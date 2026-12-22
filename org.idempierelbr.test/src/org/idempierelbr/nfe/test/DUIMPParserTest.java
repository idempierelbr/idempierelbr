package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.nfe.pucomex.DUIMPDocument;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Item;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Tax;
import org.idempierelbr.nfe.pucomex.DUIMPParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Leitura das respostas da API da DUIMP, com JSON fictício no formato da documentação. */
class DUIMPParserTest {

	@Test
	void numberIsAcceptedWithOrWithoutTheMask() {
		assertThat(DUIMPParser.normalizeNumber("26BR0000000001-5")).isEqualTo(DUIMPFixture.NUMBER);
		assertThat(DUIMPParser.normalizeNumber(" 26br00000000015 ")).isEqualTo(DUIMPFixture.NUMBER);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "2612345678", "26BR1", "26BR00000000015/../x", "26XX00000000015" })
	void invalidNumberIsRefusedBeforeReachingTheURL(String number) {
		assertThatThrownBy(() -> DUIMPParser.normalizeNumber(number)).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("número da DUIMP");
	}

	@Test
	void versionIsTheHighest() {
		assertThat(DUIMPParser.parseVersion(DUIMPFixture.versions())).isEqualTo("2");
		assertThat(DUIMPParser.parseVersion("[{\"versao\":\"2\"},{\"versao\":\"10\"},{\"versao\":\"9\"}]"))
				.as("ordem numérica").isEqualTo("10");
	}

	@Test
	void headerFields() {
		DUIMPDocument duimp = DUIMPParser.parseDocument(DUIMPFixture.header());

		assertThat(duimp.number).isEqualTo(DUIMPFixture.NUMBER);
		assertThat(duimp.version).isEqualTo("2");
		assertThat(duimp.importerTaxID).isEqualTo(DUIMPFixture.IMPORTER);
		assertThat(duimp.registrationDate).isEqualTo(Timestamp.valueOf("2026-06-10 14:20:00"));
		assertThat(duimp.clearanceDate).isEqualTo(Timestamp.valueOf("2026-06-12 09:00:00"));
		assertThat(duimp.rfbUnitCode).isEqualTo("0817800");
		assertThat(duimp.siscomexAmt).isEqualByComparingTo("30.20");
		assertThat(duimp.isCancelled()).isFalse();
		assertThat(DUIMPParser.parseDocument(DUIMPFixture.header("CANCELADA_PELA_ADUANA", null)).isCancelled()).isTrue();
	}

	@Test
	void dateInUTCBecomesTheDayInBrasilia() {
		DUIMPDocument duimp = DUIMPParser.parseDocument(DUIMPFixture.header("X", "2026-06-13T01:30:00Z"));

		assertThat(duimp.clearanceDate).as("22h30 do dia anterior em Brasília")
				.isEqualTo(Timestamp.valueOf("2026-06-12 22:30:00"));
	}

	@Test
	void additionOfEachItem() {
		assertThat(DUIMPParser.parseAdditions(DUIMPFixture.header())).as("um item por registro ou uma lista")
				.containsExactlyInAnyOrderEntriesOf(Map.of(1, 1, 2, 2, 3, 2));
	}

	@Test
	void itemAmountsAreRoundedToCents() {
		Item item = item(DUIMPFixture.item(1, "77", "OE1"));

		assertThat(item.number).isEqualTo(1);
		assertThat(item.active).isTrue();
		assertThat(item.additionNo).isEqualTo(1);
		assertThat(item.productCode).as("código numérico ou texto").isEqualTo("77");
		assertThat(item.NCM).isEqualTo("01011010");
		assertThat(item.qty).isEqualByComparingTo("10");
		assertThat(item.price).as("o preço não é arredondado").isEqualByComparingTo("18.1234567");
		assertThat(item.boardingAmt).isEqualTo(new BigDecimal("1000.00"));
		assertThat(item.customsValue).isEqualTo(new BigDecimal("1110.00"));
		assertThat(item.freightAmt).isEqualTo(new BigDecimal("100.00"));
		assertThat(item.insuredAmt).isEqualTo(new BigDecimal("10.00"));
		assertThat(item.siscomexAmt).isEqualTo(new BigDecimal("15.10"));
		assertThat(item.afrmmAmt).as("sem AFRMM na resposta").isNull();
		assertThat(item.manufacturer).as("exportador igual ao fabricante").isSameAs(item.exporter);
		assertThat(item.exporter.countryCode).isEqualTo("FR");
	}

	@Test
	void itemTaxes() {
		List<Tax> taxes = item(DUIMPFixture.item(1, "77", "OE1")).taxes;

		assertThat(taxes.stream().map(t -> t.type).toList())
				.containsExactly("II", "IPI", "PIS", "COFINS", "CBS", "IBS_ESTADUAL", "IBS_MUNICIPAL");
		assertThat(taxes.get(3).dueAmt).as("meio centavo para cima").isEqualTo(new BigDecimal("107.12"));
		assertThat(taxes.get(0).CST).isNull();
		assertThat(taxes.get(4).CST).as("CST numérica, com os zeros à esquerda").isEqualTo("000");
		assertThat(taxes.get(4).classTrib).isEqualTo("000001");
	}

	@Test
	void reducedRateAndReducedBaseAreTheApplied() {
		String tax = "{\"tipo\":\"II\",\"valoresBRL\":{\"devido\":70},\"memoriaCalculo\":{\"baseCalculoBRL\":1000,"
				+ "\"baseCalculoReduzidaBRL\":500,\"percentualReducaoBaseCalculo\":50,\"valorAliquota\":16,"
				+ "\"percentualReducaoAliquotaReduzida\":12.5,\"valorAliquotaReduzida\":14}}";
		Tax parsed = item("{\"identificacao\":{\"numeroItem\":1},\"tributos\":{\"tributosCalculados\":[" + tax + "]}}")
				.taxes.get(0);

		assertThat(parsed.baseAmt).isEqualByComparingTo("500");
		assertThat(parsed.rate).isEqualByComparingTo("14");
	}

	@Test
	void zeroReductionKeepsTheNormalRateAndBase() {
		String tax = "{\"tipo\":\"II\",\"memoriaCalculo\":{\"baseCalculoBRL\":1000,\"baseCalculoReduzidaBRL\":0,"
				+ "\"percentualReducaoBaseCalculo\":0,\"valorAliquota\":16,\"percentualReducaoAliquotaReduzida\":0,"
				+ "\"valorAliquotaReduzida\":0}}";
		Tax parsed = item("{\"identificacao\":{\"numeroItem\":1},\"tributos\":{\"tributosCalculados\":[" + tax + "]}}")
				.taxes.get(0);

		assertThat(parsed.baseAmt).isEqualByComparingTo("1000");
		assertThat(parsed.rate).isEqualByComparingTo("16");
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "null", "<html>manutenção</html>", "{\"mensagem\":\"x\"}", "[1,2]" })
	void unexpectedResponseIsReported(String body) {
		assertThatThrownBy(() -> DUIMPParser.parseDocument(body)).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("Portal Único");
	}

	@Test
	void prorationClosesToTheTotal() {
		List<BigDecimal> shares = DUIMPParser.prorate(new BigDecimal("100.00"),
				List.of(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));

		assertThat(shares).as("o centavo que sobra vai para um item só")
				.containsExactly(new BigDecimal("33.34"), new BigDecimal("33.33"), new BigDecimal("33.33"));
	}

	private static Item item(String json) {
		return DUIMPParser.parseItems(DUIMPFixture.items(json), Map.of(1, 1)).get(0);
	}
}
