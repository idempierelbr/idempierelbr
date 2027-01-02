package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;

import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTax;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.model.I_LBR_DocLine_IBSCBS;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.base.model.X_LBR_CST_IBSCBS;
import org.idempierelbr.base.model.X_LBR_ClassTrib_IBSCBS;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * IBS, CBS e IS no total do documento a partir de 01/03/2027 (NT 2025.002-RTC, regras
 * W16-10 e W60-10), numa linha de pedido de revenda com CBS e ICMS de 18% (CST 00).
 * <ul>
 * <li>lista de preços sem imposto: a CBS é somada ao preço (por fora);</li>
 * <li>lista de preços com imposto: a CBS sai do preço, e o ICMS e a CBS são calculados sobre o
 * valor sem ela;</li>
 * <li>SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS: a CBS compõe a base do ICMS;</li>
 * <li>até 28/02/2027 nada muda, mesmo com as alíquotas de 2027 (NT 2025.002-RTC v1.62).</li>
 * </ul>
 * O pedido é do GardenWorld, com o imposto resumo GST/PST, que não usa o provider do LBR: o
 * teste grava os detalhes com uma transação de impostos de CBS e ICMS, marcando os filhos GST
 * como CBS e PST como ICMS (o rollback do teste desfaz). Vale a alíquota de CBS do banco.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=IBSCBSTotal2027IT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class IBSCBSTotal2027IT extends AbstractLBRTestCase {

	private static final Timestamp DATE_2026 = TimeUtil.getDay(2026, 6, 15);
	private static final Timestamp DATE_FEB_2027 = TimeUtil.getDay(2027, 2, 28);
	private static final Timestamp DATE_2027 = TimeUtil.getDay(2027, 3, 1);
	private static final BigDecimal GROSS = new BigDecimal("1000.00");
	private static final BigDecimal ICMS_RATE = new BigDecimal("18");

	private int cbsName;
	private int icmsName;
	private MTax parent;
	private MOrder order;
	private MOrderLine orderLine;

	@BeforeEach
	void taxes() {
		cbsName = taxName("CBS");
		icmsName = taxName("ICMSPROD");

		parent = new MTax(Env.getCtx(), DictionaryIDs.C_Tax.GST_PST.id, getTrxName());
		assertThat(parent.isSummary()).as("pré-condição: GST/PST é imposto resumo").isTrue();
		mark(DictionaryIDs.C_Tax.GST.id, cbsName, MLBRTax.TAX_GROUP_CBS_NAME);
		mark(DictionaryIDs.C_Tax.PST.id, icmsName, MLBRTax.TAX_GROUP_ICMS_NAME);
	}

	// ------------------------------------------------------------ lista sem imposto

	@Test
	void notIncludedPriceAddsTheCBSToTheTotalFrom2027() {
		MLBRDocLineDetailsTax details = orderLine(DATE_2027, false);
		MLBRDocLineIBSCBS ibscbs = ibscbs(details);
		MLBRDocLineICMS icms = icms(details);

		assertThat(details.getIBSCBSTotalMode()).isEqualTo(TotalIBSCBS.Modo.POR_FORA);
		assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).as("CBS por fora a partir de 2027").isFalse();
		assertThat(icms.getLBR_TaxBaseAmt()).as("ICMS sobre o preço, sem a CBS").isEqualByComparingTo(GROSS);
		assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo("180.00");
		assertThat(ibscbs.getLBR_TaxBaseAmt()).as("base da CBS sem o ICMS").isEqualByComparingTo("820.00");
		assertThat(ibscbs.getLBR_CBS_TaxAmt()).isEqualByComparingTo(cbs("820.00", ibscbs));

		assertThat(details.getNotIncludedTaxAmt()).as("a CBS soma ao total do documento")
				.isEqualByComparingTo(ibscbs.getLBR_CBS_TaxAmt());
		assertThat(details.getIBSCBSInTotalAmt()).as("o vNF fica sem a CBS")
				.isEqualByComparingTo(ibscbs.getLBR_CBS_TaxAmt());
		assertThat(details.getNetAmounts().getvProd()).as("sem extração, o vProd é o preço")
				.isEqualByComparingTo(GROSS);
	}

	@Test
	void in2026TheCBSIsInformative() {
		MLBRDocLineDetailsTax details = orderLine(DATE_2026, false);
		MLBRDocLineIBSCBS ibscbs = ibscbs(details);

		assertThat(details.getIBSCBSTotalMode()).isEqualTo(TotalIBSCBS.Modo.INFORMATIVO);
		assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).as("destaque informativo em 2026").isTrue();
		assertThat(details.getNotIncludedTaxAmt()).as("nada soma ao total").isEqualByComparingTo(Env.ZERO);
		assertThat(details.getIBSCBSInTotalAmt()).isEqualByComparingTo(Env.ZERO);
		assertThat(icms(details).getLBR_TaxBaseAmt()).isEqualByComparingTo(GROSS);
	}

	@Test
	void untilFebruary2027TheCBSIsInformativeWithTheRateOf2027() {
		for (boolean taxIncluded : new boolean[] { false, true }) {
			MLBRDocLineDetailsTax details = orderLine(DATE_FEB_2027, taxIncluded);
			MLBRDocLineIBSCBS ibscbs = ibscbs(details);
			String as = "lista com imposto: " + taxIncluded;

			assertThat(details.getIBSCBSTotalMode()).as(as).isEqualTo(TotalIBSCBS.Modo.INFORMATIVO);
			assertThat(ibscbs.getLBR_CBS_TaxRate()).as("a nota destaca a alíquota de 2027; " + as)
					.isEqualByComparingTo("10.4");
			assertThat(ibscbs.getLBR_CBS_TaxAmt()).as("CBS de 10,4%% sobre 820,00; " + as).isEqualByComparingTo("85.28");
			assertThat(details.getNotIncludedTaxAmt()).as("nada soma ao total; " + as).isEqualByComparingTo(Env.ZERO);
			assertThat(details.getIBSCBSInTotalAmt()).as("nada sai do vNF; " + as).isEqualByComparingTo(Env.ZERO);
			assertThat(details.getNetAmounts().getvProd()).as("o vProd é o preço; " + as).isEqualByComparingTo(GROSS);
			assertThat(icms(details).getLBR_TaxBaseAmt()).as("ICMS sobre o preço; " + as).isEqualByComparingTo(GROSS);
			assertThat(icms(details).getLBR_TaxAmt()).as(as).isEqualByComparingTo("180.00");
		}
	}

	@Test
	void in2026TheICMSBaseIgnoresTheSysConfig() {
		try (MockedStatic<MSysConfig> sysConfig = icmsBaseWithIBSCBS()) {
			MLBRDocLineDetailsTax details = orderLine(DATE_2026, false);

			assertThat(icms(details).getLBR_TaxBaseAmt()).as("a inclusão só vale a partir de 01/03/2027")
					.isEqualByComparingTo(GROSS);
			assertThat(icms(orderLine(DATE_FEB_2027, false)).getLBR_TaxBaseAmt()).as("nem em fevereiro de 2027")
					.isEqualByComparingTo(GROSS);
		}
	}

	// ------------------------------------------------------------ lista com imposto

	@Test
	void includedPriceExtractsTheCBSFromThePrice() {
		MLBRDocLineDetailsTax details = orderLine(DATE_2027, true);
		MLBRDocLineIBSCBS ibscbs = ibscbs(details);
		MLBRDocLineICMS icms = icms(details);
		BigDecimal cbs = ibscbs.getLBR_CBS_TaxAmt();
		TotalIBSCBS.Liquido net = details.getNetAmounts();

		assertThat(details.getIBSCBSTotalMode()).isEqualTo(TotalIBSCBS.Modo.EXTRAIDO);
		assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).as("extraída do preço: não soma ao total").isTrue();
		assertThat(details.getNotIncludedTaxAmt()).as("o total continua o preço").isEqualByComparingTo(Env.ZERO);
		assertThat(cbs).as("pré-condição: há CBS em 2027").isPositive();

		assertThat(net.getvProd().add(cbs)).as("vProd sem a CBS + CBS = preço cobrado").isEqualByComparingTo(GROSS);
		assertThat(icms.getLBR_TaxBaseAmt()).as("ICMS sobre o valor sem a CBS (SysConfig desligada)")
				.isEqualByComparingTo(net.getvProd());
		assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo(
				net.getvProd().multiply(ICMS_RATE).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
		assertThat(ibscbs.getLBR_TaxBaseAmt()).as("base da CBS: valor sem a CBS, menos o ICMS")
				.isEqualByComparingTo(net.getvProd().subtract(icms.getLBR_TaxAmt()));
		assertThat(cbs).as("a CBS fecha com a própria base (convergência)")
				.isEqualByComparingTo(cbs(ibscbs.getLBR_TaxBaseAmt().toPlainString(), ibscbs));
		assertThat(details.getIBSCBSInTotalAmt()).as("o vNF fica sem a CBS extraída").isEqualByComparingTo(cbs);
	}

	@Test
	void includedPriceWithTheCBSInTheICMSBaseKeepsTheICMSOnThePrice() {
		try (MockedStatic<MSysConfig> sysConfig = icmsBaseWithIBSCBS()) {
			MLBRDocLineDetailsTax details = orderLine(DATE_2027, true);
			MLBRDocLineIBSCBS ibscbs = ibscbs(details);
			MLBRDocLineICMS icms = icms(details);
			TotalIBSCBS.Liquido net = details.getNetAmounts();

			assertThat(icms.getLBR_TaxBaseAmt()).as("base do ICMS = valor sem a CBS + CBS = preço")
					.isEqualByComparingTo(GROSS);
			assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo("180.00");
			assertThat(net.getvProd().add(ibscbs.getLBR_CBS_TaxAmt())).isEqualByComparingTo(GROSS);
			assertThat(ibscbs.getLBR_TaxBaseAmt()).isEqualByComparingTo(net.getvProd().subtract(new BigDecimal("180.00")));
		}
	}

	// ------------------------------------------------------------ base do ICMS

	@Test
	void notIncludedPriceWithTheCBSInTheICMSBase() {
		try (MockedStatic<MSysConfig> sysConfig = icmsBaseWithIBSCBS()) {
			MLBRDocLineDetailsTax details = orderLine(DATE_2027, false);
			MLBRDocLineIBSCBS ibscbs = ibscbs(details);
			MLBRDocLineICMS icms = icms(details);
			BigDecimal cbs = ibscbs.getLBR_CBS_TaxAmt();

			assertThat(icms.getLBR_TaxBaseAmt()).as("base do ICMS = preço + CBS (PN 770/2026-ES)")
					.isEqualByComparingTo(GROSS.add(cbs));
			assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo(
					GROSS.add(cbs).multiply(ICMS_RATE).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
			assertThat(ibscbs.getLBR_TaxBaseAmt()).as("base da CBS = preço − ICMS")
					.isEqualByComparingTo(GROSS.subtract(icms.getLBR_TaxAmt()));
			assertThat(cbs).as("a CBS fecha com a base, que depende do ICMS (convergência)")
					.isEqualByComparingTo(cbs(ibscbs.getLBR_TaxBaseAmt().toPlainString(), ibscbs));
			assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).isFalse();
		}
	}

	// ------------------------------------------------------------ cópia para a fatura

	@Test
	void invoiceOf2027FromAnOrderOf2026SumsTheCBS() {
		MLBRDocLineDetailsTax orderDetails = orderLine(DATE_2026, false);
		assertThat(ibscbs(orderDetails).isLBR_CBS_IsTaxIncluded()).as("pré-condição: pedido de 2026").isTrue();

		MLBRDocLineDetailsTax invoiceDetails = invoiceDetails(orderDetails, DATE_2027);
		MLBRDocLineIBSCBS ibscbs = ibscbs(invoiceDetails);

		assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).as("na fatura de 2027 a CBS é somada ao preço").isFalse();
		assertThat(invoiceDetails.getNotIncludedTaxAmt()).isEqualByComparingTo(ibscbs.getLBR_CBS_TaxAmt());
	}

	@Test
	void invoiceOf2027FromAnIncludedPriceOrderOf2026IsRecalculated() {
		MLBRDocLineDetailsTax orderDetails = orderLine(DATE_2026, true);
		assertThat(icms(orderDetails).getLBR_TaxBaseAmt()).as("pré-condição: ICMS do pedido sobre o preço")
				.isEqualByComparingTo(GROSS);

		MLBRDocLineDetailsTax invoiceDetails = invoiceDetails(orderDetails, DATE_2027);
		TotalIBSCBS.Liquido net = invoiceDetails.getNetAmounts();

		assertThat(invoiceDetails.getIBSCBSTotalMode()).isEqualTo(TotalIBSCBS.Modo.EXTRAIDO);
		assertThat(icms(invoiceDetails).getLBR_TaxBaseAmt())
				.as("a fatura calcula a linha inteira de novo: o ICMS sai sobre o valor sem a CBS")
				.isEqualByComparingTo(net.getvProd());
		assertThat(net.getvProd().add(ibscbs(invoiceDetails).getLBR_CBS_TaxAmt())).isEqualByComparingTo(GROSS);
	}

	@Test
	void invoiceOfMarchFromAnOrderOfFebruary2027SumsTheCBS() {
		MLBRDocLineDetailsTax orderDetails = orderLine(DATE_FEB_2027, false);
		assertThat(ibscbs(orderDetails).isLBR_CBS_IsTaxIncluded()).as("pré-condição: pedido informativo").isTrue();

		MLBRDocLineDetailsTax invoiceDetails = invoiceDetails(orderDetails, DATE_2027);
		MLBRDocLineIBSCBS ibscbs = ibscbs(invoiceDetails);

		assertThat(ibscbs.isLBR_CBS_IsTaxIncluded()).as("mesmo ano, mas a fatura já é da cobrança").isFalse();
		assertThat(invoiceDetails.getNotIncludedTaxAmt()).isEqualByComparingTo(ibscbs.getLBR_CBS_TaxAmt());
	}

	@Test
	void invoiceOfJanuary2027FromAnOrderOf2026StaysInformative() {
		MLBRDocLineDetailsTax orderDetails = orderLine(DATE_2026, true);

		MLBRDocLineDetailsTax invoiceDetails = invoiceDetails(orderDetails, TimeUtil.getDay(2027, 1, 4));

		assertThat(ibscbs(invoiceDetails).getLBR_CBS_TaxRate()).as("alíquota da data da fatura")
				.isEqualByComparingTo("10.4");
		assertThat(invoiceDetails.getNotIncludedTaxAmt()).isEqualByComparingTo(Env.ZERO);
		assertThat(invoiceDetails.getIBSCBSInTotalAmt()).isEqualByComparingTo(Env.ZERO);
		assertThat(icms(invoiceDetails).getLBR_TaxBaseAmt()).as("ICMS sobre o preço").isEqualByComparingTo(GROSS);
	}

	// ------------------------------------------------------------ apoio

	/** Linha de pedido de revenda com CBS e ICMS 18% (CST 00), preço 1.000 */
	private MLBRDocLineDetailsTax orderLine(Timestamp date, boolean taxIncluded) {
		MLBRTax tax = new MLBRTax(Env.getCtx(), 0, getTrxName());
		tax.saveEx();

		MLBRTaxLine cbs = new MLBRTaxLine(Env.getCtx(), 0, getTrxName());
		cbs.setLBR_Tax_ID(tax.get_ID());
		cbs.setLBR_TaxName_ID(cbsName);
		cbs.setLBR_TaxRate(new BigDecimal("0.9"));
		cbs.setLBR_PostTax(true);
		cbs.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID, id(X_LBR_CST_IBSCBS.Table_Name, "000"));
		cbs.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID,
				id(X_LBR_ClassTrib_IBSCBS.Table_Name, "000001"));
		cbs.saveEx();

		int cst00 = new Query(Env.getCtx(), "LBR_TaxStatus", "Name='00' AND LBR_TaxName_ID=? AND AD_Client_ID=0",
				getTrxName()).setParameters(icmsName).firstIdOnly();
		assertThat(cst00).as("pré-condição: CST 00 do ICMSPROD").isPositive();

		MLBRTaxLine icms = new MLBRTaxLine(Env.getCtx(), 0, getTrxName());
		icms.setLBR_Tax_ID(tax.get_ID());
		icms.setLBR_TaxName_ID(icmsName);
		icms.setLBR_TaxRate(ICMS_RATE);
		icms.setLBR_PostTax(true);
		icms.setLBR_TaxStatus_ID(cst00);
		icms.saveEx();

		order = new MOrder(Env.getCtx(), 0, getTrxName());
		order.setBPartner(MBPartner.get(Env.getCtx(), DictionaryIDs.C_BPartner.JOE_BLOCK.id));
		order.setC_DocTypeTarget_ID(MOrder.DocSubTypeSO_Standard);
		order.setDeliveryRule(MOrder.DELIVERYRULE_CompleteOrder);
		order.setDocStatus(DocAction.STATUS_Drafted);
		order.setDocAction(DocAction.ACTION_Complete);
		order.setDateOrdered(date);
		order.setDatePromised(date);
		order.setIsTaxIncluded(taxIncluded);
		order.set_ValueOfColumn("LBR_TransactionType", "RES");
		order.saveEx();
		assertThat(order.isTaxIncluded()).as("pré-condição: lista com ou sem imposto").isEqualTo(taxIncluded);

		orderLine = new MOrderLine(order);
		orderLine.setProduct(MProduct.get(Env.getCtx(), DictionaryIDs.M_Product.ELM.id));
		orderLine.setQty(BigDecimal.TEN);
		orderLine.setPrice(new BigDecimal("100"));
		orderLine.setC_Tax_ID(parent.get_ID());
		orderLine.saveEx();

		MLBRDocLineDetailsTax details = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		details.setAD_Org_ID(orderLine.getAD_Org_ID());
		details.setC_OrderLine_ID(orderLine.get_ID());
		details.setLBR_Tax_ID(tax.get_ID());
		details.setLBR_GrossAmt(GROSS);
		details.setLBR_QtyTax(BigDecimal.TEN);
		details.saveEx();
		return details;
	}

	/** Detalhes da linha da fatura do pedido, copiados como o evento do LBR copia */
	private MLBRDocLineDetailsTax invoiceDetails(MLBRDocLineDetailsTax orderDetails, Timestamp dateInvoiced) {
		MInvoice invoice = new MInvoice(order, MDocType.getDocType(MDocType.DOCBASETYPE_ARInvoice), dateInvoiced);
		invoice.saveEx();

		MInvoiceLine invoiceLine = new MInvoiceLine(invoice);
		invoiceLine.setOrderLine(orderLine);
		invoiceLine.setQty(BigDecimal.TEN);
		invoiceLine.saveEx();

		MLBRDocLineDetailsTax invoiceDetails = new MLBRDocLineDetailsTax(Env.getCtx(), 0, getTrxName());
		invoiceDetails.setAD_Org_ID(invoiceLine.getAD_Org_ID());
		invoiceDetails.setC_InvoiceLine_ID(invoiceLine.get_ID());
		invoiceDetails.copyFrom(orderDetails);
		invoiceDetails.saveEx();
		return invoiceDetails;
	}

	/** SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS ligada, sem gravar no banco */
	private static MockedStatic<MSysConfig> icmsBaseWithIBSCBS() {
		MockedStatic<MSysConfig> sysConfig = mockStatic(MSysConfig.class, CALLS_REAL_METHODS);
		sysConfig.when(() -> MSysConfig.getBooleanValue(eq(MLBRDocLineDetails.SYSCONFIG_ICMS_BASE_INCLUDES_IBSCBS),
				anyBoolean(), anyInt(), anyInt())).thenReturn(true);
		return sysConfig;
	}

	/** CBS = base × alíquota da CBS gravada, arredondada a 2 casas */
	private static BigDecimal cbs(String base, MLBRDocLineIBSCBS ibscbs) {
		return new BigDecimal(base).multiply(ibscbs.getLBR_CBS_TaxRate()).divide(Env.ONEHUNDRED, 2,
				RoundingMode.HALF_EVEN);
	}

	private void mark(int C_Tax_ID, int LBR_TaxName_ID, String group) {
		MTax child = new MTax(Env.getCtx(), C_Tax_ID, getTrxName());
		assertThat(child.getParent_Tax_ID()).as("pré-condição: filho do GST/PST").isEqualTo(parent.get_ID());
		child.set_ValueOfColumn("LBR_TaxName_ID", LBR_TaxName_ID);
		child.set_ValueOfColumn("LBR_TaxGroup_ID", MLBRTax.getTaxGroupID(group));
		child.saveEx();
	}

	private MLBRDocLineIBSCBS ibscbs(MLBRDocLineDetails of) {
		MLBRDocLineIBSCBS[] lines = MLBRDocLineIBSCBS.getOfDetails(of);
		assertThat(lines).as("IBS/CBS da linha").hasSize(1);
		return lines[0];
	}

	private MLBRDocLineICMS icms(MLBRDocLineDetails of) {
		MLBRDocLineICMS[] lines = MLBRDocLineICMS.getOfDetails(of);
		assertThat(lines).as("ICMS da linha").hasSize(1);
		return lines[0];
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
