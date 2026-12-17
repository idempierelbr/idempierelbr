package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;

import javax.xml.XMLConstants;
import javax.xml.validation.SchemaFactory;

import org.junit.jupiter.api.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;

/**
 * Verifica os schemas XSD da NFS-e Nacional v1.01 e suas dependências locais.
 * Não inicializa o iDempiere, não acessa banco de dados nem rede.
 */
class NFSeNacionalSchemaTest {

	private static final String BUNDLE_NAME = "org.idempierelbr.nfs.nacional";
	private static final String XSD_DIRECTORY = "org/idempierelbr/nfs/nacional/xsd/";

	private static final String[] SCHEMAS_RAIZ = {
			"CNC_v1.00.xsd",
			"DPS_v1.01.xsd",
			"NFSe_v1.01.xsd",
			"evento_v1.01.xsd",
			"pedRegEvento_v1.01.xsd"
	};

	@Test
	void schemasOficiaisV101CompilamComTodasAsDependencias() throws Exception {
		Bundle bundle = localizarBundleNacional();

		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		// XSDs vêm do próprio bundle: libera só os protocolos OSGi para resolver os imports relativos
		factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "bundleentry,bundleresource,file,jar");

		for (String schemaName : SCHEMAS_RAIZ) {
			URL schemaUrl = bundle.getEntry(XSD_DIRECTORY + schemaName);
			assertThat(schemaUrl)
					.as("Schema %s deve estar empacotado no bundle %s", schemaName, BUNDLE_NAME)
					.isNotNull();

			// O systemId da URL permite ao parser resolver os xs:include e xs:import
			// relativos, inclusive tiposComplexos, tiposSimples e XMLDSig.
			factory.newSchema(schemaUrl);
		}
	}

	private Bundle localizarBundleNacional() {
		Bundle testBundle = FrameworkUtil.getBundle(getClass());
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
