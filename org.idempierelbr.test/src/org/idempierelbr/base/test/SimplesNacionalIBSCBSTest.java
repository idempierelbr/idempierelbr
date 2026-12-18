package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.idempierelbr.base.ibscbs.SimplesNacionalIBSCBS;
import org.junit.jupiter.api.Test;

/**
 * IBS/CBS do optante do Simples Nacional, CRT 1 (NT 2026.005, gTribSN). Os valores esperados são
 * os casos dourados do CRT 1 da Calculadora do Simples Nacional da Receita (1.0.2,
 * Teste_SimplesNacionalCalculoService): pIBSSN 1,25 % e pCBSSN 2,75 %.
 */
class SimplesNacionalIBSCBSTest {

	private static final BigDecimal P_IBS = new BigDecimal("1.25");
	private static final BigDecimal P_CBS = new BigDecimal("2.75");

	@Test
	void receitaInterna_tributaAReceitaInteira() {
		// caso 01: receita 1.000,00 e tpRBSN 1
		BigDecimal fator = SimplesNacionalIBSCBS.getFatorDevido("1");

		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), fator, P_IBS)).isEqualByComparingTo("12.50");
		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), fator, P_CBS)).isEqualByComparingTo("27.50");
	}

	@Test
	void arredondamentoUnicoHalfEven() {
		// caso 02: 950,00 × 1,25 % = 11,875 → 11,88; 950,00 × 2,75 % = 26,125 → 26,12
		BigDecimal fator = SimplesNacionalIBSCBS.getFatorDevido("1");

		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("950.00"), fator, P_IBS)).isEqualTo("11.88");
		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("950.00"), fator, P_CBS)).isEqualTo("26.12");
	}

	@Test
	void mercadoInternoEExportacao_tributaMetade() {
		// caso 03: tpRBSN 5, fator 0,5
		BigDecimal fator = SimplesNacionalIBSCBS.getFatorDevido("5");

		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), fator, P_IBS)).isEqualByComparingTo("6.25");
		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), fator, P_CBS)).isEqualByComparingTo("13.75");
	}

	@Test
	void semValorDevido_nasDemaisReceitas() {
		// casos 04 a 08: exportação indireta (pendente/suspenso), 2, 3, 9 e 0
		for (String tpRBSN : new String[] { "0", "2", "3", "4", "9" }) {
			BigDecimal fator = SimplesNacionalIBSCBS.getFatorDevido(tpRBSN);
			assertThat(fator).as("tpRBSN %s", tpRBSN).isEqualByComparingTo("0");
			assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), fator, P_CBS))
					.as("tpRBSN %s", tpRBSN).isEqualTo("0.00");
		}
		assertThat(SimplesNacionalIBSCBS.getFatorDevido(null)).isNull();
		assertThat(SimplesNacionalIBSCBS.getFatorDevido("7")).isNull();
	}

	@Test
	void semAliquota_valorZero() {
		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("1000.00"), BigDecimal.ONE, null)).isEqualTo("0.00");
	}

	@Test
	void aliquotaDoPGDAS_usadaNaPrecisaoInformada() {
		// O valor usa a alíquota inteira; o XML leva 4 casas
		BigDecimal pCBS = new BigDecimal("2.35914999");

		assertThat(SimplesNacionalIBSCBS.calcularValor(new BigDecimal("10000.00"), BigDecimal.ONE, pCBS)).isEqualTo("235.91");
		assertThat(SimplesNacionalIBSCBS.aliquotaPublicada(pCBS)).isEqualTo("2.3591");
	}

	@Test
	void anexoPelaAtividade() {
		assertThat(SimplesNacionalIBSCBS.getAnexo("01")).isEqualTo("I");
		assertThat(SimplesNacionalIBSCBS.getAnexo("02")).isEqualTo("I");
		assertThat(SimplesNacionalIBSCBS.getAnexo("03")).isEqualTo("II");
		assertThat(SimplesNacionalIBSCBS.getAnexo("04")).isEqualTo("II");
		assertThat(SimplesNacionalIBSCBS.getAnexo("90")).isNull();
		assertThat(SimplesNacionalIBSCBS.getAnexo(null)).isNull();
	}

	@Test
	void atividadeDoItem_naoTributavelQuandoNaoEReceita() {
		assertThat(SimplesNacionalIBSCBS.getCAtivSN("01", "0")).isEqualTo("90");
		assertThat(SimplesNacionalIBSCBS.getCAtivSN(null, "0")).isEqualTo("90");
		assertThat(SimplesNacionalIBSCBS.getCAtivSN("01", "1")).isEqualTo("01");
		assertThat(SimplesNacionalIBSCBS.getCAtivSN(null, "1")).isNull();
	}
}
