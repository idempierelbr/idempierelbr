package org.idempierelbr.nfe.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.model.POWrapper;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.Tax;
import org.compiere.model.X_C_City;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.MLBRDI;
import org.idempierelbr.base.model.MLBRDILine;
import org.idempierelbr.base.model.MLBRDILineTax;
import org.idempierelbr.base.model.MLBRDocLineCOFINS;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineImportTax;
import org.idempierelbr.base.model.MLBRDocLinePIS;
import org.idempierelbr.base.model.MLBRNCM;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRNotaFiscalPackage;
import org.idempierelbr.base.model.MLBRNotaFiscalTransp;
import org.idempierelbr.base.util.BPartnerUtil;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.base.wrapper.I_W_M_Product;

/**
 * Gera a NF-e de entrada da importação a partir da Declaração de Importação (DUIMP), em rascunho:
 * uma nota por exportador, com uma linha por item.
 *
 * <p>O valor da mercadoria é o do local de embarque (VMLE), com frete e seguro à parte, e II, IPI,
 * PIS, COFINS, IBS e CBS são os da declaração. O ICMS, o CFOP e as CST vêm da Definição de
 * Impostos do tipo de transação Importação. A gravação dos impostos fica em
 * {@link org.idempierelbr.base.model.MLBRDocLineDetails}; aqui só se confere o resultado.
 *
 * <p>O Pedido de Compra e os demais documentos saem depois, da própria Nota Fiscal
 * ({@link NotaFiscalCreatePO}).
 *
 * @author Alan Lescano
 */
public class GenerateNFFromDI extends SvrProcess {

	private static final String COUNTRY_BRAZIL = "BR";

	private int p_C_DocType_ID = 0;
	private Timestamp p_DateDoc = null;

	/** O que impede a geração, para o usuário corrigir tudo de uma vez */
	private final List<String> problems = new ArrayList<String>();

	@Override
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			String name = para.getParameterName();

			if (para.getParameter() == null)
				;
			else if (name.equals("C_DocType_ID"))
				p_C_DocType_ID = para.getParameterAsInt();
			else if (name.equals("DateDoc"))
				p_DateDoc = para.getParameterAsTimestamp();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception {
		MLBRDI di = new MLBRDI(getCtx(), getRecord_ID(), get_TrxName());
		if (di.get_ID() <= 0)
			throw new AdempiereException("Execute o processo na janela da Declaração de Importação.");

		MDocType docType = new MDocType(getCtx(), p_C_DocType_ID, get_TrxName());
		if (!docType.get_ValueAsBoolean("LBR_IsDocIssuedByOrg")
				|| !MLBRNotaFiscal.LBR_NFEMODEL_55_NF_E.equals(docType.get_ValueAsString("LBR_NFBModel")))
			throw new AdempiereException("Escolha um Tipo de Documento de NF-e (modelo 55) emitida pela organização: a "
					+ "nota de importação é emitida pelo próprio importador.");

		Map<Integer, List<MLBRDILine>> linesByExporter = getPendingLines(di);
		Map<Integer, MBPartnerLocation> locations = new LinkedHashMap<Integer, MBPartnerLocation>();
		for (int C_BPartner_ID : linesByExporter.keySet())
			locations.put(C_BPartner_ID, getForeignLocation(C_BPartner_ID));
		throwProblems("A Nota Fiscal não foi gerada. Corrija na declaração:");

		for (Map.Entry<Integer, List<MLBRDILine>> entry : linesByExporter.entrySet()) {
			MLBRNotaFiscal nf = createNotaFiscal(di, docType, locations.get(entry.getKey()), entry.getValue());
			throwProblems("A Nota Fiscal não foi gerada, porque os impostos dela não bateram com os da declaração. "
					+ "Confira a Definição de Impostos do tipo de transação Importação:");
			addBufferLog(nf.get_ID(), nf.getDateDoc(), nf.getGrandTotal(), nf.getDocumentNo(), MLBRNotaFiscal.Table_ID,
					nf.get_ID());
		}

		addLog("Antes de completar a nota, informe a data de entrada e o transporte: a modalidade do frete, os volumes e "
				+ "o peso bruto não vêm na declaração.");
		return linesByExporter.size() == 1 ? "Nota Fiscal gerada em rascunho."
				: linesByExporter.size() + " Notas Fiscais geradas em rascunho, uma por exportador.";
	}

