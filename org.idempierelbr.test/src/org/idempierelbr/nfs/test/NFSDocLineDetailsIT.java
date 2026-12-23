package org.idempierelbr.nfs.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MDocType;
import org.compiere.model.MTable;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsNFS;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Impostos da NFS-e recalculados ao gravar os detalhes, seja qual for a classe do registro:
 * quem define o documento é o LBR_NFS_ID, e a classe que o iDempiere escolhe para a tabela
 * (a da janela) depende da ordem de nome das subclasses.
 * <p>
 * A NFS-e é do GardenWorld, com o imposto resumo GST/PST ligado ao provider do LBR e uma
 * transação de impostos de 18% (PST faz o papel do imposto). O rollback do teste desfaz tudo.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=NFSDocLineDetailsIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class NFSDocLineDetailsIT extends AbstractLBRTestCase {

	private static final Timestamp DOC_DATE = TimeUtil.getDay(2026, 6, 15);
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;
	private static final int PST = DictionaryIDs.C_Tax.PST.id;
	private static final String LBR_TAX_PROVIDER_CLASS = "org.idempierelbr.tax.DefaultTaxProvider";

	private MLBRNFS nfs;
	private MLBRTax tax;

	@BeforeEach
	void nfsWithLBRTaxes() {
		int cfg = new Query(Env.getCtx(), "C_TaxProviderCfg", "TaxProviderClass=?", getTrxName())
				.setParameters(LBR_TAX_PROVIDER_CLASS).firstIdOnly();
		assertThat(cfg).as("pré-condição: configuração do provider do LBR").isPositive();
		MTaxProvider provider = new MTaxProvider(Env.getCtx(), 0, getTrxName());
		provider.setAD_Org_ID(0);
		provider.setName("LBR (teste)");
		provider.setC_TaxProviderCfg_ID(cfg);
		provider.saveEx();

		MTax parent = new MTax(Env.getCtx(), GST_PST, getTrxName());
		parent.setC_TaxProvider_ID(provider.get_ID());
		parent.saveEx();

		int icmsName = new Query(Env.getCtx(), MLBRTaxName.Table_Name, "Name=?", getTrxName())
				.setParameters("ICMSPROD").firstIdOnly();
		assertThat(icmsName).as("pré-condição: imposto ICMSPROD do LBR no banco").isPositive();
		MTax child = new MTax(Env.getCtx(), PST, getTrxName());
		child.set_ValueOfColumn("LBR_TaxName_ID", icmsName);
		child.set_ValueOfColumn("LBR_TaxGroup_ID", MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME));
		child.saveEx();

		tax = new MLBRTax(Env.getCtx(), 0, getTrxName());
		tax.saveEx();
		MLBRTaxLine tl = new MLBRTaxLine(Env.getCtx(), 0, getTrxName());
		tl.setLBR_Tax_ID(tax.get_ID());
		tl.setLBR_TaxName_ID(icmsName);
		tl.setLBR_TaxRate(new BigDecimal("18"));
		tl.setLBR_PostTax(true);
		tl.setLBR_TaxStatus_ID(new Query(Env.getCtx(), "LBR_TaxStatus",
				"Name='00' AND LBR_TaxName_ID=? AND AD_Client_ID=0", getTrxName()).setParameters(icmsName).firstIdOnly());
		tl.saveEx();

		nfs = new MLBRNFS(Env.getCtx(), 0, getTrxName());
		nfs.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nfs.setC_DocTypeTarget_ID(MDocType.getDocType(MDocType.DOCBASETYPE_ARInvoice));
		nfs.setC_BPartner_ID(DictionaryIDs.C_BPartner.JOE_BLOCK.id);
		nfs.setC_BPartner_Location_ID(new Query(Env.getCtx(), "C_BPartner_Location", "C_BPartner_ID=?", getTrxName())
				.setParameters(nfs.getC_BPartner_ID()).firstIdOnly());
		nfs.setM_PriceList_ID(DictionaryIDs.M_PriceList.STANDARD.id);
		nfs.setC_PaymentTerm_ID(DictionaryIDs.C_PaymentTerm.IMMEDIATE.id);
		nfs.setDateDoc(DOC_DATE);
		nfs.setDescription("Serviço de teste");
		nfs.setM_Product_ID(DictionaryIDs.M_Product.ELM.id);
		nfs.setC_UOM_ID(DictionaryIDs.C_UOM.EACH.id);
		nfs.setQty(BigDecimal.TEN);
		nfs.setPrice(new BigDecimal("100"));
		nfs.setC_Tax_ID(GST_PST);
		nfs.setLBR_TransactionType(MLBRNFS.LBR_TRANSACTIONTYPE_EndUser);
		nfs.saveEx();

		assertThat(MLBRDocLineDetailsNFS.getOfPO(nfs)).as("detalhes criados pelo LBR ao gravar a NFS-e").isNotNull();
	}

	@Test
	void savedWithTheNFSClass() {
		assertRecalculated(MLBRDocLineDetailsNFS.getOfPO(nfs));
	}

	@Test
	void savedWithTheClassOfTheWindow() {
		PO details = MTable.get(Env.getCtx(), MLBRDocLineDetails.Table_Name)
				.getPO(MLBRDocLineDetailsNFS.getOfPO(nfs).get_ID(), getTrxName());
		assertRecalculated((MLBRDocLineDetails) details);
	}

	@Test
	void savedWithAnotherClassOfTheTable() {
		assertRecalculated(MLBRDocLineDetailsTax.getOfPO(nfs));
	}

	private void assertRecalculated(MLBRDocLineDetails details) {
		assertThat(MLBRDocLineICMS.getOfDetails(details)).as("pré-condição: sem impostos ainda").isEmpty();

		details.setLBR_Tax_ID(tax.get_ID());
		details.saveEx();

		MLBRDocLineICMS[] icms = MLBRDocLineICMS.getOfDetails(details);
		assertThat(icms).as("a troca da transação de impostos calcula a NFS-e").hasSize(1);
		assertThat(icms[0].getLBR_TaxBaseAmt()).isEqualByComparingTo("1000");
		assertThat(icms[0].getLBR_TaxAmt()).isEqualByComparingTo("180");
	}
}
