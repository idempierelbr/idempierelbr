package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;

import org.idempierelbr.base.util.NFeContingency;
import org.junit.jupiter.api.Test;

/**
 * Regras fixas da contingência da NF-e/NFC-e ({@link NFeContingency}).
 * Sem banco, sem rede.
 */
class NFeContingencyTest {

	/** Códigos IBGE das UFs atendidas pelo SVC-RS: AM, BA, GO, MA, MS, MT, PE, PR */
	private static final String[] SVCRS_CODES = { "13", "29", "52", "21", "50", "51", "26", "41" };

	/** Códigos IBGE das UFs atendidas pelo SVC-AN */
	private static final String[] SVCAN_CODES = { "12", "27", "16", "23", "53", "32", "31", "15", "25",
			"22", "33", "24", "11", "14", "43", "42", "28", "35", "17" };

	@Test
	void everyUFHasExactlyOneSVC() {
		assertThat(SVCRS_CODES.length + SVCAN_CODES.length).as("27 UFs").isEqualTo(27);

		for (String cUF : SVCRS_CODES)
			assertThat(NFeContingency.getSVCTpEmis(cUF)).as("SVC da UF %s", cUF).isEqualTo("7");

		for (String cUF : SVCAN_CODES)
			assertThat(NFeContingency.getSVCTpEmis(cUF)).as("SVC da UF %s", cUF).isEqualTo("6");
	}

	@Test
	void spAndRsUseSVCAN() {
		assertThat(NFeContingency.getUF("35")).isEqualTo("SP");
		assertThat(NFeContingency.getSVCTpEmis("35")).isEqualTo(NFeContingency.TPEMIS_SVCAN);
		assertThat(NFeContingency.getSVCTpEmis("43")).as("RS usa o SVC-AN, não o SVC-RS")
				.isEqualTo(NFeContingency.TPEMIS_SVCAN);
	}

	@Test
	void unknownUFHasNoSVC() {
		assertThat(NFeContingency.getSVCTpEmis(null)).isNull();
		assertThat(NFeContingency.getSVCTpEmis("")).isNull();
		assertThat(NFeContingency.getSVCTpEmis("99")).as("exterior").isNull();
		assertThat(NFeContingency.getSVCTpEmis("91")).as("Ambiente Nacional não é UF").isNull();
	}

	@Test
	void autorizadorOnlyForSVC() {
		assertThat(NFeContingency.getAutorizador("6")).isEqualTo("AN");
		assertThat(NFeContingency.getAutorizador("7")).isEqualTo("RS");

		for (String tpEmis : new String[] { null, "1", "4", "5", "9" })
			assertThat(NFeContingency.getAutorizador(tpEmis)).as("tpEmis %s usa a SEFAZ da UF", tpEmis).isNull();
	}

	@Test
	void contingencyMeansAnyIssueTypeButNormal() {
		assertThat(NFeContingency.isContingency(null)).isFalse();
		assertThat(NFeContingency.isContingency(" ")).isFalse();
		assertThat(NFeContingency.isContingency("1")).isFalse();

		for (String tpEmis : new String[] { "2", "3", "4", "5", "6", "7", "9" })
			assertThat(NFeContingency.isContingency(tpEmis)).as("tpEmis %s", tpEmis).isTrue();
	}

	@Test
	void supportedIssueTypesByModel() {
		for (String tpEmis : new String[] { "4", "5", "6", "7" })
			assertThat(NFeContingency.isSupported("55", tpEmis)).as("NF-e, tpEmis %s", tpEmis).isTrue();

		assertThat(NFeContingency.isSupported("55", "9")).as("off-line é só da NFC-e").isFalse();
		assertThat(NFeContingency.isSupported("65", "9")).isTrue();

		for (String tpEmis : new String[] { "4", "5", "6", "7" })
			assertThat(NFeContingency.isSupported("65", tpEmis)).as("NFC-e, tpEmis %s", tpEmis).isFalse();

		for (String tpEmis : new String[] { "1", "2", "3" }) {
			assertThat(NFeContingency.isSupported("55", tpEmis)).as("NF-e, tpEmis %s", tpEmis).isFalse();
			assertThat(NFeContingency.isSupported("65", tpEmis)).as("NFC-e, tpEmis %s", tpEmis).isFalse();
		}

		assertThat(NFeContingency.isSupported("58", "6")).as("MDF-e não passa por aqui").isFalse();
	}

	@Test
	void justificationLengthFollowsTheLayout() {
		assertThat(NFeContingency.validateJustification(null)).isNotNull();
		assertThat(NFeContingency.validateJustification("SEFAZ fora")).as("10 caracteres").isNotNull();
		assertThat(NFeContingency.validateJustification("   SEFAZ fora do ar   ")).as("conta sem os espaços das pontas")
				.isNull();
		assertThat(NFeContingency.validateJustification("x".repeat(14))).isNotNull();
		assertThat(NFeContingency.validateJustification("x".repeat(15))).isNull();
		assertThat(NFeContingency.validateJustification("x".repeat(256))).isNull();
		assertThat(NFeContingency.validateJustification("x".repeat(257))).isNotNull();
	}

	@Test
	void validateRejectsTheWrongSVCForTheUF() {
		assertThat(NFeContingency.validate("55", "6", "35")).isNull();
		assertThat(NFeContingency.validate("55", "7", "35")).as("SP não usa o SVC-RS")
				.contains("SP").contains("SVC-AN");
		assertThat(NFeContingency.validate("55", "7", "41")).isNull();
		assertThat(NFeContingency.validate("55", "6", "41")).as("PR não usa o SVC-AN")
				.contains("PR").contains("SVC-RS");
		assertThat(NFeContingency.validate("55", "6", null)).as("sem UF não dá para escolher o SVC").isNotNull();
	}

