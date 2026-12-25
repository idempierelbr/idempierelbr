package org.idempierelbr.nfs.nacional.xml;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.adempiere.exceptions.AdempiereException;
import org.w3c.dom.Document;
import org.w3c.dom.ls.DOMImplementationLS;

/** Validação local dos leiautes da Sefin com os XSDs do próprio bundle. */
public final class ValidadorNacional {
	private static final Map<String, Schema> schemas = new HashMap<>();

	private ValidadorNacional() {
	}

	public static String versao(String valor) {
		if (valor == null || valor.isBlank())
			return "1.01";
		if ("1.01".equals(valor.trim()) || "1.02".equals(valor.trim()))
			return valor.trim();
		throw new AdempiereException("Informe 1.01 ou 1.02 na versão do serviço da NFS-e nacional.");
	}

	public static boolean chaveValida(String chave, String versao) {
		return chave != null && chave.matches("1.02".equals(versao)
				? "[0-9]{9}[0-9A-Z]{14}[0-9]{22}[0-9A-Z]{4}[0-9]" : "[0-9]{50}");
	}

	public static void validarPedido(String xml, String versao) {
		validar(NFSeAutorizada.lerXml(xml), "pedRegEvento", versao);
	}

	public static void validarDps(String xml, String versao) {
		validar(NFSeAutorizada.lerXml(xml), "DPS", versao);
	}

	static void validar(Document documento, String tipo, String versao) {
		try {
			schema(tipo, versao(versao)).newValidator().validate(new DOMSource(documento));
		} catch (Exception e) {
			// A mensagem do parser pode incluir dados da nota.
			throw new AdempiereException("XML de " + tipo + " incompatível com o XSD nacional " + versao
					+ ". Confira a versão do serviço e os campos da nota.");
		}
	}

	private static synchronized Schema schema(String tipo, String versao) throws Exception {
		String arquivo = (versao.equals("1.02") ? "v1.02/" : "") + tipo + "_v" + versao + ".xsd";
		Schema schema = schemas.get(arquivo);
		if (schema == null) {
			SchemaFactory fabrica = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
			fabrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "bundleentry,bundleresource,file,jar");
			fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			var ls = (DOMImplementationLS) DocumentBuilderFactory.newInstance().newDocumentBuilder()
					.getDOMImplementation();
			// O XSD de assinatura inclui um DTD externo dispensável. Não acessar a rede.
			fabrica.setResourceResolver((tipoRecurso, ns, id, sistema, base) -> {
				// No XSD 1.01, o JAXP interpreta as âncoras da série como caracteres literais.
				if ("1.01".equals(versao) && sistema != null && sistema.endsWith("tiposSimples_v1.01.xsd")) {
					try (var in = ValidadorNacional.class.getResourceAsStream(
							"/org/idempierelbr/nfs/nacional/xsd/tiposSimples_v1.01.xsd")) {
						var entrada = ls.createLSInput();
						String texto = new String(in.readAllBytes(), StandardCharsets.UTF_8);
						entrada.setStringData(texto.replace("^0{0,4}\\d{1,5}$", "[0-9]{1,5}"));
						return entrada;
					} catch (IOException e) {
						throw new UncheckedIOException(e);
					}
				}
				if (sistema == null || !sistema.endsWith("XMLSchema.dtd"))
					return null;
				var entrada = ls.createLSInput();
				entrada.setStringData("<!-- DTD externo dispensado -->");
				return entrada;
			});
			schema = fabrica.newSchema(ValidadorNacional.class.getResource(
					"/org/idempierelbr/nfs/nacional/xsd/" + arquivo));
			schemas.put(arquivo, schema);
		}
		return schema;
	}
}
