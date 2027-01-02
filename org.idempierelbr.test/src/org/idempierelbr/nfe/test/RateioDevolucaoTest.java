package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.idempierelbr.nfe.devolucao.DistribuicaoDevolucao;
import org.idempierelbr.nfe.devolucao.RateioDevolucao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Valores proporcionais da devolução parcial e divisão da quantidade entre as notas. */
class RateioDevolucaoTest {

	private static BigDecimal bd(String valor) {
		return new BigDecimal(valor);
	}

	private static RateioDevolucao rateio(String nota, String antes, String devolver) {
		return new RateioDevolucao(bd(nota), bd(antes), bd(devolver));
	}

	@Test
	void totalReturnRepeatsTheNote() {
		RateioDevolucao rateio = rateio("12", "0", "12");

		assertThat(rateio.valor(bd("1234.57"))).isEqualTo("1234.57");
		assertThat(rateio.quantidade(bd("1.5"))).isEqualByComparingTo("1.5");
		assertThat(rateio.isTotal()).isTrue();
		assertThat(rateio.getPercentual()).isEqualTo("100.00");
	}

	@Test
	void partialReturnIsProportional() {
		RateioDevolucao rateio = rateio("10", "0", "4");

		assertThat(rateio.valor(bd("250.00"))).isEqualTo("100.00");
		assertThat(rateio.valor(null)).as("campo que a nota não tem continua vazio").isNull();
		assertThat(rateio.isTotal()).isFalse();
		assertThat(rateio.getPercentual()).isEqualTo("40.00");
	}

	@ParameterizedTest(name = "{0} em {1} devoluções de uma unidade")
	@CsvSource({ "100.00, 3", "0.05, 7", "1234.57, 11", "10.00, 6", "999.99, 13" })
	void partialReturnsAddUpToTheNote(String valor, int partes) {
		BigDecimal soma = BigDecimal.ZERO;
		BigDecimal proporcao = bd(valor).divide(new BigDecimal(partes), 10, RoundingMode.HALF_UP);

		for (int i = 0; i < partes; i++) {
			BigDecimal parcela = rateio(String.valueOf(partes), String.valueOf(i), "1").valor(bd(valor));
			assertThat(parcela.subtract(proporcao).abs()).isLessThanOrEqualTo(bd("0.01"));
			soma = soma.add(parcela);
		}

		assertThat(soma).as("sem centavo de sobra").isEqualByComparingTo(valor);
	}

	@ParameterizedTest(name = "nota {0}, devolvida {1}, devolver {2}")
	@CsvSource({ "10, 0, 11", "10, 7, 4", "10, 0, 0", "10, 0, -1", "0, 0, 1", "10, -1, 2" })
	void invalidQuantityIsRefused(String nota, String antes, String devolver) {
		assertThatThrownBy(() -> rateio(nota, antes, devolver)).isInstanceOf(IllegalArgumentException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "LBR_TaxAmt", "LBR_TaxBaseAmt", "LBR_ICMSST_TaxAmt", "LBR_ICMSST_TaxBaseAmt",
			"LBR_ICMSST_TaxBAmtWhd", "LBR_ICMSST_TaxAmtWhd", "LBR_ICMS_TaxAmtOp", "LBR_TaxDeferralAmt",
			"LBR_TaxReliefAmt", "LBR_TaxAmtCredit", "LBR_vICMSSubstituto", "LBR_DIFAL_TaxAmtICMSUFDest",
			"LBR_DIFAL_TaxBaseFCPUFDest", "LBR_IBS_UF_TaxAmt", "LBR_CBS_TaxDevAmt", "LBR_CBSSN_TaxAmt",
			"CustomsValue", "LBR_IOFAmt", "FreightAmt", "DiscountAmt" })
	void amountsAndBasesAreProportional(String coluna) {
		assertThat(rateio("4", "0", "1").coluna(coluna, bd("100"))).isEqualByComparingTo("25");
	}

