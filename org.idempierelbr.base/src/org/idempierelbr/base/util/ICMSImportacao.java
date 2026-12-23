package org.idempierelbr.base.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Base de cálculo do ICMS na importação (LC 87/1996, art. 13, V e § 1º, I): a soma do valor
 * aduaneiro, dos tributos e das despesas aduaneiras, com o próprio ICMS por dentro.
 *
 * @author Alan Lescano
 */
public final class ICMSImportacao {

	private static final BigDecimal CEM = new BigDecimal("100");

	private ICMSImportacao() {
	}

	/**
	 * Base = soma / (1 - alíquota) x (1 - redução), com 2 casas.
	 *
	 * @param soma valor aduaneiro, tributos e despesas aduaneiras, sem o ICMS
	 * @param aliquota alíquota do ICMS (%)
	 * @param reducao redução da base (%), ou null
	 */
	public static BigDecimal calcularBase(BigDecimal soma, BigDecimal aliquota, BigDecimal reducao) {
		BigDecimal divisor = CEM.subtract(aliquota != null ? aliquota : BigDecimal.ZERO);
		if (divisor.signum() <= 0)
			throw new IllegalArgumentException("Alíquota de ICMS inválida para o cálculo por dentro: " + aliquota);

		return soma.multiply(CEM.subtract(reducao != null ? reducao : BigDecimal.ZERO))
				.divide(divisor, 2, RoundingMode.HALF_UP);
	}

	/** ICMS = base x alíquota, com 2 casas */
	public static BigDecimal calcularValor(BigDecimal base, BigDecimal aliquota) {
		return base.multiply(aliquota != null ? aliquota : BigDecimal.ZERO).divide(CEM, 2, RoundingMode.HALF_UP);
	}
}
