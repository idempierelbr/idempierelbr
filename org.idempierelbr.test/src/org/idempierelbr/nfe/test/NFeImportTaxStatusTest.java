package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.nfe.imports.NFeImportService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * CST do ICMS do XML do fornecedor na lista do LBR. A 90 comum era gravada como "com partilha", e
 * a importação não guardava a base nem o valor do ICMS dela.
 */
class NFeImportTaxStatusTest {

	@ParameterizedTest(name = "CST {0}, ICMSPart {1}, ICMSST {2}: {3}")
	@CsvSource({ "90, false, false, " + MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_90_Outras,
			"90, true, false, " + MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_90_OutrasComPartilha,
			"10, false, false, " + MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_10_TributadaEComCobrancaDoICMSPorSubTributaria,
			"10, true, false, "
					+ MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_10_TributadaEComCobrancaDoICMSPorSubTributariaComPartilha,
			"41, false, false, " + MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_41_Nao_Tributada,
			"41, false, true, " + MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_41_Nao_TributadaRetencaoAntecipada,
			"00, false, false, 00", "60, false, false, 60", "102, false, false, 102" })
	void taxStatusOfTheXML(String CST, boolean isPart, boolean isST, String expected) {
		assertThat(NFeImportService.getDetailedTaxStatus(CST, isPart, isST)).isEqualTo(expected);
	}
}