	@ParameterizedTest
	@ValueSource(strings = { "LBR_TaxRate", "LBR_ICMSST_TaxRate", "LBR_TaxRateInAmt", "LBR_PISST_TaxRateInAmt",
			"LBR_TaxBase", "LBR_ICMSST_TaxBase", "LBR_ICMSST_TaxAdded", "LBR_TaxBaseOwnOperation", "PriceActual",
			"LBR_TaxDeferralRate", "LBR_TaxRateCredit", "LBR_DIFAL_RateICMSInterPart", "LBR_IBS_UF_TaxRedEfetRate",
			"LBR_TaxRateEspec" })
	void ratesAndUnitPricesAreNot(String coluna) {
		assertThat(rateio("4", "0", "1").coluna(coluna, bd("18"))).isEqualByComparingTo("18");
	}

	@Test
	void quantitiesKeepFourDecimals() {
		assertThat(rateio("3", "0", "1").coluna("TotalQty", bd("10"))).isEqualByComparingTo("3.3333");
	}

	// ------------------------------------------------------------ distribuição

	private static Map<String, BigDecimal> saldos(String... pares) {
		Map<String, BigDecimal> saldos = new java.util.LinkedHashMap<String, BigDecimal>();
		Stream.of(pares).map(p -> p.split("=")).forEach(p -> saldos.put(p[0], bd(p[1])));
		return saldos;
	}

	@ParameterizedTest
	@CsvSource({
			"99.99, 3, 33.33, 33.33",
			// Preço com mais casas do que o valor: a diferença fica abaixo de meio centavo
			"100.00, 3, 33.3333333333, 33.3333333333",
			"0.10, 1000, 0.0001, 0.0001",
			// Caixa fracionada: 49,998 ainda arredonda para o valor
			"50.00, 0.8333, 60, 60" })
	void thePriceOfTheNoteIsKept(String valor, String quantidade, String precoNota, String esperado) {
		assertThat(RateioDevolucao.preco(bd(valor), bd(quantidade), bd(precoNota))).isEqualTo(bd(esperado));
	}

	@ParameterizedTest
	@CsvSource({ "416.67, 0.4167, 1000", "10.00, 3, 3.33", "0.01, 7, 0.01" })
	void thePriceIsRecalculatedWhenItDoesNotGiveTheValue(String valor, String quantidade, String precoNota) {
		BigDecimal preco = RateioDevolucao.preco(bd(valor), bd(quantidade), bd(precoNota));

		assertThat(preco).isNotEqualByComparingTo(precoNota);
		assertThat(preco.scale()).as("casas do vUnCom").isLessThanOrEqualTo(10);
		assertThat(bd(quantidade).multiply(preco).setScale(2, RoundingMode.HALF_UP)).as("rejeição 629")
				.isEqualByComparingTo(valor);
	}

	@Test
	void thePriceWithoutValueOrQuantityIsTheOneOfTheNote() {
		assertThat(RateioDevolucao.preco(null, bd("1"), bd("5"))).isEqualByComparingTo("5");
		assertThat(RateioDevolucao.preco(bd("5"), BigDecimal.ZERO, bd("7"))).isEqualByComparingTo("7");
		assertThat(RateioDevolucao.preco(bd("10.00"), bd("4"), null)).isEqualByComparingTo("2.5");
	}

	private static DistribuicaoDevolucao<String> distribui(String quantidade, Map<String, BigDecimal> saldos) {
		return new DistribuicaoDevolucao<String>(bd(quantidade), List.copyOf(saldos.keySet()), saldos::get);
	}

	@Test
	void theLastPurchaseIsUsedFirst() {
		DistribuicaoDevolucao<String> d = distribui("5", saldos("ultima=8", "anterior=20"));

		assertThat(d.getQuantidades()).containsExactly(Map.entry("ultima", bd("5")));
		assertThat(d.getFalta()).isZero();
	}

	@Test
	void thePreviousPurchasesCompleteTheQuantity() {
		DistribuicaoDevolucao<String> d = distribui("10", saldos("ultima=3", "esgotada=0", "anterior=5", "antiga=9"));

		assertThat(d.getQuantidades()).containsExactly(Map.entry("ultima", bd("3")), Map.entry("anterior", bd("5")),
				Map.entry("antiga", bd("2")));
		assertThat(d.getFalta()).isZero();
	}

	@Test
	void whatDoesNotFitIsReported() {
		DistribuicaoDevolucao<String> d = distribui("10", saldos("ultima=3"));

		assertThat(d.getQuantidades()).containsExactly(Map.entry("ultima", bd("3")));
		assertThat(d.getFalta()).as("não some em silêncio").isEqualByComparingTo("7");
	}
}
