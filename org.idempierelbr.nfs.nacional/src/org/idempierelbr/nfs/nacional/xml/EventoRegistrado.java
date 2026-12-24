package org.idempierelbr.nfs.nacional.xml;

import static org.idempierelbr.nfs.nacional.xml.NFSeAutorizada.filho;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.nfs.nacional.util.AdnHttpClient;
import org.w3c.dom.Element;
import org.w3c.dom.ls.DOMImplementationLS;

import com.google.gson.JsonParser;

/** Confere o evento registrado pela Sefin antes de alterar a situação local da nota. */
public final class EventoRegistrado {
	private static Schema schema;

	private EventoRegistrado() {
	}

	public static String conferir(String resposta, String chave, String tipo, String ambiente) {
		try {
			var json = JsonParser.parseString(resposta).getAsJsonObject();
			String xml = AdnHttpClient.gunzipBase64(json.get("eventoXmlGZipB64").getAsString());
			var documento = NFSeAutorizada.lerXml(xml);
			schema().newValidator().validate(new DOMSource(documento));
			Element evento = filho(documento.getDocumentElement(), "infEvento", true);
			Element pedido = filho(filho(evento, "pedRegEvento", true), "infPedReg", true);
			// TSIdEvento e TSIdPedRegEvt do leiaute 1.01. Cancelamento é evento único.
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

	private static synchronized Schema schema() throws Exception {
		if (schema == null) {
			SchemaFactory fabrica = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
			fabrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "bundleentry,bundleresource,file,jar");
			fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			var ls = (DOMImplementationLS) DocumentBuilderFactory.newInstance().newDocumentBuilder()
					.getDOMImplementation();
			// O XSD de assinatura inclui um DTD externo dispensável. Não acessar a rede.
			fabrica.setResourceResolver((tipo, ns, id, sistema, base) -> {
				if (sistema == null || !sistema.endsWith("XMLSchema.dtd"))
					return null;
				var entrada = ls.createLSInput();
				entrada.setStringData("<!-- DTD externo dispensado -->");
				return entrada;
			});
			schema = fabrica.newSchema(EventoRegistrado.class.getResource(
					"/org/idempierelbr/nfs/nacional/xsd/evento_v1.01.xsd"));
		}
		return schema;
	}
}
