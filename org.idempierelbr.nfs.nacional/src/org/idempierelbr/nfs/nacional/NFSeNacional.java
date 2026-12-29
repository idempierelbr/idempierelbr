package org.idempierelbr.nfs.nacional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import org.compiere.model.MBPartner;
import org.compiere.model.MOrgInfo;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.idempierelbr.base.model.CancelamentoNacional;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.base.model.MLBRNFSLot;
import org.idempierelbr.base.model.MLBRNFSeWS;
import org.idempierelbr.base.model.X_LBR_NFS;
import org.idempierelbr.base.model.X_LBR_NFSeWS;
import org.idempierelbr.nfe.util.AssinaturaDigital;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil;
import org.idempierelbr.nfs.nacional.util.AdnHttpClient;
import org.idempierelbr.nfs.nacional.util.AttachmentUtil;
import org.idempierelbr.nfs.nacional.xml.CancelamentoData;
import org.idempierelbr.nfs.nacional.xml.DPSData;
import org.idempierelbr.nfs.nacional.xml.DPSXmlBuilder;
import org.idempierelbr.nfs.nacional.xml.DPSXmlWriter;
import org.idempierelbr.nfs.nacional.xml.EventoRegistrado;
import org.idempierelbr.nfs.nacional.xml.EventoXmlWriter;
import org.idempierelbr.nfs.nacional.xml.NFSeAutorizada;
import org.idempierelbr.nfs.nacional.xml.ValidadorNacional;

/**
 * Implementação de {@link INFSe} para o padrão nacional de NFS-e (Sistema
 * Nacional NFS-e / Ambiente de Dados Nacional - ADN), administrado pelo
 * governo federal.
 *
 * Fluxo geral (ver https://www.gov.br/nfse):
 *   1. generateXML  -> monta o DPS e assina digitalmente
 *   2. sendNFSe     -> envia o DPS assinado à Sefin Nacional e grava o
 *                      retorno (número da NFS-e, chave de acesso, XML). Se a
 *                      resposta se perder (timeout) ou o DPS já tiver sido
 *                      processado, recupera a NFS-e pelo Id do DPS.
 *   3. cancelNFSe   -> envia o pedido de registro do evento de cancelamento
 *   4. queryNFSeByRPS -> baixa o XML da NFS-e e atualiza número/situação
 *   5. printDANFE   -> gera o DANFSe a partir do XML autorizado
 *
 * Situação atual:
 *   - generateXML: DPS validada contra o XSD 1.01 ou 1.02 antes da assinatura.
 *   - sendNFSe / cancelNFSe / queryNFSeByRPS: conforme o contrato da API
 *     Sefin Nacional; nunca testados contra a homologação real.
 *   - A autorização da DPS substituta marca a nota original como substituída.
 *   - Lote (sendRPSLot/queryRPSLot) não se aplica ao padrão nacional.
 *
 */
public class NFSeNacional implements INFSe {

	private static final CLogger log = CLogger.getCLogger(NFSeNacional.class);

	/** Mantém a constante pública para os consumidores do plugin. */
	public static final String STATUS_SUBSTITUIDA = X_LBR_NFS.LBR_NFSESTATUS_Substituída;

	private static final String VER_APLIC = "idempierelbr-1.0";

	@Override
	public String generateXML(MLBRNFS m_nfs) throws Exception {
		MLBRNFSeWS ws = getWS(m_nfs, getConfig(m_nfs));
		return signDps(m_nfs, new DPSXmlBuilder(m_nfs, ws.getVersionNo()).buildData());
	}

