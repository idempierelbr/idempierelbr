package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import org.compiere.model.MSysConfig;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineIS;
import org.idempierelbr.base.util.TextUtil;

/**
 * Repete na linha da devolução os valores e os tributos do item da nota de origem, na proporção do
 * que está sendo devolvido. A devolução anula a operação original, com a base, a alíquota e o
 * imposto dela, e não com o cadastro de hoje.
 * <p>
 * Seguem a nota de origem o ICMS (com ST e DIFAL), o IPI, o IBS/CBS e o Imposto Seletivo. O PIS e a
 * COFINS continuam os da Definição de Impostos da devolução: o crédito e o estorno deles dependem do
 * regime da empresa, e não do que o fornecedor destacou.
 */
final class EspelhoFiscal {

	/** Parte de um item da nota de origem numa linha da devolução */
	static final class Parcela {
		final ItemOrigem item;
		final RateioDevolucao rateio;
		/** Na unidade de estoque */
		final BigDecimal quantidade;

		Parcela(ItemOrigem item, RateioDevolucao rateio, BigDecimal quantidade) {
			this.item = item;
			this.rateio = rateio;
			this.quantidade = quantidade;
		}
	}

	/** Modalidade da base do ICMS: valor da operação. Da base do ICMS-ST: margem de valor agregado */
	private static final String MODBC_VALOR_OPERACAO = "3";
	private static final String MODBCST_MVA = "4";

	/** Enquadramento do IPI: tributação normal, e outros */
	private static final int CENQ_OUTROS = 999;

	/** Colunas de controle, que o registro novo recebe ao ser gravado */
	private static final Set<String> COLUNAS_PADRAO = Set.of("AD_Client_ID", "AD_Org_ID", "IsActive", "Created",
			"CreatedBy", "Updated", "UpdatedBy");

	private final boolean entrada;

	/** @param entrada true se a devolução é uma entrada na empresa (devolução de venda) */
	EspelhoFiscal(boolean entrada) {
		this.entrada = entrada;
	}

	/**
	 * @param destino     detalhes da linha da autorização, da fatura ou da NF de devolução
	 * @param parcelas    itens de origem que formam a linha
	 * @param LBR_CFOP_ID CFOP da devolução, ou 0 para manter o da configuração
	 */
	void aplica(MLBRDocLineDetails destino, List<Parcela> parcelas, int LBR_CFOP_ID) {
		MLBRDocLineDetails origem = parcelas.get(0).item.getDetalhes();

		if (LBR_CFOP_ID > 0)
			destino.setLBR_CFOP_ID(LBR_CFOP_ID);

		if (origem.getLBR_NCM_ID() > 0)
			destino.setLBR_NCM_ID(origem.getLBR_NCM_ID());

		destino.setLBR_EXTIPI(origem.getLBR_EXTIPI());
		destino.setLBR_FCIControlNo(origem.getLBR_FCIControlNo());
		destino.setLBR_IsGrossAmtInTotal(origem.isLBR_IsGrossAmtInTotal());
		destino.setLBR_UOMTax_ID(origem.getLBR_UOMTax_ID());
		destino.setLBR_QtyTax(soma(parcelas, p -> p.rateio.quantidade(p.item.getDetalhes().getLBR_QtyTax())));
		destino.setLBR_GrossAmt(soma(parcelas, p -> p.rateio.valor(p.item.getDetalhes().getLBR_GrossAmt())));
		destino.setLBR_PriceTax(RateioDevolucao.preco(destino.getLBR_GrossAmt(), destino.getLBR_QtyTax(),
				origem.getLBR_PriceTax()));
		destino.setDiscountAmt(soma(parcelas, p -> p.rateio.valor(p.item.getDetalhes().getDiscountAmt())));
		destino.setFreightAmt(soma(parcelas, p -> p.rateio.valor(p.item.getDetalhes().getFreightAmt())));
		destino.setInsuredAmount(soma(parcelas, p -> p.rateio.valor(p.item.getDetalhes().getInsuredAmount())));
		destino.setSurcharges(soma(parcelas, p -> p.rateio.valor(p.item.getDetalhes().getSurcharges())));

		// Esta gravação recalcula os impostos pela configuração: os da nota entram depois
		destino.saveEx();

		aplicaICMS(destino, parcelas);
		aplicaIPI(destino, parcelas);
		aplicaIBSCBS(destino, parcelas);
		aplicaIS(destino, parcelas);
	}

	// ------------------------------------------------------------ tributos

