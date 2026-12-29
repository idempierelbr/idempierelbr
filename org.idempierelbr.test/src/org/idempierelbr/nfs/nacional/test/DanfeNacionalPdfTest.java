

package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.SimpleJasperReportsContext;

import org.idempierelbr.base.model.X_LBR_NFS;
import org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;


class DanfeNacionalPdfTest {

    private static Bundle nacional;

    private static final String REPORT =
        "org/idempierelbr/nfs/nacional/report/DANFSe.jasper";

    private static final String REPORT_SOURCE =
        "org/idempierelbr/nfs/nacional/report/DANFSe.jrxml";

    private static final String AVISO_HOMOLOGACAO =
        "NFS-e SEM VALIDADE JURÍDICA (HOMOLOGAÇÃO)";

    private static final String XML =
        "resources/test/nfs-nacional/exemplo-NFSe-sintetica-teste.xml";

    @BeforeAll
    static void localizarBundle() {
        Bundle testBundle =
            FrameworkUtil.getBundle(DanfeNacionalPdfTest.class);

        assertThat(testBundle).isNotNull();

        BundleContext context = testBundle.getBundleContext();
        assertThat(context).isNotNull();

        for (Bundle bundle : context.getBundles()) {
            if ("org.idempierelbr.nfs.nacional"
                    .equals(bundle.getSymbolicName())) {
                nacional = bundle;
                break;
            }
        }

        assertThat(nacional)
            .as("Bundle NFS-e Nacional")
            .isNotNull();
    }
	@BeforeEach
	void setUp() {
		DanfeNacionalUtil.setCityResolver(cMun -> "Cidade Teste/SP");
	}

	@AfterEach
	void tearDown() {
		DanfeNacionalUtil.setCityResolver(null);
	}


    @Test
    void carregaPreencheEExportaDanfePdf() throws Exception {
        validarDanfe(X_LBR_NFS.LBR_NFSESTATUS_Normal, null);
    }

    @Test
    void exibeMarcaDaNotaSubstituida() throws Exception {
        validarDanfe(X_LBR_NFS.LBR_NFSESTATUS_Substituída, "SUBSTITUÍDA");
    }