	@Override
	public void sendNFSe(MLBRNFS m_nfs) throws Exception {

		// Verifica a chave diretamente (hasImmutableStatus depende também da
		// flag LBR_IsDocIssuedByOrg e deixaria reenviar uma nota autorizada)
		if (hasChave(m_nfs))
			throw new Exception("NFS-e já transmitida.");

		MLBRNFSConfig config = getConfig(m_nfs);
		MLBRNFSeWS ws = getWS(m_nfs, config);

		DPSData dps = new DPSXmlBuilder(m_nfs, ws.getVersionNo()).buildData();
		String xmlAssinado = signDps(m_nfs, dps);

		AdnHttpClient client = new AdnHttpClient(m_nfs.getCtx(), m_nfs.getAD_Org_ID());
		AdnHttpClient.Response resp;
		try {
			resp = client.postDps(ws.getURL(), xmlAssinado);
		} catch (IOException e) {
			log.warning("Falha de comunicação ao enviar a nota " + m_nfs.get_ID() + ". Consultando a DPS.");
			if (recoverByDpsId(m_nfs, client, ws.getURL(), dps))
				return;
			throw new Exception("Envio sem confirmação. Consulte a DPS antes de reenviar.");
		}

		if (!resp.isSuccess()) {
			// Uma rejeição fiscal não autoriza a vinculação de uma emissão anterior.
			if ((resp.status == 408 || resp.status == 409 || resp.status >= 500)
					&& recoverByDpsId(m_nfs, client, ws.getURL(), dps))
				return;
			throw new Exception("Falha no envio da DPS (" + resp.diagnostico() + "). Consulte a nota antes de reenviar.");
		}

		String chave = AdnHttpClient.jsonString(resp.body, "chaveAcesso");
		String xml = obterXml(resp);
		salvarRetorno(m_nfs, chave, xml, dps);
	}

	@Override
	public void cancelNFSe(MLBRNFS m_nfs) throws Exception {

		if (!hasChave(m_nfs))
			throw new Exception("NFS-e ainda não foi transmitida, não há o que cancelar");
		if (X_LBR_NFS.LBR_NFSESTATUS_Cancelado.equals(m_nfs.getLBR_NFSeStatus()))
			throw new Exception("NFS-e já está cancelada");
		if (STATUS_SUBSTITUIDA.equals(m_nfs.getLBR_NFSeStatus()))
			throw new Exception("NFS-e já substituída. Confira a nota substituta.");

		CancelamentoNacional motivo = new CancelamentoNacional(
				m_nfs.getLBR_NFSeCancelMotivo(), m_nfs.getLBR_JustificativaCancelamentoNFS());
		CancelamentoData d = new CancelamentoData();
		d.cMotivo = motivo.codigo();
		d.xMotivo = motivo.justificativa();

		MLBRNFSConfig config = getConfig(m_nfs);
		MLBRNFSeWS ws = getWS(m_nfs, config);
		String chave = m_nfs.getLBR_NFSeID();

		d.versao = ValidadorNacional.versao(ws.getVersionNo());
		if (!ValidadorNacional.chaveValida(chave, d.versao))
			throw new Exception("Chave incompatível com a versão do serviço de cancelamento.");
		d.idPedReg = EventoXmlWriter.buildIdPedReg(chave);
		d.tpAmb = DPSXmlBuilder.getAmbiente(m_nfs);
		d.verAplic = VER_APLIC;
		d.dhEvento = nowOffset();
		d.chNFSe = chave;

		MBPartner prestador = DPSXmlBuilder.getPrestador(m_nfs);
		String cnpj = DPSXmlBuilder.cnpj(prestador.get_ValueAsString("LBR_CNPJ"));
		if (cnpj.length() == 14)
			d.cnpjAutor = cnpj;
		else {
			d.cpfAutor = DPSXmlBuilder.digits(prestador.get_ValueAsString("LBR_CPF"));
			if (d.cpfAutor.length() != 11)
				throw new Exception("Prestador sem CNPJ/CPF válido para autoria do evento");
		}

		MOrgInfo orgInfo = MOrgInfo.get(m_nfs.getCtx(), m_nfs.getAD_Org_ID(), m_nfs.get_TrxName());
		String pedido = EventoXmlWriter.toXml(d);
		ValidadorNacional.validarPedido(pedido, d.versao);
		String signed = AssinaturaDigital.Assinar(new StringBuilder(pedido), orgInfo,
				AssinaturaDigital.PEDIDO_EVENTO_NFSE).toString();

		AdnHttpClient client = new AdnHttpClient(m_nfs.getCtx(), m_nfs.getAD_Org_ID());
		AdnHttpClient.Response resp;
		try {
			resp = client.postEvento(ws.getURL(), chave, signed);
		} catch (IOException e) {
			log.warning("Falha de comunicação ao cancelar a nota " + m_nfs.get_ID() + ". Consultando o evento.");
			if (recoverCancelamento(m_nfs, client, ws.getURL(), chave, d.tpAmb))
				return;
			throw new Exception("Cancelamento sem confirmação. Tente novamente em alguns instantes.");
		}

		if (!resp.isSuccess()) {
			// O evento pode já ter sido registrado em uma tentativa anterior.
			if (recoverCancelamento(m_nfs, client, ws.getURL(), chave, d.tpAmb))
				return;
			throw new Exception("Sefin Nacional rejeitou o cancelamento (" + resp.diagnostico() + ").");
		}

		confirmarCancelamento(m_nfs, resp, chave, d.tpAmb);
	}

