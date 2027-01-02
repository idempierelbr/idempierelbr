package org.idempierelbr.tax.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Properties;
import java.util.function.Function;

import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MFactAcct;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.Query;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.model.I_LBR_DocLine_IBSCBS;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.base.model.X_LBR_CST_IBSCBS;
import org.idempierelbr.base.model.X_LBR_ClassTrib_IBSCBS;
import org.idempierelbr.nfe.model.NFTaxProvider;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * Contabilização da fatura com a CBS a partir de 01/03/2027 (Doc_Invoice do LBR): somada ao preço,
 * vai para a conta a receber ou a pagar; extraída do preço, é despesa sobre a receita, como o
 * ICMS. Em todos os casos o lançamento fecha. Também a Nota Fiscal (vNF e vNFTot) e o custo de
 * aquisição do pedido de compra (PriceCost), com a CBS recuperável ou não.
 * <p>
 * A fatura é do GardenWorld, com o imposto resumo GST/PST ligado ao provider do LBR, numa
 * transação de impostos de CBS e ICMS de 18% (CST 00): GST faz o papel da CBS e PST o do ICMS.
 * No LBR a alíquota do C_Tax é zero (quem calcula é o LBR); o teste zera a do GardenWorld na
 * transação e serve o C_Tax do cache com ela, senão o core descontaria 14,5% da receita da
 * fatura com imposto incluído. O rollback do teste desfaz tudo.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=IBSCBSProviderTotal2027IT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class IBSCBSProviderTotal2027IT extends AbstractLBRTestCase {

	/** Dentro do período aberto do GardenWorld (controle automático: até 100 dias à frente) */
	private static final Timestamp DATE_2027 = TimeUtil.getDay(2027, 3, 11);
	private static final BigDecimal PRICE = new BigDecimal("100");
	private static final BigDecimal GROSS = new BigDecimal("1000.00");
	private static final BigDecimal ICMS = new BigDecimal("180.00");
	private static final BigDecimal FREIGHT = new BigDecimal("50.00");
	private static final int GST = DictionaryIDs.C_Tax.GST.id;
	private static final int PST = DictionaryIDs.C_Tax.PST.id;
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;

	/** Configuração do provider do LBR (System) */
	private static final String LBR_TAX_PROVIDER_CLASS = "org.idempierelbr.tax.DefaultTaxProvider";

	private MockedStatic<MTax> taxCache;
	private MTaxProvider provider;
	private int cbsName;
	private int icmsName;

	@BeforeEach
	void lbrTaxes() {
		cbsName = taxName("CBS");
		icmsName = taxName("ICMSPROD");

		int cfg = new Query(Env.getCtx(), "C_TaxProviderCfg", "TaxProviderClass=?", getTrxName())
				.setParameters(LBR_TAX_PROVIDER_CLASS).firstIdOnly();
		assertThat(cfg).as("pré-condição: configuração do provider do LBR").isPositive();
		provider = new MTaxProvider(Env.getCtx(), 0, getTrxName());
		provider.setAD_Org_ID(0);
		provider.setName("LBR (teste)");
		provider.setC_TaxProviderCfg_ID(cfg);
		provider.saveEx();

		MTax parent = new MTax(Env.getCtx(), GST_PST, getTrxName());
		assertThat(parent.isSummary()).as("pré-condição: GST/PST é imposto resumo").isTrue();
		parent.setC_TaxProvider_ID(provider.get_ID());
		parent.setRate(Env.ZERO);
		parent.saveEx();
		mark(GST, cbsName, MLBRTax.TAX_GROUP_CBS_NAME);
		mark(PST, icmsName, MLBRTax.TAX_GROUP_ICMS_NAME);

		// O core lê o C_Tax pelo cache, fora da transação do teste
		String trxName = getTrxName();
		taxCache = mockStatic(MTax.class, CALLS_REAL_METHODS);
		taxCache.when(() -> MTax.get(any(Properties.class), anyInt()))
				.thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(1), trxName));
		taxCache.when(() -> MTax.get(anyInt())).thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(0), trxName));
	}

	@AfterEach
	void closeTaxCache() {
		if (taxCache != null)
			taxCache.close();
	}

	@Test
	void saleWithTheCBSAddedToThePrice() {
		MInvoice invoice = postedInvoice(true, false);
		BigDecimal cbs = cbs(invoice);

		assertThat(invoice.getGrandTotal()).as("total = preço + CBS").isEqualByComparingTo(GROSS.add(cbs));

		List<MFactAcct> facts = facts(invoice);
		assertBalanced(facts);
		assertThat(taxLines(facts, GST)).as("CBS a recolher, sem despesa: o cliente paga")
				.singleElement().satisfies(f -> {
					assertThat(f.getAmtSourceCr()).isEqualByComparingTo(cbs);
					assertThat(f.getAmtSourceDr()).isEqualByComparingTo(Env.ZERO);
				});
		assertThat(debits(facts)).as("a receber = total da fatura, com a CBS").contains(invoice.getGrandTotal());
		List<MFactAcct> icmsLines = taxLines(facts, PST);
		assertThat(icmsLines).as("ICMS por dentro, sobre o preço sem a CBS: despesa e a recolher").hasSize(2);
		assertThat(sum(icmsLines, MFactAcct::getAmtSourceDr)).isEqualByComparingTo(ICMS);
		assertThat(sum(icmsLines, MFactAcct::getAmtSourceCr)).isEqualByComparingTo(ICMS);
	}

	@Test
	void saleWithTheCBSExtractedFromThePrice() {
		MInvoice invoice = postedInvoice(true, true);
		BigDecimal cbs = cbs(invoice);

		assertThat(invoice.getGrandTotal()).as("o total continua o preço").isEqualByComparingTo(GROSS);

		List<MFactAcct> facts = facts(invoice);
		assertBalanced(facts);
		List<MFactAcct> cbsLines = taxLines(facts, GST);
		assertThat(cbsLines).as("CBS a recolher e despesa sobre a receita, como o ICMS").hasSize(2);
		assertThat(sum(cbsLines, MFactAcct::getAmtSourceCr)).isEqualByComparingTo(cbs);
		assertThat(sum(cbsLines, MFactAcct::getAmtSourceDr)).isEqualByComparingTo(cbs);
		assertThat(debits(facts)).as("a receber = preço").contains(GROSS);
	}

	@Test
	void purchaseWithTheCBSAddedToThePrice() {
		MInvoice invoice = postedInvoice(false, false);
		BigDecimal cbs = cbs(invoice);

		assertThat(invoice.getGrandTotal()).as("total = preço + CBS").isEqualByComparingTo(GROSS.add(cbs));

		List<MFactAcct> facts = facts(invoice);
		assertBalanced(facts);
		assertThat(taxLines(facts, GST)).as("CBS a recuperar").singleElement().satisfies(f -> {
			assertThat(f.getAmtSourceDr()).isEqualByComparingTo(cbs);
			assertThat(f.getAmtSourceCr()).isEqualByComparingTo(Env.ZERO);
		});
		assertThat(credits(facts)).as("a pagar = total da fatura, com a CBS").contains(invoice.getGrandTotal());
		assertThat(taxLines(facts, PST)).as("ICMS a recuperar").singleElement()
				.satisfies(f -> assertThat(f.getAmtSourceDr()).isEqualByComparingTo(ICMS));
	}

	// ------------------------------------------------------------ Custo de aquisição

	@Test
	void purchaseCostLeavesTheRecoverableCBSAddedToThePriceOut() {
		MOrderLine line = purchaseOrderLine(DATE_2027, false, true);
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		cbs(details);	// pré-condição: há CBS

		assertThat(line.getPriceCost()).as("CBS por fora e recuperável: não entra; ICMS incluído e recuperável: sai")
				.isEqualByComparingTo(PRICE.subtract(unit(icms(details))));
	}

	@Test
	void purchaseCostAddsTheNonRecoverableCBSAddedToThePrice() {
		MOrderLine line = purchaseOrderLine(DATE_2027, false, false);
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);

		assertThat(line.getPriceCost()).as("CBS por fora e não recuperável: soma ao custo")
				.isEqualByComparingTo(PRICE.subtract(unit(icms(details))).add(unit(cbs(details))));
	}

	@Test
	void purchaseCostLeavesTheRecoverableCBSExtractedFromThePriceOut() {
		MOrderLine line = purchaseOrderLine(DATE_2027, true, true);
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		assertThat(details.getIBSCBSTotalMode()).isEqualTo(TotalIBSCBS.Modo.EXTRAIDO);

		assertThat(line.getPriceCost()).as("CBS extraída do preço e recuperável: sai do custo, como o ICMS")
				.isEqualByComparingTo(PRICE.subtract(unit(icms(details))).subtract(unit(cbs(details))));
	}

	@Test
	void purchaseCostOf2026LeavesTheInformativeCBSOut() {
		MOrderLine line = purchaseOrderLine(TimeUtil.getDay(2026, 6, 15), false, true);
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		assertThat(details.isIBSCBSInTotal()).isFalse();

		// Informativa, a CBS de 2026 fica como incluída no preço: se entrasse, sairia do custo
		assertThat(line.getPriceCost()).as("CBS informativa em 2026, mesmo recuperável, fica fora do custo")
				.isEqualByComparingTo(PRICE.subtract(unit(icms(details))));
	}

	// ------------------------------------------------------------ Nota Fiscal

	@Test
	void notaFiscalOf2027KeepsTheVNFWithoutTheCBS() {
		MLBRNotaFiscal nf = notaFiscal(DATE_2027);
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);
		BigDecimal cbs = cbs(details);

		assertThat(details.getIBSCBSTotalMode()).as("NF sem documento de origem: preço sem imposto")
				.isEqualTo(TotalIBSCBS.Modo.POR_FORA);
		assertThat(nf.isIBSCBSInTotal()).isTrue();
		assertThat(nf.getGrandTotal()).as("total da nota (vNFTot) com a CBS, ao gravar a linha")
				.isEqualByComparingTo(GROSS.add(cbs));
		assertThat(nf.getLBR_vNF()).as("vNF sem a CBS, ao gravar a linha").isEqualByComparingTo(GROSS);

		assertThat(new NFTaxProvider().calculateNFTaxTotal(provider, nf)).as("cálculo completo da nota").isTrue();
		nf.saveEx();
		nf.load(getTrxName());
		assertThat(nf.getGrandTotal()).as("vNFTot no cálculo completo").isEqualByComparingTo(GROSS.add(cbs));
		assertThat(nf.getvNF()).as("vNF no cálculo completo").isEqualByComparingTo(GROSS);
	}

	@Test
	void savingALineKeepsTheCBSAndTheFreightOfTheOtherLines() {
		MLBRNotaFiscal nf = notaFiscal(DATE_2027);
		MLBRDocLineDetailsNfe first = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);
		first.setFreightAmt(FREIGHT);
		first.saveEx();
		// A segunda linha é gravada depois do frete da primeira e atualiza o cabeçalho
		notaFiscalLine(nf, 20, new MLBRTax(Env.getCtx(), first.getLBR_Tax_ID(), getTrxName()));
		nf.load(getTrxName());

		MLBRNotaFiscalLine[] lines = nf.getLines();
		assertThat(lines).hasSize(2);
		BigDecimal cbs = cbs(MLBRDocLineDetailsNfe.getOfPO(lines[0])).add(cbs(MLBRDocLineDetailsNfe.getOfPO(lines[1])));
		BigDecimal vNF = GROSS.add(GROSS).add(FREIGHT);
		assertThat(nf.getGrandTotal()).as("total com a CBS e o frete de todas as linhas, e não só da última gravada")
				.isEqualByComparingTo(vNF.add(cbs));
		assertThat(nf.getLBR_vNF()).as("vNF com o frete e sem a CBS de todas as linhas").isEqualByComparingTo(vNF);

		assertThat(new NFTaxProvider().calculateNFTaxTotal(provider, nf)).as("cálculo completo da nota").isTrue();
		nf.saveEx();
		nf.load(getTrxName());
		assertThat(nf.getGrandTotal()).as("cálculo completo igual ao da gravação da linha")
				.isEqualByComparingTo(vNF.add(cbs));
		assertThat(nf.getLBR_vNF()).isEqualByComparingTo(vNF);
	}

	@Test
	void notaFiscalOf2026HasTheVNFEqualToTheTotal() {
		MLBRNotaFiscal nf = notaFiscal(TimeUtil.getDay(2026, 6, 15));

		assertThat(nf.isIBSCBSInTotal()).isFalse();
		assertThat(nf.getGrandTotal()).as("CBS informativa em 2026").isEqualByComparingTo(GROSS);
		assertThat(nf.getvNF()).isEqualByComparingTo(nf.getGrandTotal());
	}

	// ------------------------------------------------------------ apoio

	/** Fatura de 2027 de 10 × 100, com CBS e ICMS 18% (CST 00), contabilizada */
	private MInvoice postedInvoice(boolean isSOTrx, boolean taxIncluded) {
		MLBRTax tax = lbrTax();

		MInvoice invoice = new MInvoice(Env.getCtx(), 0, getTrxName());
		invoice.setBPartner(MBPartner.get(Env.getCtx(), DictionaryIDs.C_BPartner.JOE_BLOCK.id));
		invoice.setIsSOTrx(isSOTrx);
		invoice.setC_DocTypeTarget_ID(isSOTrx ? MDocType.DOCBASETYPE_ARInvoice : MDocType.DOCBASETYPE_APInvoice);
		invoice.setM_PriceList_ID(isSOTrx ? DictionaryIDs.M_PriceList.STANDARD.id : DictionaryIDs.M_PriceList.PURCHASE.id);
		invoice.setDateInvoiced(DATE_2027);
		invoice.setDateAcct(DATE_2027);
		invoice.setIsTaxIncluded(taxIncluded);
		invoice.set_ValueOfColumn("LBR_TransactionType", "RES");
		invoice.saveEx();
		assertThat(invoice.isTaxIncluded()).as("pré-condição: lista com ou sem imposto").isEqualTo(taxIncluded);

		MInvoiceLine line = new MInvoiceLine(invoice);
		line.setProduct(MProduct.get(Env.getCtx(), DictionaryIDs.M_Product.ELM.id));
		line.setQty(BigDecimal.TEN);
		line.setPrice(new BigDecimal("100"));
		line.setC_Tax_ID(GST_PST);
		line.saveEx();

		// Com o provider do LBR, a linha já tem os detalhes: o teste só troca a transação de impostos
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		assertThat(details).as("detalhes criados pelo LBR ao gravar a linha").isNotNull();
		details.setLBR_Tax_ID(tax.get_ID());
		details.setLBR_GrossAmt(GROSS);
		details.setLBR_QtyTax(BigDecimal.TEN);
		details.saveEx();
		assertThat(details.getIBSCBSTotalMode())
				.isEqualTo(taxIncluded ? TotalIBSCBS.Modo.EXTRAIDO : TotalIBSCBS.Modo.POR_FORA);

		invoice.load(getTrxName());
		assertThat(invoice.calculateTaxTotal()).as("impostos da fatura pelo provider do LBR").isTrue();
		invoice.saveEx();

		// Completar a fatura no GardenWorld calcularia os impostos de novo: só a contabilização interessa
		DB.executeUpdateEx("UPDATE C_Invoice SET DocStatus='CO', DocAction='CL', Processed='Y', Posted='N'"
				+ " WHERE C_Invoice_ID=?", new Object[] { invoice.get_ID() }, getTrxName());
		String error = DocumentEngine.postImmediate(Env.getCtx(), invoice.getAD_Client_ID(), MInvoice.Table_ID,
				invoice.get_ID(), true, getTrxName());
		assertThat(error).as("contabilização da fatura").isNull();
		invoice.load(getTrxName());
		return invoice;
	}

	/**
	 * Linha de pedido de compra de 10 × 100, com CBS e ICMS 18% (CST 00), recarregada com o custo
	 * gravado pelo LBR. O ICMS é recuperável; a CBS, conforme o parâmetro (C_Tax.IsSalesTax = N)
	 */
	private MOrderLine purchaseOrderLine(Timestamp date, boolean taxIncluded, boolean cbsRecoverable) {
		recoverable(GST, cbsRecoverable);
		recoverable(PST, true);
		MLBRTax tax = lbrTax();

		MOrder order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setIsSOTrx(false);
		order.setC_DocTypeTarget_ID(DictionaryIDs.C_DocType.PURCHASE_ORDER.id);
		order.setBPartner(MBPartner.get(Env.getCtx(), DictionaryIDs.C_BPartner.SEED_FARM.id));
		order.setM_PriceList_ID(DictionaryIDs.M_PriceList.PURCHASE.id);
		order.setDateOrdered(date);
		order.setDatePromised(date);
		order.setIsTaxIncluded(taxIncluded);
		order.set_ValueOfColumn("LBR_TransactionType", "RES");
		order.saveEx();
		assertThat(order.isTaxIncluded()).as("pré-condição: lista com ou sem imposto").isEqualTo(taxIncluded);

		MOrderLine line = new MOrderLine(order);
		line.setProduct(MProduct.get(Env.getCtx(), DictionaryIDs.M_Product.ELM.id));
		line.setQty(BigDecimal.TEN);
		line.setPrice(PRICE);
		line.setC_Tax_ID(GST_PST);
		line.saveEx();

		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		assertThat(details).as("detalhes criados pelo LBR ao gravar a linha").isNotNull();
		details.setLBR_Tax_ID(tax.get_ID());
		details.setLBR_GrossAmt(GROSS);
		details.setLBR_QtyTax(BigDecimal.TEN);
		details.saveEx();

		return new MOrderLine(Env.getCtx(), line.get_ID(), getTrxName());
	}

	private void recoverable(int C_Tax_ID, boolean recoverable) {
		MTax tax = new MTax(Env.getCtx(), C_Tax_ID, getTrxName());
		tax.setIsSalesTax(!recoverable);
		tax.saveEx();
	}

	private BigDecimal icms(MLBRDocLineDetails details) {
		MLBRDocLineICMS[] icms = MLBRDocLineICMS.getOfDetails(details);
		assertThat(icms).hasSize(1);
		assertThat(icms[0].getLBR_TaxAmt()).as("pré-condição: ICMS por dentro").isPositive();
		return icms[0].getLBR_TaxAmt();
	}

	/** Valor da linha de 10 unidades por unidade */
	private static BigDecimal unit(BigDecimal lineAmt) {
		return lineAmt.divide(BigDecimal.TEN);
	}

	/** Nota Fiscal emitida pela organização, sem documento de origem, de 10 × 100, com CBS e ICMS 18% */
	private MLBRNotaFiscal notaFiscal(Timestamp dateDoc) {
		MLBRTax tax = lbrTax();

		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nf.setDocumentNo("IBSCBS-" + dateDoc.toLocalDateTime().getYear());
		nf.setLBR_IsDocIssuedByOrg(true);
		nf.setLBR_NFeModel(MLBRNotaFiscal.MODEL_NFE);
		nf.setDateDoc(dateDoc);
		nf.setDateAcct(dateDoc);
		nf.setC_BPartner_ID(DictionaryIDs.C_BPartner.JOE_BLOCK.id);
		nf.setC_BPartner_Location_ID(new Query(Env.getCtx(), "C_BPartner_Location", "C_BPartner_ID=?", getTrxName())
				.setParameters(nf.getC_BPartner_ID()).firstIdOnly());
		// A UF da nota é a da organização emitente; a cidade só precisa existir
		nf.setC_Region_ID(MOrgInfo.get(Env.getCtx(), GARDEN_WORLD_HQ_ORG, getTrxName()).getC_Location().getC_Region_ID());
		nf.setC_City_ID(city("3550308"));
		nf.setLBR_NFE_DestinationType(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna);
		nf.setLBR_NFeIndFinal(MLBRNotaFiscal.LBR_NFEINDFINAL_No);
		nf.setLBR_NFeIndPres(MLBRNotaFiscal.LBR_NFEINDPRES_OperacaoPresencial);
		nf.setLBR_NFeNatOp("Venda");
		nf.setLBR_TransactionType("RES");
		// Como na Nota Fiscal gerada (CreateNotaFiscal): a natureza vem do documento de origem
		nf.setIsTaxIncluded(true);
		nf.setProcessed(false);
		nf.saveEx();

		notaFiscalLine(nf, 10, tax);
		nf.load(getTrxName());
		return nf;
	}

	/** Linha de 10 × 100 da Nota Fiscal, com os detalhes na transação de impostos */
	private void notaFiscalLine(MLBRNotaFiscal nf, int lineNo, MLBRTax tax) {
		MLBRNotaFiscalLine line = new MLBRNotaFiscalLine(Env.getCtx(), 0, getTrxName());
		line.setAD_Org_ID(nf.getAD_Org_ID());
		line.setLBR_NotaFiscal_ID(nf.get_ID());
		line.setLine(lineNo);
		line.setM_Product_ID(DictionaryIDs.M_Product.ELM.id);
		line.setC_UOM_ID(DictionaryIDs.C_UOM.EACH.id);
		line.setQty(BigDecimal.TEN);
		line.setPriceActual(new BigDecimal("100"));
		line.setLineNetAmt(GROSS);
		line.setC_Tax_ID(GST_PST);
		line.saveEx();

		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
		assertThat(details).as("detalhes criados pelo LBR ao gravar a linha").isNotNull();
		details.setLBR_Tax_ID(tax.get_ID());
		details.setLBR_GrossAmt(GROSS);
		details.setLBR_QtyTax(BigDecimal.TEN);
		details.saveEx();
	}

	/** Transação de impostos com CBS e ICMS 18% (CST 00) */
	private MLBRTax lbrTax() {
		MLBRTax tax = new MLBRTax(Env.getCtx(), 0, getTrxName());
		tax.saveEx();
		taxLine(tax, cbsName, new BigDecimal("0.9"), 0, true);
		int cst00 = new Query(Env.getCtx(), "LBR_TaxStatus", "Name='00' AND LBR_TaxName_ID=? AND AD_Client_ID=0",
				getTrxName()).setParameters(icmsName).firstIdOnly();
		assertThat(cst00).as("pré-condição: CST 00 do ICMSPROD").isPositive();
		taxLine(tax, icmsName, new BigDecimal("18"), cst00, false);
		return tax;
	}

	private int city(String ibgeCode) {
		int id = new Query(Env.getCtx(), "C_City", "LBR_CityCode=? AND AD_Client_ID=0", getTrxName())
				.setParameters(ibgeCode).firstIdOnly();
		assertThat(id).as("pré-condição: cidade %s no cadastro do LBR", ibgeCode).isPositive();
		return id;
	}

	private void taxLine(MLBRTax tax, int taxName, BigDecimal rate, int taxStatus, boolean ibscbs) {
		MLBRTaxLine tl = new MLBRTaxLine(Env.getCtx(), 0, getTrxName());
		tl.setLBR_Tax_ID(tax.get_ID());
		tl.setLBR_TaxName_ID(taxName);
		tl.setLBR_TaxRate(rate);
		tl.setLBR_PostTax(true);
		if (taxStatus > 0)
			tl.setLBR_TaxStatus_ID(taxStatus);
		if (ibscbs) {
			tl.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID,
					id(X_LBR_CST_IBSCBS.Table_Name, "000"));
			tl.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID,
					id(X_LBR_ClassTrib_IBSCBS.Table_Name, "000001"));
		}
		tl.saveEx();
	}

	/** CBS gravada na linha da fatura */
	private BigDecimal cbs(MInvoice invoice) {
		return cbs(MLBRDocLineDetailsTax.getOfPO(invoice.getLines(true)[0]));
	}

	private BigDecimal cbs(MLBRDocLineDetails details) {
		MLBRDocLineIBSCBS[] ibscbs = MLBRDocLineIBSCBS.getOfDetails(details);
		assertThat(ibscbs).hasSize(1);
		assertThat(ibscbs[0].getLBR_CBS_TaxAmt()).as("pré-condição: há CBS em 2027").isPositive();
		return ibscbs[0].getLBR_CBS_TaxAmt();
	}

	private List<MFactAcct> facts(MInvoice invoice) {
		int schema = DB.getSQLValueEx(getTrxName(),
				"SELECT C_AcctSchema1_ID FROM AD_ClientInfo WHERE AD_Client_ID=?", invoice.getAD_Client_ID());
		List<MFactAcct> facts = MFactAcct.createRecordIdQuery(MInvoice.Table_ID, invoice.get_ID(), schema, getTrxName())
				.list();
		assertThat(facts).as("lançamento da fatura").isNotEmpty();
		return facts;
	}

	private static void assertBalanced(List<MFactAcct> facts) {
		assertThat(sum(facts, MFactAcct::getAmtSourceDr)).as("débito = crédito")
				.isEqualByComparingTo(sum(facts, MFactAcct::getAmtSourceCr));
	}

	private static BigDecimal sum(List<MFactAcct> facts, Function<MFactAcct, BigDecimal> amt) {
		return facts.stream().map(amt).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private static List<MFactAcct> taxLines(List<MFactAcct> facts, int C_Tax_ID) {
		return facts.stream().filter(f -> f.getC_Tax_ID() == C_Tax_ID).toList();
	}

	private static List<BigDecimal> debits(List<MFactAcct> facts) {
		return facts.stream().map(MFactAcct::getAmtSourceDr).filter(a -> a.signum() != 0)
				.map(a -> a.setScale(2)).toList();
	}

	private static List<BigDecimal> credits(List<MFactAcct> facts) {
		return facts.stream().map(MFactAcct::getAmtSourceCr).filter(a -> a.signum() != 0)
				.map(a -> a.setScale(2)).toList();
	}

	private void mark(int C_Tax_ID, int LBR_TaxName_ID, String group) {
		MTax child = new MTax(Env.getCtx(), C_Tax_ID, getTrxName());
		assertThat(child.getParent_Tax_ID()).as("pré-condição: filho do GST/PST").isEqualTo(GST_PST);
		child.setRate(Env.ZERO);
		child.set_ValueOfColumn("LBR_TaxName_ID", LBR_TaxName_ID);
		child.set_ValueOfColumn("LBR_TaxGroup_ID", MLBRTax.getTaxGroupID(group));
		child.saveEx();
	}

	private int taxName(String name) {
		int id = new Query(Env.getCtx(), MLBRTaxName.Table_Name, "Name=?", getTrxName()).setParameters(name)
				.firstIdOnly();
		assertThat(id).as("pré-condição: imposto %s do LBR no banco", name).isPositive();
		return id;
	}

	private int id(String tableName, String value) {
		return new Query(Env.getCtx(), tableName, "Value=? AND AD_Client_ID=0", getTrxName())
				.setParameters(value).firstIdOnly();
	}
}
