package org.idempierelbr.tax.cost;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.compiere.model.MOrderLine;
import org.compiere.model.MTax;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDocLineCOFINS;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineIS;
import org.idempierelbr.base.model.MLBRDocLineISSQN;
import org.idempierelbr.base.model.MLBRDocLineImportTax;
import org.idempierelbr.base.model.MLBRDocLinePIS;
import org.idempierelbr.base.model.MLBRNCMMono;
import org.idempierelbr.base.model.MLBRTax;

/**
 * Custo unitário de aquisição da linha do pedido de compra, gravado em
 * {@code C_OrderLine.PriceCost}.
 * <p>
 * O core do iDempiere usa o {@code PriceCost}, quando diferente de zero, como custo do
 * pedido no {@code Doc_MatchPO} e no {@code Doc_InOut} (recebimento com custo médio de
 * pedido ou custo padrão por lote). Assim o LBR não precisa sobrescrever essas classes:
 * basta informar o custo já com os impostos brasileiros tratados.
 * <p>
 * Regra (CPC 16, item 11; RIR/2018, art. 301): o custo é o preço pago pelo item, mais
 * frete, seguro e outras despesas da linha, menos descontos, mais os impostos cobrados
 * além do preço, menos os impostos recuperáveis. Por imposto:
 * <pre>
 *   recuperável e incluído no preço       custo = preço - imposto
 *   recuperável e não incluído no preço   custo = preço
 *   não recuperável e incluído no preço   custo = preço
 *   não recuperável e não incluído        custo = preço + imposto
 * </pre>
 * Hoje "recuperável" é {@code C_Tax.IsSalesTax = N} do imposto do grupo, com duas
 * exceções: NCM monofásico nunca é recuperável, e o ICMS próprio não entra no cálculo
 * quando a linha tem ICMS-ST.
 * <p>
 * IBS, CBS e IS seguem a mesma regra a partir de 2027, quando compõem o total do documento
 * (somados ao preço ou extraídos dele, {@link MLBRDocLineDetails#isIBSCBSInTotal()}): o
 * recuperável fica fora do custo e o não recuperável soma. Até 2026 o destaque é
 * informativo (não é pago nem gera crédito) e não entra no custo.
 * <p>
 * Quando é gravado: o {@code PriceCost} é um campo do core, opcional e editável na janela
 * de pedido de compra. O LBR o preenche sempre que mudam os dados de que ele depende
 * (detalhes da linha, frete, seguro, impostos), e o usuário pode sobrescrevê-lo à mão:
 * o valor digitado vale até a próxima mudança desses dados. Zerar o campo devolve o
 * cálculo ao LBR. Pedidos anteriores a esta regra, com o campo zerado, são preenchidos
 * na contabilização ({@link #fillPriceCost(int, String)}).
 */
public class AcquisitionCost {

	/**	Logger			*/
	private static final CLogger s_log = CLogger.getCLogger(AcquisitionCost.class);

	/** Escala do custo unitário, a mesma usada pelo core ao ratear custo por quantidade */
	public static final int UNIT_COST_SCALE = 12;

	/** Tabelas de impostos da linha que entram no custo */
	public static final String[] TAX_TABLES = new String[] {
		MLBRDocLineICMS.Table_Name, MLBRDocLineIPI.Table_Name, MLBRDocLinePIS.Table_Name,
		MLBRDocLineCOFINS.Table_Name, MLBRDocLineImportTax.Table_Name, MLBRDocLineISSQN.Table_Name,
		MLBRDocLineIBSCBS.Table_Name, MLBRDocLineIS.Table_Name
	};

	/**
	 * @param tableName nome da tabela
	 * @return true se a tabela guarda impostos da linha que entram no custo
	 */
	public static boolean isTaxTable(String tableName) {
		for (String taxTable : TAX_TABLES) {
			if (taxTable.equals(tableName))
				return true;
		}
		return false;
	}