	/** Confirma o cancelamento somente se o evento estiver registrado na Sefin. */
	private boolean recoverCancelamento(MLBRNFS nota, AdnHttpClient client, String url, String chave,
			String ambiente) throws Exception {
		AdnHttpClient.Response consulta;
		try {
			consulta = client.getEvento(url, chave, EventoXmlWriter.COD_EVENTO_CANCELAMENTO, 1);
		} catch (IOException e) {
			return false;
		}
		if (!consulta.isSuccess())
			return false;
		confirmarCancelamento(nota, consulta, chave, ambiente);
		return true;
	}

	private void confirmarCancelamento(MLBRNFS nota, AdnHttpClient.Response resposta, String chave,
			String ambiente) throws Exception {
		String evento = EventoRegistrado.conferir(resposta.body, chave, EventoXmlWriter.COD_EVENTO_CANCELAMENTO,
				ambiente);
		nota.setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
		nota.saveEx();
		anexarEvento(nota, evento);

		log.info("Cancelamento confirmado para a nota " + nota.get_ID());
	}

	@Override
	public void sendRPSLot(MLBRNFSLot m_nfslot) throws Exception {
		throw new UnsupportedOperationException(
				"O padrão nacional gera a NFS-e de forma síncrona (POST /nfse), sem lote de RPS. Use o envio individual.");
	}

	@Override
	public void queryRPSLot(MLBRNFSLot m_nfslot) throws Exception {
		throw new UnsupportedOperationException(
				"O padrão nacional não usa lote de RPS; não há consulta de lote.");
	}

	@Override
	public void substituteNFSe(MLBRNFS m_nfs) throws Exception {

		if (m_nfs.getLBR_NFSeSubstituida() == null || m_nfs.getLBR_NFSeSubstituida().trim().isEmpty())
			throw new Exception("Informe LBR_NFSeSubstituida com a chave de acesso (50 caracteres) da NFS-e a substituir");

		// No padrão nacional a substituição NÃO é um evento: é um DPS novo,
		// igual a qualquer outro, só que com o grupo <subst> preenchido
		// (chSubstda/cMotivo/xMotivo). O DPSXmlBuilder já adiciona esse
		// grupo sozinho quando LBR_NFSeSubstituida está preenchido, então o
		// fluxo de envio é o mesmo do sendNFSe.
		sendNFSe(m_nfs);
	}

	/** A falha ao atualizar a original não deve desfazer a autorização da substituta. */
	private void marcarSubstituida(MLBRNFS nova, String chaveSubstituida) {
		if (!ValidadorNacional.chaveValida(chaveSubstituida, "1.02")
				|| chaveSubstituida.equals(nova.getLBR_NFSeID()))
			return;

		try {
			MLBRNFS antiga = new Query(nova.getCtx(), MLBRNFS.Table_Name,
					MLBRNFS.COLUMNNAME_LBR_NFSeID + "=? AND " + MLBRNFS.COLUMNNAME_LBR_NFS_ID + "<>?",
					nova.get_TrxName())
					.setClient_ID()
					.setParameters(chaveSubstituida, nova.get_ID())
					.first();

			// A nota pode ter sido emitida fora do sistema ou já estar cancelada.
			if (antiga == null || X_LBR_NFS.LBR_NFSESTATUS_Cancelado.equals(antiga.getLBR_NFSeStatus())
					|| STATUS_SUBSTITUIDA.equals(antiga.getLBR_NFSeStatus()))
				return;

			antiga.setLBR_NFSeStatus(STATUS_SUBSTITUIDA);
			antiga.saveEx();
		} catch (Exception e) {
			log.severe("NFS-e autorizada. Verifique o status da nota original da substituta "
					+ nova.get_ID() + " (" + e.getClass().getSimpleName() + ").");
		}
	}

	@Override
	public void printDANFE(MLBRNFS m_nfs) throws Exception {

		byte[] pdf = DanfeNacionalUtil.gerarDanfePdf(m_nfs);
		AttachmentUtil.put(m_nfs, "DANFSe-" + m_nfs.getLBR_NFSeID() + ".pdf", pdf);
	}

