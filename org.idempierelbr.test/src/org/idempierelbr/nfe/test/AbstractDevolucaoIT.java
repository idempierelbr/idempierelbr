package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocation;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_C_City;
import org.compiere.process.DocAction;
import org.compiere.util.CacheMgt;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.nfe.devolucao.BuscaOrigem;
import org.idempierelbr.nfe.devolucao.GeradorDevolucao;
import org.idempierelbr.nfe.devolucao.MotivoDevolucao;
import org.idempierelbr.nfe.devolucao.NotaOrigem;
import org.idempierelbr.nfe.devolucao.ResultadoDevolucao;
import org.idempierelbr.nfe.devolucao.SolicitacaoDevolucao;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;

/**
 * Cenário dos testes de devolução: pedido, recebimento (ou remessa), fatura e nota de origem no
 * GardenWorld, com o imposto GST/PST calculado pelo LBR. O rollback desfaz tudo.
 */
abstract class AbstractDevolucaoIT extends AbstractLBRTestCase {


	static final Timestamp TODAY = TimeUtil.getDay(System.currentTimeMillis());
	static final int OAK = DictionaryIDs.M_Product.OAK.id;
	static final int ELM = DictionaryIDs.M_Product.ELM.id;
	static final int TREE_FARM = DictionaryIDs.C_BPartner.TREE_FARM.id;
	static final int JOE_BLOCK = DictionaryIDs.C_BPartner.JOE_BLOCK.id;
	static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;

	static final String[][] TAXES = { { "ICMSPROD", MLBRTax.TAX_GROUP_ICMS_NAME },
			{ "ICMSST", MLBRTax.TAX_GROUP_ICMSST_NAME }, { "IPI", MLBRTax.TAX_GROUP_IPI_NAME } };

	MockedStatic<MTax> taxCache;
	int nfDocType;
	int vendorReturn;
	int customerReturn;
	X_C_City city;
	int nextNumber = 7001;

	@BeforeEach
	void scenario() {
		lbrTaxes();
		city = organizationCity();
		nfDocType = nfDocType();
		vendorReturn = returnDocType(MDocType.DOCBASETYPE_PurchaseOrder);
		customerReturn = returnDocType(MDocType.DOCBASETYPE_SalesOrder);
	}

	@AfterEach
	void closeMocks() {
		if (taxCache != null)
			taxCache.close();

		CacheMgt.get().reset(MLocation.Table_Name);
		CacheMgt.get().reset(MOrgInfo.Table_Name);
	}

	BuscaOrigem search() {
		return new BuscaOrigem(Env.getCtx(), true, getTrxName());
	}

	static List<Integer> ids(BuscaOrigem search) {
		return search.getNotas(10).stream().map(n -> n.getNotaFiscal().get_ID()).collect(Collectors.toList());
	}

	ResultadoDevolucao returnAll(MLBRNotaFiscal source, MotivoDevolucao reason, int C_DocType_ID) {
		return GeradorDevolucao.gera(
				new SolicitacaoDevolucao(new NotaOrigem(source), reason).setC_DocType_ID(C_DocType_ID).setTudo());
	}

	String cfop(MLBRDocLineDetailsNfe details) {
		return new MLBRCFOP(Env.getCtx(), details.getLBR_CFOP_ID(), getTrxName()).getValue();
	}

	static final class Line {
		int M_Product_ID;
		BigDecimal qty;
		BigDecimal price;
	}

	static Line line(int M_Product_ID, String qty, String price) {
		Line line = new Line();
		line.M_Product_ID = M_Product_ID;
		line.qty = new BigDecimal(qty);
		line.price = new BigDecimal(price);
		return line;
	}

	/** Pedido, recebimento (ou remessa) e fatura, completados */
	static final class Trade {
		MOrder order;
		MInvoice invoice;
		Line[] lines;
	}

