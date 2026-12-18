package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.junit.jupiter.api.Test;

/**
 * Trava a parte do desconto dos detalhes que já está no valor da linha
 * ({@link MLBRDocLineDetails#getDiscountInLineAmt}). Com desconto impresso, o preço da
 * linha já vem descontado e o total não deduz o desconto de novo; sem ele, o desconto
 * digitado nos detalhes é deduzido do total. Lógica pura: sem banco, sem container
 * iDempiere.
 */
class DiscountInLineTest {

	private static BigDecimal bd(String value) {
		return new BigDecimal(value);
	}

	private static BigDecimal inLine(String gross, String lineNet, String discount) {
		return MLBRDocLineDetails.getDiscountInLineAmt(
				gross == null ? null : bd(gross), bd(lineNet), discount == null ? null : bd(discount));
	}

	@Test
	void printedDiscountIsAllInTheLine() {
		// lista 100 x 2 = 200, preço 90 (desconto impresso): linha 180, desconto 20
		assertThat(inLine("200", "180", "20"))
				.as("com desconto impresso o desconto está todo no valor da linha")
				.isEqualByComparingTo("20");
	}

	@Test
	void discountInformedInTheDetailsIsNotInTheLine() {
		// preço 100 x 2 = 200 sem desconto impresso, desconto de 20 digitado nos detalhes
		assertThat(inLine("200", "200", "20"))
				.as("o desconto digitado nos detalhes ainda sai do total")
				.isEqualByComparingTo("0");
	}

	@Test
	void extraDiscountOverThePrintedOneIsNotInTheLine() {
		// desconto impresso de 20 e mais 5 digitados nos detalhes: só os 5 saem do total
		assertThat(inLine("200", "180", "25")).isEqualByComparingTo("20");
	}

	@Test
	void inLineIsLimitedToTheDiscount() {
		// linha zerada com valor bruto preenchido: a diferença não passa do desconto
		assertThat(inLine("200", "0", "20")).isEqualByComparingTo("20");
		assertThat(inLine("200", "0", "0")).isEqualByComparingTo("0");
		// linha acima do valor bruto: nada do desconto está na linha
		assertThat(inLine("200", "210", "20")).isEqualByComparingTo("0");
	}

	@Test
	void negativeDocumentKeepsTheSign() {
		// documento com valores negativos (estorno): a mesma regra, com o sinal do desconto
		assertThat(inLine("-200", "-180", "-20")).isEqualByComparingTo("-20");
		assertThat(inLine("-200", "-200", "-20")).isEqualByComparingTo("0");
	}

	@Test
	void withoutDiscountOrGrossAmountNothingIsInTheLine() {
		assertThat(inLine("200", "180", null)).isEqualByComparingTo("0");
		assertThat(inLine("200", "180", "0")).isEqualByComparingTo("0");
		assertThat(inLine(null, "180", "20")).isEqualByComparingTo("0");
	}
}
