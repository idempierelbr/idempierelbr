package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

import org.adempiere.base.event.EventManager;
import org.adempiere.base.event.IEventManager;
import org.adempiere.base.event.IEventTopics;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutConfirm;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInOutLineConfirm;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MNote;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.nfe.devolucao.MotivoDevolucao;
import org.idempierelbr.nfe.devolucao.ResultadoDevolucao;
import org.junit.jupiter.api.Test;
import org.osgi.service.event.EventHandler;

/**
 * Crédito da devolução que espera a conferência da mercadoria. No GardenWorld, o recebimento da
 * devolução do cliente exige a conferência, e a remessa ao fornecedor, não.
 */
class CreditoDevolucaoIT extends AbstractDevolucaoIT {

	@Test
	void creditOfTheSaleIsCompletedByTheConfirmation() {
		ResultadoDevolucao result = saleReturn("2");
		MInvoice credit = result.getCredito();

		assertThat(result.getMovimento().isProcessed()).isFalse();
		assertThat(credit.getDocStatus()).isEqualTo(DocAction.STATUS_Drafted);
		assertThat(credit.getGrandTotal().abs()).as("já com os valores da nota").isEqualByComparingTo("132.00");
		assertThat(result.getAvisos()).anyMatch(a -> a.contains("fica em rascunho até a conferência"))
				.anyMatch(a -> a.contains("Transmita a Nota Fiscal depois da conferência"))
				.noneMatch(a -> a.contains("Confira o valor a creditar"));

		confirm(result.getMovimento(), null);

		MInvoice done = reload(credit);
		assertThat(done.getDocStatus()).isEqualTo(DocAction.STATUS_Completed);
		assertThat(done.getGrandTotal()).isEqualByComparingTo(credit.getGrandTotal());
		assertThat(notes(credit)).isEmpty();
		assertThat(DB.getSQLValueEx(getTrxName(), "SELECT COUNT(*) FROM C_Invoice WHERE M_RMA_ID=?",
				result.getAutorizacao().get_ID())).isEqualTo(1);
	}

	@Test
	void differentQuantityKeepsTheCreditAsDraft() {
		ResultadoDevolucao result = saleReturn("3");
		confirm(result.getMovimento(), new BigDecimal("2"));

		assertThat(reload(result.getCredito()).getDocStatus()).isEqualTo(DocAction.STATUS_Drafted);
		assertThat(notes(result.getCredito())).singleElement().asString()
				.contains("2 conferido(s), 3 na fatura").contains(result.getCredito().getDocumentNo());
	}

	@Test
	void creditThatCannotBeCompletedDoesNotUndoTheConfirmation() {
		ResultadoDevolucao result = saleReturn("1");
		MInvoice credit = reload(result.getCredito());
		credit.setDateAcct(Timestamp.valueOf("1990-01-01 00:00:00")); // sem período contábil
		credit.saveEx();

		confirm(result.getMovimento(), null);

		assertThat(reload(credit).getDocStatus()).isEqualTo(DocAction.STATUS_Drafted);
		assertThat(reload(credit).isProcessed()).isFalse();
		assertThat(notes(credit)).singleElement().asString().contains("não pôde ser completada");
		assertThat(new MInOut(Env.getCtx(), result.getMovimento().get_ID(), getTrxName()).getDocStatus())
				.isEqualTo(DocAction.STATUS_Completed);
	}

	@Test
	void draftNotLinkedToTheReceiptIsLeftAlone() {
		ResultadoDevolucao result = saleReturn("1");
		MInvoice credit = result.getCredito();
		DB.executeUpdateEx("UPDATE C_InvoiceLine SET M_InOutLine_ID=NULL WHERE C_Invoice_ID=?",
				new Object[] { credit.get_ID() }, getTrxName());

		confirm(result.getMovimento(), null);

		assertThat(reload(credit).getDocStatus()).isEqualTo(DocAction.STATUS_Drafted);
		assertThat(notes(credit)).isEmpty();
	}

