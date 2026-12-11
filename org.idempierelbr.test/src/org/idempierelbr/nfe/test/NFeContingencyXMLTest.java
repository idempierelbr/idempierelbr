package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.base.model.MLBRNotaFiscalEvent;
import org.idempierelbr.nfe.beans.DetEventoEPEC;
import org.idempierelbr.nfe.beans.EnvEvento;
import org.idempierelbr.nfe.beans.Evento;
import org.idempierelbr.nfe.beans.InfEvento;
import org.idempierelbr.nfe.util.NFeContingencyDanfe;
import org.idempierelbr.nfe.util.NFeEventUtil;
import org.idempierelbr.nfe.util.NFeUtil;
import org.junit.jupiter.api.Test;

/**
 * Contingência da NF-e/NFC-e a partir do XML: DANFE antes da autorização, detalhe
 * do EPEC e QR Code da NFC-e off-line. Sem banco, sem rede.
 *
 * <p>Os dados são fictícios: CNPJ, CPF e IE de exemplo, chave montada para o teste.
 */
class NFeContingencyXMLTest {

	/** NF-e fictícia: SP para PR, tpEmis informado, R$ 1.234,56 com ICMS e sem ST */
	private static String nfe(String mod, String tpEmis, String dest) {
		return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<NFe xmlns=\"http://www.portalfiscal.inf.br/nfe\">"
				+ "<infNFe Id=\"NFe35261211222333000181550010000001235123456783\" versao=\"4.00\">"
				+ "<ide><cUF>35</cUF><cNF>12345678</cNF><natOp>Venda</natOp><mod>" + mod + "</mod><serie>1</serie>"
				+ "<nNF>123</nNF><dhEmi>2026-12-07T09:30:00-03:00</dhEmi><tpNF>1</tpNF><idDest>2</idDest>"
				+ "<cMunFG>3550308</cMunFG><tpImp>1</tpImp><tpEmis>" + tpEmis + "</tpEmis><cDV>3</cDV>"
				+ "<tpAmb>2</tpAmb><finNFe>1</finNFe><indFinal>0</indFinal><indPres>1</indPres><procEmi>0</procEmi>"
				+ "<verProc>iDempiereLBR 13.0.0.qualifier</verProc>"
				+ "<dhCont>2026-12-07T08:00:00-03:00</dhCont><xJust>SEFAZ autorizadora fora do ar &amp; sem previsao</xJust>"
				+ "</ide>"
				+ "<emit><CNPJ>11222333000181</CNPJ><xNome>Emitente de Teste</xNome><IE>111111111111</IE><CRT>3</CRT></emit>"
				+ dest
				+ "<total><ICMSTot><vBC>1234.56</vBC><vICMS>148.15</vICMS><vICMSDeson>0.00</vICMSDeson>"
				+ "<vBCST>0.00</vBCST><vST>0.00</vST><vProd>1234.56</vProd><vNF>1234.56</vNF></ICMSTot></total>"
				+ "</infNFe></NFe>";
	}

	private static final String DEST_PR = "<dest><CPF>12345678909</CPF><xNome>Destinatario de Teste</xNome>"
			+ "<enderDest><xLgr>Rua A</xLgr><nro>1</nro><xBairro>Centro</xBairro><cMun>4106902</cMun>"
			+ "<xMun>Curitiba</xMun><UF>PR</UF></enderDest><indIEDest>9</indIEDest></dest>";

	private static final String DEST_EXTERIOR = "<dest><idEstrangeiro>A123</idEstrangeiro><xNome>Foreign Buyer</xNome>"
			+ "<enderDest><xLgr>Street</xLgr><nro>1</nro><xBairro>Downtown</xBairro><cMun>9999999</cMun>"
			+ "<xMun>EXTERIOR</xMun><UF>EX</UF><cPais>2496</cPais></enderDest><indIEDest>9</indIEDest></dest>";