	/**
	 * Parcela de imposto da linha para o cálculo do custo.
	 * @param name nome do imposto (para log)
	 * @param amount valor do imposto na linha
	 * @param included o imposto está contido no preço (não é somado ao total do documento)
	 * @param recoverable o imposto gera crédito para o comprador
	 */
	public record TaxPart(String name, BigDecimal amount, boolean included, boolean recoverable) {

		/** Ajuste deste imposto sobre o custo da linha */
		public BigDecimal costAdjustment() {
			if (amount == null || amount.signum() == 0)
				return BigDecimal.ZERO;
			BigDecimal adjustment = BigDecimal.ZERO;
			if (!included)
				adjustment = adjustment.add(amount);		//	pago além do preço
			if (recoverable)
				adjustment = adjustment.subtract(amount);	//	volta como crédito
			return adjustment;
		}
	}

	/**
	 * Custo unitário de aquisição.
	 * @param priceActual preço unitário da linha
	 * @param additionalCosts frete + seguro + outras despesas - desconto da linha (total da linha)
	 * @param taxes impostos da linha
	 * @param qty quantidade da linha
	 * @return custo unitário, com escala {@link #UNIT_COST_SCALE}
	 */
	public static BigDecimal unitCost(BigDecimal priceActual, BigDecimal additionalCosts, List<TaxPart> taxes, BigDecimal qty) {
		BigDecimal price = priceActual != null ? priceActual : BigDecimal.ZERO;
		BigDecimal lineAdjustment = additionalCosts != null ? additionalCosts : BigDecimal.ZERO;
		if (taxes != null) {
			for (TaxPart tax : taxes)
				lineAdjustment = lineAdjustment.add(tax.costAdjustment());
		}
		if (lineAdjustment.signum() == 0 || qty == null || qty.signum() == 0)
			return price;
		return price.add(lineAdjustment.divide(qty, UNIT_COST_SCALE, RoundingMode.HALF_UP));
	}

	/**
	 * Custo unitário de aquisição da linha do pedido de compra.
	 * @param line linha do pedido
	 * @return custo unitário, ou null se a linha não tiver detalhes de impostos do LBR
	 */
	public static BigDecimal unitCost(MOrderLine line) {
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		if (details == null)
			return null;

		BigDecimal additionalCosts = Env.ZERO;
		if (details.getSurcharges() != null)
			additionalCosts = additionalCosts.add(details.getSurcharges());
		if (details.getFreightAmt() != null)
			additionalCosts = additionalCosts.add(details.getFreightAmt());
		if (details.getInsuredAmount() != null)
			additionalCosts = additionalCosts.add(details.getInsuredAmount());
		additionalCosts = additionalCosts.add(discountNotInPrice(line.getPriceActual(), line.getQtyOrdered(),
				details.getLBR_GrossAmt(), details.getDiscountAmt()));

		return unitCost(line.getPriceActual(), additionalCosts, getTaxParts(line, details), line.getQtyOrdered());
	}

	/**
	 * Parte do desconto da linha que o preço ainda não tem, com sinal negativo.
	 * <p>
	 * O valor da operação é o valor bruto menos o desconto, a mesma base dos impostos da
	 * linha. Com desconto impresso, o valor bruto é o de lista e o {@code PriceActual} já
	 * vem com o desconto: subtrair o desconto do preço o contaria duas vezes. Quando o
	 * desconto é informado à parte (nota importada, por exemplo), o valor bruto é o do
	 * preço e o desconto inteiro é subtraído.
	 * @param priceActual preço unitário da linha
	 * @param qty quantidade da linha
	 * @param grossAmt valor bruto da linha (LBR_GrossAmt)
	 * @param discountAmt desconto da linha
	 * @return ajuste do total da linha: valor da operação menos preço x quantidade
	 */
	public static BigDecimal discountNotInPrice(BigDecimal priceActual, BigDecimal qty, BigDecimal grossAmt, BigDecimal discountAmt) {
		BigDecimal discount = discountAmt != null ? discountAmt : BigDecimal.ZERO;
		if (grossAmt == null || grossAmt.signum() == 0 || priceActual == null || qty == null)
			return discount.negate();
		return grossAmt.subtract(discount).subtract(priceActual.multiply(qty));
	}

