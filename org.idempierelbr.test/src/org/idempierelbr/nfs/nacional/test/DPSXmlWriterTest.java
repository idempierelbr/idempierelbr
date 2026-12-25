package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockStatic;

import java.io.StringReader;
import java.net.URL;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MCity;
import org.compiere.model.MRefList;
import org.compiere.model.MSysConfig;
import org.idempierelbr.base.model.I_LBR_CST_IBSCBS;
import org.idempierelbr.base.model.I_LBR_ClassTrib_IBSCBS;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.X_LBR_NFS;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.nfs.nacional.xml.DPSData;
import org.idempierelbr.nfs.nacional.xml.DPSXmlBuilder;
import org.idempierelbr.nfs.nacional.xml.DPSXmlWriter;
import org.idempierelbr.nfs.nacional.xml.NFSeAutorizada;
import org.idempierelbr.nfs.nacional.xml.ValidadorNacional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;

/**
 * Valida os cenários essenciais do DPSXmlWriter diretamente contra o XSD
 * v1.01 com a adaptação da série documentada em SchemaTestSupport.
 */
class DPSXmlWriterTest {

	private static final String BUNDLE_NAME = "org.idempierelbr.nfs.nacional";
	private static final String XSD_PATH = "org/idempierelbr/nfs/nacional/xsd/DPS_v1.01.xsd";

	private static Schema schema;

	@BeforeAll
	static void carregarSchemaDPS() throws Exception {
		Bundle bundle = localizarBundleNacional();
		URL schemaUrl = bundle.getEntry(XSD_PATH);
		assertThat(schemaUrl).as("XSD oficial da DPS v1.01").isNotNull();

		SchemaFactory factory = SchemaTestSupport.novaFabrica(
				bundle.getEntry(XSD_PATH.replace("DPS_v1.01", "tiposSimples_v1.01")));
		schema = factory.newSchema(schemaUrl);
	}

	@Test
	void validaPrestadorETomadorCnpjComEndereco() throws Exception {
		DPSData d = dadosBasicos();
		d.tomaCNPJ = "12345678000195";
		d.tomaNome = "Tomador Ltda";
		d.tomaEnd = enderecoTomador();

		validar(d);
	}

	@Test
	void buildIdComCnpjAtendeAoPadraoTSIdDPS() throws Exception {
		DPSData dados = dadosBasicos();
		dados.prestCNPJ = "11111111111111";
		dados.serie = "7";
		dados.nDPS = "42";
		dados.id = DPSXmlWriter.buildId(dados.cLocEmi, "2", dados.prestCNPJ, dados.serie, dados.nDPS);

		assertThat(dados.id).hasSize(45).matches("DPS[0-9]{42}")
				.isEqualTo("DPS" + "3550308" + "2" + "11111111111111" + "00007" + "000000000000042");
		validar(dados);
	}

	@Test
	void buildIdComCpfCompletaInscricaoComTresZeros() throws Exception {
		DPSData dados = dadosBasicos();
		dados.prestCNPJ = null;
		dados.prestCPF = "11111111111";
		dados.serie = "7";
		dados.nDPS = "42";
		dados.id = DPSXmlWriter.buildId(dados.cLocEmi, "1", dados.prestCPF, dados.serie, dados.nDPS);

		assertThat(dados.id).hasSize(45).matches("DPS[0-9]{42}")
				.isEqualTo("DPS" + "3550308" + "1" + "00011111111111" + "00007" + "000000000000042");
		validar(dados);
	}

	@Test
	void validaTomadorCpf() throws Exception {
		DPSData d = dadosBasicos();
		d.tomaCPF = "12345678909";
		d.tomaNome = "Pessoa Física";

		validar(d);
	}

	@Test
	void validaRegimeEspecialDeTributacaoOutros() throws Exception {
		DPSData d = dadosBasicos();
		d.regEspTrib = "9"; // 9 - Outros (TSRegEspTrib)

		validar(d);
	}

	@Test
	void validaDpsSemTomador() throws Exception {
		validar(dadosBasicos());
	}

	@Test
	void validaDescontosCondicionadoEIncondicionado() throws Exception {
		DPSData d = dadosBasicos();
		d.vDescIncond = "5.00";
		d.vDescCond = "10.00";

		validar(d);
	}

	@Test
	void validaGrupoDeSubstituicao() throws Exception {
		DPSData d = dadosBasicos();
		d.chSubstda = repetir('1', 50);
		d.substCMotivo = "99";
		d.substXMotivo = "Substituição para correção de dados";

		validar(d);
	}

