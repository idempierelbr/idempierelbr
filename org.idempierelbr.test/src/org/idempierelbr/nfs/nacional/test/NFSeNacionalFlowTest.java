package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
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
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.osgi.framework.FrameworkUtil;

class NFSeNacionalFlowTest {

	private static final String URL = "https://nfse.example.test/API/SefinNacional";
	private static final String CHAVE = "2".repeat(50);

	@Test
	void emiteDpsAssinadaEGravaRetornoAutorizado() throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = mock(MLBRNFSeWS.class);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		DPSData dados = DPSXmlWriterTest.dadosBasicos();
		String xmlAutorizado = DPSXmlWriterTest.retorno(dados);
		String body = "{\"chaveAcesso\":\"" + CHAVE + "\",\"nfseXmlGZipB64\":\""
				+ AdnHttpClient.gzipBase64(xmlAutorizado) + "\"}";
		AdnHttpClient.Response resposta = new AdnHttpClient.Response(200, body);

		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getLBR_NFSeID()).thenReturn(null);
		when(ws.getURL()).thenReturn(URL);

		try (MockedStatic<MLBRNFSeWS> webservices = mockStatic(MLBRNFSeWS.class);
				MockedStatic<DPSXmlBuilder> dadosDps = mockStatic(DPSXmlBuilder.class);
				MockedStatic<MOrgInfo> orgs = mockStatic(MOrgInfo.class);
				MockedStatic<AssinaturaDigital> assinaturas = mockStatic(AssinaturaDigital.class);
				MockedStatic<AttachmentUtil> anexos = mockStatic(AttachmentUtil.class);
				MockedConstruction<DPSXmlBuilder> builders = mockConstruction(DPSXmlBuilder.class,
						(builder, contexto) -> when(builder.buildData()).thenReturn(dados));
				MockedConstruction<AdnHttpClient> clientes = mockConstruction(AdnHttpClient.class,
						(client, contexto) -> when(client.postDps(anyString(), anyString())).thenReturn(resposta))) {
			dadosDps.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class)))
					.thenReturn(ws);
			orgs.when(() -> MOrgInfo.get(nullable(Properties.class), eq(0), nullable(String.class)))
					.thenReturn(orgInfo);
			anexos.when(() -> AttachmentUtil.nfseXmlName(CHAVE)).thenReturn("NFSe-" + CHAVE + ".xml");
			assinaturas.when(() -> AssinaturaDigital.Assinar(any(StringBuilder.class), eq(orgInfo),
					eq(AssinaturaDigital.DPS))).thenReturn(new StringBuilder("<DPS_ASSINADA/>"));

			invocar("sendNFSe", nota);

			ArgumentCaptor<StringBuilder> xml = ArgumentCaptor.forClass(StringBuilder.class);
			assinaturas.verify(() -> AssinaturaDigital.Assinar(xml.capture(), eq(orgInfo), eq(AssinaturaDigital.DPS)));
			assertThat(xml.getValue().toString()).startsWith("<?xml").contains("<infDPS ");
			verify(clientes.constructed().get(0)).postDps(URL, "<DPS_ASSINADA/>");
			verify(nota).setLBR_NFSeID(CHAVE);
			verify(nota).setLBR_NFSeNumero("1");
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Normal);
			verify(nota).saveEx();
			assertThat(builders.constructed()).hasSize(1);
		}
	}

	@Test
	void cancelaNfseEnviandoPedidoAssinadoEAtualizaSituacao() throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = mock(MLBRNFSeWS.class);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		MBPartner prestador = mock(MBPartner.class);
		when(nota.getLBR_NFSeID()).thenReturn(CHAVE);
		when(nota.getLBR_NFSeStatus()).thenReturn(X_LBR_NFS.LBR_NFSESTATUS_Normal);
		when(nota.getLBR_NFSeCancelMotivo()).thenReturn("1");
		when(nota.getLBR_JustificativaCancelamentoNFS()).thenReturn("Erro na emissão do documento fiscal");
		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getAD_Org_ID()).thenReturn(0);
		when(ws.getURL()).thenReturn(URL);
		when(prestador.get_ValueAsString("LBR_CNPJ")).thenReturn("12345678000195");

		AdnHttpClient.Response resposta = new AdnHttpClient.Response(200, evento("101101"));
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
			assertThat(xml.getValue().toString()).contains("<pedRegEvento", "<infPedReg Id=", "</infPedReg>")
					.doesNotContain("<infEvento");
			verify(clientes.constructed().get(0)).postEvento(URL, CHAVE, "<PEDIDO_ASSINADO/>");
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
			verify(nota).saveEx();
			anexos.verify(() -> AttachmentUtil.put(eq(nota), eq("Evento-Cancelamento-" + CHAVE + ".xml"), any(byte[].class)));
		}
	}

	@Test
	void rejeitaEventoAusenteOuDivergente() throws Exception {
		String resposta = evento("101101");
		assertThatThrownBy(() -> EventoRegistrado.conferir("{}", CHAVE, "101101", "2")).hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, "3".repeat(50), "101101", "2"))
				.hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, CHAVE, "105102", "2")).hasMessageContaining("Evento");
		assertThatThrownBy(() -> EventoRegistrado.conferir(resposta, CHAVE, "101101", "1")).hasMessageContaining("Evento");
	}

	@Test
	void consultaReconheceSubstituicaoExterna() throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = mock(MLBRNFSeWS.class);
		when(nota.getNFSConfig()).thenReturn(config);
		when(nota.getLBR_NFSeID()).thenReturn(CHAVE);
		when(ws.getURL()).thenReturn(URL);
		String xml = DPSXmlWriterTest.retorno(DPSXmlWriterTest.dadosBasicos());
		var autorizacao = new AdnHttpClient.Response(200, "{\"nfseXmlGZipB64\":\"" + AdnHttpClient.gzipBase64(xml) + "\"}");
		var substituicao = new AdnHttpClient.Response(200, evento("105102"));
		try (var webservices = mockStatic(MLBRNFSeWS.class);
				var dados = mockStatic(DPSXmlBuilder.class);
				var anexos = mockStatic(AttachmentUtil.class);
				var clientes = mockConstruction(AdnHttpClient.class, (cliente, contexto) -> {
					when(cliente.getNfse(URL, CHAVE)).thenReturn(autorizacao);
					when(cliente.getEvento(URL, CHAVE, "105102", 1)).thenReturn(substituicao);
				})) {
			dados.when(() -> DPSXmlBuilder.getAmbiente(nota)).thenReturn("2");
			webservices.when(() -> MLBRNFSeWS.getWS(nullable(Properties.class), eq(config), eq("2"),
					nullable(String.class))).thenReturn(ws);
			invocar("queryNFSeByRPS", nota);
			verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Substituída);
			verify(clientes.constructed().get(0)).getEvento(URL, CHAVE, "105102", 1);
			anexos.verify(() -> AttachmentUtil.put(eq(nota), eq("Evento-Cancelamento-" + CHAVE + ".xml"), any(byte[].class)));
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

	@Test
	void cancelamentoSemRespostaConfirmaPeloEvento() throws Exception {
		var consulta = new AdnHttpClient.Response(200, evento("101101"));
		MLBRNFS nota = cancelar(null, consulta, null);
		verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
		verify(nota).saveEx();
	}

	@Test
	void cancelamentoSemRespostaESemEventoMantemSituacao() throws Exception {
		var consulta = new AdnHttpClient.Response(404, "");
		MLBRNFS nota = cancelar(null, consulta, "Cancelamento sem confirmação");
		verify(nota, never()).setLBR_NFSeStatus(anyString());
		verify(nota, never()).saveEx();
	}

	@Test
	void cancelamentoRecusadoComEventoRegistradoAtualizaNota() throws Exception {
		var recusa = new AdnHttpClient.Response(400, "{}");
		var consulta = new AdnHttpClient.Response(200, evento("101101"));
		MLBRNFS nota = cancelar(recusa, consulta, null);
		verify(nota).setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
	}

	/** Executa o cancelamento; envio nulo simula a perda da resposta. */
	private static MLBRNFS cancelar(AdnHttpClient.Response envio, AdnHttpClient.Response consulta,
			String erroEsperado) throws Exception {
		MLBRNFS nota = mock(MLBRNFS.class);
		MLBRNFSConfig config = mock(MLBRNFSConfig.class);
		MLBRNFSeWS ws = mock(MLBRNFSeWS.class);
		MOrgInfo orgInfo = mock(MOrgInfo.class);
		MBPartner prestador = mock(MBPartner.class);
		when(nota.getLBR_NFSeID()).thenReturn(CHAVE);
		when(nota.getLBR_NFSeStatus()).thenReturn(X_LBR_NFS.LBR_NFSESTATUS_Normal);
		when(nota.getLBR_NFSeCancelMotivo()).thenReturn("1");
		when(nota.getLBR_JustificativaCancelamentoNFS()).thenReturn("Erro na emissão do documento fiscal");
		when(nota.getNFSConfig()).thenReturn(config);
		when(ws.getURL()).thenReturn(URL);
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
					when(cliente.getEvento(URL, CHAVE, "101101", 1)).thenReturn(consulta);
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
	private static String evento(String tipo) throws Exception {
		String detalhe = tipo.equals("101101")
				? "<xDesc>Cancelamento de NFS-e</xDesc><cMotivo>1</cMotivo><xMotivo>Erro na emissão do documento fiscal</xMotivo>"
				: "<xDesc>Cancelamento de NFS-e por Substituição</xDesc><cMotivo>01</cMotivo><chSubstituta>"
						+ "3".repeat(50) + "</chSubstituta>";
		String xml = """
				<evento xmlns="http://www.sped.fazenda.gov.br/nfse" versao="1.01">
				  <infEvento Id="EVT%1$s%2$s001">
				    <verAplic>teste</verAplic><ambGer>2</ambGer><nSeqEvento>001</nSeqEvento>
				    <dhProc>2026-01-10T11:00:00-03:00</dhProc><nDFSe>1</nDFSe>
				    <pedRegEvento versao="1.01"><infPedReg Id="PRE%1$s%2$s">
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
				""".formatted(CHAVE, tipo, detalhe);
		return "{\"eventoXmlGZipB64\":\"" + AdnHttpClient.gzipBase64(xml) + "\"}";
	}

	private static void invocar(String metodo, MLBRNFS nota) throws Exception {
		Class<?> tipo = FrameworkUtil.getBundle(NFSeNacionalFactory.class)
				.loadClass("org.idempierelbr.nfs.nacional.NFSeNacional");
		Method operacao = tipo.getMethod(metodo, MLBRNFS.class);
		operacao.invoke(tipo.getConstructor().newInstance(), nota);
	}
}
