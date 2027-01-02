package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MSequence;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.Tax;
import org.compiere.model.X_C_City;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessCall;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.CacheMgt;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.I_LBR_DocLine_IBSCBS;
import org.idempierelbr.base.model.MLBRDI;
import org.idempierelbr.base.model.MLBRDILine;
import org.idempierelbr.base.model.MLBRDILineTax;
import org.idempierelbr.base.model.MLBRDocLineCOFINS;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineImportTax;
import org.idempierelbr.base.model.MLBRDocLinePIS;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.base.model.MLBRTaxNfe;
import org.idempierelbr.base.model.X_LBR_CST_IBSCBS;
import org.idempierelbr.base.model.X_LBR_ClassTrib_IBSCBS;
import org.idempierelbr.base.model.X_LBR_TaxStatus;
import org.idempierelbr.nfe.beans.AdicoesDI;
import org.idempierelbr.nfe.beans.DeclaracaoDI;
import org.idempierelbr.nfe.process.ProcessFactory;
import org.idempierelbr.nfe.pucomex.DUIMPImportService;
import org.idempierelbr.nfe.pucomex.PUCOMEXClient;
import org.idempierelbr.nfe.test.DUIMPFixture.FakePortal;
import org.idempierelbr.nfe.util.AssinaturaDigital;
import org.idempierelbr.nfe.util.NFeLineUtil;
import org.idempierelbr.nfe.util.NFeUtil;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * Da DUIMP ao Pedido de Compra: gravação da declaração, geração da NF-e de importação com os
 * valores dela e pedido na moeda do exportador. O Portal Único é de mentira ({@link DUIMPFixture}).
 * <p>
 * O imposto resumo GST/PST do GardenWorld passa a usar o provider do LBR, com um filho por imposto,
 * e a Definição de Impostos é servida pelo teste. O rollback desfaz tudo.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Dtest=DUIMPNotaFiscalIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class DUIMPNotaFiscalIT extends AbstractLBRTestCase {

	private static final Timestamp DATE_DOC = TimeUtil.getDay(2026, 6, 15);
	private static final int ELM = DictionaryIDs.M_Product.ELM.id;
	private static final int OAK = DictionaryIDs.M_Product.OAK.id;
	private static final int GST_PST = DictionaryIDs.C_Tax.GST_PST.id;
	private static final int WOOD_INC = 50000;
	private static final int CHEMICAL_INC = 50003;
	private static final int PRICELIST_IMPORT_EUR = 200000;
	private static final int PRICELIST_PURCHASE_USD = 102;
	private static final int DOCTYPE_PURCHASE_ORDER = 126;

	/** Imposto do LBR, grupo de imposto, CST e alíquota da operação. Os do ICMS mudam por teste */
	private static final String[][] TAXES = {
			{ "ICMSPROD", MLBRTax.TAX_GROUP_ICMS_NAME, null, null },
			{ "IPI", MLBRTax.TAX_GROUP_IPI_NAME, "00", "99" },
			{ "PISPROD", MLBRTax.TAX_GROUP_PIS_NAME, "50", "99" },
			{ "COFINSPROD", MLBRTax.TAX_GROUP_COFINS_NAME, "50", "99" },
			{ "II", MLBRTax.TAX_GROUP_II_NAME, null, "99" },
			{ "CBS", MLBRTax.TAX_GROUP_CBS_NAME, null, "0.9" },
			{ "IBSUF", MLBRTax.TAX_GROUP_IBS_UF_NAME, null, "0.1" },
			{ "IBSMun", MLBRTax.TAX_GROUP_IBS_MUN_NAME, null, "0" } };

	private FakePortal portal;
	private String withoutTax = null;
	private String icmsCST = "00";
	private String icmsRate = "18";
	private int nfDocType;
	private MockedStatic<MSequence> sequence;
	private MockedStatic<MTax> taxCache;
	private MockedStatic<Tax> taxLookup;
	private MockedStatic<MLBRTaxNfe> taxDefinition;

	@BeforeEach
	void scenario() {
		sequence();
		organization();
		lbrTaxes();
		nfDocType = nfDocType();
		// Os produtos do GardenWorld não têm NCM
		setNCM(ELM, "01011010");
		setNCM(OAK, "01011010");
		portal = new FakePortal().on("/versoes", DUIMPFixture.versions())
				.on("/itens", DUIMPFixture.items(DUIMPFixture.item(1, "77", "OE1")))
				.on("/produto/11222333/77/", "{\"codigosInterno\":[\"" + MProduct.get(Env.getCtx(), ELM).getValue() + "\"]}")
				.on("/produto/11222333/88/", "{\"codigosInterno\":[{\"codigoInterno\":\""
						+ MProduct.get(Env.getCtx(), OAK).getValue() + "\"}]}")
				.on("/operador-estrangeiro/11222333/FR/OE1/", "{\"nome\":\"X\",\"codigoInterno\":\""
						+ partner(WOOD_INC).getValue() + "\"}")
				.on("/operador-estrangeiro/11222333/FR/OE2/", "{\"nome\":\"" + partner(CHEMICAL_INC).getName() + "\"}")
				// O endereço da versão é o começo dos outros: por isso vem por último
				.on("/" + DUIMPFixture.NUMBER + "/2", DUIMPFixture.header());
	}

	@AfterEach
	void closeMocks() {
		for (MockedStatic<?> mock : new MockedStatic<?>[] { sequence, taxCache, taxLookup, taxDefinition })
			if (mock != null)
				mock.close();
		CacheMgt.get().reset(MLocation.Table_Name);
		CacheMgt.get().reset(MOrgInfo.Table_Name);
	}

	// ------------------------------------------------------------ importação

	@Test
	void importSavesTheDeclarationWithTheLinkedRecords() {
		DUIMPImportService service = service();
		MLBRDI di = importDUIMP(service);

		assertThat(di.getLBR_DI_No()).isEqualTo(DUIMPFixture.NUMBER);
		assertThat(di.getLBR_DUIMPVersion()).isEqualTo("2");
		assertThat(di.getDateDoc()).isEqualTo(TimeUtil.getDay(2026, 6, 10));
		assertThat(di.getLBR_ClearanceDate()).isEqualTo(TimeUtil.getDay(2026, 6, 12));
		assertThat(di.getLBR_DI_MediationImpType()).isEqualTo(MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorContaPropria);
		assertThat(di.getLBR_BP_Importer_ID()).as("importador pelo CNPJ")
				.isEqualTo(DictionaryIDs.C_BPartner.SEED_FARM.id);

		assertThat(di.getLines()).hasSize(1);
		MLBRDILine line = di.getLines().get(0);
		assertThat(line.getM_Product_ID()).as("produto pelo código interno do Catálogo").isEqualTo(ELM);
		assertThat(line.getLBR_BP_Exporter_ID()).as("exportador pelo código interno").isEqualTo(WOOD_INC);
		assertThat(line.getLBR_BP_Manufacturer_ID()).as("exportador igual ao fabricante").isEqualTo(WOOD_INC);
		assertThat(line.getC_UOM_ID()).isEqualTo(DictionaryIDs.C_UOM.EACH.id);
		assertThat(line.getC_Currency().getISO_Code()).isEqualTo("EUR");
		assertThat(line.getLBR_NCM_ID()).as("NCM sem pontos na API").isPositive();
		assertThat(line.getPriceActual()).as("preço com as casas da DUIMP").isEqualByComparingTo("18.1234567");
		assertThat(line.getTaxes()).hasSize(7);
		assertThat(line.getTax(MLBRDILineTax.LBR_DI_TAXTYPE_CBS).getLBR_ClassTrib_IBSCBS_ID()).isPositive();
		assertThat(line.getICMSBaseSum()).as("VA + II + IPI + PIS + COFINS + Siscomex").isEqualByComparingTo("1537.47");
		assertThat(service.getWarnings()).as("nada a completar").isEmpty();
	}

	@Test
	void importAgainUpdatesTheItemsAndKeepsWhatTheUserFilled() {
		portal.on("/itens", DUIMPFixture.items(DUIMPFixture.item(1, "99", "OE9"), DUIMPFixture.item(2, "77", "OE1")));
		DUIMPImportService service = service();
		MLBRDI di = importDUIMP(service);
		assertThat(service.getWarnings()).as("produto e exportador desconhecidos viram aviso")
				.anyMatch(w -> w.contains("produto 99")).anyMatch(w -> w.contains("OE9"));
		MLBRDILine line = di.getLines().get(0);
		assertThat(line.getM_Product_ID()).isZero();
		line.setM_Product_ID(OAK);
		line.setLBR_BP_Exporter_ID(CHEMICAL_INC);
		line.saveEx();

		portal.on("/itens", DUIMPFixture.items(DUIMPFixture.item(1, "99", "OE9")));
		MLBRDI again = importDUIMP(service());

		assertThat(again.get_ID()).as("a mesma declaração").isEqualTo(di.get_ID());
		assertThat(again.getLines()).as("o item 2 saiu da DUIMP").hasSize(1);
		assertThat(again.getLines().get(0).get_ID()).isEqualTo(line.get_ID());
		assertThat(again.getLines().get(0).getM_Product_ID()).as("produto informado pelo usuário").isEqualTo(OAK);
		assertThat(again.getLines().get(0).getLBR_BP_Exporter_ID()).isEqualTo(CHEMICAL_INC);
		assertThat(again.getLines().get(0).getTaxes()).as("sem repetir tributo").hasSize(7);
	}

	@Test
	void importerOfAnotherCompanyIsRefused() {
		DB.executeUpdateEx("UPDATE C_BPartner SET LBR_CNPJ=? WHERE C_BPartner_ID=?",
				new Object[] { "11444777000161", DictionaryIDs.C_BPartner.SEED_FARM.id }, getTrxName());

		assertThatThrownBy(() -> importDUIMP(service())).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("Escolha a organização");
	}

	// ------------------------------------------------------------ Nota Fiscal

	@Test
	void notaFiscalHasTheAmountsOfTheDeclaration() {
		MLBRDI di = importDUIMP(service());
		MLBRNotaFiscal nf = generate(di).get(0);

		assertThat(nf.getDocStatus()).as("rascunho, para conferência").isEqualTo(DocAction.STATUS_Drafted);
		assertThat(nf.getLBR_NFE_OperationType()).isEqualTo(MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_In);
		assertThat(nf.getLBR_NFE_DestinationType()).isEqualTo(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoComExterior);
		assertThat(nf.getLBR_TransactionType()).isEqualTo("IMP");
		assertThat(nf.getC_BPartner_ID()).isEqualTo(WOOD_INC);
		assertThat(nf.getLBR_TaxPayerInfo()).contains(DUIMPFixture.NUMBER).contains("10/06/2026");
		assertThat(nf.getGrandTotal()).as("vProd + frete + seguro + II + IPI, como a SEFAZ soma o vNF")
				.isEqualByComparingTo("1391.94");

		MLBRNotaFiscalLine line = nf.getLines()[0];
		assertThat(line.getLineNetAmt()).as("vProd = valor no local de embarque").isEqualByComparingTo("1000.00");
		assertThat(line.getPriceActual()).isEqualByComparingTo("100");
		assertDeclarationTaxes(MLBRDocLineDetailsNfe.getOfPO(line));
	}

	@Test
	void recalculatingTheLineKeepsTheAmountsOfTheDeclaration() {
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);

		// Um desconto refaz todos os impostos da linha
		details.setDiscountAmt(new BigDecimal("1"));
		details.saveEx();

		assertDeclarationTaxes(MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]));
	}

	private void assertDeclarationTaxes(MLBRDocLineDetailsNfe details) {
		assertThat(details.getFreightAmt()).isEqualByComparingTo("100");
		assertThat(details.getInsuredAmount()).isEqualByComparingTo("10");

		MLBRDocLineImportTax ii = MLBRDocLineImportTax.getOfDetails(details)[0];
		assertThat(ii.getLBR_TaxBaseAmt()).isEqualByComparingTo("1110.00");
		assertThat(ii.getLBR_TaxAmt()).isEqualByComparingTo("155.40");
		assertThat(ii.getCustomsValue()).as("vDespAdu = Siscomex").isEqualByComparingTo("15.10");
		assertThat(ii.getLBR_IOFAmt()).isEqualByComparingTo("0");

		MLBRDocLineIPI ipi = MLBRDocLineIPI.getOfDetails(details)[0];
		assertThat(ipi.getLBR_TaxBaseAmt()).isEqualByComparingTo("1265.40");
		assertThat(ipi.getLBR_TaxRate()).as("alíquota da declaração, e não a da definição").isEqualByComparingTo("10");
		assertThat(ipi.getLBR_TaxAmt()).isEqualByComparingTo("126.54");
		assertThat(ipi.getLBR_IPI_RegardingCode()).as("enquadramento da tributação normal").isEqualTo(999);

		MLBRDocLinePIS pis = MLBRDocLinePIS.getOfDetails(details)[0];
		assertThat(pis.getLBR_TaxRate()).isEqualByComparingTo("2.1");
		assertThat(pis.getLBR_TaxAmt()).isEqualByComparingTo("23.31");
		assertThat(pis.isTaxIncluded()).as("o PIS não entra no vNF").isTrue();
		assertThat(MLBRDocLineCOFINS.getOfDetails(details)[0].getLBR_TaxAmt()).isEqualByComparingTo("107.12");

		MLBRDocLineICMS icms = MLBRDocLineICMS.getOfDetails(details)[0];
		assertThat(icms.getLBR_TaxBaseAmt()).as("(1.537,47) / (1 - 18%)").isEqualByComparingTo("1874.96");
		assertThat(icms.getLBR_TaxAmt()).isEqualByComparingTo("337.49");

		MLBRDocLineIBSCBS ibscbs = MLBRDocLineIBSCBS.getOfDetails(details)[0];
		assertThat(ibscbs.getLBR_TaxBaseAmt()).as("base do IBS/CBS da declaração").isEqualByComparingTo("1280.50");
		assertThat(ibscbs.getLBR_CBS_TaxAmt()).isEqualByComparingTo("11.52");
		assertThat(ibscbs.getLBR_IBS_UF_TaxAmt()).isEqualByComparingTo("1.28");
	}

	@Test
	void theXMLGroupComesFromTheDeclaration() {
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		List<DeclaracaoDI> declarations = new NFeLineUtil(nf.getLines()[0]).getDeclaracaoDI();

		assertThat(declarations).hasSize(1);
		DeclaracaoDI di = declarations.get(0);
		assertThat(di.getnDI()).isEqualTo(DUIMPFixture.NUMBER);
		assertThat(di.getdDI()).as("data de registro, e não a de criação").isEqualTo("2026-06-10");
		assertThat(di.getdDesemb()).isEqualTo("2026-06-12");
		assertThat(di.getUFDesemb()).isEqualTo("SP");
		assertThat(di.getTpViaTransp()).isEqualTo("1");
		assertThat(di.getvAFRMM()).as("obrigatório na via marítima, mesmo zerado").isEqualTo("0.00");
		assertThat(di.getTpIntermedio()).isEqualTo("1");
		assertThat(di.getCNPJ()).as("sem adquirente").isNull();
		assertThat(di.getcExportador()).isEqualTo(partner(WOOD_INC).getValue());
		assertThat(di.getAdi()).hasSize(1);
		AdicoesDI addition = di.getAdi().get(0);
		assertThat(addition.getnAdicao()).isEqualTo("1");
		assertThat(addition.getnSeqAdic()).isEqualTo("1");
		assertThat(addition.getcFabricante()).isEqualTo(partner(WOOD_INC).getValue());
	}

	/** O gerador valida o XML inteiro no XSD da NF-e; só a assinatura é de mentira */
	@Test
	void theWholeXMLIsValidInTheSchema() {
		brazilianIssuer();

		assertThat(xmlOf(generate(importDUIMP(service())).get(0)))
				.contains("<tpNF>0</tpNF><idDest>3</idDest>").contains("<CFOP>3102</CFOP>")
				.contains("<DI><nDI>" + DUIMPFixture.NUMBER + "</nDI><dDI>2026-06-10</dDI>")
				.contains("<II><vBC>1110.00</vBC><vDespAdu>15.10</vDespAdu><vII>155.40</vII><vIOF>0.00</vIOF></II>")
				.contains("<vFrete>100.00</vFrete><vSeg>10.00</vSeg>")
				.contains("<ICMSTot><vBC>1874.96</vBC><vICMS>337.49</vICMS>")
				.contains("<vII>155.40</vII><vIPI>126.54</vIPI>")
				.contains("<vPIS>23.31</vPIS><vCOFINS>107.12</vCOFINS><vOutro>0.00</vOutro>")
				.contains("<dest><idEstrangeiro></idEstrangeiro><xNome>")
				.contains("<vNF>1391.94</vNF>").contains("<tPag>90</tPag><vPag>0.00</vPag>");
	}

	/** ICMS todo diferido, informado com alíquota zero */
	@Test
	void theDeferredICMSIsValidInTheSchema() {
		icmsCST = "51";
		icmsRate = "0";
		brazilianIssuer();

		assertThat(xmlOf(generate(importDUIMP(service())).get(0)))
				.contains("<CST>51</CST>").contains("<vBC>1537.47</vBC><pICMS>0.00</pICMS><vICMS>0.00</vICMS></ICMS51>")
				.contains("<vNF>1391.94</vNF>");
	}

	/** No XSD, a declaração vem antes do número do pedido */
	@Test
	void thePurchaseOrderNumberIsValidWithTheDeclaration() {
		brazilianIssuer();
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(nf.getLines()[0]);
		details.setPOReference("PO-1");
		details.setLBR_POReferenceLine(1);
		details.saveEx();

		assertThat(xmlOf(nf)).contains("</DI><xPed>PO-1</xPed><nItemPed>1</nItemPed>");
	}

	/** Gera o XML como na preparação da nota. O gerador recusa o que não passa no XSD */
	private String xmlOf(MLBRNotaFiscal nf) {
		nf.setLBR_NFeTpEmis("1");
		nf.saveEx();
		// Os totais dos impostos são calculados ao preparar a nota
		assertThat(new NFeUtil(nf).calculateTaxTotal()).isTrue();

		StringBuilder xml = new StringBuilder();
		try (MockedStatic<AssinaturaDigital> signature = mockStatic(AssinaturaDigital.class, CALLS_REAL_METHODS)) {
			signature.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), any(MOrgInfo.class), any()))
					.thenAnswer(i -> xml.append(sign(i.getArgument(0).toString())));

			assertThat(new NFeUtil(nf).generateXML()).as("erro do gerador").isNull();
		}

		return xml.toString();
	}

	/** Emitente com endereço, IE (a do exemplo da SEFAZ SP) e tipo de documento de homologação */
	private void brazilianIssuer() {
		int C_City_ID = new Query(Env.getCtx(), "C_City", "LBR_CityCode='3548500' AND AD_Client_ID=0", getTrxName())
				.firstIdOnly();
		DB.executeUpdateEx("UPDATE C_Location SET Address1='Rua Teste', Address2='100', Address3='Centro', "
				+ "Postal='11010000', City='Santos', C_City_ID=?, C_Country_ID=139, "
				+ "C_Region_ID=(SELECT C_Region_ID FROM C_City WHERE C_City_ID=?) WHERE C_Location_ID=?",
				new Object[] { C_City_ID, C_City_ID,
						MOrgInfo.get(Env.getCtx(), GARDEN_WORLD_HQ_ORG, getTrxName()).getC_Location_ID() },
				getTrxName());
		DB.executeUpdateEx("UPDATE AD_OrgInfo SET LBR_CNAE='4619200' WHERE AD_Org_ID=?",
				new Object[] { GARDEN_WORLD_HQ_ORG }, getTrxName());
		DB.executeUpdateEx("UPDATE C_BPartner SET LBR_IE='110042490114' WHERE C_BPartner_ID=?",
				new Object[] { DictionaryIDs.C_BPartner.SEED_FARM.id }, getTrxName());
		DB.executeUpdateEx("UPDATE C_Location SET Address2='51', Address3='Centre' WHERE C_Location_ID IN "
				+ "(SELECT C_Location_ID FROM C_BPartner_Location WHERE C_BPartner_ID=?)", new Object[] { WOOD_INC },
				getTrxName());
		DB.executeUpdateEx("UPDATE C_DocType SET LBR_NFeEnv='2', LBR_DANFEFormat='1' WHERE C_DocType_ID=?",
				new Object[] { nfDocType }, getTrxName());
		// O core lê o endereço do parceiro e os dados da organização pelo cache
		CacheMgt.get().reset(MLocation.Table_Name);
		CacheMgt.get().reset(MOrgInfo.Table_Name);
	}

	/** Assinatura de mentira, só com a estrutura que o XSD exige */
	static String sign(String xml) {
		int id = xml.indexOf("Id=\"") + 4;
		String algorithm = "http://www.w3.org/2000/09/xmldsig#";
		String c14n = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";
		return xml.replace("</NFe>", "<Signature xmlns=\"" + algorithm + "\"><SignedInfo>"
				+ "<CanonicalizationMethod Algorithm=\"" + c14n + "\"/>"
				+ "<SignatureMethod Algorithm=\"" + algorithm + "rsa-sha1\"/>"
				+ "<Reference URI=\"#" + xml.substring(id, xml.indexOf('"', id)) + "\"><Transforms>"
				+ "<Transform Algorithm=\"" + algorithm + "enveloped-signature\"/>"
				+ "<Transform Algorithm=\"" + c14n + "\"/></Transforms>"
				+ "<DigestMethod Algorithm=\"" + algorithm + "sha1\"/>"
				+ "<DigestValue>AAAAAAAAAAAAAAAAAAAAAAAAAAA=</DigestValue></Reference></SignedInfo>"
				+ "<SignatureValue>AAAA</SignatureValue><KeyInfo><X509Data><X509Certificate>AAAA</X509Certificate>"
				+ "</X509Data></KeyInfo></Signature></NFe>");
	}

	@Test
	void oneNotaFiscalPerExporter() {
		portal.on("/itens", DUIMPFixture.items(DUIMPFixture.item(1, "77", "OE1"), DUIMPFixture.item(2, "88", "OE2"),
				DUIMPFixture.item(3, "88", "OE1")));
		List<MLBRNotaFiscal> nfs = generate(importDUIMP(service()));

		assertThat(nfs.stream().map(MLBRNotaFiscal::getC_BPartner_ID).toList())
				.containsExactlyInAnyOrder(WOOD_INC, CHEMICAL_INC);
		MLBRNotaFiscal wood = nfs.stream().filter(nf -> nf.getC_BPartner_ID() == WOOD_INC).findFirst().get();
		assertThat(Stream.of(wood.getLines()).map(MLBRNotaFiscalLine::getLine).toList()).containsExactly(1, 3);
		assertThat(wood.getGrandTotal()).as("total das duas linhas").isEqualByComparingTo("2783.88");
	}

	@Test
	void anItemGoesToASingleNotaFiscal() {
		MLBRDI di = importDUIMP(service());
		generate(di);

		assertThat(generateWithError(di)).contains("já estão em Nota Fiscal");
		assertThatThrownBy(() -> importDUIMP(service())).as("a declaração da nota não muda")
				.isInstanceOf(AdempiereException.class).hasMessageContaining("já gerou a Nota Fiscal");
	}

	@Test
	void whatIsMissingIsListedAtOnce() {
		portal.on("/" + DUIMPFixture.NUMBER + "/2", DUIMPFixture.header("REGISTRADA_AGUARDANDO_CANAL", null))
				.on("/itens", DUIMPFixture.items(DUIMPFixture.item(1, "99", "OE9")));
		MLBRDI di = importDUIMP(service());

		assertThat(generateWithError(di)).contains("Data de Desembaraço").contains("item 1: falta Produto, Exportador");
		assertThat(notasFiscais(di)).isEmpty();
	}

	@Test
	void theNCMOfTheProductHasToBeTheDeclaredOne() {
		setNCM(ELM, "02011000");
		assertThat(generateWithError(importDUIMP(service()))).contains("é 02011000, e o da declaração, 01011010");

		setNCM(ELM, null);
		assertThat(generateWithError(importDUIMP(service()))).contains("está sem NCM (na declaração, 01011010)");
	}

	@Test
	void aTaxOfTheDeclarationThatIsNotInTheDefinitionIsReported() {
		withoutTax = "IPI";
		MLBRDI di = importDUIMP(service());

		assertThat(generateWithError(di)).contains("Definição de Impostos").contains("item 1: IPI é 126.54");
	}

	// ------------------------------------------------------------ SPED

	/** O bundle do SPED não exporta pacotes: as classes dele são chamadas por reflexão */
	@Test
	void theSPEDFindsTheNumberOfTheDUIMP() throws ReflectiveOperationException {
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		// A visão só traz nota completada
		DB.executeUpdateEx("UPDATE LBR_NotaFiscal SET DocStatus='CO' WHERE LBR_NotaFiscal_ID=?",
				new Object[] { nf.get_ID() }, getTrxName());
		PO fact = new Query(Env.getCtx(), "LBR_FactFiscal", "LBR_NotaFiscal_ID=?", getTrxName())
				.setParameters(nf.get_ID()).first();

		assertThat(fact.getClass().getMethod("getLBR_DI_No").invoke(fact)).as("registro C120, NUM_DOC_IMP")
				.isEqualTo(DUIMPFixture.NUMBER);

		Method code = fact.getClass().getClassLoader().loadClass("org.idempierelbr.sped.icmsipi.util.EFDUtil")
				.getMethod("getCOD_DOC_IMP", String.class, Timestamp.class);
		assertThat(code.invoke(null, DUIMPFixture.NUMBER, TimeUtil.getDay(2026, 12, 31)))
				.as("sem código próprio até o leiaute 020").isEqualTo("0");
		assertThat(code.invoke(null, DUIMPFixture.NUMBER, TimeUtil.getDay(2027, 1, 1)))
				.as("DUIMP no leiaute 021").isEqualTo("2");
		assertThat(code.invoke(null, "2600000015", TimeUtil.getDay(2027, 1, 1))).as("DI").isEqualTo("0");
	}

	// ------------------------------------------------------------ Pedido de Compra

	@Test
	void purchaseOrderHasTheNegotiatedPriceWithoutTaxes() {
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		nf.setDocStatus(DocAction.STATUS_Completed);
		nf.saveEx();

		ProcessInfo pi = run("org.idempierelbr.nfe.process.NotaFiscalCreatePO", MLBRNotaFiscal.Table_ID, nf.get_ID(),
				orderParameters(PRICELIST_IMPORT_EUR));
		assertThat(pi.isError()).as(pi.getSummary()).isFalse();

		nf.load(getTrxName());
		MOrder order = new MOrder(Env.getCtx(), nf.getC_Order_ID(), getTrxName());
		assertThat(order.getC_Currency().getISO_Code()).isEqualTo("EUR");
		MOrderLine line = order.getLines(true, null)[0];
		assertThat(line.getPriceActual()).as("preço negociado, e não o da nota em reais")
				.isEqualByComparingTo("18.1234567");
		assertThat(line.getPriceEntered()).isEqualByComparingTo("18.1234567");
		assertThat(line.getLineNetAmt()).isEqualByComparingTo("181.23");
		assertThat(order.getGrandTotal()).as("o exportador não cobra os tributos da importação")
				.isEqualByComparingTo("181.23");
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
		assertThat(MLBRDocLineImportTax.getOfDetails(details)).isEmpty();
		assertThat(MLBRDocLineIPI.getOfDetails(details)).isEmpty();
	}

	@Test
	void purchaseOrderInAnotherCurrencyIsRefused() {
		MLBRNotaFiscal nf = generate(importDUIMP(service())).get(0);
		nf.setDocStatus(DocAction.STATUS_Completed);
		nf.saveEx();

		ProcessInfo pi = run("org.idempierelbr.nfe.process.NotaFiscalCreatePO", MLBRNotaFiscal.Table_ID, nf.get_ID(),
				orderParameters(PRICELIST_PURCHASE_USD));
		assertThat(pi.isError()).isTrue();
		assertThat(pi.getSummary()).contains("EUR").contains("USD").contains("Lista de Preços");
	}

	private ProcessInfoParameter[] orderParameters(int M_PriceList_ID) {
		return new ProcessInfoParameter[] { parameter("C_DocType_ID", DOCTYPE_PURCHASE_ORDER),
				parameter("M_Warehouse_ID", DictionaryIDs.M_Warehouse.HQ.id), parameter("M_PriceList_ID", M_PriceList_ID),
				parameter("SalesRep_ID", DictionaryIDs.AD_User.GARDEN_ADMIN.id),
				parameter("C_PaymentTerm_ID", DictionaryIDs.C_PaymentTerm.IMMEDIATE.id) };
	}

	// ------------------------------------------------------------ apoio

	private DUIMPImportService service() {
		PUCOMEXClient client = new PUCOMEXClient(UUID.randomUUID().toString(), "https://portal", "id", "segredo", portal,
				Clock.systemUTC());
		return new DUIMPImportService(Env.getCtx(), client, getTrxName());
	}

	private MLBRDI importDUIMP(DUIMPImportService service) {
		int C_City_ID = new Query(Env.getCtx(), "C_City", "LBR_CityCode='3548500' AND AD_Client_ID=0", getTrxName())
				.firstIdOnly();
		int C_Region_ID = new X_C_City(Env.getCtx(), C_City_ID, getTrxName()).getC_Region_ID();
		return service.save(service.fetch(DUIMPFixture.NUMBER), GARDEN_WORLD_HQ_ORG, C_Region_ID, C_City_ID,
				MLBRDI.LBR_DI_TRANSPTYPE_Maritima);
	}

	private List<MLBRNotaFiscal> generate(MLBRDI di) {
		ProcessInfo pi = runGenerate(di);
		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		return notasFiscais(di);
	}

	private String generateWithError(MLBRDI di) {
		ProcessInfo pi = runGenerate(di);
		assertThat(pi.isError()).as("o processo deveria parar: " + pi.getSummary()).isTrue();
		return pi.getSummary();
	}

	private ProcessInfo runGenerate(MLBRDI di) {
		return run("org.idempierelbr.nfe.process.GenerateNFFromDI", MLBRDI.Table_ID, di.get_ID(),
				parameter("C_DocType_ID", nfDocType), parameter("DateDoc", DATE_DOC));
	}

	private ProcessInfo run(String className, int AD_Table_ID, int Record_ID, ProcessInfoParameter... parameters) {
		ProcessCall process = new ProcessFactory().newProcessInstance(className);
		assertThat(process).as("processo registrado na ProcessFactory").isNotNull();
		ProcessInfo pi = new ProcessInfo("Teste", 0, AD_Table_ID, Record_ID);
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		pi.setParameter(parameters);
		process.startProcess(Env.getCtx(), pi, Trx.get(getTrxName(), false));
		return pi;
	}

	private static ProcessInfoParameter parameter(String name, Object value) {
		return new ProcessInfoParameter(name, value instanceof Integer ? new BigDecimal((Integer) value) : value, null,
				null, null);
	}

	private List<MLBRNotaFiscal> notasFiscais(MLBRDI di) {
		return new Query(Env.getCtx(), MLBRNotaFiscal.Table_Name, "LBR_NotaFiscal_ID IN (SELECT nfl.LBR_NotaFiscal_ID "
				+ "FROM LBR_NotaFiscalLine nfl INNER JOIN LBR_DI_Line dil ON (dil.LBR_DI_Line_ID=nfl.LBR_DI_Line_ID) "
				+ "WHERE dil.LBR_DI_ID=?)", getTrxName())
			.setParameters(di.get_ID()).setOrderBy("LBR_NotaFiscal_ID").list();
	}

	private MBPartner partner(int C_BPartner_ID) {
		return new MBPartner(Env.getCtx(), C_BPartner_ID, getTrxName());
	}

	/**
	 * A tabela LBR_DI veio do seed sem a sequência de IDs. Quem a cria é o processo Sequence Check, na
	 * pós-migração; para não depender dele, o teste serve o ID.
	 */
	private void sequence() {
		if (DB.getSQLValueEx(getTrxName(), "SELECT COUNT(*) FROM AD_Sequence WHERE Name=? AND IsTableID='Y'",
				MLBRDI.Table_Name) > 0)
			return;
		AtomicInteger next = new AtomicInteger(
				1 + DB.getSQLValueEx(getTrxName(), "SELECT COALESCE(MAX(LBR_DI_ID),1000000) FROM LBR_DI"));
		sequence = mockStatic(MSequence.class, CALLS_REAL_METHODS);
		sequence.when(() -> MSequence.getNextID(anyInt(), eq(MLBRDI.Table_Name), any()))
				.thenAnswer(i -> next.getAndIncrement());
	}

	/** Empresa da organização com o CNPJ do importador, e a cidade dela no cadastro */
	private void organization() {
		DB.executeUpdateEx("UPDATE C_BPartner SET AD_OrgBP_ID=?, LBR_CNPJ=? WHERE C_BPartner_ID=?",
				new Object[] { GARDEN_WORLD_HQ_ORG, DUIMPFixture.IMPORTER, DictionaryIDs.C_BPartner.SEED_FARM.id },
				getTrxName());

		MLocation location = new MLocation(Env.getCtx(),
				MOrgInfo.get(Env.getCtx(), GARDEN_WORLD_HQ_ORG, getTrxName()).getC_Location_ID(), getTrxName());
		X_C_City city = new X_C_City(Env.getCtx(), 0, getTrxName());
		city.setAD_Org_ID(0);
		city.setName(location.getCity());
		city.setC_Country_ID(location.getC_Country_ID());
		city.setC_Region_ID(location.getC_Region_ID());
		city.saveEx();
	}

	private void setNCM(int M_Product_ID, String value) {
		DB.executeUpdateEx("UPDATE M_Product SET LBR_NCM_ID=(SELECT MAX(LBR_NCM_ID) FROM LBR_NCM "
				+ "WHERE AD_Client_ID=0 AND REPLACE(Value, '.', '')=?) WHERE M_Product_ID=?",
				new Object[] { value != null ? value : "", M_Product_ID }, getTrxName());
	}

	private int nfDocType() {
		MDocType docType = new MDocType(Env.getCtx(), 0, getTrxName());
		docType.setAD_Org_ID(0);
		docType.setName("NF-e de Importação (teste)");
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

	private void lbrTaxes() {
		int cfg = new Query(Env.getCtx(), "C_TaxProviderCfg", "TaxProviderClass=?", getTrxName())
				.setParameters("org.idempierelbr.tax.DefaultTaxProvider").firstIdOnly();
		assertThat(cfg).as("pré-condição: configuração do provider do LBR").isPositive();
		MTaxProvider provider = new MTaxProvider(Env.getCtx(), 0, getTrxName());
		provider.setAD_Org_ID(0);
		provider.setName("LBR (teste)");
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
			child.setName(tax[0] + " (teste)");
			child.setC_TaxCategory_ID(parent.getC_TaxCategory_ID());
			child.setParent_Tax_ID(GST_PST);
			child.setRate(Env.ZERO);
			child.setValidFrom(parent.getValidFrom());
			child.set_ValueOfColumn("LBR_TaxName_ID", taxName(tax[0]));
			child.set_ValueOfColumn("LBR_TaxGroup_ID", MLBRTax.getTaxGroupID(tax[1]));
			child.saveEx();
		}

		// O core lê o C_Tax pelo cache, fora da transação do teste
		String trxName = getTrxName();
		taxCache = mockStatic(MTax.class, CALLS_REAL_METHODS);
		taxCache.when(() -> MTax.get(any(Properties.class), anyInt()))
				.thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(1), trxName));
		taxCache.when(() -> MTax.get(anyInt())).thenAnswer(i -> new MTax(Env.getCtx(), (Integer) i.getArgument(0), trxName));
		taxLookup = mockStatic(Tax.class, inv -> inv.getMethod().getName().equals("getProduct") ? GST_PST
				: inv.callRealMethod());

		// A Definição de Impostos é pesquisada fora da transação do teste
		int cfop = new Query(Env.getCtx(), "LBR_CFOP", "Value='3.102' AND AD_Client_ID=0", getTrxName()).firstIdOnly();
		assertThat(cfop).as("pré-condição: CFOP 3.102").isPositive();
		taxDefinition = mockStatic(MLBRTaxNfe.class, CALLS_REAL_METHODS);
		taxDefinition.when(() -> MLBRTaxNfe.getTaxes(any(Properties.class), any(MLBRNotaFiscalLine.class), any()))
				.thenAnswer(i -> new Object[] { definition(), 0, cfop, "" });
	}

	/** Impostos da operação, com alíquotas de propósito diferentes das da DUIMP (99%) */
	private Map<Integer, MLBRTaxLine> definition() {
		Map<Integer, MLBRTaxLine> taxes = new HashMap<Integer, MLBRTaxLine>();
		for (String[] tax : TAXES) {
			if (tax[0].equals(withoutTax))
				continue;
			int LBR_TaxName_ID = taxName(tax[0]);
			MLBRTaxLine line = new MLBRTaxLine(Env.getCtx(), 0, getTrxName());
			line.setLBR_TaxName_ID(LBR_TaxName_ID);
			boolean isICMS = tax[1].equals(MLBRTax.TAX_GROUP_ICMS_NAME);
			String CST = isICMS ? icmsCST : tax[2];
			line.setLBR_TaxRate(new BigDecimal(isICMS ? icmsRate : tax[3]));
			line.setLBR_PostTax(true);
			if (CST != null)
				line.setLBR_TaxStatus_ID(taxStatus(LBR_TaxName_ID, CST));
			if (tax[1].equals(MLBRTax.TAX_GROUP_CBS_NAME) || tax[1].startsWith("IBS")) {
				line.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID,
						id(X_LBR_CST_IBSCBS.Table_Name, "000"));
				line.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID,
						id(X_LBR_ClassTrib_IBSCBS.Table_Name, "000001"));
			}
			taxes.put(LBR_TaxName_ID, line);
		}
		return taxes;
	}

	/** CST do imposto; se o seed não tiver a de entrada, cria na transação */
	private int taxStatus(int LBR_TaxName_ID, String name) {
		int id = new Query(Env.getCtx(), "LBR_TaxStatus", "Name=? AND LBR_TaxName_ID=? AND AD_Client_ID=0", getTrxName())
				.setParameters(name, LBR_TaxName_ID).firstId();
		if (id > 0)
			return id;

		// O seed só tem as CST de IPI de saída: as de entrada são cadastradas pela empresa
		X_LBR_TaxStatus status = new X_LBR_TaxStatus(Env.getCtx(), 0, getTrxName());
		status.setAD_Org_ID(0);
		status.setLBR_TaxName_ID(LBR_TaxName_ID);
		status.setName(name);
		status.setDescription("CST " + name);
		status.setValidFrom(TimeUtil.getDay(2020, 1, 1));
		status.saveEx();
		return status.get_ID();
	}

	private int taxName(String name) {
		int id = new Query(Env.getCtx(), MLBRTaxName.Table_Name, "Name=?", getTrxName()).setParameters(name)
				.firstIdOnly();
		assertThat(id).as("pré-condição: imposto %s do LBR no banco", name).isPositive();
		return id;
	}

	private int id(String tableName, String value) {
		return new Query(Env.getCtx(), tableName, "Value=? AND AD_Client_ID=0", getTrxName()).setParameters(value)
				.firstIdOnly();
	}
}