	@Test
	void validaSimplesNacionalMeEppSemAliquota() throws Exception {
		DPSData d = dadosBasicos();
		d.opSimpNac = "3";
		d.regApTribSN = "1";
		d.pAliq = null;

		String xml = DPSXmlWriter.toXml(d);
		assertThat(xml).contains("<regApTribSN>1</regApTribSN>")
				.doesNotContain("<pAliq>");
		validar(xml);
	}

	@Test
	void escapaTextoERemoveCaractereDeControle() throws Exception {
		DPSData d = dadosBasicos();
		d.xDescServ = "Serviço & manutenção <especial>" + (char) 0x01 + " concluída";

		String xml = DPSXmlWriter.toXml(d);
		assertThat(xml).contains("Serviço &amp; manutenção &lt;especial&gt;")
				.doesNotContain(String.valueOf((char) 0x01));

		validar(xml);
	}

	@ParameterizedTest
	@CsvSource({
		"AUTO, SN, 3, 1, 0",
		"AUTO, TN, 1, , 0",
		"'', SN, 3, 1, 0",
		"'', TN, 1, , 0",
		"1, SN, 1, , 9",
		"2, SN, 2, , 0",
		"3, TN, 3, 2, 6"
	})
	void aplicaRegimeDoPrestador(String opcao, String icms, String esperado, String apuracao,
			String especial) throws Exception {
		DPSData d = dadosBasicos();
		MLBRNFS nota = mock(MLBRNFS.class);
		try (MockedStatic<MSysConfig> config = mockStatic(MSysConfig.class)) {
			config.when(() -> MSysConfig.getValue("LBR_NFSE_NAC_OPSIMPNAC", "AUTO", 0, 0)).thenReturn(opcao);
			config.when(() -> MSysConfig.getValue("LBR_ICMS_REGIME", "TN", 0, 0)).thenReturn(icms);
			config.when(() -> MSysConfig.getValue("LBR_NFSE_NAC_REGAPTRIBSN", "1", 0, 0)).thenReturn(apuracao);
			config.when(() -> MSysConfig.getValue("LBR_NFSE_NAC_REGESPTRIB", "0", 0, 0)).thenReturn(especial);

			var preencher = DPSXmlBuilder.class.getDeclaredMethod("fillRegime", DPSData.class);
			preencher.setAccessible(true);
			preencher.invoke(new DPSXmlBuilder(nota), d);
		}

		assertThat(d.opSimpNac).isEqualTo(esperado);
		assertThat(d.regApTribSN).isEqualTo(apuracao);
		assertThat(d.regEspTrib).isEqualTo(especial);
		String xml = DPSXmlWriter.toXml(d);
		assertThat(xml).contains("<opSimpNac>" + esperado + "</opSimpNac>").doesNotContain("AUTO");
		validar(xml);
	}

	@Test
	void confereDpsRecuperadaMesmoComPrefixoEHoraDeEnvioDiferente() {
		DPSData dados = dadosBasicos();
		String xml = retorno(dados).replace("<infDPS ", "<n:infDPS xmlns:n=\"" + DPSXmlWriter.NAMESPACE + "\" ")
				.replace("</infDPS>", "</n:infDPS>");
		dados.dhEmi = "2026-12-14T10:05:00-03:00";
		assertThat(NFSeAutorizada.conferir(xml, "2".repeat(50), dados).numero()).isEqualTo("1");
	}

	@Test
	void rejeitaAutorizacaoDeOutraNotaOuConteudo() {
		DPSData dados = dadosBasicos();
		String xml = retorno(dados);
		assertThatThrownBy(() -> NFSeAutorizada.conferir(xml, "3".repeat(50), dados))
				.isInstanceOf(AdempiereException.class);
		dados.vServ = "101.00";
		assertThatThrownBy(() -> NFSeAutorizada.conferir(xml, "2".repeat(50), dados))
				.isInstanceOf(AdempiereException.class);
		dados.vServ = "100.00";
		dados.id = "DPS" + "9".repeat(42);
		assertThatThrownBy(() -> NFSeAutorizada.conferir(xml, "2".repeat(50), dados))
				.isInstanceOf(AdempiereException.class);
	}

	@Test
	void rejeitaDocumentoComDtd() {
		assertThatThrownBy(() -> NFSeAutorizada.lerXml("<!DOCTYPE NFSe><NFSe/>"))
				.isInstanceOf(AdempiereException.class);
	}

	static String retorno(DPSData dados) {
		String dps = DPSXmlWriter.toXml(dados);
		return "<NFSe xmlns=\"" + DPSXmlWriter.NAMESPACE + "\"><infNFSe Id=\"NFS" + "2".repeat(50)
				+ "\"><nNFSe>1</nNFSe>" + dps.substring(dps.indexOf("<DPS")) + "</infNFSe></NFSe>";
	}

