package org.idempierelbr.nfs.nacional.xml;

import static org.idempierelbr.nfs.nacional.xml.NFSeAutorizada.filho;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.nfs.nacional.util.AdnHttpClient;
import org.w3c.dom.Element;

import com.google.gson.JsonParser;

/** Confere o evento registrado pela Sefin antes de alterar a situação local da nota. */
public final class EventoRegistrado {
	private EventoRegistrado() {
	}

	public static String conferir(String resposta, String chave, String tipo, String ambiente) {
		try {
			var json = JsonParser.parseString(resposta).getAsJsonObject();
			String xml = AdnHttpClient.gunzipBase64(json.get("eventoXmlGZipB64").getAsString());
			var documento = NFSeAutorizada.lerXml(xml);
			ValidadorNacional.validar(documento, "evento", documento.getDocumentElement().getAttribute("versao"));
			Element evento = filho(documento.getDocumentElement(), "infEvento", true);
			Element pedido = filho(filho(evento, "pedRegEvento", true), "infPedReg", true);
			// TSIdEvento e TSIdPedRegEvt dos leiautes 1.01 e 1.02. Cancelamento é evento único.
			if (("EVT" + chave + tipo + "001").equals(evento.getAttribute("Id"))
					&& ("PRE" + chave + tipo).equals(pedido.getAttribute("Id"))
					&& "1".equals(filho(evento, "nSeqEvento", true).getTextContent().replaceFirst("^0+", ""))
					&& chave.equals(filho(pedido, "chNFSe", true).getTextContent())
					&& ambiente.equals(filho(pedido, "tpAmb", true).getTextContent())
					&& filho(pedido, "e" + tipo, false) != null)
				return xml;
		} catch (Exception e) {
			// O texto da exceção do parser pode conter o XML fiscal.
		}
		throw new AdempiereException("Evento ausente, inválido ou divergente. Consulte a NFS-e na Sefin.");
	}
}