	@Test
	void validateAcceptsNonSVCModesInAnyUF() {
		for (String cUF : new String[] { "35", "41", "43", null }) {
			assertThat(NFeContingency.validate("55", "4", cUF)).as("EPEC, UF %s", cUF).isNull();
			assertThat(NFeContingency.validate("55", "5", cUF)).as("FS-DA, UF %s", cUF).isNull();
			assertThat(NFeContingency.validate("65", "9", cUF)).as("off-line, UF %s", cUF).isNull();
		}
	}

	@Test
	void validateRejectsObsoleteAndMismatchedModes() {
		assertThat(NFeContingency.validate("55", "2", "35")).as("FS-IA").isNotNull();
		assertThat(NFeContingency.validate("55", "3", "35")).as("SCAN").isNotNull();
		assertThat(NFeContingency.validate("65", "6", "35")).as("SVC não atende NFC-e").isNotNull();
		assertThat(NFeContingency.validate("55", "9", "35")).as("off-line não vale para NF-e").isNotNull();
	}

	@Test
	void printedBeforeAuthorizationOnlyForEPECFSDAAndOffline() {
		for (String tpEmis : new String[] { "4", "5", "9" })
			assertThat(NFeContingency.isPrintedBeforeAuthorization(tpEmis)).as("tpEmis %s", tpEmis).isTrue();

		for (String tpEmis : new String[] { null, "1", "6", "7" })
			assertThat(NFeContingency.isPrintedBeforeAuthorization(tpEmis)).as("tpEmis %s", tpEmis).isFalse();
	}

	@Test
	void entryDateUpTo30DaysBeforeIssue() {
		Timestamp dhEmi = Timestamp.valueOf("2026-12-11 10:00:00");
		long day = TimeUnit.DAYS.toMillis(1);

		assertThat(NFeContingency.validateEntryDate(new Timestamp(dhEmi.getTime() - 30 * day), dhEmi)).isNull();
		assertThat(NFeContingency.validateEntryDate(new Timestamp(dhEmi.getTime() - 30 * day - 1000), dhEmi))
				.as("Rejeição 569").contains("569");
		assertThat(NFeContingency.validateEntryDate(null, dhEmi)).isNull();
	}

	@Test
	void reusesCNFOnlyForTheSameKeyPrefix() {
		// Chave fictícia: SP, 12/2026, CNPJ de exemplo, modelo 55, série 1, número 123, tpEmis 5, cNF 12345678
		String key = "35261211222333000181550010000001235123456783";
		String prefix = key.substring(0, 35);

		assertThat(NFeContingency.getReusableCNF(key, prefix)).isEqualTo("12345678");
		assertThat(NFeContingency.getReusableCNF(" " + key + " ", prefix)).as("ignora espaços").isEqualTo("12345678");
		assertThat(NFeContingency.getReusableCNF(key, prefix.substring(0, 34) + "1"))
				.as("outra forma de emissão gera chave nova").isNull();
		assertThat(NFeContingency.getReusableCNF(key, "35261211222333000181550010000001245"))
				.as("outro número").isNull();
		assertThat(NFeContingency.getReusableCNF(null, prefix)).isNull();
		assertThat(NFeContingency.getReusableCNF("NFe" + key, prefix)).isNull();
	}

	@Test
	void fsdaBarcodeFollowsTheLayout() {
		// cUF 35, tpEmis 5, CNPJ de exemplo, R$ 1.234,56, com ICMS próprio, sem ST, dia 7
		assertThat(NFeContingency.getFSDABarcode("35", "5", "11.222.333/0001-81", new BigDecimal("1234.56"),
				true, false, 7)).isEqualTo("355112223330001810000000012345612070");

		// CPF vai com zeros à esquerda até 14 dígitos; centavos arredondados
		assertThat(NFeContingency.getFSDABarcode("41", "5", "123.456.789-09", new BigDecimal("0.005"),
				false, true, 1)).isEqualTo("415000123456789090000000000000121016");
	}

	@Test
	void fsdaBarcodeForeignOperation() {
		String barcode = NFeContingency.getFSDABarcode(null, "5", "11222333000181", BigDecimal.TEN, false, false, 31);

		assertThat(barcode).as("UF 99 e documento zerado").isEqualTo("995000000000000000000000000100022310");
		assertThat(NFeContingency.getFSDABarcode("99", "5", null, BigDecimal.TEN, false, false, 31)).isEqualTo(barcode);
	}

	@Test
	void fsdaBarcodeRejectsInvalidData() {
		assertThatThrownBy(() -> NFeContingency.getFSDABarcode("35", "5", "11222333000181",
				new BigDecimal("1000000000000.00"), true, true, 1)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void mod11LikeTheAccessKey() {
		assertThat(NFeContingency.mod11("3526121122233300018155001000000123512345678")).isEqualTo(3);
		assertThat(NFeContingency.mod11("3526121122233300018165001000000123912345678")).isEqualTo(9);
		assertThat(NFeContingency.mod11("3526121122233300018155001000000123512345674")).as("resto 0").isZero();
		assertThat(NFeContingency.mod11("3526121122233300018155001000000123512345679")).as("resto 10").isEqualTo(1);
	}

	@Test
	void blocksOfFourDigits() {
		assertThat(NFeContingency.formatBlocks("355112223330001810000000012345612070"))
				.isEqualTo("3551 1222 3330 0018 1000 0000 0123 4561 2070");
		assertThat(NFeContingency.formatBlocks("12345")).isEqualTo("1234 5");
		assertThat(NFeContingency.formatBlocks(null)).isEmpty();
	}
}
