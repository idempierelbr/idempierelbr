package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;
import java.net.URL;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.base.model.CancelamentoNacional;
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

        SchemaFactory factory = SchemaTestSupport.novaFabrica();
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
    void validaMotivosNacionaisNosLimitesDoXsd() throws Exception {
        for (String codigo : new String[] {"1", "2", "9"}) {
            for (int tamanho : new int[] {15, 255}) {
                String texto = "á".repeat(tamanho);
                CancelamentoNacional motivo = new CancelamentoNacional(codigo, " " + texto + " ");
                CancelamentoData d = dadosBasicos();
                d.cpfAutor = "11111111111";
                d.cMotivo = motivo.codigo();
                d.xMotivo = motivo.justificativa();
                String xml = EventoXmlWriter.toXml(d);
                assertThat(xml).contains("<cMotivo>" + codigo + "</cMotivo><xMotivo>" + texto + "</xMotivo>");
                validar(xml);
            }
        }
    }

    @Test
    void rejeitaMotivoAusenteOuInvalidoSemAssumirOutros() {
        for (String codigo : new String[] {null, "", "3", "01", "1x"}) {
            assertThatThrownBy(() -> new CancelamentoNacional(codigo, "Erro na emissão da nota"))
                    .isInstanceOf(AdempiereException.class).hasMessageContaining("motivo");
        }
    }

    @Test
    void rejeitaJustificativaInvalidaSemTruncar() {
        for (String texto : new String[] {null, " ", " " + "a".repeat(14), "a".repeat(256),
                "Erro na emissão\nda nota", "Erro na emissão da nota €"}) {
            assertThatThrownBy(() -> new CancelamentoNacional("9", texto))
                    .isInstanceOf(AdempiereException.class).hasMessageContaining("justificativa");
        }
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