	Trade trade(boolean isSOTrx, int C_BPartner_ID, Line... lines) {
		Trade trade = new Trade();
		trade.lines = lines;
		MOrder order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setIsSOTrx(isSOTrx);
		order.setBPartner(MBPartner.get(Env.getCtx(), C_BPartner_ID));

		if (isSOTrx)
			order.setC_DocTypeTarget_ID(MOrder.DocSubTypeSO_Standard);
		else
			order.setC_DocTypeTarget_ID(DictionaryIDs.C_DocType.PURCHASE_ORDER.id);

		order.setDateOrdered(TODAY);
		order.setDatePromised(TODAY);
		order.setDocStatus(DocAction.STATUS_Drafted);
		order.setDocAction(DocAction.ACTION_Complete);
		order.saveEx();
		trade.order = order;

		for (Line line : lines) {
			MOrderLine ol = new MOrderLine(order);
			ol.setProduct(MProduct.get(Env.getCtx(), line.M_Product_ID));
			ol.setQty(line.qty);
			ol.setPrice(line.price);
			ol.setC_Tax_ID(GST_PST);
			ol.saveEx();
		}

		complete(order);

		MInOut inOut = new MInOut(order, DictionaryIDs.C_DocType.MM_RECEIPT.id, TODAY);

		if (isSOTrx)
			inOut.setC_DocType_ID(DictionaryIDs.C_DocType.MM_SHIPMENT.id);

		inOut.saveEx();
		trade.invoice = new MInvoice(order, MDocType.getDocType(
				isSOTrx ? MDocType.DOCBASETYPE_ARInvoice : MDocType.DOCBASETYPE_APInvoice), TODAY);
		trade.invoice.saveEx();

		MOrderLine[] orderLines = order.getLines(true, null);
		MInOutLine[] inOutLines = new MInOutLine[orderLines.length];

		for (int i = 0; i < orderLines.length; i++) {
			inOutLines[i] = new MInOutLine(inOut);
			inOutLines[i].setOrderLine(orderLines[i], 0, orderLines[i].getQtyOrdered());
			inOutLines[i].setQty(orderLines[i].getQtyOrdered());
			inOutLines[i].saveEx();
		}

		complete(inOut);

		for (int i = 0; i < orderLines.length; i++) {
			MInvoiceLine il = new MInvoiceLine(trade.invoice);
			il.setOrderLine(orderLines[i]);
			il.setM_InOutLine_ID(inOutLines[i].get_ID());
			il.setQty(orderLines[i].getQtyOrdered());
			il.saveEx();
		}

		complete(trade.invoice);
		return trade;
	}

	void complete(PO po) {
		DocAction doc = (DocAction) po;

		try {
			assertThat(doc.processIt(DocAction.ACTION_Complete)).as(po + ": " + doc.getProcessMsg()).isTrue();
		} catch (Exception e) {
			throw new AssertionError(po.toString(), e);
		}

		po.saveEx();
		assertThat(doc.getDocStatus()).as(po + ": " + doc.getProcessMsg()).isEqualTo(DocAction.STATUS_Completed);
	}

	MLBRNotaFiscal supplierNote(Trade trade, String CFOP, String ownCFOP, Line... lines) {
		MLBRNotaFiscal nf = note(trade, false, MLBRNotaFiscal.MODEL_NFE, lines.length > 0 ? lines : trade.lines);

		for (MLBRNotaFiscalLine line : nf.getLines()) {
			MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
			details.setLBR_CFOP_ID(MLBRCFOP.getCFOP(Env.getCtx(), CFOP, getTrxName()).get_ID());
			details.set_ValueOfColumn("LBR_OwnCFOP_ID", MLBRCFOP.getCFOP(Env.getCtx(), ownCFOP, getTrxName()).get_ID());
			details.saveEx();
		}

		return complete(nf);
	}

	MLBRNotaFiscal ownNote(Trade trade, String model, String CFOP) {
		MLBRNotaFiscal nf = note(trade, true, model, trade.lines);
		MOrderLine[] orderLines = trade.order.getLines();
		MLBRNotaFiscalLine[] lines = nf.getLines();

		for (int i = 0; i < lines.length; i++) {
			lines[i].setC_OrderLine_ID(orderLines[i].get_ID());
			lines[i].saveEx();
			MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(lines[i]);
			details.setLBR_CFOP_ID(MLBRCFOP.getCFOP(Env.getCtx(), CFOP, getTrxName()).get_ID());
			details.saveEx();
		}

		return complete(nf);
	}