	private void throwProblems(String message) {
		if (!problems.isEmpty())
			throw new AdempiereException(message + "\n- " + String.join("\n- ", problems));
	}

	// ------------------------------------------------------------ conferência

	/** Itens que ainda não estão em Nota Fiscal, por exportador, na ordem da declaração */
	private Map<Integer, List<MLBRDILine>> getPendingLines(MLBRDI di) {
		if (di.getLBR_DUIMPStatus() != null && di.getLBR_DUIMPStatus().startsWith("CANCELADA"))
			problems.add("a DUIMP está cancelada no Portal Único");
		if (di.getLBR_ClearanceDate() == null)
			problems.add("falta a Data de Desembaraço (importe a DUIMP de novo depois do desembaraço)");
		if (!MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorContaPropria.equals(di.getLBR_DI_MediationImpType())
				&& (di.getLBR_BP_Buyer_ID() <= 0 || di.getLBR_BP_BuyerLocation_ID() <= 0))
			problems.add("falta o adquirente ou encomendante, com o endereço, que a importação por conta e ordem ou por "
					+ "encomenda exige");

		List<MLBRDILine> lines = di.getLines();
		if (lines.isEmpty())
			problems.add("a declaração não tem itens");

		Map<Integer, List<MLBRDILine>> linesByExporter = new LinkedHashMap<Integer, List<MLBRDILine>>();
		int invoiced = 0;
		for (MLBRDILine line : lines) {
			if (line.hasActiveNotaFiscal()) {
				invoiced++;
				continue;
			}
			checkLine(line);
			linesByExporter.computeIfAbsent(line.getLBR_BP_Exporter_ID(), id -> new ArrayList<MLBRDILine>()).add(line);
		}
		if (invoiced > 0 && invoiced == lines.size())
			problems.add("todos os itens já estão em Nota Fiscal (" + di.getActiveNotaFiscalNo() + ")");

		return linesByExporter;
	}

	private void checkLine(MLBRDILine line) {
		List<String> missing = new ArrayList<String>();
		if (line.getM_Product_ID() <= 0)
			missing.add("Produto");
		if (line.getLBR_BP_Exporter_ID() <= 0)
			missing.add("Exportador");
		if (line.getC_UOM_ID() <= 0)
			missing.add("Unidade");
		if (line.getQty().setScale(4, RoundingMode.HALF_UP).signum() <= 0)
			missing.add("Quantidade");
		if (line.getLBR_BoardingAmt().signum() <= 0)
			missing.add("Valor no Local de Embarque");
		if (line.getLBR_CustomsValue().signum() <= 0)
			missing.add("Valor Aduaneiro");
		if (line.getTaxes().isEmpty())
			missing.add("Tributos");

		if (!missing.isEmpty())
			problems.add("item " + line.getLine() + ": falta " + String.join(", ", missing));
		if (line.getM_Product_ID() > 0)
			checkNCM(line);
	}

	/** A nota e a Definição de Impostos usam o NCM do produto, que tem de ser o da declaração */
	private void checkNCM(MLBRDILine line) {
		MProduct product = new MProduct(getCtx(), line.getM_Product_ID(), get_TrxName());
		String productNCM = getNCM(POWrapper.create(product, I_W_M_Product.class).getLBR_NCM_ID());
		String declaredNCM = getNCM(line.getLBR_NCM_ID());
		if (productNCM.isEmpty())
			problems.add("item " + line.getLine() + ": o produto " + product.getValue() + " está sem NCM"
					+ (declaredNCM.isEmpty() ? "" : " (na declaração, " + declaredNCM + ")"));
		else if (!declaredNCM.isEmpty() && !productNCM.equals(declaredNCM))
			problems.add("item " + line.getLine() + ": o NCM do produto " + product.getValue() + " é " + productNCM
					+ ", e o da declaração, " + declaredNCM);
	}