	@Test
	void fsdaDadosNFeUseTheRecipient() throws Exception {
		// cUF do destinatário (41), tpEmis 5, CPF, R$ 1.234,56, com ICMS, sem ST, dia 07
		assertThat(NFeContingencyDanfe.getDadosNFe(nfe("55", "5", DEST_PR)))
				.isEqualTo("415000123456789090000000012345612077");
	}

	@Test
	void fsdaDadosNFeForeignRecipient() throws Exception {
		assertThat(NFeContingencyDanfe.getDadosNFe(nfe("55", "5", DEST_EXTERIOR)))
				.startsWith("995" + "0".repeat(14) + "00000000123456");
	}

	@Test
	void noticeByIssueType() throws Exception {
		assertThat(NFeContingencyDanfe.getNotice(nfe("55", "5", DEST_PR)))
				.contains(NFeContingencyDanfe.NOTICE_FSDA)
				.contains("Entrada em contingência: 07/12/2026 08:00:00")
				.contains("SEFAZ autorizadora fora do ar &amp; sem previsao");

		assertThat(NFeContingencyDanfe.getNotice(nfe("55", "4", DEST_PR))).contains(NFeContingencyDanfe.NOTICE_EPEC);
		assertThat(NFeContingencyDanfe.getNotice(nfe("55", "6", DEST_PR))).as("SVC imprime como normal").isNull();
	}

	@Test
	void wrapInNfeProcDropsTheDeclaration() {
		String wrapped = NFeContingencyDanfe.wrapInNfeProc(nfe("55", "5", DEST_PR));

		assertThat(wrapped).startsWith("<nfeProc xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"4.00\"><NFe ")
				.endsWith("</NFe></nfeProc>")
				.doesNotContain("<?xml");
	}

	@Test
	void epecProtocolFromTheDistributionXML() {
		String procEvento = "<procEventoNFe xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"1.00\">"
				+ "<evento versao=\"1.00\"><infEvento><nSeqEvento>1</nSeqEvento></infEvento></evento>"
				+ "<retEvento versao=\"1.00\"><infEvento><cStat>136</cStat><xMotivo>Evento registrado</xMotivo>"
				+ "<dhRegEvento>2026-12-07T09:31:02-03:00</dhRegEvento><nProt>891260000000001</nProt>"
				+ "</infEvento></retEvento></procEventoNFe>";

		assertThat(NFeContingencyDanfe.getEPECProtocol(procEvento)).isEqualTo("891260000000001 - 07/12/2026 09:31:02");
		assertThat(NFeContingencyDanfe.getEPECProtocol(null)).isNull();
		assertThat(NFeContingencyDanfe.getEPECProtocol("<procEventoNFe/>")).isNull();
	}

	@Test
	void epecDetailFromTheNFe() throws Exception {
		DetEventoEPEC det = NFeEventUtil.createEPECDetail(nfe("55", "4", DEST_PR));

		assertThat(det.getDescEvento()).isEqualTo("EPEC");
		assertThat(det.getCOrgaoAutor()).isEqualTo("35");
		assertThat(det.getTpAutor()).isEqualTo("1");
		assertThat(det.getVerAplic()).as("até 20 caracteres").isEqualTo("iDempiereLBR 13.0.0.");
		assertThat(det.getDhEmi()).isEqualTo("2026-12-07T09:30:00-03:00");
		assertThat(det.getTpNF()).isEqualTo("1");
		assertThat(det.getIE()).isEqualTo("111111111111");
		assertThat(det.getDest().getUF()).isEqualTo("PR");
		assertThat(det.getDest().getCPF()).isEqualTo("12345678909");
		assertThat(det.getDest().getCNPJ()).isNull();
		assertThat(det.getDest().getIE()).as("destinatário sem IE").isNull();
		assertThat(det.getDest().getVNF()).isEqualTo("1234.56");
		assertThat(det.getDest().getVICMS()).isEqualTo("148.15");
		assertThat(det.getDest().getVST()).isEqualTo("0.00");
	}

