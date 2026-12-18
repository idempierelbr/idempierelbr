package org.idempierelbr.tax.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.idempierelbr.tax.cost.AcquisitionCost;
import org.idempierelbr.tax.cost.AcquisitionCost.TaxPart;
import org.junit.jupiter.api.Test;

/**
 * Trava a regra do custo unitário de aquisição gravado em {@code C_OrderLine.PriceCost}
 * (CPC 16): preço, mais despesas da linha, menos desconto, mais impostos cobrados além do
 * preço, menos impostos recuperáveis. Lógica pura: sem banco, sem container iDempiere.
 */
class AcquisitionCostTest {

	private static BigDecimal bd(String value) {
		return new BigDecimal(value);
	}

	@Test
	void printedDiscountIsAlreadyInPrice() {
		// lista 100, preço 90 (desconto impresso): valor bruto 200 = lista x qtd, desconto 20
		assertThat(AcquisitionCost.discountNotInPrice(bd("90"), bd("2"), bd("200"), bd("20")))
				.as("com desconto impresso o PriceActual já vem descontado: o desconto não sai de novo")
				.isEqualByComparingTo("0");
	}

	@Test
	void discountInformedApartIsSubtracted() {
		// preço 100 sem desconto, valor bruto 200 = preço x qtd, desconto 20 informado à parte
		assertThat(AcquisitionCost.discountNotInPrice(bd("100"), bd("2"), bd("200"), bd("20")))
				.as("desconto fora do preço (nota importada) reduz o custo")
				.isEqualByComparingTo("-20");
	}

	@Test
	void withoutGrossAmountTheWholeDiscountIsSubtracted() {
		assertThat(AcquisitionCost.discountNotInPrice(bd("100"), bd("2"), null, bd("20")))
				.as("sem valor bruto não há como saber se o preço tem o desconto: vale a regra anterior")
				.isEqualByComparingTo("-20");
		assertThat(AcquisitionCost.discountNotInPrice(bd("100"), bd("2"), BigDecimal.ZERO, null))
				.isEqualByComparingTo("0");
	}

	@Test
	void lineWithoutDiscountHasNoAdjustment() {
		assertThat(AcquisitionCost.discountNotInPrice(bd("12.5"), bd("4"), bd("50"), BigDecimal.ZERO))
				.isEqualByComparingTo("0");
	}

	@Test
	void taxAdjustmentFollowsInclusionAndRecoverability() {
		BigDecimal amt = bd("10");
		assertThat(new TaxPart("ICMS", amt, true, true).costAdjustment())
				.as("recuperável e incluído no preço: sai do custo")
				.isEqualByComparingTo("-10");
		assertThat(new TaxPart("IPI", amt, false, true).costAdjustment())
				.as("recuperável e não incluído: pago e recuperado, não muda o custo")
				.isEqualByComparingTo("0");
		assertThat(new TaxPart("PIS", amt, true, false).costAdjustment())
				.as("não recuperável e incluído: já está no preço")
				.isEqualByComparingTo("0");
		assertThat(new TaxPart("IPI", amt, false, false).costAdjustment())
				.as("não recuperável e não incluído: soma ao custo")
				.isEqualByComparingTo("10");
		assertThat(new TaxPart("IPI", null, false, false).costAdjustment()).isEqualByComparingTo("0");
	}

	@Test
	void unitCostSpreadsLineAdjustmentsOverQuantity() {
		List<TaxPart> taxes = List.of(
				new TaxPart("IPI", bd("10"), false, false),		//	+10
				new TaxPart("ICMS", bd("18"), true, true));		//	-18
		// preço 100, frete 10 na linha, 2 unidades: 100 + (10 + 10 - 18) / 2
		assertThat(AcquisitionCost.unitCost(bd("100"), bd("10"), taxes, bd("2")))
				.isEqualByComparingTo("101");
	}

	@Test
	void unitCostWithoutAdjustmentKeepsThePrice() {
		assertThat(AcquisitionCost.unitCost(bd("79.90"), BigDecimal.ZERO, List.of(), bd("4")))
				.isEqualTo(bd("79.90"));
		assertThat(AcquisitionCost.unitCost(bd("79.90"), bd("5"), List.of(), BigDecimal.ZERO))
				.as("sem quantidade não há como ratear: fica o preço")
				.isEqualTo(bd("79.90"));
	}
}