	private String getNCM(int LBR_NCM_ID) {
		return LBR_NCM_ID <= 0 ? ""
				: TextUtil.toNumeric(new MLBRNCM(getCtx(), LBR_NCM_ID, get_TrxName()).getValue());
	}

	/** Endereço do exportador no exterior: é ele que faz da nota uma operação com o exterior */
	private MBPartnerLocation getForeignLocation(int C_BPartner_ID) {
		if (C_BPartner_ID <= 0)
			return null; // já apontado no item

		MBPartnerLocation foreign = null;
		for (MBPartnerLocation location : MBPartnerLocation.getForBPartner(getCtx(), C_BPartner_ID, get_TrxName())) {
			if (COUNTRY_BRAZIL.equals(location.getLocation(false).getCountry().getCountryCode()))
				continue;
			if (foreign == null || (location.isBillTo() && !foreign.isBillTo()))
				foreign = location;
		}
		if (foreign == null)
			problems.add("o exportador " + new MBPartner(getCtx(), C_BPartner_ID, get_TrxName()).getName()
					+ " não tem endereço no exterior");
		return foreign;
	}

	// ------------------------------------------------------------ geração

	private MLBRNotaFiscal createNotaFiscal(MLBRDI di, MDocType docType, MBPartnerLocation exporterLocation,
			List<MLBRDILine> diLines) {
		MLBRNotaFiscal nf = createHeader(di, docType, exporterLocation);

		BigDecimal netWeight = Env.ZERO;
		BigDecimal qty = Env.ZERO;
		MLBRDILine biggest = null;
		int biggestCFOP_ID = 0;

		for (MLBRDILine diLine : diLines) {
			MLBRDocLineDetailsNfe details = createLine(nf, diLine);
			netWeight = netWeight.add(diLine.getLBR_NetWeight());
			qty = qty.add(diLine.getQty());

			// Natureza da operação: a do CFOP da linha de maior valor, como na NF da operação
			if (biggest == null || diLine.getLBR_BoardingAmt().compareTo(biggest.getLBR_BoardingAmt()) > 0) {
				biggest = diLine;
				biggestCFOP_ID = details != null ? details.getLBR_CFOP_ID() : 0;
			}
		}

		// Os totais foram gravados pelas linhas
		nf.load(get_TrxName());
		if (biggestCFOP_ID > 0) {
			String description = new MLBRCFOP(getCtx(), biggestCFOP_ID, get_TrxName()).getDescription();
			if (description != null && !description.trim().isEmpty())
				nf.setLBR_NFeNatOp(description.trim());
		}
		nf.saveEx();

		createPackage(nf, qty, netWeight);
		return nf;
	}

