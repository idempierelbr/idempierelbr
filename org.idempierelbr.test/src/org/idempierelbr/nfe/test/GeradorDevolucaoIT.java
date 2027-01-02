package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import org.adempiere.base.event.EventManager;
import org.adempiere.base.event.IEventManager;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.AdempiereException;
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
import org.compiere.model.MSysConfig;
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
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalDocRef;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.nfe.devolucao.BuscaOrigem;
import org.idempierelbr.nfe.devolucao.DistribuicaoDevolucao;
import org.idempierelbr.nfe.devolucao.GeradorDevolucao;
import org.idempierelbr.nfe.devolucao.ItemOrigem;
import org.idempierelbr.nfe.devolucao.MotivoDevolucao;
import org.idempierelbr.nfe.devolucao.NotaOrigem;
import org.idempierelbr.nfe.devolucao.ResultadoDevolucao;
import org.idempierelbr.nfe.devolucao.SolicitacaoDevolucao;
import org.idempierelbr.nfe.util.AssinaturaDigital;
import org.idempierelbr.nfe.util.NFeUtil;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.osgi.service.event.EventHandler;

/**
 * Devolução de uma nota: autorização, estoque, fatura de crédito e NF com os valores e os tributos
 * da nota de origem. O pedido, o recebimento e a fatura são do GardenWorld, com o imposto GST/PST
 * passado para o provider do LBR; a nota do fornecedor é gravada como a importação do XML a grava.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=GeradorDevolucaoIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class GeradorDevolucaoIT extends AbstractLBRTestCase {

	private static final Timestamp TODAY = TimeUtil.getDay(System.currentTimeMillis());
	private static final int OAK = DictionaryIDs.M_Product.OAK.id;
	private static final int ELM = DictionaryIDs.M_Product.ELM.id;
	private static final int TREE_FARM = DictionaryIDs.C_BPartner.TREE_FARM.id;
	private static final int JOE_BLOCK = DictionaryIDs.C_BPartner.JOE_BLOCK.id;
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;

	private static final String[][] TAXES = { { "ICMSPROD", MLBRTax.TAX_GROUP_ICMS_NAME },
			{ "ICMSST", MLBRTax.TAX_GROUP_ICMSST_NAME }, { "IPI", MLBRTax.TAX_GROUP_IPI_NAME } };

	private MockedStatic<MTax> taxCache;
	private int nfDocType;
	private int vendorReturn;
	private int customerReturn;
	private X_C_City city;
	private int nextNumber = 7001;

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

	// ------------------------------------------------------------ compra

	@Test
	void partialPurchaseReturnHasTheValuesOfTheSupplierNote() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "10", "33.33"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102");
		addTaxes(source, 0, "00", "333.30", "18", "59.99", "33.33");

		NotaOrigem origin = new NotaOrigem(source);
		assertThat(origin.getImpedimento()).isNull();
		assertThat(origin.isCompra()).isTrue();
		ItemOrigem item = origin.getItens().get(0);
		assertThat(item.getSaldo()).isEqualByComparingTo("10");

		ResultadoDevolucao result = GeradorDevolucao.gera(new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(vendorReturn).setQuantidade(item, new BigDecimal("3")));

		assertThat(result.getAutorizacao().getDocStatus()).isEqualTo(DocAction.STATUS_Completed);
		assertThat(result.getMovimento().getMovementType()).isEqualTo(MInOut.MOVEMENTTYPE_VendorReturns);
		assertThat(result.getMovimento().getDocStatus()).isEqualTo(DocAction.STATUS_Completed);
		assertThat(result.getMovimento().getLines()[0].getMovementQty()).isEqualByComparingTo("3");
		assertThat(result.getCredito().getDocStatus()).isEqualTo(DocAction.STATUS_Completed);

		MLBRNotaFiscal nf = result.getNotaFiscal();
		assertThat(nf.getLBR_FinNFe()).isEqualTo(MLBRNotaFiscal.LBR_FINNFE_DevolucaoRetorno);
		assertThat(nf.getLBR_NFE_OperationType()).as("saída").isEqualTo(MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_Out);
		assertThat(nf.getLBR_NFE_DestinationType()).as("idDest do CFOP 5.202")
				.isEqualTo(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna);
		assertThat(nf.getDocRefs()).hasSize(1);
		assertThat(nf.getDocRefs()[0].getLBR_NFeID()).isEqualTo(source.getLBR_NFeID());
		assertThat(nf.getLBR_TaxPayerInfo()).contains(source.getLBR_NFeID());

		MLBRNotaFiscalLine line = nf.getLines()[0];
		assertThat(line.getQty()).isEqualByComparingTo("3");
		assertThat(line.getPriceActual()).isEqualByComparingTo("33.33");
		assertThat(line.getLineNetAmt()).isEqualByComparingTo("99.99");

		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
		assertThat(cfop(details)).isEqualTo("5.202");
		assertThat(details.getLBR_GrossAmt()).isEqualByComparingTo("99.99");

		MLBRDocLineICMS icms = MLBRDocLineICMS.getOfDetails(details)[0];
		assertThat(icms.getLBR_ICMS_TaxStatusTN()).isEqualTo("00");
		assertThat(icms.getLBR_TaxBaseAmt()).isEqualByComparingTo("99.99");
		assertThat(icms.getLBR_TaxRate()).isEqualByComparingTo("18");
		assertThat(icms.getLBR_TaxAmt()).as("59,99 x 3/10").isEqualByComparingTo("18.00");

		MLBRDocLineIPI ipi = MLBRDocLineIPI.getOfDetails(details)[0];
		assertThat(ipi.getLBR_IPI_TaxStatus()).isEqualTo("50");
		assertThat(ipi.getLBR_TaxAmt()).as("33,33 x 3/10").isEqualByComparingTo("10.00");
		assertThat(ipi.getLBR_IPI_RegardingCode()).as("enquadramento que a nota importada não tinha").isEqualTo(999);

		assertThat(nf.getGrandTotal()).as("mercadoria e IPI").isEqualByComparingTo("109.99");
		assertThat(result.getCredito().getGrandTotal().abs()).as("o crédito é o valor da nota")
				.isEqualByComparingTo("109.99");
		assertThat(result.getAvisos()).isEmpty();
	}

	@Test
	void partialReturnsAddUpToTheSupplierNote() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "3", "33.33"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102");
		addTaxes(source, 0, "00", "99.99", "18", "17.99", "10.00");

		BigDecimal icms = Env.ZERO;
		BigDecimal ipi = Env.ZERO;

		for (int i = 0; i < 3; i++) {
			NotaOrigem origin = new NotaOrigem(source);
			assertThat(origin.getItens().get(0).getSaldo()).isEqualByComparingTo(String.valueOf(3 - i));
			MLBRNotaFiscal nf = GeradorDevolucao.gera(new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
					.setC_DocType_ID(vendorReturn).setQuantidade(origin.getItens().get(0), BigDecimal.ONE)).getNotaFiscal();
			MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);
			icms = icms.add(MLBRDocLineICMS.getOfDetails(details)[0].getLBR_TaxAmt());
			ipi = ipi.add(MLBRDocLineIPI.getOfDetails(details)[0].getLBR_TaxAmt());
		}

		assertThat(icms).isEqualByComparingTo("17.99");
		assertThat(ipi).isEqualByComparingTo("10.00");
		assertThat(new NotaOrigem(source).getImpedimento()).contains("toda devolvida");
	}

	@Test
	void goodsBoughtForConsumptionAreReturnedWithTheirOwnCFOP() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "1", "50"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.556");

		MLBRNotaFiscal nf = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn).getNotaFiscal();

		assertThat(cfop(MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]))).isEqualTo("5.556");
	}

	@Test
	void substitutionTaxIsPartOfTheReturn() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "2", "100"));
		MLBRNotaFiscal source = supplierNote(trade, "5.403", "1.403");
		MLBRDocLineICMS icms = addTaxes(source, 0, "10_1", "200", "18", "36.00", null);
		icms.setLBR_ICMSST_TaxBaseAmt(new BigDecimal("300"));
		icms.setLBR_ICMSST_TaxRate(new BigDecimal("18"));
		icms.setLBR_ICMSST_TaxAmt(new BigDecimal("18"));
		icms.setLBR_ICMSST_TaxBaseType("4");
		icms.setLBR_ICMSST_IsTaxIncluded(false);
		icms.saveEx();

		MLBRNotaFiscal nf = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn).getNotaFiscal();
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);

		assertThat(cfop(details)).isEqualTo("5.411");
		assertThat(MLBRDocLineICMS.getOfDetails(details)[0].getLBR_ICMSST_TaxAmt()).isEqualByComparingTo("18");
		assertThat(nf.getGrandTotal()).isEqualByComparingTo("218");
	}

	@Test
	void twoItemsReceivedTogetherAreTwoLinesOfTheReturn() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "10", "20"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102", line(OAK, "6", "20"), line(OAK, "4", "20"));
		addTaxes(source, 0, "00", "120", "18", "21.60", null);
		addTaxes(source, 1, "00", "80", "18", "14.40", null);

		ResultadoDevolucao result = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn);

		assertThat(result.getAutorizacao().getLines(true)).hasSize(1);
		MLBRNotaFiscalLine[] lines = result.getNotaFiscal().getLines();
		assertThat(lines).hasSize(2);
		assertThat(lines[0].getQty()).isEqualByComparingTo("6");
		assertThat(lines[1].getQty()).isEqualByComparingTo("4");
		assertThat(MLBRDocLineICMS.getOfDetails(MLBRDocLineDetailsNfe.getOfPO(lines[1]))[0].getLBR_TaxAmt())
				.isEqualByComparingTo("14.40");
		assertThat(result.getNotaFiscal().getGrandTotal()).isEqualByComparingTo("200");
		assertThat(result.getCredito().getGrandTotal().abs()).isEqualByComparingTo("200");
	}

	@Test
	void repairDoesNotGenerateCreditAndIsNotAReturnForSEFAZ() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "1", "50"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102");

		ResultadoDevolucao result = returnAll(source, MotivoDevolucao.CONSERTO, vendorReturn);

		assertThat(result.getCredito()).isNull();
		assertThat(result.getMovimento()).isNotNull();
		assertThat(result.getNotaFiscal().getLBR_FinNFe()).isEqualTo(MLBRNotaFiscal.LBR_FINNFE_NF_ENormal);
		assertThat(cfop(MLBRDocLineDetailsNfe.getOfPO(result.getNotaFiscal().getLines()[0]))).isEqualTo("5.915");
	}

	@Test
	void lastPurchaseOfTheProductIsSuggested() {
		Trade older = trade(false, TREE_FARM, line(ELM, "5", "10"));
		MLBRNotaFiscal olderNote = supplierNote(older, "5.102", "1.102");
		olderNote.setDateDoc(TimeUtil.addDays(TODAY, -5));
		olderNote.saveEx();
		MLBRNotaFiscal newerNote = supplierNote(trade(false, TREE_FARM, line(ELM, "2", "11")), "5.102", "1.102");

		DistribuicaoDevolucao<ItemOrigem> suggestion = new BuscaOrigem(Env.getCtx(), true, getTrxName())
				.setC_BPartner_ID(TREE_FARM).sugere(ELM, new BigDecimal("3"));

		assertThat(suggestion.getFalta()).isEqualByComparingTo("0");
		assertThat(suggestion.getQuantidades().entrySet().stream().map(e -> e.getKey().getNota().getNotaFiscal().get_ID()
				+ "=" + e.getValue().intValueExact()).collect(Collectors.toList()))
						.containsExactly(newerNote.get_ID() + "=2", olderNote.get_ID() + "=1");
	}

	@Test
	void notesAreFoundByKeyAndByNumber() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "1", "50")), "5.102", "1.102");

		assertThat(ids(search().setChave(source.getLBR_NFeID()))).containsExactly(source.get_ID());
		assertThat(ids(search().setC_BPartner_ID(TREE_FARM).setNumero("000" + source.getDocumentNo())))
				.containsExactly(source.get_ID());
		assertThat(search().setC_Order_ID(source.getC_Order_ID()).getNotas(10)).hasSize(1);
		assertThat(new BuscaOrigem(Env.getCtx(), false, getTrxName()).setChave(source.getLBR_NFeID()).getNotas(10))
				.as("não é uma venda").isEmpty();
	}

	@Test
	void moreThanTheBalanceIsRefused() {
		NotaOrigem origin = new NotaOrigem(
				supplierNote(trade(false, TREE_FARM, line(OAK, "2", "50")), "5.102", "1.102"));
		SolicitacaoDevolucao request = new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(vendorReturn).setQuantidade(origin.getItens().get(0), new BigDecimal("3"));

		assertThatThrownBy(() -> GeradorDevolucao.gera(request)).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("maior que o saldo");
	}

	// ------------------------------------------------------------ venda

	@Test
	void saleReturnIsAnEntryWithTheTaxesOfTheSale() {
		Trade trade = trade(true, JOE_BLOCK, line(OAK, "4", "60"));
		MLBRNotaFiscal source = ownNote(trade, MLBRNotaFiscal.MODEL_NFE, "5.102");
		addTaxes(source, 0, "00", "240", "18", "43.20", "24.00");

		NotaOrigem origin = new NotaOrigem(source);
		assertThat(origin.isCompra()).isFalse();
		ResultadoDevolucao result = GeradorDevolucao.gera(new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(customerReturn).setQuantidade(origin.getItens().get(0), BigDecimal.ONE));

		assertThat(result.getMovimento().getMovementType()).isEqualTo(MInOut.MOVEMENTTYPE_CustomerReturns);
		MLBRNotaFiscal nf = result.getNotaFiscal();
		assertThat(nf.getLBR_NFE_OperationType()).as("entrada").isEqualTo(MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_In);
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);
		assertThat(cfop(details)).isEqualTo("1.202");
		assertThat(MLBRDocLineICMS.getOfDetails(details)[0].getLBR_TaxAmt()).isEqualByComparingTo("10.80");
		assertThat(MLBRDocLineIPI.getOfDetails(details)[0].getLBR_IPI_TaxStatus()).as("CST de entrada").isEqualTo("00");
		assertThat(nf.getGrandTotal()).isEqualByComparingTo("66.00");
		assertThat(result.getCredito().getGrandTotal().abs()).isEqualByComparingTo("66.00");
	}

	@Test
	void consumerNoteNeedsTheCustomer() {
		MLBRNotaFiscal source = ownNote(trade(true, JOE_BLOCK, line(OAK, "1", "60")), MLBRNotaFiscal.MODEL_NFCE, "5.102");
		NotaOrigem origin = new NotaOrigem(source);
		SolicitacaoDevolucao request = new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(customerReturn).setTudo();
		assertThat(request.getErros()).anyMatch(e -> e.contains("Informe o cliente"));

		request.setParceiro(DictionaryIDs.C_BPartner.C_AND_W.id, 0);
		MLBRNotaFiscal nf = GeradorDevolucao.gera(request).getNotaFiscal();

		assertThat(nf.getC_BPartner_ID()).isEqualTo(DictionaryIDs.C_BPartner.C_AND_W.id);
		assertThat(nf.getLBR_NFeModel()).as("a devolução é sempre NF-e").isEqualTo(MLBRNotaFiscal.MODEL_NFE);
	}

	@Test
	void refusalIsACreditNoteOfTheWholeSale() {
		MLBRNotaFiscal source = ownNote(trade(true, JOE_BLOCK, line(OAK, "2", "60")), MLBRNotaFiscal.MODEL_NFE, "5.102");
		NotaOrigem origin = new NotaOrigem(source);
		assertThat(new SolicitacaoDevolucao(origin, MotivoDevolucao.RECUSA).setC_DocType_ID(customerReturn)
				.setQuantidade(origin.getItens().get(0), BigDecimal.ONE).getErros())
						.anyMatch(e -> e.contains("nota inteira"));

		MLBRNotaFiscal nf = returnAll(source, MotivoDevolucao.RECUSA, customerReturn).getNotaFiscal();

		assertThat(nf.getLBR_FinNFe()).isEqualTo("5");
		assertThat(nf.getLBR_tpNFCredito()).isEqualTo("03");
		assertThat(cfop(MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]))).isEqualTo("1.949");
	}

	// ------------------------------------------------------------ outros casos

	@Test
	void noteInAnotherUnitIsReturnedInStockUnits() {
		// ELM: a caixa (109) tem 6 unidades. Duas caixas a 60,00 são as 12 unidades do pedido
		Trade trade = trade(false, TREE_FARM, line(ELM, "12", "10"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102", line(ELM, "2", "60"));
		DB.executeUpdateEx("UPDATE LBR_NotaFiscalLine SET C_UOM_ID=109 WHERE LBR_NotaFiscal_ID=?",
				new Object[] { source.get_ID() }, getTrxName());
		NotaOrigem origin = new NotaOrigem(new MLBRNotaFiscal(Env.getCtx(), source.get_ID(), getTrxName()));
		ItemOrigem item = origin.getItens().get(0);
		assertThat(item.getSaldo()).as("unidades").isEqualByComparingTo("12");
		assertThat(item.paraUnidadeNota(item.getSaldo())).as("caixas").isEqualByComparingTo("2");

		ResultadoDevolucao result = GeradorDevolucao.gera(new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(vendorReturn).setQuantidade(item, new BigDecimal("5")));

		assertThat(result.getMovimento().getLines()[0].getMovementQty()).isEqualByComparingTo("5");
		MLBRNotaFiscalLine line = result.getNotaFiscal().getLines()[0];
		assertThat(line.getC_UOM_ID()).isEqualTo(109);
		assertThat(line.getQty()).isEqualByComparingTo("0.8333");
		assertThat(line.getLineNetAmt()).as("5 x 10,00").isEqualByComparingTo("50.00");
		assertThat(line.getQty().multiply(line.getPriceActual()).setScale(2, RoundingMode.HALF_UP))
				.as("quantidade x preço dá o valor (rejeição 629)").isEqualByComparingTo("50.00");
		assertThat(result.getCredito().getGrandTotal().abs()).isEqualByComparingTo("50.00");
	}

	@Test
	void simplesNacionalReturnsTheICMSOfTheNoteWithCSOSN900() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "1", "100"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102");
		addTaxes(source, 0, "00", "100", "18", "18.00", null);

		try (MockedStatic<MSysConfig> config = mockStatic(MSysConfig.class, CALLS_REAL_METHODS)) {
			config.when(() -> MSysConfig.getValue(eq("LBR_ICMS_REGIME"), any(), anyInt(), anyInt())).thenReturn("SN");
			MLBRNotaFiscal nf = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn).getNotaFiscal();

			MLBRDocLineICMS icms = MLBRDocLineICMS.getOfDetails(MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]))[0];
			assertThat(icms.getLBR_ICMSRegime()).isEqualTo("SN");
			assertThat(icms.getLBR_ICMS_TaxStatusSN()).isEqualTo("900");
			assertThat(icms.getLBR_ICMS_TaxStatusTN()).isNull();
			assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo("18.00");
		}
	}

	@Test
	void returnIssuedWithoutAuthorizationIsDeducted() {
		Trade trade = trade(false, TREE_FARM, line(OAK, "5", "10"));
		MLBRNotaFiscal source = supplierNote(trade, "5.102", "1.102");
		MLBRNotaFiscal loose = note(trade, true, MLBRNotaFiscal.MODEL_NFE, new Line[] { line(OAK, "2", "10") });
		loose.setLBR_FinNFe(MLBRNotaFiscal.LBR_FINNFE_DevolucaoRetorno);
		loose.saveEx();
		MLBRNotaFiscalDocRef ref = new MLBRNotaFiscalDocRef(Env.getCtx(), 0, getTrxName());
		ref.setAD_Org_ID(loose.getAD_Org_ID());
		ref.setLBR_NotaFiscal_ID(loose.get_ID());
		ref.setLBR_NFeDocRefType(MLBRNotaFiscalDocRef.LBR_NFEDOCREFTYPE_NF_E);
		ref.setLBR_NFeID(source.getLBR_NFeID());
		ref.saveEx();
		complete(loose);

		assertThat(new NotaOrigem(source).getItens().get(0).getSaldo()).isEqualByComparingTo("3");
	}

	@Test
	void shipmentCreatedByAnotherPluginIsNotRepeated() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "1", "50")), "5.102", "1.102");
		String trxName = getTrxName();
		EventHandler plugin = event -> {
			PO rma = (PO) event.getProperty(IEventManager.EVENT_DATA);

			if (!trxName.equals(rma.get_TrxName()))
				return;

			MInOut shipment = new MInOut(Env.getCtx(), 0, trxName);
			shipment.setM_RMA_ID(rma.get_ID());
			shipment.setAD_Org_ID(rma.getAD_Org_ID());
			shipment.setIsSOTrx(false);
			shipment.setC_DocType_ID(DictionaryIDs.C_DocType.MM_VENDOR_RETURN.id);
			shipment.setMovementType(MInOut.MOVEMENTTYPE_VendorReturns);
			shipment.setM_Warehouse_ID(DictionaryIDs.M_Warehouse.HQ.id);
			shipment.setC_BPartner_ID(source.getC_BPartner_ID());
			shipment.setC_BPartner_Location_ID(source.getC_BPartner_Location_ID());
			shipment.setMovementDate(TODAY);
			shipment.setDateAcct(TODAY);
			shipment.saveEx();
		};
		EventManager.getInstance().register(IEventTopics.DOC_AFTER_COMPLETE, "(tableName=M_RMA)", plugin);

		try {
			ResultadoDevolucao result = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn);

			assertThat(result.getMovimento().getDocStatus()).as("a do plugin, como ele a deixou")
					.isEqualTo(DocAction.STATUS_Drafted);
			assertThat(DB.getSQLValueEx(trxName, "SELECT COUNT(*) FROM M_InOut WHERE M_RMA_ID=?",
					result.getAutorizacao().get_ID())).isEqualTo(1);
		} finally {
			EventManager.getInstance().unregister(plugin);
		}
	}

	// ------------------------------------------------------------ XML

	@Test
	void xmlOfThePurchaseReturnIsValid() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "10", "33.33")), "5.102", "1.102");
		addTaxes(source, 0, "00", "333.30", "18", "59.99", "33.33");
		NotaOrigem origin = new NotaOrigem(source);

		String xml = xml(GeradorDevolucao.gera(new SolicitacaoDevolucao(origin, MotivoDevolucao.DEVOLUCAO)
				.setC_DocType_ID(vendorReturn).setQuantidade(origin.getItens().get(0), new BigDecimal("3")))
				.getNotaFiscal());

		assertThat(xml).contains("<tpNF>1</tpNF>").contains("<finNFe>4</finNFe>").contains("<idDest>1</idDest>")
				.contains("<refNFe>" + source.getLBR_NFeID() + "</refNFe>").contains("<CFOP>5202</CFOP>")
				.contains("<qCom>3.0000</qCom>").contains("<vProd>99.99</vProd>").contains("<vIPI>10.00</vIPI>")
				.contains("<vICMS>18.00</vICMS>").contains("<vNF>109.99</vNF>");
	}

	@Test
	void xmlOfTheRefusalIsValid() {
		MLBRNotaFiscal source = ownNote(trade(true, JOE_BLOCK, line(OAK, "2", "60")), MLBRNotaFiscal.MODEL_NFE, "5.102");
		addTaxes(source, 0, "00", "120", "18", "21.60", null);

		String xml = xml(returnAll(source, MotivoDevolucao.RECUSA, customerReturn).getNotaFiscal());

		assertThat(xml).contains("<tpNF>0</tpNF>").contains("<finNFe>5</finNFe>")
				.contains("<tpNFCredito>03</tpNFCredito>").contains("<CFOP>1949</CFOP>")
				.contains("<refNFe>" + source.getLBR_NFeID() + "</refNFe>");
	}

	/** Gera o XML, que o gerador valida pelo XSD, sem certificado */
	private String xml(MLBRNotaFiscal nf) {
		brazil(nf);
		assertThat(new NFeUtil(nf).calculateTaxTotal()).isTrue();
		nf.saveEx();
		StringBuilder xml = new StringBuilder();

		try (MockedStatic<AssinaturaDigital> signature = mockStatic(AssinaturaDigital.class, CALLS_REAL_METHODS)) {
			signature.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), any(MOrgInfo.class), any()))
					.thenAnswer(i -> xml.append(DUIMPNotaFiscalIT.sign(i.getArgument(0).toString())));
			assertThat(new NFeUtil(nf).generateXML()).as("erro do gerador").isNull();
		}

		return xml.toString();
	}

	/** Emitente, destinatário e produto com o que a NF-e exige e o GardenWorld não tem */
	private void brazil(MLBRNotaFiscal nf) {
		int C_City_ID = new Query(Env.getCtx(), "C_City", "LBR_CityCode='3548500' AND AD_Client_ID=0", getTrxName())
				.firstIdOnly();
		DB.executeUpdateEx("UPDATE C_Location SET Address1='Rua Teste', Address2='100', Address3='Centro', "
				+ "Postal='11010000', City='Santos', RegionName='SP', C_City_ID=?, C_Country_ID=139, C_Region_ID="
				+ "(SELECT C_Region_ID FROM C_City WHERE C_City_ID=?) WHERE C_Location_ID IN (?,?)",
				new Object[] { C_City_ID, C_City_ID,
						MOrgInfo.get(Env.getCtx(), nf.getAD_Org_ID(), getTrxName()).getC_Location_ID(),
						nf.getC_BPartner_Location().getC_Location_ID() },
				getTrxName());
		DB.executeUpdateEx("UPDATE LBR_NotaFiscal SET C_City_ID=?, C_Region_ID=(SELECT C_Region_ID FROM C_City "
				+ "WHERE C_City_ID=?) WHERE LBR_NotaFiscal_ID=?", new Object[] { C_City_ID, C_City_ID, nf.get_ID() },
				getTrxName());
		DB.executeUpdateEx("UPDATE AD_OrgInfo SET LBR_CNAE='4619200' WHERE AD_Org_ID=?",
				new Object[] { nf.getAD_Org_ID() }, getTrxName());
		// CNPJ e IE de exemplo, os mesmos do teste da DUIMP
		DB.executeUpdateEx("UPDATE C_BPartner SET AD_OrgBP_ID=?, LBR_CNPJ=?, LBR_IE='110042490114' WHERE C_BPartner_ID=?",
				new Object[] { nf.getAD_Org_ID(), DUIMPFixture.IMPORTER, DictionaryIDs.C_BPartner.SEED_FARM.id },
				getTrxName());
		DB.executeUpdateEx("UPDATE C_BPartner SET LBR_BPTypeBR='PJ', LBR_CNPJ=?, LBR_IE='110042490114' WHERE C_BPartner_ID=?",
				new Object[] { DUIMPFixture.IMPORTER, nf.getC_BPartner_ID() }, getTrxName());
		DB.executeUpdateEx("UPDATE C_DocType SET LBR_NFeEnv='2', LBR_DANFEFormat='1' WHERE C_DocType_ID=?",
				new Object[] { nfDocType }, getTrxName());
		DB.executeUpdateEx("UPDATE LBR_DocLine_Details SET LBR_NCM_ID=(SELECT MAX(LBR_NCM_ID) FROM LBR_NCM "
				+ "WHERE AD_Client_ID=0 AND REPLACE(Value, '.', '')='01011010') WHERE LBR_NotaFiscalLine_ID IN "
				+ "(SELECT LBR_NotaFiscalLine_ID FROM LBR_NotaFiscalLine WHERE LBR_NotaFiscal_ID=?)",
				new Object[] { nf.get_ID() }, getTrxName());
		CacheMgt.get().reset(MLocation.Table_Name);
		CacheMgt.get().reset(MOrgInfo.Table_Name);
		nf.load(getTrxName());
	}

	// ------------------------------------------------------------ apoio

	private BuscaOrigem search() {
		return new BuscaOrigem(Env.getCtx(), true, getTrxName());
	}

	private static List<Integer> ids(BuscaOrigem search) {
		return search.getNotas(10).stream().map(n -> n.getNotaFiscal().get_ID()).collect(Collectors.toList());
	}

	private ResultadoDevolucao returnAll(MLBRNotaFiscal source, MotivoDevolucao reason, int C_DocType_ID) {
		return GeradorDevolucao.gera(
				new SolicitacaoDevolucao(new NotaOrigem(source), reason).setC_DocType_ID(C_DocType_ID).setTudo());
	}

	private String cfop(MLBRDocLineDetailsNfe details) {
		return new MLBRCFOP(Env.getCtx(), details.getLBR_CFOP_ID(), getTrxName()).getValue();
	}

	private static final class Line {
		int M_Product_ID;
		BigDecimal qty;
		BigDecimal price;
	}

	private static Line line(int M_Product_ID, String qty, String price) {
		Line line = new Line();
		line.M_Product_ID = M_Product_ID;
		line.qty = new BigDecimal(qty);
		line.price = new BigDecimal(price);
		return line;
	}

	/** Pedido, recebimento (ou remessa) e fatura, completados */
	private static final class Trade {
		MOrder order;
		MInvoice invoice;
		Line[] lines;
	}

	private Trade trade(boolean isSOTrx, int C_BPartner_ID, Line... lines) {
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

	private void complete(PO po) {
		DocAction doc = (DocAction) po;

		try {
			assertThat(doc.processIt(DocAction.ACTION_Complete)).as(po + ": " + doc.getProcessMsg()).isTrue();
		} catch (Exception e) {
			throw new AssertionError(po.toString(), e);
		}

		po.saveEx();
		assertThat(doc.getDocStatus()).as(po + ": " + doc.getProcessMsg()).isEqualTo(DocAction.STATUS_Completed);
	}

	private MLBRNotaFiscal supplierNote(Trade trade, String CFOP, String ownCFOP, Line... lines) {
		MLBRNotaFiscal nf = note(trade, false, MLBRNotaFiscal.MODEL_NFE, lines.length > 0 ? lines : trade.lines);

		for (MLBRNotaFiscalLine line : nf.getLines()) {
			MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
			details.setLBR_CFOP_ID(MLBRCFOP.getCFOP(Env.getCtx(), CFOP, getTrxName()).get_ID());
			details.set_ValueOfColumn("LBR_OwnCFOP_ID", MLBRCFOP.getCFOP(Env.getCtx(), ownCFOP, getTrxName()).get_ID());
			details.saveEx();
		}

		return complete(nf);
	}

	private MLBRNotaFiscal ownNote(Trade trade, String model, String CFOP) {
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

	private MLBRNotaFiscal note(Trade trade, boolean isOwn, String model, Line[] lines) {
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
	private static String accessKey(String model, int number) {
		String key = "352701" + DUIMPFixture.IMPORTER + model + "001" + String.format("%09d", number) + "1"
				+ String.format("%08d", number);
		int sum = 0;

		for (int i = 0; i < 43; i++)
			sum += (key.charAt(42 - i) - '0') * (2 + i % 8);

		return key + (sum % 11 < 2 ? 0 : 11 - sum % 11);
	}

	/** A nota de origem entra já completada: completar geraria o XML, que não é o que se testa */
	private MLBRNotaFiscal complete(MLBRNotaFiscal nf) {
		DB.executeUpdateEx("UPDATE LBR_NotaFiscal SET DocStatus='CO' WHERE LBR_NotaFiscal_ID=?",
				new Object[] { nf.get_ID() }, getTrxName());
		return new MLBRNotaFiscal(Env.getCtx(), nf.get_ID(), getTrxName());
	}

	/** ICMS e IPI do item como a importação do XML os grava */
	private MLBRDocLineICMS addTaxes(MLBRNotaFiscal nf, int index, String CST, String base, String rate, String amt,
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
	private X_C_City organizationCity() {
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

	private int nfDocType() {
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

	private int returnDocType(String docBaseType) {
		MDocType docType = new Query(Env.getCtx(), MDocType.Table_Name, "DocBaseType=? AND DocSubTypeSO='RM'",
				getTrxName()).setParameters(docBaseType).setClient_ID().first();
		assertThat(docType).as("pré-condição: tipo de RMA %s", docBaseType).isNotNull();
		docType.set_ValueOfColumn("LBR_C_DocTypeNF_ID", nfDocType);
		docType.saveEx();
		return docType.get_ID();
	}

	private void lbrTaxes() {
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