	MLBRNotaFiscal note(Trade trade, boolean isOwn, String model, Line[] lines) {
		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setAD_Org_ID(trade.order.getAD_Org_ID());
		nf.setC_DocType_ID(nfDocType);
		nf.setDocumentNo(String.valueOf(nextNumber));
		nf.setLBR_NFeModel(model);
		nf.setLBR_NFeSerie("1");
		nf.setLBR_IsDocIssuedByOrg(isOwn);
		// Na nota do fornecedor, o tpNF é o dele: saída
		nf.setLBR_NFE_OperationType(MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_Out);
		nf.setDateDoc(TODAY);
		nf.setDateAcct(TODAY);
		nf.setPaymentRule("0");
		nf.setLBR_NFeTpEmis("1");
		nf.setLBR_FinNFe(MLBRNotaFiscal.LBR_FINNFE_NF_ENormal);
		nf.setLBR_NFeNatOp("Venda");
		nf.setLBR_NFE_DestinationType(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna);
		nf.setLBR_NFeIndFinal("0");
		nf.setLBR_NFeIndPres("0");
		nf.setC_City_ID(city.get_ID());
		nf.setC_Region_ID(city.getC_Region_ID());
		nf.setC_BPartner_ID(trade.order.getC_BPartner_ID());
		nf.setC_BPartner_Location_ID(trade.order.getC_BPartner_Location_ID());
		nf.setC_Order_ID(trade.order.get_ID());
		nf.setC_Invoice_ID(trade.invoice.get_ID());
		nf.setIsTaxIncluded(true);
		nf.setLBR_NFeStatus("100");
		nf.setLBR_NFeID(accessKey(model, nextNumber++));
		nf.saveEx();

		for (Line line : lines) {
			MLBRNotaFiscalLine nl = new MLBRNotaFiscalLine(Env.getCtx(), 0, getTrxName());
			nl.setAD_Org_ID(nf.getAD_Org_ID());
			nl.setLBR_NotaFiscal_ID(nf.get_ID());
			nl.setLine(10 * (nf.getLines().length + 1));
			nl.setM_Product_ID(line.M_Product_ID);
			nl.setC_UOM_ID(MProduct.get(Env.getCtx(), line.M_Product_ID).getC_UOM_ID());
			nl.setC_Tax_ID(GST_PST);
			nl.setQty(line.qty);
			nl.setPriceActual(line.price);
			nl.setLineNetAmt(line.qty.multiply(line.price).setScale(2));
			nl.saveEx();
		}

		return nf;
	}

	/** Chave de acesso com CNPJ de exemplo e dígito verificador certo */
	static String accessKey(String model, int number) {
		String key = "352701" + DUIMPFixture.IMPORTER + model + "001" + String.format("%09d", number) + "1"
				+ String.format("%08d", number);
		int sum = 0;

		for (int i = 0; i < 43; i++)
			sum += (key.charAt(42 - i) - '0') * (2 + i % 8);

		return key + (sum % 11 < 2 ? 0 : 11 - sum % 11);
	}

	/** A nota de origem entra já completada: completar geraria o XML, que não é o que se testa */
	MLBRNotaFiscal complete(MLBRNotaFiscal nf) {
		DB.executeUpdateEx("UPDATE LBR_NotaFiscal SET DocStatus='CO' WHERE LBR_NotaFiscal_ID=?",
				new Object[] { nf.get_ID() }, getTrxName());
		return new MLBRNotaFiscal(Env.getCtx(), nf.get_ID(), getTrxName());
	}

	/** ICMS e IPI do item como a importação do XML os grava */
	MLBRDocLineICMS addTaxes(MLBRNotaFiscal nf, int index, String CST, String base, String rate, String amt,
			String ipiAmt) {
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[index]);

		for (MLBRDocLineICMS old : MLBRDocLineICMS.getOfDetails(details))
			old.deleteEx(true);

		MLBRDocLineICMS icms = new MLBRDocLineICMS(Env.getCtx(), 0, getTrxName());
		icms.setAD_Org_ID(details.getAD_Org_ID());
		icms.setLBR_DocLine_Details_ID(details.get_ID());
		icms.setLBR_ICMSRegime(MLBRDocLineICMS.LBR_ICMSREGIME_DefaultTaxation);
		icms.setLBR_ICMS_TaxStatusTN(CST);
		icms.setLBR_ProductSource("0");
		icms.setLBR_ICMS_TaxBaseType("3");
		icms.setLBR_TaxBaseAmt(new BigDecimal(base));
		icms.setLBR_TaxRate(new BigDecimal(rate));
		icms.setLBR_TaxAmt(new BigDecimal(amt));
		icms.setIsTaxIncluded(true);
		icms.saveEx();

		if (ipiAmt != null) {
			MLBRDocLineIPI ipi = new MLBRDocLineIPI(Env.getCtx(), 0, getTrxName());
			ipi.setAD_Org_ID(details.getAD_Org_ID());
			ipi.setLBR_DocLine_Details_ID(details.get_ID());
			ipi.setLBR_IPI_TaxStatus("50");
			ipi.setLBR_TaxBaseAmt(new BigDecimal(base));
			ipi.setLBR_TaxRate(BigDecimal.TEN);
			ipi.setLBR_TaxAmt(new BigDecimal(ipiAmt));
			ipi.setIsTaxIncluded(false);
			ipi.saveEx();
		}

