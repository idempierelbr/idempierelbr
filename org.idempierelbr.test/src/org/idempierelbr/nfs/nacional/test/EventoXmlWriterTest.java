package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.base.model.CancelamentoNacional;
import org.idempierelbr.nfe.util.AssinaturaDigital;
import org.idempierelbr.nfs.nacional.xml.CancelamentoData;
import org.idempierelbr.nfs.nacional.xml.EventoXmlWriter;
import org.idempierelbr.nfs.nacional.xml.ValidadorNacional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/**
 * Valida o pedido de registro de cancelamento contra os XSDs oficiais 1.01 e 1.02.
 * O XSD permite omitir ds:Signature em TCPedRegEvt (minOccurs=0), mas
 * também validamos a assinatura real com um certificado sintético temporário.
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

    @ParameterizedTest
    @CsvSource({"1.01,false", "1.01,true", "1.02,false", "1.02,true"})
    void validaPedidoAssinadoComCertificadoAutoassinado(String versao, boolean pessoaFisica) throws Exception {
        Path diretorio = Files.createTempDirectory("nfse-assinatura-teste-");
        Path arquivo = diretorio.resolve("certificado-teste.p12");
        String senhaTeste = "somente-teste";
        try {
            // O keytool do próprio JDK gera uma chave RSA e um certificado novos
            // a cada execução. Nenhum certificado real ou fixture de chave privada.
            Path keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
            if (!Files.isExecutable(keytool))
                keytool = keytool.resolveSibling("keytool.exe");
            Process processo = new ProcessBuilder(keytool.toString(), "-genkeypair",
                    "-alias", "teste", "-keyalg", "RSA", "-keysize", "2048",
                    "-sigalg", "SHA256withRSA", "-dname", "CN=NFS-e Teste Sintético",
                    "-validity", "2", "-storetype", "PKCS12", "-keystore", arquivo.toString(),
                    "-storepass", senhaTeste, "-keypass", senhaTeste, "-noprompt")
                    .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            if (!processo.waitFor(30, TimeUnit.SECONDS)) {
                processo.destroyForcibly().waitFor();
                throw new AssertionError("Tempo esgotado ao gerar o certificado sintético");
            }
            assertThat(processo.exitValue()).as("Geração do certificado sintético").isZero();

            KeyStore keystore = KeyStore.getInstance("PKCS12");
            try (InputStream entrada = Files.newInputStream(arquivo)) {
                keystore.load(entrada, senhaTeste.toCharArray());
            }
            PrivateKey chave = (PrivateKey) keystore.getKey("teste", senhaTeste.toCharArray());
            X509Certificate certificado = (X509Certificate) keystore.getCertificate("teste");

            // Exercita a implementação real de AssinaturaDigital sem depender do
            // carregamento do certificado a partir do banco do iDempiere.
            var assinar = AssinaturaDigital.class.getDeclaredMethod("assinarDocumento",
                    StringBuilder.class, String.class, PrivateKey.class, X509Certificate.class);
            assinar.setAccessible(true);

            CancelamentoData d = dadosBasicos();
            d.versao = versao;
            if ("1.02".equals(versao)) {
                d.chNFSe = "1".repeat(45) + "ABCD0";
                d.idPedReg = EventoXmlWriter.buildIdPedReg(d.chNFSe);
            }
            if (pessoaFisica)
                d.cpfAutor = "11111111111";
            else
                d.cnpjAutor = "1.02".equals(versao) ? "12ABC34501DE35" : "11111111111111";
            String xml = assinar.invoke(null, new StringBuilder(EventoXmlWriter.toXml(d)),
                    AssinaturaDigital.PEDIDO_EVENTO_NFSE, chave, certificado).toString();

            ValidadorNacional.validarPedido(xml, versao);
            assertThat(xml).contains("versao=\"" + versao + "\"", "<chNFSe>" + d.chNFSe + "</chNFSe>");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element infPedReg = (Element) doc.getElementsByTagNameNS(
                    EventoXmlWriter.NAMESPACE, EventoXmlWriter.TAG_ASSINADA).item(0);
            Element assinatura = (Element) doc.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature").item(0);
            assertThat(infPedReg).isNotNull();
            assertThat(assinatura).isNotNull();
            assertThat(assinatura.getParentNode()).isSameAs(doc.getDocumentElement());
            assertThat(doc.getDocumentElement().getLastChild()).isSameAs(assinatura);

            DOMValidateContext contexto = new DOMValidateContext(certificado.getPublicKey(), assinatura);
            contexto.setIdAttributeNS(infPedReg, null, "Id");
            // O fluxo compartilhado usa RSA-SHA1. A exceção à validação
            // segura é restrita a este XML criado pelo próprio teste.
            contexto.setProperty("org.jcp.xml.dsig.secureValidation", false);
            XMLSignature assinaturaXml = XMLSignatureFactory.getInstance("DOM").unmarshalXMLSignature(contexto);
            assertThat(assinaturaXml.getSignedInfo().getReferences()).hasSize(1);
            Reference referencia = assinaturaXml.getSignedInfo().getReferences().get(0);
            assertThat(referencia.getURI()).isEqualTo("#" + d.idPedReg);
            assertThat(assinaturaXml.validate(contexto)).as("Assinatura e digest de infPedReg").isTrue();

            // Alterar o texto assinado deve invalidar o digest; usar um novo
            // contexto e uma nova assinatura desserializada evita resultados em cache.
            Element motivo = (Element) doc.getElementsByTagNameNS(EventoXmlWriter.NAMESPACE, "xMotivo").item(0);
            assertThat(motivo).isNotNull();
            motivo.setTextContent("Justificativa alterada após a assinatura");
            DOMValidateContext contextoAlterado = new DOMValidateContext(certificado.getPublicKey(), assinatura);
            contextoAlterado.setIdAttributeNS(infPedReg, null, "Id");
            contextoAlterado.setProperty("org.jcp.xml.dsig.secureValidation", false);
            XMLSignature assinaturaAlterada = XMLSignatureFactory.getInstance("DOM").unmarshalXMLSignature(contextoAlterado);
            assertThat(assinaturaAlterada.validate(contextoAlterado)).as("Alteração do conteúdo assinado").isFalse();
            assertThat(assinaturaAlterada.getSignedInfo().getReferences().get(0).validate(contextoAlterado))
                    .as("Digest do infPedReg alterado").isFalse();
        } finally {
            Files.deleteIfExists(arquivo);
            Files.deleteIfExists(diretorio);
        }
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

    @Test
    void aceitaChaveAlfanumericaNoCancelamento102() {
        CancelamentoData d = dadosBasicos();
        d.versao = "1.02";
        d.chNFSe = "1".repeat(45) + "ABCD0";
        d.idPedReg = EventoXmlWriter.buildIdPedReg(d.chNFSe);
        d.cnpjAutor = "2".repeat(14);
        ValidadorNacional.validarPedido(EventoXmlWriter.toXml(d), d.versao);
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
