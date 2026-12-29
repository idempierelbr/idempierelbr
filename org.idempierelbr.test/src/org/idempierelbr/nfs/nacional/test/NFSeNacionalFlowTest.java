package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Properties;

import org.compiere.model.MBPartner;
import org.compiere.model.MOrgInfo;
import org.compiere.model.Query;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.base.model.MLBRNFSeWS;
import org.idempierelbr.base.model.X_LBR_NFS;
import org.idempierelbr.nfe.util.AssinaturaDigital;
import org.idempierelbr.nfs.nacional.factory.NFSeNacionalFactory;
import org.idempierelbr.nfs.nacional.util.AdnHttpClient;
import org.idempierelbr.nfs.nacional.util.AttachmentUtil;
import org.idempierelbr.nfs.nacional.xml.DPSData;
import org.idempierelbr.nfs.nacional.xml.DPSXmlBuilder;
import org.idempierelbr.nfs.nacional.xml.DPSXmlWriter;
import org.idempierelbr.nfs.nacional.xml.EventoRegistrado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.osgi.framework.FrameworkUtil;

class NFSeNacionalFlowTest {

	// Endereços reservados para os mocks: nenhuma requisição à Sefin real.
	private static String url(String versao) {
		return "https://nfse.example.test" + ("1.02".equals(versao) ? "/v2" : "/API/SefinNacional");
	}

	private static String chave(String versao) {
		return "1.02".equals(versao) ? "2".repeat(45) + "ABCD0" : "2".repeat(50);
	}

	private static MLBRNFSeWS webservice(String versao) {
		MLBRNFSeWS ws = mock(MLBRNFSeWS.class);
		when(ws.getVersionNo()).thenReturn(versao);
		when(ws.getURL()).thenReturn(url(versao));
		return ws;
	}

	private static DPSData dados(String versao) {
		DPSData d = DPSXmlWriterTest.dadosBasicos();
		d.versao = versao;
		if ("1.02".equals(versao))
			d.indDest = "0";
		return d;
	}

	// Retorno mínimo usado para conferir a chave e o conteúdo da DPS local.
	private static String retorno(DPSData dados, String chave) {
		String dps = DPSXmlWriter.toXml(dados);
		return "<NFSe xmlns=\"" + DPSXmlWriter.NAMESPACE + "\" versao=\"" + dados.versao
				+ "\"><infNFSe Id=\"NFS" + chave + "\"><nNFSe>1</nNFSe>"
				+ dps.substring(dps.indexOf("<DPS")) + "</infNFSe></NFSe>";
	}

	@ParameterizedTest
	@CsvSource({"1.01,false", "1.02,false", "1.01,true", "1.02,true"})
	void emiteDpsAssinadaEGravaRetornoAutorizado(String versao, boolean substituicao) throws Exception {
		String url = url(versao);
		String chave = chave(versao);
		String chaveOriginal = "1".repeat(50);
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		DPSData dados = dados(versao);
		MLBRNFS original = mock(MLBRNFS.class);
		when(original.getLBR_NFSeStatus()).thenReturn(X_LBR_NFS.LBR_NFSESTATUS_Normal);
		if (substituicao) {
			dados.chSubstda = chaveOriginal;
			dados.substCMotivo = "01";
			dados.substXMotivo = "Correção do serviço";
			when(nota.getLBR_NFSeSubstituida()).thenReturn(chaveOriginal);
		}
		String xmlAutorizado = retorno(dados, chave);
		String body = "{\"chaveAcesso\":\"" + chave + "\",\"nfseXmlGZipB64\":\""
				+ AdnHttpClient.gzipBase64(xmlAutorizado) + "\"}";
		AdnHttpClient.Response resposta = new AdnHttpClient.Response(200, body);

		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getLBR_NFSeID()).thenReturn(null);