	@Test
	void creditOfThePurchaseIsMatchedToTheShipmentOfAnotherPlugin() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "4", "50")), "5.102", "1.102");
		String trxName = getTrxName();
		EventHandler plugin = event -> {
			PO rma = (PO) event.getProperty(IEventManager.EVENT_DATA);

			if (trxName.equals(rma.get_TrxName()))
				draftShipment((MRMA) rma, source);
		};
		EventManager.getInstance().register(IEventTopics.DOC_AFTER_COMPLETE, "(tableName=M_RMA)", plugin);

		try {
			ResultadoDevolucao result = returnAll(source, MotivoDevolucao.DEVOLUCAO, vendorReturn);
			MInvoice credit = result.getCredito();
			assertThat(credit.getDocStatus()).isEqualTo(DocAction.STATUS_Drafted);
			assertThat(result.getAvisos()).anyMatch(a -> a.contains("A remessa ao fornecedor aguarda a conferência"));

			complete(new MInOut(Env.getCtx(), result.getMovimento().get_ID(), trxName));

			assertThat(reload(credit).getDocStatus()).isEqualTo(DocAction.STATUS_Completed);
			MInvoiceLine line = reload(credit).getLines()[0];
			assertThat(DB.getSQLValueBDEx(trxName, "SELECT SUM(Qty) FROM M_MatchInv WHERE C_InvoiceLine_ID=? AND M_InOutLine_ID=?",
					line.get_ID(), line.getM_InOutLine_ID())).as("fatura casada com a remessa").isEqualByComparingTo("-4");
		} finally {
			EventManager.getInstance().unregister(plugin);
		}
	}

	@Test
	void creditHasThePaymentTermsOfTheOriginalInvoice() {
		Trade trade = trade(true, JOE_BLOCK, line(OAK, "1", "60"));
		int C_PaymentTerm_ID = new Query(Env.getCtx(), MPaymentTerm.Table_Name,
				"AD_Client_ID=? AND C_PaymentTerm_ID<>?", getTrxName())
			.setParameters(Env.getAD_Client_ID(Env.getCtx()), trade.invoice.getC_PaymentTerm_ID())
			.setOnlyActiveRecords(true).setOrderBy("C_PaymentTerm_ID").firstId();
		payment(trade.invoice, C_PaymentTerm_ID, MInvoice.PAYMENTRULE_DirectDeposit);

		MInvoice credit = saleReturn(trade, "1").getCredito();

		assertThat(credit.getC_PaymentTerm_ID()).isEqualTo(C_PaymentTerm_ID);
		assertThat(credit.getPaymentRule()).isEqualTo(MInvoice.PAYMENTRULE_DirectDeposit);
	}

	@Test
	void cashSaleDoesNotPayTheCreditByItself() {
		Trade trade = trade(true, JOE_BLOCK, line(OAK, "1", "60"));
		payment(trade.invoice, trade.invoice.getC_PaymentTerm_ID(), MInvoice.PAYMENTRULE_Cash);

		assertThat(saleReturn(trade, "1").getCredito().getPaymentRule()).isNotEqualTo(MInvoice.PAYMENTRULE_Cash);
	}

	private void payment(MInvoice invoice, int C_PaymentTerm_ID, String paymentRule) {
		DB.executeUpdateEx("UPDATE C_Invoice SET C_PaymentTerm_ID=?, PaymentRule=? WHERE C_Invoice_ID=?",
				new Object[] { C_PaymentTerm_ID, paymentRule, invoice.get_ID() }, getTrxName());
	}

	private ResultadoDevolucao saleReturn(String qty) {
		return saleReturn(trade(true, JOE_BLOCK, line(OAK, qty, "60")), qty);
	}

	private ResultadoDevolucao saleReturn(Trade trade, String qty) {
		MLBRNotaFiscal source = ownNote(trade, MLBRNotaFiscal.MODEL_NFE, "5.102");
		BigDecimal net = new BigDecimal("60").multiply(new BigDecimal(qty));
		addTaxes(source, 0, "00", net.toPlainString(), "18", net.multiply(new BigDecimal("0.18")).toPlainString(),
				net.multiply(new BigDecimal("0.10")).toPlainString());

		return returnAll(source, MotivoDevolucao.DEVOLUCAO, customerReturn);
	}

	/** Confere a mercadoria e completa o recebimento, como na janela padrão do iDempiere */
	private void confirm(MInOut receipt, BigDecimal qty) {
		MInOutConfirm[] confirmations = receipt.getConfirmations(true);
		assertThat(confirmations).isNotEmpty();

		for (MInOutConfirm confirmation : confirmations) {
			if (qty != null)
				for (MInOutLineConfirm line : confirmation.getLines(true)) {
					line.setConfirmedQty(qty);
					line.saveEx();
				}

			complete(confirmation);
		}

		complete(new MInOut(Env.getCtx(), receipt.get_ID(), getTrxName()));
	}

	private void draftShipment(MRMA rma, MLBRNotaFiscal source) {
		MInOut shipment = new MInOut(Env.getCtx(), 0, getTrxName());
		shipment.setM_RMA_ID(rma.get_ID());
		shipment.setAD_Org_ID(rma.getAD_Org_ID());
		shipment.setIsSOTrx(false);
		shipment.setC_DocType_ID(DictionaryIDs.C_DocType.MM_VENDOR_RETURN.id);
		shipment.setMovementType(MInOut.MOVEMENTTYPE_VendorReturns);
		shipment.setM_Warehouse_ID(rma.getShipment().getM_Warehouse_ID());
		shipment.setC_BPartner_ID(source.getC_BPartner_ID());
		shipment.setC_BPartner_Location_ID(source.getC_BPartner_Location_ID());
		shipment.setMovementDate(TODAY);
		shipment.setDateAcct(TODAY);
		shipment.saveEx();

		for (MRMALine rmaLine : rma.getLines(true)) {
			MInOutLine line = new MInOutLine(shipment);
			line.setM_RMALine_ID(rmaLine.get_ID());
			line.setM_Product_ID(rmaLine.getM_Product_ID());
			line.setC_UOM_ID(rmaLine.getC_UOM_ID());
			line.setM_Locator_ID(new MInOutLine(Env.getCtx(), rmaLine.getM_InOutLine_ID(), getTrxName()).getM_Locator_ID());
			line.setQty(rmaLine.getQty());
			line.saveEx();
		}
	}

	private MInvoice reload(MInvoice credit) {
		return new MInvoice(Env.getCtx(), credit.get_ID(), getTrxName());
	}

	private List<String> notes(MInvoice credit) {
		return new Query(Env.getCtx(), MNote.Table_Name, "AD_Table_ID=? AND Record_ID=?", getTrxName())
				.setParameters(MInvoice.Table_ID, credit.get_ID()).<MNote>list().stream().map(MNote::getTextMsg)
				.collect(Collectors.toList());
	}
}