	@Test
	void epecDetailForeignRecipient() throws Exception {
		DetEventoEPEC det = NFeEventUtil.createEPECDetail(nfe("55", "4", DEST_EXTERIOR));

		assertThat(det.getDest().getUF()).isEqualTo("EX");
		assertThat(det.getDest().getIdEstrangeiro()).isEqualTo("A123");
	}

	@Test
	void epecOnlyForNFeIssuedAsEPEC() {
		assertThatThrownBy(() -> NFeEventUtil.createEPECDetail(nfe("55", "1", DEST_PR)))
				.isInstanceOf(AdempiereException.class).hasMessageContaining("484");
		assertThatThrownBy(() -> NFeEventUtil.createEPECDetail(nfe("65", "4", DEST_PR)))
				.isInstanceOf(AdempiereException.class).hasMessageContaining("484");
	}

	@Test
	void epecDetailKeepsTheLayoutOrder() throws Exception {
		DetEventoEPEC det = NFeEventUtil.createEPECDetail(nfe("55", "4", DEST_PR));
		det.setVersao(NFeUtil.VERSAO_EPEC);

		InfEvento inf = new InfEvento();
		inf.setTpEvento(DetEventoEPEC.TP_EVENTO);
		inf.setDetEvento(det);
		Evento evento = new Evento();
		evento.setInfEvento(inf);
		EnvEvento env = new EnvEvento();
		env.addEvento(evento);

		String xml = new NFeEventUtil(mock(MLBRNotaFiscalEvent.class)).envToString(env);

		// e110140_v1.00.xsd: a ordem dos campos importa para a validação
		assertThat(xml).contains("<detEvento versao=\"1.00\"><descEvento>EPEC</descEvento>"
				+ "<cOrgaoAutor>35</cOrgaoAutor><tpAutor>1</tpAutor><verAplic>iDempiereLBR 13.0.0.</verAplic>"
				+ "<dhEmi>2026-12-07T09:30:00-03:00</dhEmi><tpNF>1</tpNF><IE>111111111111</IE>"
				+ "<dest><UF>PR</UF><CPF>12345678909</CPF><vNF>1234.56</vNF><vICMS>148.15</vICMS><vST>0.00</vST></dest>"
				+ "</detEvento>");
	}

	@Test
	void nfceOfflineQRCode() throws Exception {
		// Chave fictícia de NFC-e (modelo 65, tpEmis 9); DigestValue e algoritmo do exemplo
		// 4.3.6.2 do Manual de Padrões Técnicos do DANFE NFC-e e QR Code; CSC fictício.
		// Hash conferido fora do Java (SHA-1 dos parâmetros seguidos do CSC).
		String params = NFeUtil.generateQRCodeNFCeOfflineParams("35261211222333000181650010000001239123456789",
				"2", 11, new BigDecimal("60.9"), "yzGYhUx1/XYYzksWB+fPR3Qc50c=", "000001",
				"CSC-DE-TESTE-HOMOLOGACAO-36-CARACTER");

		assertThat(params).isEqualTo("35261211222333000181650010000001239123456789|2|2|11|60.90"
				+ "|797a4759685578312f5859597a6b7357422b6650523351633530633d|1"
				+ "|E3EB62F1865F2EDAE1D82320741A231437F0EA16");
	}

	@Test
	void nfceOfflineQRCodeNeedsCSCAndDigest() {
		assertThatThrownBy(() -> NFeUtil.generateQRCodeNFCeOfflineParams("3526", "2", 1, BigDecimal.ONE,
				"abc=", "1", null)).hasMessageContaining("CSC");
		assertThatThrownBy(() -> NFeUtil.generateQRCodeNFCeOfflineParams("3526", "2", 1, BigDecimal.ONE,
				null, "1", "CSC")).hasMessageContaining("DigestValue");
	}
}