		try (MockedStatic<MLBRNFSeWS> webservices = mockStatic(MLBRNFSeWS.class);
				MockedStatic<DPSXmlBuilder> dadosDps = mockStatic(DPSXmlBuilder.class);
				MockedStatic<MOrgInfo> orgs = mockStatic(MOrgInfo.class);
				MockedStatic<AssinaturaDigital> assinaturas = mockStatic(AssinaturaDigital.class);
				MockedStatic<AttachmentUtil> anexos = mockStatic(AttachmentUtil.class);
				MockedConstruction<DPSXmlBuilder> builders = mockConstruction(DPSXmlBuilder.class,
						(builder, contexto) -> {
							assertThat(contexto.arguments()).hasSize(2);
							assertThat(contexto.arguments().get(0)).isSameAs(nota);
							assertThat(contexto.arguments().get(1)).isEqualTo(versao);
							when(builder.buildData()).thenReturn(dados);
						});
				MockedConstruction<Query> consultas = mockConstruction(Query.class, (consulta, contexto) -> {
					when(consulta.setClient_ID()).thenReturn(consulta);
					when(consulta.setParameters(chaveOriginal, nota.get_ID())).thenReturn(consulta);
					when(consulta.first()).thenReturn(original);
				});
				MockedConstruction<AdnHttpClient> clientes = mockConstruction(AdnHttpClient.class,
						(client, contexto) -> when(client.postDps(anyString(), anyString())).thenReturn(resposta))) {
			dadosDps.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class)))
					.thenReturn(ws);
			orgs.when(() -> MOrgInfo.get(nullable(Properties.class), eq(0), nullable(String.class)))
					.thenReturn(orgInfo);
			anexos.when(() -> AttachmentUtil.nfseXmlName(chave)).thenReturn("NFSe-" + chave + ".xml");
			assinaturas.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), eq(orgInfo),
					eq(AssinaturaDigital.DPS))).thenReturn(new StringBuilder("<DPS_ASSINADA/>"));

			invocar(substituicao ? "substituteNFSe" : "sendNFSe", nota);

			ArgumentCaptor<StringBuilder> xml = ArgumentCaptor.forClass(StringBuilder.class);
			assinaturas.verify(() -> AssinaturaDigital.Assinar(xml.capture(), eq(orgInfo), eq(AssinaturaDigital.DPS)));
			assertThat(xml.getValue().toString()).startsWith("<?xml")
					.contains("<infDPS ", "versao=\"" + versao + "\"", "<tpAmb>2</tpAmb>");
			if ("1.02".equals(versao))
				assertThat(xml.getValue().toString()).contains("<finNFSe>0</finNFSe>", "<indDest>0</indDest>");
			if (substituicao)
				assertThat(xml.getValue().toString()).contains("<subst>", "<chSubstda>" + chaveOriginal + "</chSubstda>");
			else
				assertThat(xml.getValue().toString()).doesNotContain("<subst>");
			verify(clientes.constructed().get(0)).postDps(url, "<DPS_ASSINADA/>");
			verify(nota).setLBR_NFSeID(chave);
			verify(nota).setLBR_NFSeNumero("1");
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Normal);
			verify(nota).saveEx();
			assertThat(builders.constructed()).hasSize(1);
			if (substituicao) {
				assertThat(consultas.constructed()).hasSize(1);
				var ordem = inOrder(nota, original);
				ordem.verify(nota).saveEx();
				ordem.verify(original).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Substituída);
				ordem.verify(original).saveEx();
			} else {
				assertThat(consultas.constructed()).isEmpty();
				verify(original, never()).saveEx();
			}
		}
	}

	@ParameterizedTest
	@CsvSource({"1.01,REJEICAO", "1.02,REJEICAO", "1.01,TIMEOUT_SEM_DPS", "1.02,TIMEOUT_SEM_DPS",
			"1.01,TIMEOUT_AUTORIZADA", "1.02,TIMEOUT_AUTORIZADA"})
	void envioSemSucessoSoGravaQuandoAutorizacaoConfirmada(String versao, String cenario) throws Exception {
		String url = url(versao);
		String chave = chave(versao);
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		DPSData dados = dados(versao);
		boolean rejeicao = "REJEICAO".equals(cenario);
		boolean autorizada = "TIMEOUT_AUTORIZADA".equals(cenario);
		var respostaDps = autorizada
				? new AdnHttpClient.Response(200, "{\"chaveAcesso\":\"" + chave + "\"}")
				: new AdnHttpClient.Response(404, "");
		var respostaNfse = new AdnHttpClient.Response(200, "{\"nfseXmlGZipB64\":\""
				+ AdnHttpClient.gzipBase64(retorno(dados, chave)) + "\"}");
		when(nota.getNFSConfig()).thenReturn(config);

		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dadosDps = mockStatic(DPSXmlBuilder.class);
				var orgs = mockStatic(MOrgInfo.class);
				var assinaturas = mockStatic(AssinaturaDigital.class);
				var anexos = mockStatic(AttachmentUtil.class);
				var builders = mockConstruction(DPSXmlBuilder.class, (builder, contexto) ->
						when(builder.buildData()).thenReturn(dados));
				var clientes = mockConstruction(AdnHttpClient.class, (client, contexto) -> {
					if (rejeicao)
						when(client.postDps(anyString(), anyString()))
								.thenReturn(new AdnHttpClient.Response(400, "{}"));
					else
						when(client.postDps(anyString(), anyString())).thenThrow(new IOException("timeout"));
					when(client.getDps(url, dados.id)).thenReturn(respostaDps);
					when(client.getNfse(url, chave)).thenReturn(respostaNfse);
				})) {
			dadosDps.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class))).thenReturn(ws);
			orgs.when(() -> MOrgInfo.get(nullable(Properties.class), eq(0), nullable(String.class)))
					.thenReturn(orgInfo);
			anexos.when(() -> AttachmentUtil.nfseXmlName(chave)).thenReturn("NFSe-" + chave + ".xml");
			assinaturas.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), eq(orgInfo),
					eq(AssinaturaDigital.DPS))).thenReturn(new StringBuilder("<DPS_ASSINADA/>"));

			if (autorizada) {
				invocar("sendNFSe", nota);
				verify(nota).setLBR_NFSeID(chave);
				verify(nota).setLBR_NFSeNumero("1");
				verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Normal);
				verify(nota).saveEx();
			} else {
				assertThatThrownBy(() -> invocar("sendNFSe", nota))
						.isInstanceOf(InvocationTargetException.class)
						.hasStackTraceContaining(rejeicao ? "Falha no envio da DPS" : "Envio sem confirmação");
				verify(nota, never()).setLBR_NFSeID(anyString());
				verify(nota, never()).setLBR_NFSeNumero(anyString());
				verify(nota, never()).setLBR_NFSeStatus(anyString());
				verify(nota, never()).saveEx();
			}

			AdnHttpClient cliente = clientes.constructed().get(0);
			verify(cliente).postDps(url, "<DPS_ASSINADA/>");
			if (rejeicao)
				verify(cliente, never()).getDps(anyString(), anyString());
			else
				verify(cliente).getDps(url, dados.id);
			if (autorizada)
				verify(cliente).getNfse(url, chave);
			else
				verify(cliente, never()).getNfse(anyString(), anyString());
		}
	}

	// Consulta apenas a proteção contra mistura de versões; não valida rotas reais.
	@ParameterizedTest
	@CsvSource({"1.01,https://nfse.example.test/v2", "1.02,https://nfse.example.test/SefinNacional"})
	void bloqueiaUrlDeOutraVersaoEmProducaoAntesDeTransmitir(String versao, String urlIncompativel) throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		when(ws.getURL()).thenReturn(urlIncompativel);
		when(nota.getNFSConfig()).thenReturn(config);
		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dados = mockStatic(DPSXmlBuilder.class);
				var builders = mockConstruction(DPSXmlBuilder.class);
				var clientes = mockConstruction(AdnHttpClient.class)) {
			dados.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("1");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("1"),
					nullable(String.class))).thenReturn(ws);
			assertThatThrownBy(() -> invocar("sendNFSe", nota))
					.isInstanceOf(InvocationTargetException.class)
					.hasStackTraceContaining("A URL e a versão do serviço da NFS-e nacional são incompatíveis.");
			assertThat(builders.constructed()).isEmpty();
			assertThat(clientes.constructed()).isEmpty();
			verify(nota, never()).saveEx();
		}
	}

	// O manual oficial publica um único endereço de homologação: a trava por versão não vale nele.
	@ParameterizedTest
	@CsvSource({"1.01,https://nfse.example.test/API/SefinNacional", "1.02,https://nfse.example.test/API/SefinNacional",
			"1.02,https://nfse.example.test/API/SefinNacional/"})
	void homologacaoAceitaEnderecoUnicoNosDoisLeiautes(String versao, String url) throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		DPSData dps = dados(versao);
		when(ws.getURL()).thenReturn(url);
		when(nota.getNFSConfig()).thenReturn(config);
		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dados = mockStatic(DPSXmlBuilder.class);
				var builders = mockConstruction(DPSXmlBuilder.class, (builder, contexto) ->
						when(builder.buildData()).thenReturn(dps));
				var clientes = mockConstruction(AdnHttpClient.class, (cliente, contexto) ->
						when(cliente.getDps(url, dps.id)).thenReturn(new AdnHttpClient.Response(404, "")))) {
			dados.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class))).thenReturn(ws);
			// Sem chave, a consulta procura a autorização pela DPS e não retransmite.
			assertThatThrownBy(() -> invocar("queryNFSeByRPS", nota))
					.isInstanceOf(InvocationTargetException.class)
					.hasStackTraceContaining("Nenhuma NFS-e encontrada para a DPS.");
			AdnHttpClient cliente = clientes.constructed().get(0);
			verify(cliente).getDps(url, dps.id);
			verify(cliente, never()).postDps(anyString(), anyString());
			verify(nota, never()).saveEx();
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void cancelaNfseEnviandoPedidoAssinadoEAtualizaSituacao(String versao) throws Exception {
		String url = url(versao);
		String chave = chave(versao);
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		MBPartner prestador = mock(MBPartner.class);
		when(nota.getLBR_NFSeID()).thenReturn(chave);
		when(nota.getLBR_NFSeStatus()).thenReturn(X_LBR_NFS.LBR_NFSESTATUS_Normal);
		when(nota.getLBR_NFSeCancelMotivo()).thenReturn("1");
		when(nota.getLBR_JustificativaCancelamentoNFS()).thenReturn("Erro na emissão do documento fiscal");
		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getAD_Org_ID()).thenReturn(0);
		when(prestador.get_ValueAsString("LBR_CNPJ")).thenReturn("12345678000195");

		AdnHttpClient.Response resposta = new AdnHttpClient.Response(200, evento(versao, "101101"));
		try (MockedStatic<MLBRNFSeWS> webservices = mockStatic(MLBRNFSeWS.class);
				MockedStatic<DPSXmlBuilder> dadosDps = mockStatic(DPSXmlBuilder.class);
				MockedStatic<MOrgInfo> orgs = mockStatic(MOrgInfo.class);
				MockedStatic<AssinaturaDigital> assinaturas = mockStatic(AssinaturaDigital.class);
				MockedStatic<AttachmentUtil> anexos = mockStatic(AttachmentUtil.class);
				MockedConstruction<AdnHttpClient> clientes = mockConstruction(AdnHttpClient.class,
						(client, contexto) -> when(client.postEvento(anyString(), anyString(), anyString()))
								.thenReturn(resposta))) {
			dadosDps.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			dadosDps.when(() -> DPSXmlBuilder.getPrestador(nota)).thenReturn(prestador);
			dadosDps.when(() -> DPSXmlBuilder.cnpj("12345678000195")).thenReturn("12345678000195");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class)))
					.thenReturn(ws);
			orgs.when(() -> MOrgInfo.get(nullable(Properties.class), eq(0), nullable(String.class)))
					.thenReturn(orgInfo);
			assinaturas.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), eq(orgInfo),
					eq(AssinaturaDigital.PEDIDO_EVENTO_NFSE)))
					.thenReturn(new StringBuilder("<PEDIDO_ASSINADO/>"));

			invocar("cancelNFSe", nota);

			ArgumentCaptor<StringBuilder> xml = ArgumentCaptor.forClass(StringBuilder.class);
			assinaturas.verify(() -> AssinaturaDigital.Assinar(xml.capture(), eq(orgInfo),
					eq(AssinaturaDigital.PEDIDO_EVENTO_NFSE)));
			assertThat(xml.getValue().toString()).contains("<pedRegEvento", "<infPedReg Id=", "</infPedReg>",
						"versao=\"" + versao + "\"", "<tpAmb>2</tpAmb>", "<chNFSe>" + chave + "</chNFSe>")
					.doesNotContain("<infEvento");
			verify(clientes.constructed().get(0)).postEvento(url, chave, "<PEDIDO_ASSINADO/>");
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
			verify(nota).saveEx();
			anexos.verify(() -> AttachmentUtil.put(eq(nota), eq("Evento-Cancelamento-" + chave + ".xml"), any(byte[].class)));
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void rejeitaEventoAusenteOuDivergente(String versao) throws Exception {
		String chave = chave(versao);
		String resposta = evento(versao, "101101");
		assertThatThrownBy(() -> EventoRegistrado.conferir("{}", chave, "101101", "2")).hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, "3".repeat(50), "101101", "2"))
				.hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, chave, "105102", "2")).hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, chave, "101101", "1")).hasMessageContaining("Evento");
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void consultaReconheceSubstituicaoExterna(String versao) throws Exception {
		String url = url(versao);
		String chave = chave(versao);
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getLBR_NFSeID()).thenReturn(chave);
		String xml = retorno(dados(versao), chave);
		var autorizacao = new AdnHttpClient.Response(200, "{\"nfseXmlGZipB64\":\"" + AdnHttpClient.gzipBase64(xml) + "\"}");
		var substituicao = new AdnHttpClient.Response(200, evento(versao, "105102"));
		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dados = mockStatic(DPSXmlBuilder.class);
				var anexos = mockStatic(AttachmentUtil.class);
				var clientes = mockConstruction(AdnHttpClient.class, (cliente, contexto) -> {
					when(cliente.getNfse(url, chave)).thenReturn(autorizacao);
					when(cliente.getEvento(url, chave, "105102", 1)).thenReturn(substituicao);
				})) {
			dados.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class))).thenReturn(ws);
			invocar("queryNFSeByRPS", nota);
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Substituída);
			verify(clientes.constructed().get(0)).getEvento(url, chave, "105102", 1);
			anexos.verify(() -> AttachmentUtil.put(eq(nota), eq("Evento-Cancelamento-" + chave + ".xml"), any(byte[].class)));
		}
	}

	@Test
	void cnpjPreservaLetrasERejeitaFormatoInvalido() {
		assertThat(DPSXmlBuilder.cnpj("12.ABC.345/01DE-35")).isEqualTo("12ABC34501DE35");
		assertThat(DPSXmlBuilder.cnpj("12abc34501de35")).isEqualTo("12ABC34501DE35");
		assertThat(DPSXmlBuilder.cnpj("12.345.678/0001-95")).isEqualTo("12345678000195");
		assertThat(DPSXmlBuilder.cnpj("12ABC34501DEAB")).isEmpty();
		assertThat(DPSXmlBuilder.cnpj("123")).isEmpty();
		assertThat(DPSXmlBuilder.cnpj(null)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void cancelamentoSemRespostaConfirmaPeloEvento(String versao) throws Exception {
		var consulta = new AdnHttpClient.Response(200, evento(versao, "101101"));
		MLBRNFS nota = cancelar(versao, null, consulta, null);
		verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
		verify(nota).saveEx();
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void cancelamentoSemRespostaESemEventoMantemSituacao(String versao) throws Exception {
		var consulta = new AdnHttpClient.Response(404, "");
		MLBRNFS nota = cancelar(versao, null, consulta, "Cancelamento sem confirmação");
		verify(nota, never()).setLBR_NFSeStatus(anyString());
		verify(nota, never()).saveEx();
	}

	@ParameterizedTest
	@ValueSource(strings = {"1.01", "1.02"})
	void cancelamentoRecusadoComEventoRegistradoAtualizaNota(String versao) throws Exception {
		var recusa = new AdnHttpClient.Response(400, "{}");
		var consulta = new AdnHttpClient.Response(200, evento(versao, "101101"));
		MLBRNFS nota = cancelar(versao, recusa, consulta, null);
		verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
	}

	/** Executa o cancelamento; envio nulo simula a perda da resposta. */
	private static MLBRNFS cancelar(String versao, AdnHttpClient.Response envio, AdnHttpClient.Response consulta,
			String erroEsperado) throws Exception {
		String url = url(versao);
		String chave = chave(versao);
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = webservice(versao);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		MBPartner prestador = mock(MBPartner.class);
		when(nota.getLBR_NFSeID()).thenReturn(chave);
		when(nota.getLBR_NFSeStatus()).thenReturn(X_LBR_NFS.LBR_NFSESTATUS_Normal);
		when(nota.getLBR_NFSeCancelMotivo()).thenReturn("1");
		when(nota.getLBR_JustificativaCancelamentoNFS()).thenReturn("Erro na emissão do documento fiscal");
		when(nota.getNFSConfig()).thenReturn(config);
		when(prestador.get_ValueAsString("LBR_CNPJ")).thenReturn("12345678000195");

		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dados = mockStatic(DPSXmlBuilder.class);
				var orgs = mockStatic(MOrgInfo.class);
				var assinaturas = mockStatic(AssinaturaDigital.class);
				var anexos = mockStatic(AttachmentUtil.class);
				var clientes = mockConstruction(AdnHttpClient.class, (cliente, contexto) -> {
					if (envio == null)
						when(cliente.postEvento(anyString(), anyString(), anyString()))
								.thenThrow(new IOException("timeout"));
					else
						when(cliente.postEvento(anyString(), anyString(), anyString())).thenReturn(envio);
					when(cliente.getEvento(url, chave, "101101", 1)).thenReturn(consulta);
				})) {
			dados.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			dados.when(() -> DPSXmlBuilder.getPrestador(nota)).thenReturn(prestador);
			dados.when(() -> DPSXmlBuilder.cnpj("12345678000195")).thenReturn("12345678000195");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class))).thenReturn(ws);
			orgs.when(() -> MOrgInfo.get(nullable(Properties.class), eq(0), nullable(String.class)))
					.thenReturn(orgInfo);
			assinaturas.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), eq(orgInfo),
					eq(AssinaturaDigital.PEDIDO_EVENTO_NFSE)))
					.thenReturn(new StringBuilder("<PEDIDO_ASSINADO/>"));

			if (erroEsperado == null)
				invocar("cancelNFSe", nota);
			else
				assertThatThrownBy(() -> invocar("cancelNFSe", nota))
						.isInstanceOf(InvocationTargetException.class)
						.hasStackTraceContaining(erroEsperado);
		}
		return nota;
	}

	// Assinatura estrutural sintética para validar o envelope contra o XSD.
	private static String evento(String versao, String tipo) throws Exception {
		String chave = chave(versao);
		String detalhe = tipo.equals("101101")
				? "<xDesc>Cancelamento de NFS-e</xDesc><cMotivo>1</cMotivo><xMotivo>Erro na emissão do documento fiscal</xMotivo>"
				: "<xDesc>Cancelamento de NFS-e por Substituição</xDesc><cMotivo>01</cMotivo><chSubstituta>"
						+ "3".repeat(50) + "</chSubstituta>";
		String xml = """
				<evento xmlns="http://www.sped.fazenda.gov.br/nfse" versao="%4$s">
				  <infEvento Id="EVT%1$s%2$s001">
				    <verAplic>teste</verAplic><ambGer>2</ambGer><nSeqEvento>001</nSeqEvento>
				    <dhProc>2026-01-10T11:00:00-03:00</dhProc><nDFSe>1</nDFSe>
				    <pedRegEvento versao="%4$s"><infPedReg Id="PRE%1$s%2$s">
				      <tpAmb>2</tpAmb><verAplic>teste</verAplic><dhEvento>2026-01-10T11:00:00-03:00</dhEvento>
				      <CNPJAutor>22222222222222</CNPJAutor><chNFSe>%1$s</chNFSe><e%2$s>%3$s</e%2$s>
				    </infPedReg></pedRegEvento>
				  </infEvento>
				  <Signature xmlns="http://www.w3.org/2000/09/xmldsig#">
				    <SignedInfo><CanonicalizationMethod Algorithm="urn:teste"/><SignatureMethod Algorithm="urn:teste"/>
				      <Reference><DigestMethod Algorithm="urn:teste"/><DigestValue>AA==</DigestValue></Reference>
				    </SignedInfo><SignatureValue>AA==</SignatureValue>
				  </Signature>
				</evento>
				""".formatted(chave, tipo, detalhe, versao);
		return "{\"eventoXmlGZipB64\":\"" + AdnHttpClient.gzipBase64(xml) + "\"}";
	}

	private static void invocar(String metodo, MLBRNFS nota) throws Exception {
		Class<?> tipo = FrameworkUtil.getBundle(NFSeNacionalFactory.class)
				.loadClass("org.idempierelbr.nfs.nacional.NFSeNacional");
		Method operacao = tipo.getMethod(metodo, MLBRNFS.class);
		operacao.invoke(tipo.getConstructor().newInstance(), nota);
	}
}
