package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.io.StringReader;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.Validator;

import javax.xml.validation.SchemaFactory;

import org.junit.jupiter.api.Test;
import org.idempierelbr.nfs.nacional.xml.CancelamentoData;
import org.idempierelbr.nfs.nacional.xml.EventoXmlWriter;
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
			"pedRegEvento_v1.01.xsd",
			"v1.02/DPS_v1.02.xsd",
			"v1.02/NFSe_v1.02.xsd",
			"v1.02/evento_v1.02.xsd",
			"v1.02/pedRegEvento_v1.02.xsd"
	};

	@Test
	void schemasOficiaisCompilamComTodasAsDependencias() throws Exception {
		Bundle bundle = localizarBundleNacional();

		SchemaFactory factory = SchemaTestSupport.novaFabrica();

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

	@Test
	void pedidoDeCancelamentoGeradoPeloWriterValidaContraXsdOficial() throws Exception {
		Bundle bundle = localizarBundleNacional();
		URL schemaUrl = bundle.getEntry(XSD_DIRECTORY + "pedRegEvento_v1.01.xsd");
		assertThat(schemaUrl).as("XSD oficial do pedido de registro de evento").isNotNull();

		CancelamentoData d = new CancelamentoData();
		String chave = "35167052123456780001950000000000000000000000000000";
		d.idPedReg = EventoXmlWriter.buildIdPedReg(chave);
		d.tpAmb = "2";
		d.verAplic = "idempierelbr-1.0";
		d.dhEvento = "2026-12-18T12:00:00-03:00";
		d.cnpjAutor = "12345678000195";
		d.chNFSe = chave;
		d.cMotivo = "9";
		d.xMotivo = "Cancelamento para teste de validacao do XML";

		Schema schema = SchemaTestSupport.novaFabrica().newSchema(schemaUrl);
		Validator validator = schema.newValidator();
		validator.validate(new StreamSource(new StringReader(EventoXmlWriter.toXml(d))));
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