	private void aplicaICMS(MLBRDocLineDetails destino, List<Parcela> parcelas) {
		MLBRDocLineICMS icms = espelha(destino, parcelas, MLBRDocLineICMS::getOfDetails,
				() -> new MLBRDocLineICMS(destino.getCtx(), 0, destino.get_TrxName()));

		// A nota sem ICMS informado não diz nada: fica o da configuração
		if (icms == null)
			return;

		boolean origemSN = MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(icms.getLBR_ICMSRegime());
		String regime = getRegime(destino);
		boolean comICMS = isPositivo(icms.getLBR_TaxAmt());
		boolean comST = isPositivo(icms.getLBR_ICMSST_TaxAmt());
		String situacao = SituacaoICMSDevolucao.getSituacao(icms.getLBR_ICMSRegime(),
				origemSN ? icms.getLBR_ICMS_TaxStatusSN() : icms.getLBR_ICMS_TaxStatusTN(), regime, comICMS, comST);

		if (situacao == null)
			return;

		boolean emitenteSN = MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(regime);
		icms.setLBR_ICMSRegime(regime);
		icms.setLBR_ICMS_TaxStatusTN(emitenteSN ? null : situacao);
		icms.setLBR_ICMS_TaxStatusSN(emitenteSN ? situacao : null);
		icms.set_ValueOfColumn("LBR_ICMS_OwnTaxStatus", null);

		// Crédito do Simples transferido pelo fornecedor: não se destaca na devolução
		icms.setLBR_TaxRateCredit(null);
		icms.setLBR_TaxAmtCredit(null);

		completaICMS(icms, situacao, destino);

		remove(MLBRDocLineICMS.getOfDetails(destino));
		// O benefício fiscal é o da UF de quem emite
		icms.updateCBenef(destino, destino.getProduct(), null);
		icms.saveEx();
	}

	/** Campos que a emissão exige e que o XML do fornecedor, ou a troca de regime, deixa vazios */
	private static void completaICMS(MLBRDocLineICMS icms, String situacao, MLBRDocLineDetails detalhes) {
		if (icms.getLBR_TaxBaseAmt() != null || icms.getLBR_TaxRate() != null || icms.getLBR_TaxAmt() != null) {
			icms.setLBR_TaxBaseAmt(zeroSeNull(icms.getLBR_TaxBaseAmt()));
			icms.setLBR_TaxRate(zeroSeNull(icms.getLBR_TaxRate()));
			icms.setLBR_TaxAmt(zeroSeNull(icms.getLBR_TaxAmt()));

			if (isVazio(icms.getLBR_ICMS_TaxBaseType()))
				icms.setLBR_ICMS_TaxBaseType(MODBC_VALOR_OPERACAO);
		}

		if (isPositivo(icms.getLBR_ICMSST_TaxAmt()) && isVazio(icms.getLBR_ICMSST_TaxBaseType()))
			icms.setLBR_ICMSST_TaxBaseType(MODBCST_MVA);

		if (TextUtil.match(situacao, MLBRDocLineICMS.CSOSN_500)) {
			icms.setLBR_ICMSST_TaxBAmtWhd(zeroSeNull(icms.getLBR_ICMSST_TaxBAmtWhd()));
			icms.setLBR_ICMSST_TaxAmtWhd(zeroSeNull(icms.getLBR_ICMSST_TaxAmtWhd()));
		}

		if (TextUtil.match(situacao, MLBRDocLineICMS.CST_ICMS_20, MLBRDocLineICMS.CST_ICMS_70)
				&& icms.getLBR_TaxBase() == null)
			icms.setLBR_TaxBase(getReducao(icms.getLBR_TaxBaseAmt(), detalhes));
	}

	/** Percentual de redução da base, para a nota importada sem ele: o que falta para a base cheia */
	private static BigDecimal getReducao(BigDecimal base, MLBRDocLineDetails detalhes) {
		BigDecimal cheia = detalhes.getLBR_GrossAmt().subtract(detalhes.getDiscountAmt())
				.add(detalhes.getFreightAmt()).add(detalhes.getInsuredAmount()).add(detalhes.getSurcharges());

		if (base == null || cheia.signum() <= 0 || base.compareTo(cheia) >= 0)
			return Env.ZERO;

		return Env.ONEHUNDRED.subtract(base.multiply(Env.ONEHUNDRED).divide(cheia, 4, RoundingMode.HALF_UP));
	}

	private void aplicaIPI(MLBRDocLineDetails destino, List<Parcela> parcelas) {
		MLBRDocLineIPI ipi = espelha(destino, parcelas, MLBRDocLineIPI::getOfDetails,
				() -> new MLBRDocLineIPI(destino.getCtx(), 0, destino.get_TrxName()));

		// Sem IPI na origem, não há IPI a devolver
		remove(MLBRDocLineIPI.getOfDetails(destino));

		if (ipi == null)
			return;

		ipi.setLBR_IPI_TaxStatus(SituacaoIPIDevolucao.getSituacao(ipi.getLBR_IPI_TaxStatus(), entrada));
		ipi.set_ValueOfColumn("LBR_IPI_OwnTaxStatus", null);

		if (ipi.getLBR_IPI_RegardingCode() <= 0)
			ipi.setLBR_IPI_RegardingCode(CENQ_OUTROS);

		if (ipi.getCalculationType() == null)
			ipi.setCalculationType(MLBRDocLineIPI.CALCULATIONTYPE_Percentage);

		ipi.setLBR_TaxBaseAmt(zeroSeNull(ipi.getLBR_TaxBaseAmt()));
		ipi.setLBR_TaxRate(zeroSeNull(ipi.getLBR_TaxRate()));
		ipi.setLBR_TaxAmt(zeroSeNull(ipi.getLBR_TaxAmt()));
		ipi.saveEx();
	}