	@ParameterizedTest
	@CsvSource({"A1, 123", "1, RPS123", "1, 000", "123456, 1", "1, 1234567890123456"})
	void rejeitaIdentificacaoQuePoderiaColidir(String serie, String numero) {
		MLBRNFS nota = mock(MLBRNFS.class);
		when(nota.getLBR_RPSSerie()).thenReturn(serie);
		when(nota.getLBR_RPSNumero()).thenReturn(numero);
		assertThatThrownBy(() -> preencher(nota, "preencherIdentificacao"))
				.hasCauseInstanceOf(AdempiereException.class);
	}

	@Test
	void exigeChaveMotivoEJustificativaPropriosDaSubstituicao() throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		when(nota.getLBR_MotivoCancelamentoNFS()).thenReturn("Texto que não pertence à substituição");
		when(nota.getLBR_NFSeSubstituida()).thenReturn("abc");
		assertThatThrownBy(() -> preencher(nota, "preencherSubstituicao")).hasCauseInstanceOf(AdempiereException.class);
		when(nota.getLBR_NFSeSubstituida()).thenReturn("1".repeat(50));
		when(nota.getLBR_NFSeSubstJustificativa()).thenReturn("Correção do serviço");
		assertThatThrownBy(() -> preencher(nota, "preencherSubstituicao")).hasCauseInstanceOf(AdempiereException.class);
		when(nota.getLBR_NFSeSubstMotivo()).thenReturn("01");
		for (String invalida : new String[] {null, "curta", "a".repeat(256), "Texto com quebra\nde linha"}) {
			when(nota.getLBR_NFSeSubstJustificativa()).thenReturn(invalida);
			assertThatThrownBy(() -> preencher(nota, "preencherSubstituicao")).hasCauseInstanceOf(AdempiereException.class);
		}
		when(nota.getLBR_NFSeSubstJustificativa()).thenReturn("Correção do serviço");
		DPSData dados = preencher(nota, "preencherSubstituicao");
		assertThat(dados.substCMotivo).isEqualTo("01");
		validar(dados);
	}

	@ParameterizedTest
	@CsvSource({"01", "02", "03", "04", "05", "99"})
	void aceitaTodosOsMotivosDeSubstituicaoDoDicionario(String codigo) throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		when(nota.getLBR_NFSeSubstituida()).thenReturn("1".repeat(50));
		when(nota.getLBR_NFSeSubstMotivo()).thenReturn(codigo);
		when(nota.getLBR_NFSeSubstJustificativa()).thenReturn("Correção do serviço");
		DPSData dados = preencher(nota, "preencherSubstituicao");
		assertThat(dados.substCMotivo).isEqualTo(codigo);
		validar(dados);
	}

	@ParameterizedTest
	@CsvSource({"00", "06", "09", "98", "1", "99x"})
	void rejeitaMotivosForaDoDicionario(String codigo) {
		MLBRNFS nota = mock(MLBRNFS.class);
		when(nota.getLBR_NFSeSubstituida()).thenReturn("1".repeat(50));
		when(nota.getLBR_NFSeSubstMotivo()).thenReturn(codigo);
		when(nota.getLBR_NFSeSubstJustificativa()).thenReturn("Correção do serviço");
		assertThatThrownBy(() -> preencher(nota, "preencherSubstituicao"))
				.hasCauseInstanceOf(AdempiereException.class);
	}

	@Test
	void bloqueiaTomadorSemDocumento() {
		MLBRNFS nota = mock(MLBRNFS.class);
		try (var parceiros = mockConstruction(MBPartner.class)) {
			assertThatThrownBy(() -> preencher(nota, "fillTomador")).hasRootCauseMessage(
					"Informe o CNPJ ou CPF do tomador antes de emitir a DPS.");
			assertThat(parceiros.constructed()).hasSize(1);
		}
	}

	@Test
	void bloqueiaMunicipioDeIncidenciaSemIbge() throws Exception {
		var builder = new DPSXmlBuilder(mock(MLBRNFS.class));
		var metodo = DPSXmlBuilder.class.getDeclaredMethod("codigoMunicipio", int.class, String.class);
		metodo.setAccessible(true);
		try (var cidades = mockConstruction(MCity.class)) {
			assertThatThrownBy(() -> metodo.invoke(builder, 1, "Município de incidência"))
					.hasCauseInstanceOf(AdempiereException.class);
			assertThat(cidades.constructed()).hasSize(1);
		}
	}

	private static DPSData preencher(MLBRNFS nota, String metodo) throws Exception {
		DPSData dados = dadosBasicos();
		var preencher = DPSXmlBuilder.class.getDeclaredMethod(metodo, DPSData.class);
		preencher.setAccessible(true);
		preencher.invoke(new DPSXmlBuilder(nota), dados);
		return dados;
	}

	@ParameterizedTest
	@CsvSource({"1.01", "1.02"})
	void classificaServicoConformeVersao(String versao) {
		DPSData d = dadosBasicos();
		d.versao = versao;
		d.cNBS = "115021000";
		d.indDest = "0";
		d.indFinal = "0";
		d.cIndOp = "100301";
		d.cst = "000";
		d.cClassTrib = "000001";
		String xml = DPSXmlWriter.toXml(d);
		ValidadorNacional.validarDps(xml, versao);
		assertThat(xml).containsOnlyOnce("<finNFSe>0</finNFSe>").containsOnlyOnce("<indDest>0</indDest>");
		if ("1.02".equals(versao)) {
			assertThat(xml).contains("</tpEmit><finNFSe>0</finNFSe><cLocEmi>", "</cNBS><xDescServ>",
					"<trib><CST>000</CST><cClassTrib>000001</cClassTrib>");
		} else {
			assertThat(xml).contains("<IBSCBS><finNFSe>0</finNFSe>", "</xDescServ><cNBS>",
					"<trib><gIBSCBS><CST>000</CST>");
		}
	}

	@ParameterizedTest
	@CsvSource({"1", "2"})
	void rejeitaFinalidadesAindaNaoAceitasPeloXsd102(String finalidade) {
		DPSData d = dadosBasicos();
		d.versao = "1.02";
		d.indDest = "0";
		String xml = DPSXmlWriter.toXml(d);
		ValidadorNacional.validarDps(xml, d.versao);
		String alterado = xml.replace("<finNFSe>0", "<finNFSe>" + finalidade);
		assertThatThrownBy(() -> ValidadorNacional.validarDps(alterado, d.versao))
				.isInstanceOf(AdempiereException.class).hasMessageContaining("XSD");
	}

	@Test
	void exigeDestinatarioNaVersao102() {
		DPSData d = dadosBasicos();
		d.versao = "1.02";
		assertThatThrownBy(() -> ValidadorNacional.validarDps(DPSXmlWriter.toXml(d), d.versao))
				.isInstanceOf(AdempiereException.class);
	}

	@Test
	void preservaVersaoAnteriorEValidaChaveAlfanumerica() {
		assertThat(ValidadorNacional.versao(null)).isEqualTo("1.01");
		assertThatThrownBy(() -> ValidadorNacional.versao("1.03")).isInstanceOf(AdempiereException.class);
		String chave = "2".repeat(45) + "ABCD0";
		assertThat(ValidadorNacional.chaveValida(chave, "1.02")).isTrue();
		assertThat(ValidadorNacional.chaveValida(chave, "1.01")).isFalse();
		assertThat(ValidadorNacional.chaveValida("X" + chave.substring(1), "1.02")).isFalse();
	}

	@Test
	void leClassificacaoDaNotaEValidaIndicadorDaOperacao() throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		var detalhes = mock(MLBRDocLineDetails.class);
		var linha = mock(MLBRDocLineIBSCBS.class);
		var cst = mock(I_LBR_CST_IBSCBS.class);
		var classe = mock(I_LBR_ClassTrib_IBSCBS.class);
		var indicador = mock(MRefList.class);
		var builder = new DPSXmlBuilder(nota, "1.02");
		var metodo = DPSXmlBuilder.class.getDeclaredMethod("preencherIBSCBS", DPSData.class, MLBRDocLineDetails.class);
		metodo.setAccessible(true);
		DPSData dados = dadosBasicos();
		dados.versao = "1.02";
		when(nota.getDateDoc()).thenReturn(java.sql.Timestamp.valueOf("2026-12-14 00:00:00"));
		when(nota.getLBR_NFSeIndDest()).thenReturn("0");
		when(nota.getLBR_NFSeIndFinal()).thenReturn("0");
		when(linha.getLBR_CST_IBSCBS_ID()).thenReturn(1);
		when(linha.getLBR_ClassTrib_IBSCBS_ID()).thenReturn(2);
		when(linha.getLBR_CST_IBSCBS()).thenReturn(cst);
		when(linha.getLBR_ClassTrib_IBSCBS()).thenReturn(classe);
		when(cst.isActive()).thenReturn(true);
		when(cst.getLBR_IBSCBSIndNFSe()).thenReturn("Y");
		when(cst.getLBR_IndgIBSCBS()).thenReturn("1");
		when(cst.getValue()).thenReturn("000");
		when(classe.isActive()).thenReturn(true);
		when(classe.getLBR_CST_IBSCBS_ID()).thenReturn(1);
		when(classe.getValue()).thenReturn("000001");
		when(indicador.isActive()).thenReturn(true);
		try (var impostos = mockStatic(MLBRDocLineIBSCBS.class);
				var lista = mockStatic(MRefList.class)) {
			impostos.when(() -> MLBRDocLineIBSCBS.getOfDetails(detalhes)).thenReturn(new MLBRDocLineIBSCBS[] { linha });
			lista.when(() -> MRefList.get(null, X_LBR_NFS.LBR_NFSEINDOP_AD_Reference_ID, "100301", null))
					.thenReturn(indicador);
			assertThatThrownBy(() -> metodo.invoke(builder, dados, detalhes))
					.hasRootCauseMessage("Informe o indicador da operação de IBS/CBS na NFS-e.");
			when(nota.getLBR_NFSeIndOp()).thenReturn("100301");
			metodo.invoke(builder, dados, detalhes);
			assertThat(dados.cst).isEqualTo("000");
			assertThat(dados.cClassTrib).isEqualTo("000001");
			assertThat(dados.cIndOp).isEqualTo("100301");
			ValidadorNacional.validarDps(DPSXmlWriter.toXml(dados), dados.versao);
			when(cst.getLBR_IndgIBSCBS()).thenReturn("0");
			assertThatThrownBy(() -> metodo.invoke(builder, dados, detalhes))
					.hasRootCauseMessage("Não informe o indicador da operação para esta CST de IBS/CBS.");
			when(cst.getLBR_IBSCBSIndNFSe()).thenReturn("N");
			assertThatThrownBy(() -> metodo.invoke(builder, dados, detalhes))
					.hasRootCauseMessage("Selecione uma CST de IBS/CBS habilitada para NFS-e.");
			when(nota.getLBR_NFSeIndDest()).thenReturn("1");
			assertThatThrownBy(() -> metodo.invoke(builder, dados, detalhes))
					.hasRootCauseMessage("A emissão para destinatário diferente do tomador ainda não é suportada.");
		}
	}

	static DPSData dadosBasicos() {
		DPSData d = new DPSData();
		d.id = DPSXmlWriter.buildId("3550308", "2", "12345678000195", "1", "1");
		d.tpAmb = "2";
		d.dhEmi = "2026-12-14T10:00:00-03:00";
		d.verAplic = "iDempiereLBR";
		d.serie = "1";
		d.nDPS = "1";
		d.dCompet = "2026-12-14";
		d.tpEmit = "1";
		d.cLocEmi = "3550308";

		d.prestCNPJ = "12345678000195";
		d.opSimpNac = "1";
		d.regEspTrib = "0";

		d.cLocPrestacao = "3550308";
		d.cTribNac = "010101";
		d.xDescServ = "Serviço de teste";
		d.vServ = "100.00";
		d.tribISSQN = "1";
		d.tpRetISSQN = "1";
		d.indTotTrib = "0";
		return d;
	}

	private static DPSData.Endereco enderecoTomador() {
		DPSData.Endereco e = new DPSData.Endereco();
		e.cMun = "3550308";
		e.cep = "01001000";
		e.xLgr = "Praça da Sé";
		e.nro = "100";
		e.xCpl = "Sala 1";
		e.xBairro = "Sé";
		return e;
	}

	private static void validar(DPSData d) throws Exception {
		validar(DPSXmlWriter.toXml(d));
	}

	private static void validar(String xml) throws Exception {
		Validator validator = schema.newValidator();
		validator.validate(new StreamSource(new StringReader(xml)));
	}

	private static String repetir(char caractere, int quantidade) {
		StringBuilder valor = new StringBuilder(quantidade);
		for (int i = 0; i < quantidade; i++) {
			valor.append(caractere);
		}
		return valor.toString();
	}

	private static Bundle localizarBundleNacional() {
		Bundle testBundle = FrameworkUtil.getBundle(DPSXmlWriterTest.class);
		assertThat(testBundle).as("Bundle de testes OSGi").isNotNull();

		BundleContext context = testBundle.getBundleContext();
		assertThat(context).as("Contexto OSGi do bundle de testes").isNotNull();

		for (Bundle bundle : context.getBundles()) {
			if (BUNDLE_NAME.equals(bundle.getSymbolicName())) {
				return bundle;
			}
		}
		throw new AssertionError("Bundle não encontrado: " + BUNDLE_NAME);
	}
}