	/**
	 * Consulta a NFS-e pela chave de acesso: baixa o XML autorizado (anexando-o
	 * se ainda não estiver anexado, como quando a nota foi recuperada sem o
	 * XML), preenche o número e marca a nota como cancelada se houver evento
	 * de cancelamento registrado.
	 */
	@Override
	public void queryNFSeByRPS(MLBRNFS m_nfs) throws Exception {

		MLBRNFSConfig config = getConfig(m_nfs);
		MLBRNFSeWS ws = getWS(m_nfs, config);
		AdnHttpClient client = new AdnHttpClient(m_nfs.getCtx(), m_nfs.getAD_Org_ID());

		// Sem chave: talvez o envio tenha se perdido; procura pelo Id do DPS
		if (!hasChave(m_nfs)) {
			DPSData dps = new DPSXmlBuilder(m_nfs, ws.getVersionNo()).buildData();
			if (!recoverByDpsId(m_nfs, client, ws.getURL(), dps))
				throw new Exception("Nenhuma NFS-e encontrada para a DPS.");
			consultarEventos(m_nfs, client, ws.getURL());
			return;
		}

		String chave = m_nfs.getLBR_NFSeID();
		if (!ValidadorNacional.chaveValida(chave, ValidadorNacional.versao(ws.getVersionNo())))
			throw new Exception("Chave incompatível com a versão do serviço de consulta.");
		AdnHttpClient.Response resp = client.getNfse(ws.getURL(), chave);
		if (!resp.isSuccess())
			throw new Exception("Consulta rejeitada (" + resp.diagnostico() + ").");

		String nfseXml = obterXml(resp);
		NFSeAutorizada retorno = NFSeAutorizada.conferir(nfseXml, chave, null);
		if (m_nfs.getLBR_NFSeNumero() == null || m_nfs.getLBR_NFSeNumero().isEmpty())
			m_nfs.setLBR_NFSeNumero(retorno.numero());
		AttachmentUtil.put(m_nfs, AttachmentUtil.nfseXmlName(chave), nfseXml.getBytes(StandardCharsets.UTF_8));

		m_nfs.saveEx();
		marcarSubstituida(m_nfs, retorno.substituida());
		consultarEventos(m_nfs, client, ws.getURL());
	}

	private void consultarEventos(MLBRNFS nota, AdnHttpClient client, String url) throws Exception {
		String chave = nota.getLBR_NFSeID();
		for (String tipo : new String[] { EventoXmlWriter.COD_EVENTO_SUBSTITUICAO,
				EventoXmlWriter.COD_EVENTO_CANCELAMENTO }) {
			AdnHttpClient.Response resposta = client.getEvento(url, chave, tipo, 1);
			if (resposta.status == 404)
				continue;
			if (!resposta.isSuccess())
				throw new Exception("Falha ao consultar evento da NFS-e (" + resposta.diagnostico() + ").");
			String xml = EventoRegistrado.conferir(resposta.body, chave, tipo, DPSXmlBuilder.getAmbiente(nota));
			nota.setLBR_NFSeStatus(EventoXmlWriter.COD_EVENTO_SUBSTITUICAO.equals(tipo)
					? STATUS_SUBSTITUIDA : X_LBR_NFS.LBR_NFSESTATUS_Cancelado);
			nota.saveEx();
			anexarEvento(nota, xml);
			return;
		}
	}