	/**
	 * Impostos da linha, com a recuperabilidade do imposto do grupo na tributação da linha.
	 * Um grupo sem imposto na tributação da linha não entra no custo.
	 */
	private static List<TaxPart> getTaxParts(MOrderLine line, MLBRDocLineDetailsTax details) {
		Map<Integer, MTax> taxByGroup = getTaxByGroup(line.getCtx(), line.getC_Tax_ID());
		String ncm = getNCM(details);
		List<TaxPart> parts = new ArrayList<TaxPart>();

		addIBSCBS(parts, taxByGroup, ncm, details);

		MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(details);
		if (icmsLines.length > 0) {
			MLBRDocLineICMS icms = icmsLines[0];
			boolean hasST = icms.getLBR_ICMSST_TaxAmt() != null && icms.getLBR_ICMSST_TaxAmt().signum() != 0;
			//	Com ICMS-ST, o ICMS próprio não é recuperado nem somado ao custo
			if (!hasST)
				add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_ICMS_NAME, icms.getLBR_TaxAmt(), icms.isTaxIncluded());
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_ICMSST_NAME, icms.getLBR_ICMSST_TaxAmt(), icms.isLBR_ICMSST_IsTaxIncluded());
		}

		MLBRDocLineIPI[] ipiLines = MLBRDocLineIPI.getOfDetails(details);
		if (ipiLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_IPI_NAME, ipiLines[0].getLBR_TaxAmt(), ipiLines[0].isTaxIncluded());

		MLBRDocLinePIS[] pisLines = MLBRDocLinePIS.getOfDetails(details);
		if (pisLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_PIS_NAME, pisLines[0].getLBR_TaxAmt(), pisLines[0].isTaxIncluded());

		MLBRDocLineCOFINS[] cofinsLines = MLBRDocLineCOFINS.getOfDetails(details);
		if (cofinsLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_COFINS_NAME, cofinsLines[0].getLBR_TaxAmt(), cofinsLines[0].isTaxIncluded());

		MLBRDocLineImportTax[] iiLines = MLBRDocLineImportTax.getOfDetails(details);
		if (iiLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_II_NAME, iiLines[0].getLBR_TaxAmt(), iiLines[0].isTaxIncluded());

		MLBRDocLineISSQN[] issqnLines = MLBRDocLineISSQN.getOfDetails(details);
		if (issqnLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_ISSQN_NAME, issqnLines[0].getLBR_TaxAmt(), issqnLines[0].isTaxIncluded());

		return parts;
	}

	/**
	 * IBS, CBS e IS da linha de qualquer documento de compra, com a recuperabilidade do imposto
	 * do grupo na tributação da linha, pela regra da classe. Até 2026 (destaque informativo), a
	 * lista sai vazia. Para plugins que calculam o custo por conta própria, como o da fatura de
	 * compra: some {@link TaxPart#costAdjustment()} ao total da linha.
	 * @param details detalhes da linha
	 * @param C_Tax_ID imposto da linha (resumo ou não)
	 * @return parcelas de IBS, CBS e IS
	 */
	public static List<TaxPart> getIBSCBSTaxParts(MLBRDocLineDetails details, int C_Tax_ID) {
		List<TaxPart> parts = new ArrayList<TaxPart>();
		addIBSCBS(parts, getTaxByGroup(details.getCtx(), C_Tax_ID), getNCM(details), details);
		return parts;
	}

	/**	IBS, CBS e IS: só a partir de 2027 (ver a documentação da classe) */
	private static void addIBSCBS(List<TaxPart> parts, Map<Integer, MTax> taxByGroup, String ncm,
			MLBRDocLineDetails details) {
		if (!details.isIBSCBSInTotal())
			return;

		MLBRDocLineIBSCBS[] ibscbsLines = MLBRDocLineIBSCBS.getOfDetails(details);
		if (ibscbsLines.length > 0) {
			MLBRDocLineIBSCBS ibscbs = ibscbsLines[0];
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_IBS_UF_NAME, ibscbs.getLBR_IBS_UF_TaxAmt(), ibscbs.isLBR_IBS_UF_IsTaxIncluded());
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_IBS_MUN_NAME, ibscbs.getLBR_IBS_Mun_TaxAmt(), ibscbs.isLBR_IBS_Mun_IsTaxIncluded());
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_CBS_NAME, ibscbs.getLBR_CBS_TaxAmt(), ibscbs.isLBR_CBS_IsTaxIncluded());
		}

		MLBRDocLineIS[] isLines = MLBRDocLineIS.getOfDetails(details);
		if (isLines.length > 0)
			add(parts, taxByGroup, ncm, MLBRTax.TAX_GROUP_IS_NAME, isLines[0].getLBR_TaxAmt(), isLines[0].isTaxIncluded());
	}

	private static String getNCM(MLBRDocLineDetails details) {
		return details.getLBR_NCM_ID() > 0 ? details.getLBR_NCM().getValue() : null;
	}

	private static void add(List<TaxPart> parts, Map<Integer, MTax> taxByGroup, String ncm,
			String groupName, BigDecimal amount, boolean included) {
		if (amount == null || amount.signum() == 0)
			return;
		MTax tax = taxByGroup.get(MLBRTax.getTaxGroupID(groupName));
		if (tax == null)
			return;
		boolean recoverable = !tax.isSalesTax();
		//	NCM monofásico: imposto não recuperável e contido no preço
		if (ncm != null && MLBRNCMMono.isMonophase(tax.getC_Tax_ID(), ncm)) {
			recoverable = false;
			included = true;
		}
		parts.add(new TaxPart(groupName, amount, included, recoverable));
	}

	/**
	 * Imposto de cada grupo de impostos do LBR na tributação da linha: os filhos do
	 * imposto resumo, ou o próprio imposto. É o mesmo desdobramento que o provedor de
	 * impostos faz no C_OrderTax ao preparar o pedido, mas não depende dele.
	 */
	private static Map<Integer, MTax> getTaxByGroup(Properties ctx, int C_Tax_ID) {
		Map<Integer, MTax> taxByGroup = new HashMap<Integer, MTax>();
		if (C_Tax_ID <= 0)
			return taxByGroup;
		MTax tax = MTax.get(ctx, C_Tax_ID);
		MTax[] taxes = tax.isSummary() ? tax.getChildTaxes(false) : new MTax[] {tax};
		for (MTax t : taxes) {
			int groupID = t.get_ValueAsInt("LBR_TaxGroup_ID");
			if (groupID > 0 && !taxByGroup.containsKey(groupID))
				taxByGroup.put(groupID, t);
		}
		return taxByGroup;
	}

	/**
	 * Recalcula o custo da linha de pedido de compra dona dos detalhes ou do imposto gravado.
	 * Detalhes de fatura, autorização de devolução e nota fiscal são ignorados.
	 * @param po registro de LBR_DocLine_Details ou de uma das {@link #TAX_TABLES}
	 */
	public static void updatePriceCostOfDetails(PO po) {
		//	Detalhes de outro documento: nem consulta o banco
		if (MLBRDocLineDetails.Table_Name.equals(po.get_TableName())
				&& po.get_ValueAsInt(MLBRDocLineDetails.COLUMNNAME_C_OrderLine_ID) <= 0)
			return;
		//	Uma consulta só, que já descarta o pedido de venda, sem carregar linha e pedido
		int C_OrderLine_ID = DB.getSQLValueEx(po.get_TrxName(),
				"SELECT COALESCE(MAX(ol.C_OrderLine_ID),0) FROM LBR_DocLine_Details d "
				+ "JOIN C_OrderLine ol ON (ol.C_OrderLine_ID=d.C_OrderLine_ID) "
				+ "JOIN C_Order o ON (o.C_Order_ID=ol.C_Order_ID) "
				+ "WHERE d.LBR_DocLine_Details_ID=? AND o.IsSOTrx='N'",
				po.get_ValueAsInt(MLBRDocLineDetails.COLUMNNAME_LBR_DocLine_Details_ID));
		if (C_OrderLine_ID <= 0)
			return;
		updatePriceCost(new MOrderLine(po.getCtx(), C_OrderLine_ID, po.get_TrxName()), false);
	}

	/**
	 * Mantém o custo digitado pelo usuário na linha, depois do recálculo dos detalhes
	 * disparado pela mesma gravação. Custo digitado igual a zero devolve o cálculo ao LBR.
	 * @param line linha do pedido, recém-gravada
	 * @param userPriceCost custo digitado
	 */
	public static void keepUserPriceCost(MOrderLine line, BigDecimal userPriceCost) {
		if (line.getParent().isSOTrx())
			return;
		if (userPriceCost.signum() == 0) {
			updatePriceCost(new MOrderLine(line.getCtx(), line.getC_OrderLine_ID(), line.get_TrxName()), false);
			return;
		}
		DB.executeUpdateEx("UPDATE C_OrderLine SET PriceCost=? WHERE C_OrderLine_ID=? AND COALESCE(PriceCost,0)<>?",
				new Object[] {userPriceCost, line.getC_OrderLine_ID(), userPriceCost}, line.get_TrxName());
	}

	/**
	 * Grava o custo unitário de aquisição da linha do pedido de compra.
	 * Usa UPDATE direto: a linha não deve ser salva de novo (o save dispara o
	 * recálculo dos impostos do pedido).
	 * @param line linha do pedido
	 * @param onlyIfEmpty só grava se o PriceCost estiver zerado (pedidos anteriores a esta regra)
	 */
	public static void updatePriceCost(MOrderLine line, boolean onlyIfEmpty) {
		if (line == null || line.getC_OrderLine_ID() <= 0)
			return;
		if (onlyIfEmpty && line.getPriceCost() != null && line.getPriceCost().signum() != 0)
			return;
		if (line.getParent().isSOTrx())
			return;
		BigDecimal cost = unitCost(line);
		if (cost == null)
			return;
		if (line.getPriceCost() != null && line.getPriceCost().compareTo(cost) == 0)
			return;
		//	Sem set_Value na linha em memória: marcada como alterada, o PriceCost voltaria
		//	a ser tratado como digitado pelo usuário num save seguinte
		DB.executeUpdateEx("UPDATE C_OrderLine SET PriceCost=? WHERE C_OrderLine_ID=?",
				new Object[] {cost, line.getC_OrderLine_ID()}, line.get_TrxName());
		if (s_log.isLoggable(java.util.logging.Level.FINE))
			s_log.fine("C_OrderLine_ID=" + line.getC_OrderLine_ID() + " PriceCost=" + cost);
	}

	/**
	 * Preenche o custo das linhas de pedido de compra que ainda estão sem PriceCost.
	 * @param C_OrderLine_ID linha do pedido
	 * @param trxName transação
	 */
	public static void fillPriceCost(int C_OrderLine_ID, String trxName) {
		if (C_OrderLine_ID <= 0)
			return;
		updatePriceCost(new MOrderLine(Env.getCtx(), C_OrderLine_ID, trxName), true);
	}

	/**
	 * Preenche o custo das linhas de pedido de compra de um recebimento que ainda
	 * estão sem PriceCost.
	 * @param M_InOut_ID recebimento
	 * @param trxName transação
	 */
	public static void fillPriceCostOfReceipt(int M_InOut_ID, String trxName) {
		int[] orderLineIDs = DB.getIDsEx(trxName,
				"SELECT DISTINCT iol.C_OrderLine_ID FROM M_InOutLine iol "
				+ "JOIN M_InOut io ON (io.M_InOut_ID=iol.M_InOut_ID) "
				+ "JOIN C_OrderLine ol ON (ol.C_OrderLine_ID=iol.C_OrderLine_ID) "
				+ "WHERE io.M_InOut_ID=? AND io.IsSOTrx='N' AND COALESCE(ol.PriceCost,0)=0",
				M_InOut_ID);
		for (int C_OrderLine_ID : orderLineIDs)
			fillPriceCost(C_OrderLine_ID, trxName);
	}
}
