package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/**
 * Parte do item da nota de origem que está sendo devolvida.
 * <p>
 * Os valores saem por diferença entre o acumulado depois e antes desta devolução. Assim, várias
 * devoluções parciais do mesmo item somam exatamente o valor da nota, sem centavo de sobra, e
 * cada uma fica a no máximo um centavo da proporção (a tolerância da SEFAZ para base x alíquota).
 */
public final class RateioDevolucao {

	/** Casas decimais do valor em reais e da quantidade na NF-e */
	private static final int CASAS_VALOR = 2;
	private static final int CASAS_QUANTIDADE = 4;
	private static final int CASAS_PRECO = 10;

	/** A SEFAZ confere valor = quantidade x preço (rejeição 629) */
	private static final BigDecimal MEIO_CENTAVO = new BigDecimal("0.005");

	/** Colunas de valor ou quantidade que não seguem o sufixo Amt */
	private static final Set<String> COLUNAS_VALOR = Set.of("LBR_vICMSSubstituto", "CustomsValue",
			"LBR_DIFAL_TaxBaseFCPUFDest");
	private static final Set<String> COLUNAS_QUANTIDADE = Set.of("TotalQty", "LBR_QtyTax",
			"LBR_PISST_TotalQty", "LBR_COFST_TotalQty");

	private final BigDecimal quantidadeNota;
	private final BigDecimal antes;
	private final BigDecimal depois;

	/**
	 * @param quantidadeNota quantidade do item na nota de origem
	 * @param jaDevolvida    quantidade devolvida antes, nas mesmas unidades
	 * @param devolver       quantidade desta devolução
	 * @throws IllegalArgumentException se não houver saldo para a quantidade
	 */
	public RateioDevolucao(BigDecimal quantidadeNota, BigDecimal jaDevolvida, BigDecimal devolver) {
		if (quantidadeNota == null || quantidadeNota.signum() <= 0)
			throw new IllegalArgumentException("Quantidade da nota de origem inválida: " + quantidadeNota);

		if (devolver == null || devolver.signum() <= 0)
			throw new IllegalArgumentException("Quantidade a devolver inválida: " + devolver);

		this.quantidadeNota = quantidadeNota;
		this.antes = jaDevolvida == null ? BigDecimal.ZERO : jaDevolvida;
		this.depois = antes.add(devolver);

		if (antes.signum() < 0 || depois.compareTo(quantidadeNota) > 0)
			throw new IllegalArgumentException("Quantidade a devolver (" + devolver + ") maior que o saldo da nota ("
					+ quantidadeNota.subtract(antes) + ")");
	}

	/** @return parte proporcional de um valor do item da nota; null continua null */
	public BigDecimal valor(BigDecimal valorNota) {
		return proporcao(valorNota, CASAS_VALOR);
	}

	/** @return parte proporcional de uma quantidade do item da nota; null continua null */
	public BigDecimal quantidade(BigDecimal quantidadeNota) {
		return proporcao(quantidadeNota, CASAS_QUANTIDADE);
	}

	/**
	 * Preço unitário do item devolvido. É o da nota, salvo quando a quantidade proporcional foi
	 * arredondada (5 de uma caixa com 12: 0,4167) e quantidade x preço não daria mais o valor.
	 */
	public static BigDecimal preco(BigDecimal valor, BigDecimal quantidade, BigDecimal precoNota) {
		if (valor == null || quantidade == null || quantidade.signum() == 0)
			return precoNota;

		if (precoNota != null
				&& quantidade.multiply(precoNota).subtract(valor).abs().compareTo(MEIO_CENTAVO) <= 0)
			return precoNota;

		return valor.divide(quantidade, CASAS_PRECO, RoundingMode.HALF_UP);
	}

	/** @return true se esta devolução é do item inteiro, sem devolução anterior */
	public boolean isTotal() {
		return antes.signum() == 0 && depois.compareTo(quantidadeNota) == 0;
	}

	/** @return percentual da mercadoria devolvida (pDevol), de 0,01 a 100 */
	public BigDecimal getPercentual() {
		return depois.subtract(antes).multiply(new BigDecimal(100))
				.divide(quantidadeNota, CASAS_VALOR, RoundingMode.HALF_UP).max(new BigDecimal("0.01"));
	}

	/**
	 * Proporção de uma coluna dos registros de imposto da linha (LBR_DocLine_*): valores,
	 * bases e quantidades são proporcionais; alíquotas, percentuais e valor por unidade, não.
	 *
	 * @return o valor proporcional, ou o próprio valor se a coluna não for proporcional
	 */
	public BigDecimal coluna(String coluna, BigDecimal valorNota) {
		if (isValor(coluna))
			return valor(valorNota);

		return isQuantidade(coluna) ? quantidade(valorNota) : valorNota;
	}

	static boolean isValor(String coluna) {
		// LBR_TaxRateInAmt é o valor por unidade do PIS e da COFINS: uma alíquota
		return COLUNAS_VALOR.contains(coluna) || (coluna.contains("Amt") && !coluna.contains("Rate"));
	}

	static boolean isQuantidade(String coluna) {
		return COLUNAS_QUANTIDADE.contains(coluna);
	}

	private BigDecimal proporcao(BigDecimal total, int casas) {
		if (total == null)
			return null;

		return acumulado(total, depois, casas).subtract(acumulado(total, antes, casas));
	}

	private BigDecimal acumulado(BigDecimal total, BigDecimal quantidade, int casas) {
		// No fim, o acumulado é o próprio total, mesmo que ele tenha mais casas que o padrão
		if (quantidade.compareTo(quantidadeNota) == 0)
			return total.scale() < casas ? total.setScale(casas) : total;

		return total.multiply(quantidade).divide(quantidadeNota, casas, RoundingMode.HALF_UP);
	}
}
