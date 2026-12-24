package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

		AdnHttpClient.Response resposta = new AdnHttpClient.Response(200, "{}");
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
			dadosDps.when(() -> DPSXmlBuilder.digits("12345678000195")).thenReturn("12345678000195");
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
			anexos.verifyNoInteractions();
		}
	}

	private static void invocar(String metodo, MLBRNFS nota) throws Exception {
		Class<?> tipo = FrameworkUtil.getBundle(NFSeNacionalFactory.class)
				.loadClass("org.idempierelbr.nfs.nacional.NFSeNacional");
		Method operacao = tipo.getMethod(metodo, MLBRNFS.class);
		operacao.invoke(tipo.getConstructor().newInstance(), nota);
	}
}
