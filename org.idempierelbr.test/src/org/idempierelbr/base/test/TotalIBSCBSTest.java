package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.ibscbs.TotalIBSCBS.Modo;
import org.junit.jupiter.api.Test;

/**
 * IBS, CBS e IS no total do documento a partir de 01/03/2027 (NT 2025.002-RTC, regras W16-10
 * e W60-10): o modo da linha e a extração do preço com imposto.
 */
class TotalIBSCBSTest {

	private static final LocalDate MARCO_2027 = LocalDate.of(2027, 3, 1);

	@Test
	void ateFevereiroDe2027ODestaqueEInformativo() {
		for (LocalDate data : new LocalDate[] { LocalDate.of(2026, 6, 15), LocalDate.of(2027, 1, 1),
				LocalDate.of(2027, 2, 28) }) {
			assertThat(TotalIBSCBS.getModo(data, true, false))
					.as("NT 2025.002 v1.62: até 28/02/2027 não compõe o valor a pagar (%s)", data)
					.isEqualTo(Modo.INFORMATIVO);
			assertThat(TotalIBSCBS.getModo(data, true, true)).as("%s", data).isEqualTo(Modo.INFORMATIVO);
			assertThat(TotalIBSCBS.isCobrado(data)).as("%s", data).isFalse();
		}
	}

	@Test
	void semDataNaoHaCobranca() {
		assertThat(TotalIBSCBS.isCobrado(null)).isFalse();
		assertThat(TotalIBSCBS.getModo(null, true, false)).isEqualTo(Modo.INFORMATIVO);
	}

	@Test
	void simplesNacionalFicaComoAntes() {
		assertThat(TotalIBSCBS.getModo(MARCO_2027, false, false))
				.as("NT 2026.005: o total do Simples fica sem o IBS/CBS")
				.isEqualTo(Modo.INFORMATIVO);
		assertThat(TotalIBSCBS.getModo(LocalDate.of(2028, 1, 1), false, true)).isEqualTo(Modo.INFORMATIVO);
	}

	@Test
	void regimeRegularAPartirDeMarcoDe2027() {
		assertThat(TotalIBSCBS.getModo(MARCO_2027, true, false))
				.as("lista de preços sem imposto: somado ao total")
				.isEqualTo(Modo.POR_FORA);
		assertThat(TotalIBSCBS.getModo(MARCO_2027, true, true))
				.as("lista de preços com imposto: extraído do preço")
				.isEqualTo(Modo.EXTRAIDO);
		assertThat(TotalIBSCBS.getModo(LocalDate.of(2033, 1, 1), true, false)).isEqualTo(Modo.POR_FORA);
	}

	@Test
	void extracaoSoDoProduto() {
		TotalIBSCBS.Liquido net = TotalIBSCBS.liquido(new BigDecimal("100.00"), null, null, null, null,
				new BigDecimal("10.00"));

		assertThat(net.getvProd()).isEqualByComparingTo("90.00");
		assertThat(net.getTotal()).isEqualByComparingTo("90.00");
	}

	@Test
	void extracaoProporcionalEmTodosOsComponentes() {
		// T = 110 - 10 + 20 = 120; sem os 12 extraídos, 108 (90%)
		TotalIBSCBS.Liquido net = TotalIBSCBS.liquido(new BigDecimal("110.00"), new BigDecimal("10.00"),
				new BigDecimal("20.00"), null, null, new BigDecimal("12.00"));

		assertThat(net.getvDesc()).isEqualByComparingTo("9.00");
		assertThat(net.getvFrete()).isEqualByComparingTo("18.00");
		assertThat(net.getvProd()).as("o produto fecha a conta: 108 + 9 - 18").isEqualByComparingTo("99.00");
		assertThat(net.getTotal()).isEqualByComparingTo("108.00");
	}

	@Test
	void arredondamentoFicaNoProduto() {
		BigDecimal vProd = new BigDecimal("33.33");
		BigDecimal vFrete = new BigDecimal("10.01");
		BigDecimal vSeg = new BigDecimal("0.07");
		BigDecimal vOutro = new BigDecimal("1.99");
		BigDecimal vDesc = new BigDecimal("0.03");
		BigDecimal extraido = new BigDecimal("4.87");

		TotalIBSCBS.Liquido net = TotalIBSCBS.liquido(vProd, vDesc, vFrete, vSeg, vOutro, extraido);
		BigDecimal total = vProd.subtract(vDesc).add(vFrete).add(vSeg).add(vOutro);

		assertThat(net.getTotal())
				.as("o total sem os tributos fecha exatamente em T - X")
				.isEqualByComparingTo(total.subtract(extraido));
		assertThat(net.getvFrete().scale()).isEqualTo(2);
		assertThat(net.getvProd().scale()).isEqualTo(2);
	}

	@Test
	void semExtracaoOsValoresNaoMudam() {
		TotalIBSCBS.Liquido net = TotalIBSCBS.liquido(new BigDecimal("100.00"), new BigDecimal("5.00"),
				new BigDecimal("7.00"), null, null, BigDecimal.ZERO);

		assertThat(net.getvProd()).isEqualByComparingTo("100.00");
		assertThat(net.getvDesc()).isEqualByComparingTo("5.00");
		assertThat(net.getvFrete()).isEqualByComparingTo("7.00");

		TotalIBSCBS.Liquido invalido = TotalIBSCBS.liquido(new BigDecimal("10.00"), null, null, null, null,
				new BigDecimal("10.00"));
		assertThat(invalido.getvProd()).as("extraído igual ao total não é extração").isEqualByComparingTo("10.00");
	}

	@Test
	void estimativaDoExtraido() {
		// Base proporcional ao preço: 10% sobre 100 = 10; extraído X = 10 / 1,1 = 9,09, e 9,09 ≈ 10% de 90,91
		assertThat(TotalIBSCBS.estimarExtraido(new BigDecimal("100.00"), new BigDecimal("10.00")))
				.isEqualByComparingTo("9.09");
		assertThat(TotalIBSCBS.estimarExtraido(BigDecimal.ZERO, new BigDecimal("10.00")))
				.as("total zero: devolve o calculado")
				.isEqualByComparingTo("10.00");
	}
}