	private MLBRNotaFiscal createHeader(MLBRDI di, MDocType docType, MBPartnerLocation exporterLocation) {
		MLocation orgLocation = new MLocation(getCtx(), MOrgInfo.get(getCtx(), di.getAD_Org_ID(), get_TrxName())
				.getC_Location_ID(), get_TrxName());
		X_C_City orgCity = BPartnerUtil.getX_C_City(getCtx(), orgLocation, get_TrxName());

		// Hoje, a nota leva também a hora
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp dateDoc = p_DateDoc == null || TimeUtil.isSameDay(p_DateDoc, now) ? now : p_DateDoc;

		MLBRNotaFiscal nf = new MLBRNotaFiscal(getCtx(), 0, get_TrxName());
		nf.setAD_Org_ID(di.getAD_Org_ID());
		nf.setC_DocType_ID(docType.getC_DocType_ID());
		nf.setLBR_NFeModel(docType.get_ValueAsString("LBR_NFBModel"));
		nf.setLBR_NFeSerie(docType.get_ValueAsString("LBR_NFeSerie"));
		nf.setLBR_IsDocIssuedByOrg(true);
		nf.setLBR_NFE_OperationType(MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_In);
		nf.setLBR_NFE_DestinationType(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoComExterior);
		nf.setLBR_FinNFe(MLBRNotaFiscal.LBR_FINNFE_NF_ENormal);
		nf.setLBR_TransactionType(MLBRNotaFiscal.LBR_TRANSACTIONTYPE_Import);
		nf.setLBR_NFeTpEmis("1");
		nf.setLBR_NFeNatOp("Importação de mercadoria");
		nf.setLBR_NFeIndFinal(MLBRNotaFiscal.LBR_NFEINDFINAL_No);
		nf.setLBR_NFeIndPres(MLBRNotaFiscal.LBR_NFEINDPRES_NaoSeAplica);
		nf.setLBR_NFeIndIntermed(MLBRNotaFiscal.LBR_NFEINDINTERMED_WithoutAnIntermediary);
		nf.setPaymentRule("0");
		nf.setDateDoc(dateDoc);
		nf.setDateAcct(dateDoc);
		nf.setC_Region_ID(orgLocation.getC_Region_ID());
		if (orgCity != null)
			nf.setC_City_ID(orgCity.get_ID());
		nf.setC_BPartner_ID(exporterLocation.getC_BPartner_ID());
		nf.setC_BPartner_Location_ID(exporterLocation.getC_BPartner_Location_ID());
		nf.setLBR_TaxPayerInfo(di.getLBR_DI_DocType() + " " + di.getLBR_DI_No() + " de "
				+ new SimpleDateFormat("dd/MM/yyyy").format(di.getDateDoc()));
		nf.setIsTaxIncluded(true);
		nf.saveEx();
		return nf;
	}

	/** @return os detalhes fiscais da linha, ou null se o imposto dela não for calculado pelo LBR */
	private MLBRDocLineDetailsNfe createLine(MLBRNotaFiscal nf, MLBRDILine diLine) {
		MLBRNotaFiscalLine nfLine = new MLBRNotaFiscalLine(getCtx(), 0, get_TrxName());
		nfLine.setAD_Org_ID(nf.getAD_Org_ID());
		nfLine.setLBR_NotaFiscal_ID(nf.getLBR_NotaFiscal_ID());
		nfLine.setLine(diLine.getLine());
		nfLine.setLBR_DI_Line_ID(diLine.getLBR_DI_Line_ID());
		nfLine.setM_Product_ID(diLine.getM_Product_ID());
		nfLine.setC_UOM_ID(diLine.getC_UOM_ID());
		nfLine.setQty(diLine.getQty());
		nfLine.setPriceActual(diLine.getLBR_BoardingAmt().divide(nfLine.getQty(), 10, RoundingMode.HALF_UP));
		nfLine.setLineNetAmt(diLine.getLBR_BoardingAmt());
		nfLine.setC_Tax_ID(Tax.getProduct(getCtx(), diLine.getM_Product_ID(), nf.getDateDoc(), nf.getDateDoc(),
				nf.getAD_Org_ID(), 0, nf.getC_BPartner_Location_ID(), nf.getC_BPartner_Location_ID(), false,
				get_TrxName()));
		// Cria os detalhes e calcula os impostos (EventHandler)
		nfLine.saveEx();

		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nfLine);
		if (details == null) {
			problems.add("item " + diLine.getLine() + ": o imposto da linha (C_Tax) não usa o provedor de impostos do LBR");
			return null;
		}
		details.setFreightAmt(diLine.getFreightAmt());
		details.setInsuredAmount(diLine.getInsuredAmount());
		details.setLBR_SiscomexAmt(diLine.getLBR_SiscomexAmt());
		details.saveEx();