	private static void anexarEvento(MLBRNFS nota, String xml) {
		try {
			AttachmentUtil.put(nota, "Evento-Cancelamento-" + nota.getLBR_NFSeID() + ".xml",
					xml.getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			log.severe("Falha ao anexar o evento de cancelamento à nota " + nota.get_ID());
		}
	}

	// -------------------------------------------------------------------

	private String signDps(MLBRNFS m_nfs, DPSData dps) throws Exception {
		MOrgInfo orgInfo = MOrgInfo.get(m_nfs.getCtx(), m_nfs.getAD_Org_ID(), m_nfs.get_TrxName());
		String xml = DPSXmlWriter.toXml(dps);
		ValidadorNacional.validarDps(xml, dps.versao);
		return AssinaturaDigital.Assinar(new StringBuilder(xml), orgInfo,
				AssinaturaDigital.DPS).toString();
	}

	private boolean recoverByDpsId(MLBRNFS nota, AdnHttpClient client, String baseUrl, DPSData dps) throws Exception {
		AdnHttpClient.Response consulta = client.getDps(baseUrl, dps.id);
		if (consulta.status == 404)
			return false;
		if (!consulta.isSuccess())
			throw new Exception("Falha ao consultar a DPS (HTTP " + consulta.status + "). Verifique a autorização.");
		String chave = AdnHttpClient.jsonString(consulta.body, "chaveAcesso");
		if (!ValidadorNacional.chaveValida(chave, dps.versao))
			throw new Exception("Chave inválida na consulta da DPS. Confira a autorização.");
		AdnHttpClient.Response autorizada = client.getNfse(baseUrl, chave);
		if (!autorizada.isSuccess())
			throw new Exception("DPS localizada, mas o XML está indisponível. Consulte novamente antes de reenviar.");
		salvarRetorno(nota, chave, obterXml(autorizada), dps);
		return true;
	}

	private static String obterXml(AdnHttpClient.Response resposta) throws Exception {
		String conteudo = AdnHttpClient.jsonString(resposta.body, "nfseXmlGZipB64");
		if (conteudo == null || conteudo.isBlank())
			throw new Exception("XML ausente no retorno da Sefin. Consulte a autorização antes de reenviar.");
		return AdnHttpClient.gunzipBase64(conteudo);
	}

	private void salvarRetorno(MLBRNFS nota, String chave, String xml, DPSData dps) throws Exception {
		NFSeAutorizada retorno = NFSeAutorizada.conferir(xml, chave, dps);
		try {
			nota.setLBR_NFSeID(chave);
			nota.setLBR_NFSeNumero(retorno.numero());
			nota.setLBR_NFSeStatus(X_LBR_NFS.LBR_NFSESTATUS_Normal);
			nota.saveEx();
			AttachmentUtil.put(nota, AttachmentUtil.nfseXmlName(chave), xml.getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			log.severe("Falha ao gravar a autorização da nota " + nota.get_ID() + " (" + e.getClass().getSimpleName() + ").");
			throw new Exception("NFS-e autorizada. Consulte a DPS para recuperar os dados antes de reenviar.");
		}
		marcarSubstituida(nota, retorno.substituida());
	}

	private static boolean hasChave(MLBRNFS m_nfs) {
		return m_nfs.getLBR_NFSeID() != null && !m_nfs.getLBR_NFSeID().trim().isEmpty();
	}

	/** Data/hora atual no formato AAAA-MM-DDThh:mm:ss+hh:mm */
	private static String nowOffset() {
		return OffsetDateTime.now().withNano(0)
				.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx"));
	}

	private static MLBRNFSConfig getConfig(MLBRNFS m_nfs) throws Exception {
		MLBRNFSConfig config = m_nfs.getNFSConfig();
		if (config == null)
			throw new Exception("LBR_NFSConfig não definido no tipo de documento");
		return config;
	}

	private MLBRNFSeWS getWS(MLBRNFS m_nfs, MLBRNFSConfig config) throws Exception {
		String env = DPSXmlBuilder.getAmbiente(m_nfs);
		MLBRNFSeWS ws = MLBRNFSeWS.getWS(m_nfs.getCtx(), config, env, m_nfs.get_TrxName());
		if (ws == null)
			throw new Exception("Webservice (LBR_NFSeWS) não cadastrado para a configuração de NFS-e e ambiente " + env);
		String versao = ValidadorNacional.versao(ws.getVersionNo());
		String url = ws.getURL();
		if (url == null || url.isBlank())
			throw new Exception("Informe a URL do serviço da NFS-e nacional.");
		// Só a produção tem um endereço por leiaute (Manual dos Municípios, API do Emissor
		// Público 1.3, item 1.6). A homologação tem um endereço único, em /API/SefinNacional.
		String caminho = java.net.URI.create(url).getPath().replaceFirst("/+$", "");
		if (X_LBR_NFSeWS.LBR_NFEENV_Production.equals(env)
				&& (("1.02".equals(versao) && caminho.endsWith("/SefinNacional"))
						|| ("1.01".equals(versao) && caminho.endsWith("/v2"))))
			throw new Exception("A URL e a versão do serviço da NFS-e nacional são incompatíveis.");
		return ws;
	}

}
