

package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;


class DanfeNacionalPdfTest {

    private static Bundle nacional;

    private static final String REPORT =
        "org/idempierelbr/nfs/nacional/report/DANFSe.jrxml";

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
    void compilaPreencheEExportaDanfePdf() throws Exception {

        // 1. Carrega XML anonimizado
        String xml;

        try (InputStream in =
                FrameworkUtil.getBundle(DanfeNacionalPdfTest.class)
                    .getEntry(XML).openStream()) {
            xml = new String(in.readAllBytes(),
                    StandardCharsets.UTF_8);
        }

        // 2. Executa buildParams
        Class<?> util = nacional.loadClass(
            "org.idempierelbr.nfs.nacional.report.DanfeNacionalUtil");

        Method method = util.getDeclaredMethod(
            "buildParams", String.class, String.class);

        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> params =
            (Map<String, Object>) method.invoke(null, xml, null);

        params.put("REPORT_LOCALE", new Locale("pt", "BR"));

        assertThat(params).containsKeys(
            "f1", "f2", "f11", "f14", "f32", "f42", "f46");

        // 3. Compila o JRXML
        JasperReport report;

        try (InputStream jrxml =
                nacional.getEntry(REPORT).openStream()) {
            report = JasperCompileManager.compileReport(jrxml);
        }

        assertThat(report).isNotNull();

        // 4. Preenche o relatório
        JasperPrint print = JasperFillManager.fillReport(
            report, params, new JREmptyDataSource(1));

        assertThat(print).isNotNull();
        assertThat(print.getPages()).isNotEmpty();

        // 5. Exporta PDF
        byte[] pdf = JasperExportManager.exportReportToPdf(print);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII))
            .isEqualTo("%PDF-");
    }
}