		return icms;
	}

	/** A cidade do endereço da organização, que a NF exige e o GardenWorld não tem no cadastro */
	X_C_City organizationCity() {
		MLocation location = new MLocation(Env.getCtx(),
				MOrgInfo.get(Env.getCtx(), DictionaryIDs.AD_Org.HQ.id, getTrxName()).getC_Location_ID(), getTrxName());
		X_C_City city = new X_C_City(Env.getCtx(), 0, getTrxName());
		city.setAD_Org_ID(0);
		city.setName(location.getCity());
		city.setC_Country_ID(location.getC_Country_ID());
		city.setC_Region_ID(location.getC_Region_ID());
		city.saveEx();
		return city;
	}

	int nfDocType() {
		MDocType docType = new MDocType(Env.getCtx(), 0, getTrxName());
		docType.setAD_Org_ID(0);
		docType.setName("NF-e (teste de devolução)");
		docType.setPrintName("NF-e");
		docType.setDocBaseType("NFB");
		docType.setGL_Category_ID(new Query(Env.getCtx(), "GL_Category", null, getTrxName()).setClient_ID()
				.setOrderBy("GL_Category_ID").firstId());
		docType.set_ValueOfColumn("LBR_IsDocIssuedByOrg", true);
		docType.set_ValueOfColumn("LBR_NFBModel", MLBRNotaFiscal.MODEL_NFE);
		docType.set_ValueOfColumn("LBR_NFeSerie", "1");
		docType.saveEx();
		return docType.get_ID();
	}

	int returnDocType(String docBaseType) {
		MDocType docType = new Query(Env.getCtx(), MDocType.Table_Name, "DocBaseType=? AND DocSubTypeSO='RM'",
				getTrxName()).setParameters(docBaseType).setClient_ID().first();
		assertThat(docType).as("pré-condição: tipo de RMA %s", docBaseType).isNotNull();
		docType.set_ValueOfColumn("LBR_C_DocTypeNF_ID", nfDocType);
		docType.saveEx();
		return docType.get_ID();
	}

	void lbrTaxes() {
		int cfg = new Query(Env.getCtx(), "C_TaxProviderCfg", "TaxProviderClass=?", getTrxName())
				.setParameters("org.idempierelbr.tax.DefaultTaxProvider").firstIdOnly();
		assertThat(cfg).as("pré-condição: configuração do provider do LBR").isPositive();
		MTaxProvider provider = new MTaxProvider(Env.getCtx(), 0, getTrxName());
		provider.setAD_Org_ID(0);
		provider.setName("LBR (teste de devolução)");
		provider.setC_TaxProviderCfg_ID(cfg);
		provider.saveEx();

		MTax parent = new MTax(Env.getCtx(), GST_PST, getTrxName());
		parent.setC_TaxProvider_ID(provider.get_ID());
		parent.setRate(Env.ZERO);
		parent.saveEx();
		// Os filhos do GardenWorld não são impostos do LBR
		DB.executeUpdateEx("UPDATE C_Tax SET Parent_Tax_ID=NULL WHERE Parent_Tax_ID=?", new Object[] { GST_PST },
				getTrxName());

		for (String[] tax : TAXES) {
			MTax child = new MTax(Env.getCtx(), 0, getTrxName());
			child.setAD_Org_ID(0);
			child.setName(tax[0] + " (teste de devolução)");
			child.setC_TaxCategory_ID(parent.getC_TaxCategory_ID());
			child.setParent_Tax_ID(GST_PST);
			child.setRate(Env.ZERO);
			child.setValidFrom(parent.getValidFrom());
			child.set_ValueOfColumn("LBR_TaxName_ID", new Query(Env.getCtx(), MLBRTaxName.Table_Name, "Name=?",
					getTrxName()).setParameters(tax[0]).firstIdOnly());
			child.set_ValueOfColumn("LBR_TaxGroup_ID", MLBRTax.getTaxGroupID(tax[1]));
			child.saveEx();
		}

		// O core lê o C_Tax pelo cache, fora da transação do teste
		String trxName = getTrxName();
		taxCache = mockStatic(MTax.class, CALLS_REAL_METHODS);
		taxCache.when(() -> MTax.get(any(Properties.class), anyInt()))
				.thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(1), trxName));
		taxCache.when(() -> MTax.get(anyInt())).thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(0), trxName));
	}
}
