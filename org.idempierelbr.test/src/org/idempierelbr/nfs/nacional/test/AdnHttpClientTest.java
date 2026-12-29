package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import org.idempierelbr.nfs.nacional.util.AdnHttpClient;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários dos utilitários de compactação e leitura de payload JSON
 * usados pelo cliente HTTP da API Nacional da NFS-e.
 */
class AdnHttpClientTest {

    @Test
    void informaCodigosSemExporConteudoFiscal() {
        var resposta = new AdnHttpClient.Response(400,
                "{\"erros\":[{\"Codigo\":\"E001\",\"Complemento\":\"privado\"},{\"codigo\":\"E002\"}]}");
        assertThat(resposta.diagnostico()).isEqualTo("HTTP 400, rejeição E001, E002");
        assertThat(new AdnHttpClient.Response(502, "<html>").diagnostico()).isEqualTo("HTTP 502");
    }

    @Test
    void gzipBase64EGunzipBase64DevemPreservarXmlNaIdaEVolta() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<DPS><xNome>Garça &amp; região</xNome>"
                + "<descricao>Emissão de NFS-e: ação, café e informação.</descricao></DPS>";

        String compactado = AdnHttpClient.gzipBase64(xml);
        String descompactado = AdnHttpClient.gunzipBase64(compactado);

        assertThat(compactado).isNotBlank();
        assertThat(compactado).matches("^[A-Za-z0-9+/]+={0,2}$");
        assertThat(descompactado).isEqualTo(xml);
    }

    @Test
    void jsonStringRetornaValorQuandoCampoEstaPresente() {
        String json = "{\"status\":\"SUCESSO\",\"mensagem\":\"Documento recebido\"}";

        assertThat(AdnHttpClient.jsonString(json, "mensagem"))
                .isEqualTo("Documento recebido");
    }

    @Test
    void jsonStringRetornaNullQuandoCampoEstaAusente() {
        String json = "{\"status\":\"SUCESSO\"}";

        assertThat(AdnHttpClient.jsonString(json, "mensagem")).isNull();
    }

    @Test
    void jsonStringInterpretaAspasEscapadas() {
        String json = "{\"mensagem\":\"O servidor respondeu: \\\"processado\\\".\"}";

        assertThat(AdnHttpClient.jsonString(json, "mensagem"))
                .isEqualTo("O servidor respondeu: \"processado\".");
    }

    @Test
    void jsonStringInterpretaEscapeUnicode() {
        // Monta o escape em partes para preservar literalmente \\u00e7 no JSON de entrada.
        String json = "{\"municipio\":\"Gar" + "\\" + "u00e7a\"}";

        assertThat(AdnHttpClient.jsonString(json, "municipio")).isEqualTo("Garça");
    }

    @Test
    void jsonStringRetornaNullQuandoValorNaoEString() {
        String json = "{\"codigo\":123,\"ativo\":true,\"detalhes\":null}";

        assertThat(AdnHttpClient.jsonString(json, "codigo")).isNull();
        assertThat(AdnHttpClient.jsonString(json, "ativo")).isNull();
        assertThat(AdnHttpClient.jsonString(json, "detalhes")).isNull();
    }
}
