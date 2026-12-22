package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Map;

import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.IDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsNFS;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;

/**
 * Detalhes fiscais da linha por tipo de documento: busca e criação a partir da linha,
 * preenchimento com os dados do documento e parâmetros passados ao cálculo dos impostos
 * ({@link MLBRTax#calculate}) em pedido, fatura, autorização de devolução, Nota Fiscal e NFS-e.
 * <p>
 * Os documentos são do GardenWorld, com o imposto resumo GST/PST, que não usa o provider do
 * LBR: o LBR não cria os detalhes sozinho. O rollback do teste desfaz tudo.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=DocLineDetailsIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class DocLineDetailsIT extends AbstractLBRTestCase {

	private static final Timestamp DOC_DATE = TimeUtil.getDay(2026, 6, 15);
	private static final int ELM = DictionaryIDs.M_Product.ELM.id;
	private static final int EACH = DictionaryIDs.C_UOM.EACH.id;
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;
	private static final String RESALE = "RES";
	private static final String END_USER = "END";

	// ------------------------------------------------------------ busca e criação

	@Test
	void createFromPOLinksTheLineAndGetOfPOFindsTheSameRecord() {
		MOrderLine line = orderLine(order(false));
		assertThat(MLBRDocLineDetailsTax.getOfPO(line)).as("linha sem detalhes").isNull();
		assertThat(MLBRDocLineDetailsNfe.getOfPO(line)).isNull();
		assertThat(MLBRDocLineDetailsNFS.getOfPO(line)).isNull();

		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.createFromPO(line);
		assertThat(details.get_ID()).as("novo, ainda não gravado").isZero();
		assertThat(details.getC_OrderLine_ID()).isEqualTo(line.get_ID());
		assertThat(details.getAD_Org_ID()).isEqualTo(line.getAD_Org_ID());
		details.saveEx();

		assertThat(MLBRDocLineDetailsTax.createFromPO(line).get_ID()).as("já existe: não cria outro")
				.isEqualTo(details.get_ID());
		assertSameRecord(MLBRDocLineDetailsTax.getOfPO(line), MLBRDocLineDetailsTax.class, details);
		assertSameRecord(MLBRDocLineDetailsNfe.getOfPO(line), MLBRDocLineDetailsNfe.class, details);
		assertSameRecord(MLBRDocLineDetailsNFS.getOfPO(line), MLBRDocLineDetailsNFS.class, details);
	}

	private void assertSameRecord(MLBRDocLineDetails found, Class<?> type, MLBRDocLineDetails expected) {
		assertThat(found).as("plugins usam o tipo da própria classe").isExactlyInstanceOf(type);
		assertThat(found.get_ID()).isEqualTo(expected.get_ID());
		assertThat(found.get_TrxName()).isEqualTo(getTrxName());
	}

	// ------------------------------------------------------------ preenchimento

	@Test
	void orderLineWithThePrintedDiscount() {
		MOrder order = order(true);
		order.setPOReference("PED-1");
		order.saveEx();
		int LBR_NCM_ID = productNCM();
		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.populateFromPO(orderLine(order));

		assertAmounts(details, "10", "100", "100", "1100");
		assertProduct(details);
		assertThat(details.getLBR_UOMTax_ID()).isEqualTo(EACH);
		assertThat(details.getPOReference()).isEqualTo("PED-1");
		assertThat(details.getLBR_NCM_ID()).isEqualTo(LBR_NCM_ID);
	}

	@Test
	void orderLineWithoutThePrintedDiscount() {
		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.populateFromPO(orderLine(order(false)));

		assertAmounts(details, "10", "100", "0", "1000");
	}

	@Test
	void invoiceLineWithThePrintedDiscount() {
		MInvoice invoice = invoice();
		invoice.setIsDiscountPrinted(true);
		invoice.setPOReference("PED-2");
		invoice.saveEx();
		MInvoiceLine line = new MInvoiceLine(invoice);
		line.setProduct(MProduct.get(Env.getCtx(), ELM));
		line.setQty(BigDecimal.TEN);
		line.setPriceList(new BigDecimal("110"));
		line.setPrice(new BigDecimal("100"));
		line.setC_Tax_ID(GST_PST);
		line.saveEx();

		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.populateFromPO(line);

		assertAmounts(details, "10", "100", "100", "1100");
		assertProduct(details);
		assertThat(details.getPOReference()).isEqualTo("PED-2");
	}

	@Test
	void rmaLine() {
		MRMALine line = new MRMALine(Env.getCtx(), 0, getTrxName());
		line.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		line.setM_Product_ID(ELM);
		line.setQty(new BigDecimal("3"));
		line.setAmt(new BigDecimal("100"));
		line.setLineNetAmt(new BigDecimal("300"));

		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.populateFromPO(line);

		assertAmounts(details, "3", "100", "0", "300");
		assertProduct(details);
		assertThat(details.getLBR_UOMTax_ID()).as("a linha da RMA não tem unidade: vale a do produto").isEqualTo(EACH);
	}

	@Test
	void notaFiscalLineKeepsTheDiscountOfTheDetails() {
		MLBRNotaFiscalLine line = new MLBRNotaFiscalLine(Env.getCtx(), 0, getTrxName());
		line.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		line.setM_Product_ID(ELM);
		line.setC_UOM_ID(EACH);
		line.setQty(BigDecimal.TEN);
		line.setPriceActual(new BigDecimal("100"));
		line.setLineNetAmt(new BigDecimal("1000"));
		int LBR_NCM_ID = productNCM();

		MLBRDocLineDetailsNfe details = new MLBRDocLineDetailsNfe(Env.getCtx(), 0, getTrxName());
		details.setDiscountAmt(new BigDecimal("50"));
		details.populateFromPO(line);

		assertAmounts(details, "10", "100", "50", "1050");
		assertProduct(details);
		assertThat(details.getAD_Org_ID()).isEqualTo(GARDEN_WORLD_HQ_ORG);
		assertThat(details.getLBR_NCM_ID()).isEqualTo(LBR_NCM_ID);
	}

	@Test
	void nfsUsesTheUnitOfTheProductAndLeavesTheNCMAndTheUPCAlone() {
		MLBRNFS nfs = nfs();
		productNCM();
		MLBRDocLineDetailsNFS details = new MLBRDocLineDetailsNFS(Env.getCtx(), 0, getTrxName());
		details.setLBR_UPCTax("123");
		details.populateFromPO(nfs);

		assertAmounts(details, "10", "100", "0", "1000");
		assertThat(details.getProductName()).isEqualTo(MProduct.get(Env.getCtx(), ELM).getName());
		assertThat(details.getLBR_UOMTax_ID()).isEqualTo(EACH);
		assertThat(details.getLBR_UPCTax()).as("código de barras não se aplica ao serviço").isEqualTo("123");
		assertThat(details.getLBR_NCM_ID()).as("NCM não se aplica ao serviço").isZero();
	}

	@Test
	void lineWithoutProductClearsTheProductData() {
		MOrder order = order(false);
		MOrderLine line = new MOrderLine(order);
		line.setQty(BigDecimal.TEN);
		line.setPrice(new BigDecimal("100"));
		line.setLineNetAmt(new BigDecimal("1000"));

		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.setProductValue("X");
		details.setProductName("X");
		details.setLBR_UPCTax("X");
		details.setLBR_TaxationType(MLBRDocLineDetails.LBR_TAXATIONTYPE_ISSQN);
		details.populateFromPO(line);

		assertThat(details.getProductValue()).isNull();
		assertThat(details.getProductName()).isNull();
		assertThat(details.getLBR_UPCTax()).isNull();
		assertThat(details.getLBR_TaxationType()).isNull();
	}

	private static void assertAmounts(MLBRDocLineDetails details, String qty, String price, String discount,
			String gross) {
		assertThat(details.getLBR_QtyTax()).as("quantidade tributável").isEqualByComparingTo(qty);
		assertThat(details.getLBR_PriceTax()).as("preço tributável").isEqualByComparingTo(price);
		assertThat(details.getDiscountAmt()).as("desconto").isEqualByComparingTo(discount);
		assertThat(details.getLBR_GrossAmt()).as("valor bruto").isEqualByComparingTo(gross);
	}

	/** NCM no produto do teste, só na transação */
	private int productNCM() {
		int LBR_NCM_ID = new Query(Env.getCtx(), "LBR_NCM", null, getTrxName()).setOrderBy("LBR_NCM_ID").firstId();
		assertThat(LBR_NCM_ID).as("pré-condição: NCM no banco").isPositive();
		DB.executeUpdateEx("UPDATE M_Product SET LBR_NCM_ID=? WHERE M_Product_ID=?",
				new Object[] { LBR_NCM_ID, ELM }, getTrxName());
		return LBR_NCM_ID;
	}

	private static void assertProduct(MLBRDocLineDetails details) {
		MProduct product = MProduct.get(Env.getCtx(), ELM);
		assertThat(details.getProductValue()).isEqualTo(product.getValue());
		assertThat(details.getProductName()).isEqualTo(product.getName());
		assertThat(details.getLBR_UPCTax()).isEqualTo(product.getUPC());
		assertThat(details.getLBR_TaxationType()).isEqualTo(MLBRDocLineDetails.LBR_TAXATIONTYPE_ICMS);
	}

	// ------------------------------------------------------------ parâmetros do cálculo

	@Test
	void taxParametersOfTheOrder() {
		MOrder order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setDateOrdered(DOC_DATE);
		order.setIsTaxIncluded(true);
		order.set_ValueOfColumn("LBR_TransactionType", END_USER);
		MOrderLine line = new MOrderLine(Env.getCtx(), 0, getTrxName());

		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), order, line, 1, 1,
				true, DOC_DATE, END_USER);
		// A janela grava os detalhes do pedido com a classe escolhida pelo iDempiere para a tabela
		assertCalculation(new MLBRDocLineDetailsNFS(Env.getCtx(), 0, getTrxName()), order, line, 1, 1,
				true, DOC_DATE, END_USER);
		assertCalculation(new MLBRDocLineDetailsNfe(Env.getCtx(), 0, getTrxName()), order, line, 1, 1,
				true, DOC_DATE, END_USER);
	}

	@Test
	void taxParametersOfAnOrderWithNegativeQuantityKeepTheChargesPositive() {
		MOrder order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setDateOrdered(DOC_DATE);
		order.setIsTaxIncluded(false);
		order.set_ValueOfColumn("LBR_TransactionType", END_USER);

		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), order,
				new MOrderLine(Env.getCtx(), 0, getTrxName()), -1, 1, false, DOC_DATE, END_USER);
	}

	@Test
	void taxParametersOfTheInvoiceFollowTheSignOfTheReversal() {
		MInvoice invoice = new MInvoice(Env.getCtx(), 0, getTrxName());
		invoice.setDateInvoiced(DOC_DATE);
		invoice.setIsTaxIncluded(false);
		invoice.set_ValueOfColumn("LBR_TransactionType", RESALE);
		MInvoiceLine line = new MInvoiceLine(Env.getCtx(), 0, getTrxName());

		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), invoice, line, 1, 1,
				false, DOC_DATE, RESALE);
		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), invoice, line, -1, -1,
				false, DOC_DATE, RESALE);
	}

	@Test
	void taxParametersOfTheRMAUseTheShipment() {
		MInOut shipment = new Query(Env.getCtx(), MInOut.Table_Name, "IsSOTrx='Y' AND C_Order_ID>0", getTrxName())
				.setClient_ID().setOrderBy(MInOut.COLUMNNAME_M_InOut_ID).first();
		assertThat(shipment).as("pré-condição: remessa no GardenWorld").isNotNull();
		MOrder order = new MOrder(Env.getCtx(), shipment.getC_Order_ID(), getTrxName());
		order.set_ValueOfColumn("LBR_TransactionType", END_USER);
		order.saveEx();
		MRMA rma = new MRMA(Env.getCtx(), 0, getTrxName());
		rma.setM_InOut_ID(shipment.get_ID());
		MRMALine line = new MRMALine(Env.getCtx(), 0, getTrxName());

		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), rma, line, 1, 1,
				rma.isTaxIncluded(), shipment.getMovementDate(), END_USER);
		assertCalculation(new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName()), rma, line, -1, -1,
				rma.isTaxIncluded(), shipment.getMovementDate(), END_USER);
	}

	@Test
	void taxParametersOfTheNotaFiscal() {
		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setDateDoc(DOC_DATE);
		nf.setIsTaxIncluded(true);
		nf.setLBR_TransactionType(RESALE);
		MLBRNotaFiscalLine line = new MLBRNotaFiscalLine(Env.getCtx(), 0, getTrxName());

		assertCalculation(new MLBRDocLineDetailsNfe(Env.getCtx(), 0, getTrxName()), nf, line, 1, 1,
				true, DOC_DATE, RESALE);
	}

	@Test
	void taxParametersOfTheNFS() {
		MLBRNFS nfs = nfs();

		assertCalculation(new MLBRDocLineDetailsNFS(Env.getCtx(), 0, getTrxName()), nfs, nfs, 1, 1,
				true, DOC_DATE, END_USER);
	}

	@Test
	void withoutTaxTransactionNothingIsCalculated() {
		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		try (MockedConstruction<MLBRTax> taxes = mockConstruction(MLBRTax.class)) {
			assertThat(details.calculateTaxes(new MOrder(Env.getCtx(), 0, getTrxName()),
					new MOrderLine(Env.getCtx(), 0, getTrxName()))).isNull();
			assertThat(taxes.constructed()).isEmpty();
		}
	}

	/**
	 * Parâmetros do cálculo de uma linha de 10 × 100 com 50 de desconto
	 * @param sign sinal da quantidade e do valor bruto
	 * @param chargesSign sinal esperado do frete, do seguro, das outras despesas e da Siscomex
	 */
	private void assertCalculation(MLBRDocLineDetails details, PO doc, PO line, int sign, int chargesSign,
			boolean taxIncluded, Timestamp date, String transactionType) {
		BigDecimal s = BigDecimal.valueOf(sign);
		BigDecimal cs = BigDecimal.valueOf(chargesSign);
		details.setLBR_Tax_ID(1);
		details.setLBR_QtyTax(BigDecimal.TEN.multiply(s));
		details.setLBR_GrossAmt(new BigDecimal("1000").multiply(s));
		details.setDiscountAmt(new BigDecimal("50"));
		details.setLBR_SiscomexAmt(new BigDecimal("1"));
		details.setInsuredAmount(new BigDecimal("2"));
		details.setFreightAmt(new BigDecimal("3"));
		details.setSurcharges(new BigDecimal("4"));

		try (MockedConstruction<MLBRTax> taxes = mockConstruction(MLBRTax.class)) {
			assertThat(((IDocLineDetails) details).calculateTaxes(doc, line)).isNull();

			assertThat(taxes.constructed()).as("um cálculo só, para o documento da linha").hasSize(1);
			@SuppressWarnings("unchecked")
			ArgumentCaptor<Map<String, BigDecimal>> params = ArgumentCaptor.forClass(Map.class);
			ArgumentCaptor<Boolean> included = ArgumentCaptor.forClass(Boolean.class);
			ArgumentCaptor<Timestamp> dateDoc = ArgumentCaptor.forClass(Timestamp.class);
			ArgumentCaptor<String> type = ArgumentCaptor.forClass(String.class);
			verify(taxes.constructed().get(0)).calculate(included.capture(), dateDoc.capture(), params.capture(),
					type.capture());

			assertThat(included.getValue()).as("imposto incluído na lista de preços").isEqualTo(taxIncluded);
			assertThat(dateDoc.getValue()).as("data do documento").isEqualTo(date);
			assertThat(type.getValue()).as("tipo de transação").isEqualTo(transactionType);
			assertThat(params.getValue()).containsOnlyKeys(MLBRTax.SISCOMEX, MLBRTax.INSURANCE, MLBRTax.FREIGHT,
					MLBRTax.OTHERCHARGES, MLBRTax.QTY, MLBRTax.AMT);
			assertParam(params.getValue(), MLBRTax.SISCOMEX, cs);
			assertParam(params.getValue(), MLBRTax.INSURANCE, new BigDecimal("2").multiply(cs));
			assertParam(params.getValue(), MLBRTax.FREIGHT, new BigDecimal("3").multiply(cs));
			assertParam(params.getValue(), MLBRTax.OTHERCHARGES, new BigDecimal("4").multiply(cs));
			assertParam(params.getValue(), MLBRTax.QTY, BigDecimal.TEN.multiply(s));
			assertParam(params.getValue(), MLBRTax.AMT, new BigDecimal("1000").multiply(s).subtract(new BigDecimal("50")));
		}
	}

	private static void assertParam(Map<String, BigDecimal> params, String name, BigDecimal expected) {
		assertThat(params.get(name)).as(name).isEqualByComparingTo(expected);
	}

	// ------------------------------------------------------------ apoio

	private MOrder order(boolean discountPrinted) {
		MOrder order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setBPartner(MBPartner.get(Env.getCtx(), DictionaryIDs.C_BPartner.JOE_BLOCK.id));
		order.setC_DocTypeTarget_ID(MOrder.DocSubTypeSO_Standard);
		order.setDateOrdered(DOC_DATE);
		order.setDatePromised(DOC_DATE);
		order.setIsDiscountPrinted(discountPrinted);
		order.saveEx();
		return order;
	}

	/** Linha de 10 × 100, com preço de lista de 110 */
	private MOrderLine orderLine(MOrder order) {
		MOrderLine line = new MOrderLine(order);
		line.setProduct(MProduct.get(Env.getCtx(), ELM));
		line.setQty(BigDecimal.TEN);
		line.setPriceList(new BigDecimal("110"));
		line.setPrice(new BigDecimal("100"));
		line.setC_Tax_ID(GST_PST);
		line.saveEx();
		return line;
	}

	private MInvoice invoice() {
		MInvoice invoice = new MInvoice(Env.getCtx(), 0, getTrxName());
		invoice.setBPartner(MBPartner.get(Env.getCtx(), DictionaryIDs.C_BPartner.JOE_BLOCK.id));
		invoice.setC_DocTypeTarget_ID(MDocType.DOCBASETYPE_ARInvoice);
		invoice.setDateInvoiced(DOC_DATE);
		invoice.setDateAcct(DOC_DATE);
		return invoice;
	}

	/** NFS-e em memória, de 10 × 100 */
	private MLBRNFS nfs() {
		MLBRNFS nfs = new MLBRNFS(Env.getCtx(), 0, getTrxName());
		nfs.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nfs.setM_Product_ID(ELM);
		nfs.setQty(BigDecimal.TEN);
		nfs.setPrice(new BigDecimal("100"));
		nfs.setTotalLines(new BigDecimal("1000"));
		nfs.setDateDoc(DOC_DATE);
		nfs.setIsTaxIncluded(true);
		nfs.setLBR_TransactionType(END_USER);
		return nfs;
	}
}
