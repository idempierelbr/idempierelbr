package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * Descrição do item (xProd) na linha da Nota Fiscal com a SysConfig
 * LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED: o nome da categoria do produto, também quando a linha é
 * alterada, como na nota de uma remessa parcial, que regrava a linha com a quantidade entregue.
 * <p>
 * A nota é do GardenWorld, com o imposto resumo GST/PST ligado ao provider do LBR. O rollback
 * do teste desfaz tudo.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=NotaFiscalProductNameIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class NotaFiscalProductNameIT extends AbstractLBRTestCase {

	private static final Timestamp DOC_DATE = TimeUtil.getDay(2026, 6, 15);
	private static final int ELM = DictionaryIDs.M_Product.ELM.id;
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;
	private static final String LBR_TAX_PROVIDER_CLASS = "org.idempierelbr.tax.DefaultTaxProvider";

	private MockedStatic<MSysConfig> sysConfig;
	private String productName;
	private String categoryName;

	@BeforeEach
	void lbrTaxProvider() {
		int cfg = new Query(Env.getCtx(), "C_TaxProviderCfg", "TaxProviderClass=?", getTrxName())
				.setParameters(LBR_TAX_PROVIDER_CLASS).firstIdOnly();
		assertThat(cfg).as("pré-condição: configuração do provider do LBR").isPositive();
		MTaxProvider provider = new MTaxProvider(Env.getCtx(), 0, getTrxName());
		provider.setAD_Org_ID(0);
		provider.setName("LBR (teste)");
		provider.setC_TaxProviderCfg_ID(cfg);
		provider.saveEx();
		MTax tax = new MTax(Env.getCtx(), GST_PST, getTrxName());
		tax.setC_TaxProvider_ID(provider.get_ID());
		tax.saveEx();

		MProduct product = MProduct.get(Env.getCtx(), ELM);
		productName = product.getName();
		categoryName = product.getM_Product_Category().getName();
		assertThat(categoryName).as("pré-condição: categoria com nome diferente do produto").isNotEqualTo(productName);

		sysConfig = mockStatic(MSysConfig.class, CALLS_REAL_METHODS);
	}

	@AfterEach
	void closeSysConfig() {
		if (sysConfig != null)
			sysConfig.close();
	}

	private void simplified(boolean value) {
		sysConfig.when(() -> MSysConfig.getBooleanValue("LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED", false,
				Env.getAD_Client_ID(Env.getCtx()), GARDEN_WORLD_HQ_ORG)).thenReturn(value);
	}

	@Test
	void ownNotaFiscalUsesTheCategoryName() {
		simplified(true);
		MLBRNotaFiscalLine line = line(true);

		assertThat(xProd(line)).as("nota avulsa, ao criar a linha").isEqualTo(categoryName);
	}

	@Test
	void changingTheQuantityKeepsTheCategoryName() {
		simplified(true);
		MLBRNotaFiscalLine line = line(true);
		// Descrição copiada do pedido, como na nota gerada de uma remessa
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
		details.setProductName(categoryName);
		details.saveEx();

		line.setQty(new BigDecimal("4"));
		line.setLineNetAmt(new BigDecimal("400"));
		line.saveEx();

		assertThat(MLBRDocLineDetailsNfe.getOfPO(line).getLBR_QtyTax())
				.as("pré-condição: a alteração preencheu os detalhes de novo").isEqualByComparingTo("4");
		assertThat(xProd(line)).as("remessa parcial: mesma descrição do pedido").isEqualTo(categoryName);
	}

	@Test
	void withoutTheSysConfigTheProductNameIsUsed() {
		simplified(false);

		assertThat(xProd(line(true))).isEqualTo(productName);
	}

	@Test
	void thirdPartyNotaFiscalDoesNotUseTheCategoryName() {
		simplified(true);

		assertThat(xProd(line(false))).as("a descrição simplificada é da emissão própria").isEqualTo(productName);
	}

	private String xProd(MLBRNotaFiscalLine line) {
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
		assertThat(details).as("detalhes criados pelo LBR ao gravar a linha").isNotNull();
		return details.getProductName();
	}

	/** Linha de 10 × 100 de uma Nota Fiscal gravada */
	private MLBRNotaFiscalLine line(boolean issuedByOrg) {
		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nf.setDocumentNo("XPROD");
		nf.setLBR_IsDocIssuedByOrg(issuedByOrg);
		nf.setLBR_NFeModel(MLBRNotaFiscal.MODEL_NFE);
		nf.setDateDoc(DOC_DATE);
		nf.setDateAcct(DOC_DATE);
		nf.setC_BPartner_ID(DictionaryIDs.C_BPartner.JOE_BLOCK.id);
		nf.setC_BPartner_Location_ID(new Query(Env.getCtx(), "C_BPartner_Location", "C_BPartner_ID=?", getTrxName())
				.setParameters(nf.getC_BPartner_ID()).firstIdOnly());
		nf.setC_Region_ID(MOrgInfo.get(Env.getCtx(), GARDEN_WORLD_HQ_ORG, getTrxName()).getC_Location().getC_Region_ID());
		int city = new Query(Env.getCtx(), "C_City", "LBR_CityCode=? AND AD_Client_ID=0", getTrxName())
				.setParameters("3550308").firstIdOnly();
		assertThat(city).as("pré-condição: cidade no cadastro do LBR").isPositive();
		nf.setC_City_ID(city);
		nf.setLBR_NFE_DestinationType(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna);
		nf.setLBR_NFeIndFinal(MLBRNotaFiscal.LBR_NFEINDFINAL_No);
		nf.setLBR_NFeIndPres(MLBRNotaFiscal.LBR_NFEINDPRES_OperacaoPresencial);
		nf.setLBR_NFeNatOp("Venda");
		nf.setLBR_TransactionType("RES");
		nf.setIsTaxIncluded(true);
		nf.setProcessed(false);
		nf.saveEx();

		MLBRNotaFiscalLine line = new MLBRNotaFiscalLine(nf);
		line.setAD_Org_ID(nf.getAD_Org_ID());
		line.setLine(10);
		line.setM_Product_ID(ELM);
		line.setC_UOM_ID(DictionaryIDs.C_UOM.EACH.id);
		line.setQty(BigDecimal.TEN);
		line.setPriceActual(new BigDecimal("100"));
		line.setLineNetAmt(new BigDecimal("1000"));
		line.setC_Tax_ID(GST_PST);
		line.saveEx();
		return line;
	}
}
