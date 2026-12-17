package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;
import java.net.URL;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.idempierelbr.nfs.nacional.xml.CancelamentoData;
import org.idempierelbr.nfs.nacional.xml.EventoXmlWriter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;

/**
 * Valida o pedido de registro de cancelamento contra o XSD oficial v1.01.
 * O XSD permite omitir ds:Signature em TCPedRegEvt (minOccurs=0), portanto
 * estes testes validam o XML sem certificado ou chave privada.
 */
class EventoXmlWriterTest {

    private static final String BUNDLE_NAME = "org.idempierelbr.nfs.nacional";
    private static final String XSD_PATH =
            "org/idempierelbr/nfs/nacional/xsd/pedRegEvento_v1.01.xsd";

    private static Schema schema;

    @BeforeAll
    static void carregarSchemaPedidoEvento() throws Exception {
        Bundle bundle = localizarBundleNacional();
        URL schemaUrl = bundle.getEntry(XSD_PATH);
        assertThat(schemaUrl).as("XSD oficial do pedido de registro de evento").isNotNull();

        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        // XSDs vêm do próprio bundle: libera só os protocolos OSGi para resolver os imports relativos
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "bundleentry,bundleresource,file,jar");
        schema = factory.newSchema(schemaUrl);
    }

    @Test
    void validaPedidoCancelamentoComCNPJAutor() throws Exception {
        CancelamentoData d = dadosBasicos();
        d.cnpjAutor = "12345678000195";

        String xml = EventoXmlWriter.toXml(d);

        assertThat(xml).contains("<CNPJAutor>12345678000195</CNPJAutor>")
                .doesNotContain("<CPFAutor>");
        validar(xml);
    }

    @Test
    void validaPedidoCancelamentoComCPFAutor() throws Exception {
        CancelamentoData d = dadosBasicos();
        d.cpfAutor = "12345678909";

        String xml = EventoXmlWriter.toXml(d);

        assertThat(xml).contains("<CPFAutor>12345678909</CPFAutor>")
                .doesNotContain("<CNPJAutor>");
        validar(xml);
    }

    @Test
    void buildIdPedRegAtendeAoPadraoTSIdPedRegEvt() {
        String chaveNFSe = repetir('1', 50);

        String id = EventoXmlWriter.buildIdPedReg(chaveNFSe);

        assertThat(id)
                .hasSize(59)
                .matches("^PRE[0-9]{56}$")
                .isEqualTo("PRE" + chaveNFSe + EventoXmlWriter.COD_EVENTO_CANCELAMENTO);
    }

    private static CancelamentoData dadosBasicos() {
        CancelamentoData d = new CancelamentoData();
        String chaveNFSe = repetir('1', 50);
        d.idPedReg = EventoXmlWriter.buildIdPedReg(chaveNFSe);
        d.tpAmb = "2";
        d.verAplic = "iDempiereLBR";
        d.dhEvento = "2026-12-14T10:00:00-03:00";
        d.chNFSe = chaveNFSe;
        d.cMotivo = "1";
        d.xMotivo = "Erro na emissão da nota fiscal";
        return d;
    }

    private static void validar(String xml) throws Exception {
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new StringReader(xml)));
    }

    private static String repetir(char caractere, int quantidade) {
        StringBuilder valor = new StringBuilder(quantidade);
        for (int i = 0; i < quantidade; i++) {
            valor.append(caractere);
        }
        return valor.toString();
    }

    private static Bundle localizarBundleNacional() {
        Bundle testBundle = FrameworkUtil.getBundle(EventoXmlWriterTest.class);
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