		checkTaxes(diLine, details);
		return details;
	}

	/** Cada tributo da declaração tem de estar na linha, com o mesmo valor */
	private void checkTaxes(MLBRDILine diLine, MLBRDocLineDetailsNfe details) {
		String label = "item " + diLine.getLine() + ": ";
		if (details.getLBR_Tax_ID() <= 0) {
			problems.add(label + "nenhuma Definição de Impostos se aplica ao produto nesta operação");
			return;
		}

		String CFOP = details.getLBR_CFOP_ID() > 0 ? details.getLBR_CFOP().getValue() : null;
		if (CFOP == null || !CFOP.startsWith("3"))
			problems.add(label + "o CFOP " + (CFOP != null ? CFOP : "não informado") + " não é de importação (3.xxx)");

		for (MLBRDocLineIPI ipi : MLBRDocLineIPI.getOfDetails(details))
			if (ipi.getLBR_IPI_RegardingCode() <= 0)
				addLog("Item " + diLine.getLine() + ": informe o Código de Enquadramento Legal do IPI, que a CST "
						+ ipi.getLBR_IPI_TaxStatus() + " exige.");

		for (MLBRDILineTax tax : diLine.getTaxes()) {
			boolean ibscbs = MLBRDILineTax.isIBSCBS(tax.getLBR_DI_TaxType());
			// O optante do Simples Nacional informa o IBS/CBS do próprio regime
			if (ibscbs && details.isSimplesNacionalIssuer())
				continue;
			if (tax.getTaxAmt().signum() == 0)
				continue;

			BigDecimal amt = getTaxAmt(details, tax.getLBR_DI_TaxType());
			String taxName = tax.get_DisplayValue(MLBRDILineTax.COLUMNNAME_LBR_DI_TaxType, true);
			if (amt == null)
				addLog("Item " + diLine.getLine() + ": " + taxName + ", de " + tax.getTaxAmt() + ", entrou na base do ICMS, "
						+ "mas não tem campo próprio na NF-e. Confira com a contabilidade se deve ir em Outras Despesas.");
			else if (amt.compareTo(tax.getTaxAmt()) != 0)
				problems.add(label + taxName + " é " + tax.getTaxAmt() + " na declaração e " + amt + " na nota"
						+ (amt.signum() == 0 ? " (falta o imposto, ou a CST dele não tem valor)" : ""));
		}
	}

	/** @return valor do tributo na linha, zero se não estiver nela, ou null se a NF-e não o informa */
	private static BigDecimal getTaxAmt(MLBRDocLineDetailsNfe details, String taxType) {
		switch (taxType) {
			case MLBRDILineTax.LBR_DI_TAXTYPE_ImpostoDeImportaçãoII:
				for (MLBRDocLineImportTax tax : MLBRDocLineImportTax.getOfDetails(details))
					return tax.getLBR_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_IPI:
				for (MLBRDocLineIPI tax : MLBRDocLineIPI.getOfDetails(details))
					return tax.getLBR_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_PIS_Importação:
				for (MLBRDocLinePIS tax : MLBRDocLinePIS.getOfDetails(details))
					return tax.getLBR_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_COFINS_Importação:
				for (MLBRDocLineCOFINS tax : MLBRDocLineCOFINS.getOfDetails(details))
					return tax.getLBR_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_CBS:
				for (MLBRDocLineIBSCBS tax : MLBRDocLineIBSCBS.getOfDetails(details))
					return tax.getLBR_CBS_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_IBSEstadual:
				for (MLBRDocLineIBSCBS tax : MLBRDocLineIBSCBS.getOfDetails(details))
					return tax.getLBR_IBS_UF_TaxAmt();
				return Env.ZERO;
			case MLBRDILineTax.LBR_DI_TAXTYPE_IBSMunicipal:
				for (MLBRDocLineIBSCBS tax : MLBRDocLineIBSCBS.getOfDetails(details))
					return tax.getLBR_IBS_Mun_TaxAmt();
				return Env.ZERO;
			default:
				return null;
		}
	}

	private void createPackage(MLBRNotaFiscal nf, BigDecimal qty, BigDecimal netWeight) {
		MLBRNotaFiscalTransp transp = nf.getTransp();
		if (transp == null)
			return;

		MLBRNotaFiscalPackage pack = new MLBRNotaFiscalPackage(getCtx(), 0, get_TrxName());
		pack.setAD_Org_ID(nf.getAD_Org_ID());
		pack.setLBR_NotaFiscalTransp_ID(transp.get_ID());
		pack.setC_UOM_ID(MUOM.getDefault_UOM_ID(getCtx()));
		pack.setQty(qty);
		pack.setLBR_NetWeight(netWeight);
		pack.setLBR_GrossWeight(netWeight);
		pack.saveEx();
	}
}