    @Test
    void preservaMarcaDaNotaCancelada() throws Exception {
        validarDanfe(X_LBR_NFS.LBR_NFSESTATUS_Cancelado, "CANCELADA");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "2"})
    void compilaJrxmlEConfereComJasperVersionado(String ambiente) throws Exception {
        // Compila em memória: o artefato versionado não é sobrescrito pelo teste.
        assertThat(nacional.getEntry(REPORT_SOURCE))
            .as("JRXML do DANFSe disponível no bundle")
            .isNotNull();
        SimpleJasperReportsContext contexto = new SimpleJasperReportsContext();
        contexto.setProperty("net.sf.jasperreports.compiler.java",
            "net.sf.jasperreports.engine.design.JRJdtCompiler");
        contexto.setProperty("org.eclipse.jdt.core.compiler.source", "1.8");
        contexto.setProperty("org.eclipse.jdt.core.compiler.compliance", "1.8");
        contexto.setProperty("org.eclipse.jdt.core.compiler.codegen.targetPlatform", "1.8");
        JasperReport compilado;
        try (InputStream in = nacional.getEntry(REPORT_SOURCE).openStream()) {
            compilado = JasperCompileManager.getInstance(contexto).compile(in);
        }

        // Preenche e exporta os dois relatórios com a mesma NFS-e sintética.
        // Cada chamada cria seus próprios streams de imagem.
        Map<String, Object> params = prepararParametros(X_LBR_NFS.LBR_NFSESTATUS_Normal, null);
        params.put("tpAmb", ambiente);
        JasperPrint novo = preencherEExportar(compilado, params);
        Map<String, Object> paramsVersionado = prepararParametros(X_LBR_NFS.LBR_NFSESTATUS_Normal, null);
        paramsVersionado.put("tpAmb", ambiente);
        JasperPrint versionado = preencherEExportar(carregarReportVersionado(), paramsVersionado);

        List<String> textos = textosDoRelatorio(novo);
        assertThat(novo.getPages()).hasSameSizeAs(versionado.getPages());
        assertThat(textos).as("Textos do JRXML e do .jasper versionado")
            .containsExactlyElementsOf(textosDoRelatorio(versionado));
        assertThat(textos).contains("123", "Prestador de Serviços Exemplo Ltda", "Suporte tecnico");
        if ("2".equals(ambiente))
            assertThat(textos).contains(AVISO_HOMOLOGACAO);
        else
            assertThat(textos).doesNotContain(AVISO_HOMOLOGACAO);
    }

    private static List<String> textosDoRelatorio(JasperPrint print) {
        return print.getPages().stream()
            .flatMap(pagina -> pagina.getElements().stream())
            .filter(JRPrintText.class::isInstance)
            .map(JRPrintText.class::cast)
            .map(JRPrintText::getFullText)
            .toList();
    }

    private void validarDanfe(String status, String marca) throws Exception {
        preencherEExportar(carregarReportVersionado(), prepararParametros(status, marca));
    }

    private Map<String, Object> prepararParametros(String status, String marca) throws Exception {

        // Carrega XML sintético
        String xml;

        try (InputStream in =
                FrameworkUtil.getBundle(DanfeNacionalPdfTest.class)
                    .getEntry(XML).openStream()) {
            xml = new String(in.readAllBytes(),
                    StandardCharsets.UTF_8);
        }

        // Executa buildParams
        Class<?> util = nacional.loadClass(
            "org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil");

        Method method = util.getDeclaredMethod(
            "buildParams", String.class, String.class, String.class);

        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> params =
            (Map<String, Object>) method.invoke(null, xml, null, status);

        if (marca == null) {
            assertThat(params).doesNotContainKey("watermark");
        } else {
            Method gerar = util.getDeclaredMethod("generateWatermark", String.class);
            gerar.setAccessible(true);
            InputStream imagem = (InputStream) params.get("watermark");
            assertThat(imagem).isNotNull();
            assertThat(imagem.readAllBytes()).isEqualTo((byte[]) gerar.invoke(null, marca));
            imagem.reset();
        }

        params.put("REPORT_LOCALE", new Locale("pt", "BR"));

        // Assim como a geração de produção, fornece o QR Code ao relatório.
        Method gerarQrCode = util.getDeclaredMethod("generateQrCode", String.class);
        gerarQrCode.setAccessible(true);
        byte[] qr = (byte[]) gerarQrCode.invoke(null, params.get("chave"));
        assertThat(qr).as("QR Code da NFS-e").isNotEmpty();
        params.put("qrcode", new ByteArrayInputStream(qr));

        assertThat(params).containsKeys(
            "f1", "f2", "f11", "f14", "f32", "f42", "f46");

        return params;
    }

    private JasperReport carregarReportVersionado() throws Exception {
        // Carrega o mesmo artefato compilado que será usado no servidor.
        assertThat(nacional.getEntry(REPORT)).isNotNull();
        Class<?> util = nacional.loadClass(
            "org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil");
        Method carregar = util.getDeclaredMethod("getCompiledReport");
        carregar.setAccessible(true);
        JasperReport report = (JasperReport) carregar.invoke(null);

        assertThat(report).isNotNull();
        return report;
    }

    private static JasperPrint preencherEExportar(JasperReport report, Map<String, Object> params)
            throws Exception {
        assertThat(report).isNotNull();
        // Preenche o relatório
        JasperPrint print = JasperFillManager.fillReport(
            report, params, new JREmptyDataSource(1));

        assertThat(print).isNotNull();
        assertThat(print.getPages()).isNotEmpty();

        // Exporta PDF
        byte[] pdf = JasperExportManager.exportReportToPdf(print);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII))
            .isEqualTo("%PDF-");
        return print;
    }
}