	private void aplicaIBSCBS(MLBRDocLineDetails destino, List<Parcela> parcelas) {
		// O optante do Simples informa o IBS/CBS do regime dele, e não o da nota de origem
		if (MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(getRegime(destino)))
			return;

		MLBRDocLineIBSCBS ibscbs = espelha(destino, parcelas, MLBRDocLineIBSCBS::getOfDetails,
				() -> new MLBRDocLineIBSCBS(destino.getCtx(), 0, destino.get_TrxName()));

		// Nota anterior à Reforma, ou de fornecedor do Simples: fica o da configuração
		if (ibscbs == null || ibscbs.getLBR_TaxBaseAmt() == null)
			return;

		remove(MLBRDocLineIBSCBS.getOfDetails(destino));
		ibscbs.saveEx();
	}

	private void aplicaIS(MLBRDocLineDetails destino, List<Parcela> parcelas) {
		MLBRDocLineIS is = espelha(destino, parcelas, MLBRDocLineIS::getOfDetails,
				() -> new MLBRDocLineIS(destino.getCtx(), 0, destino.get_TrxName()));

		remove(MLBRDocLineIS.getOfDetails(destino));

		if (is != null)
			is.saveEx();
	}

	// ------------------------------------------------------------ cópia proporcional

	/**
	 * Copia o tributo dos itens de origem, com as bases e os valores na proporção devolvida. As
	 * alíquotas e as situações são as do primeiro item; os valores somam todos.
	 *
	 * @return registro novo, não gravado, ou null se a origem não tiver o tributo
	 */
	private static <T extends PO> T espelha(MLBRDocLineDetails destino, List<Parcela> parcelas,
			Function<MLBRDocLineDetails, T[]> tributos, Supplier<T> novo) {
		T espelho = null;

		for (Parcela parcela : parcelas) {
			T[] daOrigem = tributos.apply(parcela.item.getDetalhes());

			if (daOrigem.length == 0)
				continue;

			T origem = daOrigem[0];
			boolean primeiro = espelho == null;

			if (primeiro) {
				espelho = novo.get();
				copia(origem, espelho);
				espelho.setAD_Org_ID(destino.getAD_Org_ID());
				espelho.set_ValueOfColumn(MLBRDocLineDetails.COLUMNNAME_LBR_DocLine_Details_ID, destino.get_ID());
			}

			for (int i = 0; i < origem.get_ColumnCount(); i++) {
				String coluna = origem.get_ColumnName(i);

				if (!(origem.get_Value(i) instanceof BigDecimal)
						|| !(RateioDevolucao.isValor(coluna) || RateioDevolucao.isQuantidade(coluna)))
					continue;

				BigDecimal valor = parcela.rateio.coluna(coluna, (BigDecimal) origem.get_Value(i));
				Object somado = primeiro ? null : espelho.get_Value(coluna);
				espelho.set_ValueOfColumn(coluna, somado == null ? valor : valor.add((BigDecimal) somado));
			}
		}

		return espelho;
	}

	private static void copia(PO origem, PO destino) {
		POInfo info = POInfo.getPOInfo(origem.getCtx(), origem.get_Table_ID(), origem.get_TrxName());

		for (int i = 0; i < info.getColumnCount(); i++) {
			String coluna = info.getColumnName(i);

			if (!info.isVirtualColumn(i) && !info.isKey(i) && !COLUNAS_PADRAO.contains(coluna)
					&& !coluna.equals(PO.getUUIDColumnName(origem.get_TableName())))
				destino.set_ValueOfColumn(coluna, origem.get_Value(i));
		}
	}

	private static BigDecimal soma(List<Parcela> parcelas, Function<Parcela, BigDecimal> valor) {
		BigDecimal soma = Env.ZERO;

		for (Parcela parcela : parcelas)
			soma = soma.add(zeroSeNull(valor.apply(parcela)));

		return soma;
	}

	private static void remove(PO[] registros) {
		for (PO registro : registros)
			registro.deleteEx(true);
	}

	static String getRegime(PO documento) {
		return MSysConfig.getValue("LBR_ICMS_REGIME", MLBRDocLineICMS.LBR_ICMSREGIME_DefaultTaxation,
				documento.getAD_Client_ID(), documento.getAD_Org_ID());
	}

	private static boolean isPositivo(BigDecimal valor) {
		return valor != null && valor.signum() > 0;
	}

	private static boolean isVazio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}

	private static BigDecimal zeroSeNull(BigDecimal valor) {
		return valor != null ? valor : Env.ZERO;
	}
}
