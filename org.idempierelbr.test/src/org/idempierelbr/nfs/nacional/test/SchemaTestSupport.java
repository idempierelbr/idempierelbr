package org.idempierelbr.nfs.nacional.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSInput;

/**
 * Cria a fábrica de schemas usada pelos testes dos XSDs do NFS-e nacional.
 *
 * O xmldsig-core-schema.xsd do pacote traz um DOCTYPE que aponta para
 * http://www.w3.org/2001/XMLSchema.dtd. Com o processamento seguro ligado o
 * parser nega o acesso a http, e o teste também não deve depender da internet.
 * O resolvedor entrega um DTD vazio para essa URL: as entidades que o schema
 * usa já estão declaradas no próprio DOCTYPE.
 */
final class SchemaTestSupport {

	/** Protocolos liberados para os imports relativos entre os XSDs do bundle */
	private static final String PROTOCOLOS_PERMITIDOS = "bundleentry,bundleresource,file,jar";

	// Não pode ser texto vazio: o parser trata "" como entrada ausente e descarta o grammar
	private static final String DTD_DISPENSADO = "<!-- DTD externo do W3C dispensado: acesso à rede negado de propósito -->";

	private SchemaTestSupport() {
	}

	static SchemaFactory novaFabrica() throws Exception {
		return novaFabrica(null);
	}

	/** Apenas para validar exemplos de DPS com série numérica no JAXP. */
	static SchemaFactory novaFabrica(URL tiposSimples) throws Exception {
		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, PROTOCOLOS_PERMITIDOS);

		DOMImplementationLS ls = (DOMImplementationLS) DocumentBuilderFactory.newInstance().newDocumentBuilder()
				.getDOMImplementation();
		factory.setResourceResolver((type, namespaceURI, publicId, systemId, baseURI) -> {
			if (tiposSimples != null && systemId != null && systemId.endsWith("tiposSimples_v1.01.xsd")) {
				// No XSD 1.01 publicado, ^ e $ são literais para o JAXP.
				try (var arquivo = tiposSimples.openStream()) {
					String schema = new String(arquivo.readAllBytes(), StandardCharsets.UTF_8);
					LSInput input = ls.createLSInput();
					input.setSystemId(tiposSimples.toExternalForm());
					input.setStringData(schema.replace("^0{0,4}\\d{1,5}$", "0{0,4}\\d{1,5}"));
					return input;
				} catch (IOException e) {
					throw new UncheckedIOException(e);
				}
			}
			if (systemId == null || !systemId.endsWith("XMLSchema.dtd"))
				return null; // os demais recursos seguem o caminho normal
			LSInput input = ls.createLSInput();
			input.setPublicId(publicId);
			input.setSystemId(systemId);
			input.setStringData(DTD_DISPENSADO);
			return input;
		});
		return factory;
	}
}
