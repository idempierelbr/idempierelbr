package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.idempierelbr.base.util.ICMSImportacao;
import org.junit.jupiter.api.Test;

/** Base do ICMS na importação, com o imposto por dentro (LC 87/1996, art. 13, V e § 1º, I). */
class ICMSImportacaoTest {

	private static final BigDecimal SOMA = new BigDecimal("1537.47");
	private static final BigDecimal ALIQUOTA = new BigDecimal("18");

	@Test
	void baseIncluiOProprioICMS() {
		BigDecimal base = ICMSImportacao.calcularBase(SOMA, ALIQUOTA, null);

		assertThat(base).isEqualByComparingTo("1874.96");
		assertThat(ICMSImportacao.calcularValor(base, ALIQUOTA)).isEqualByComparingTo("337.49");
		assertThat(base.subtract(ICMSImportacao.calcularValor(base, ALIQUOTA)))
				.as("a base sem o ICMS volta à soma").isEqualByComparingTo(SOMA);
	}

	@Test
	void reducaoIncideSobreABaseJaComOICMS() {
		assertThat(ICMSImportacao.calcularBase(new BigDecimal("820"), ALIQUOTA, new BigDecimal("50")))
				.isEqualByComparingTo("500.00");
	}

	@Test
	void semAliquotaABaseEASoma() {
		assertThat(ICMSImportacao.calcularBase(SOMA, BigDecimal.ZERO, null)).isEqualByComparingTo(SOMA);
		assertThat(ICMSImportacao.calcularBase(SOMA, null, null)).isEqualByComparingTo(SOMA);
		assertThat(ICMSImportacao.calcularValor(SOMA, null)).isEqualByComparingTo("0");
	}

	@Test
	void aliquotaDe100PorCentoERecusada() {
		assertThatThrownBy(() -> ICMSImportacao.calcularBase(SOMA, new BigDecimal("100"), null))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
