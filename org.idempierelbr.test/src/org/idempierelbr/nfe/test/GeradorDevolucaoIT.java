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
import java.util.stream.Collectors;

import org.adempiere.base.event.EventManager;
import org.adempiere.base.event.IEventManager;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MInOut;
import org.compiere.model.MLocation;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MSysConfig;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.util.CacheMgt;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalDocRef;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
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
class GeradorDevolucaoIT extends AbstractDevolucaoIT {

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
}
