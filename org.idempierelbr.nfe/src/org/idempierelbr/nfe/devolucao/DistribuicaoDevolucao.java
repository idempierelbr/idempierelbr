package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Divide a quantidade a devolver de um produto entre as compras (ou vendas) dele, para quem sabe
 * o que tem de devolver, mas não de qual nota veio.
 * <p>
 * Começa pela primeira da lista, que é a mais recente, e completa com a seguinte enquanto faltar.
 *
 * @param <T> compra ou venda com saldo a devolver
 */
public final class DistribuicaoDevolucao<T> {

	private final Map<T, BigDecimal> quantidades = new LinkedHashMap<T, BigDecimal>();
	private BigDecimal falta;

	/**
	 * @param quantidade quantidade a devolver
	 * @param origens    compras ou vendas do produto, na ordem de preferência
	 * @param saldo      saldo a devolver de cada uma, na unidade da quantidade
	 */
	public DistribuicaoDevolucao(BigDecimal quantidade, List<T> origens, Function<T, BigDecimal> saldo) {
		if (quantidade == null || quantidade.signum() <= 0)
			throw new IllegalArgumentException("Quantidade a devolver inválida: " + quantidade);

		falta = quantidade;

		for (T origem : origens) {
			if (falta.signum() == 0)
				break;

			BigDecimal disponivel = saldo.apply(origem);

			if (disponivel == null || disponivel.signum() <= 0)
				continue;

			BigDecimal usada = disponivel.min(falta);
			quantidades.merge(origem, usada, BigDecimal::add);
			falta = falta.subtract(usada);
		}
	}

	/** @return quantidade a devolver de cada origem, na ordem em que foram usadas */
	public Map<T, BigDecimal> getQuantidades() {
		return Collections.unmodifiableMap(quantidades);
	}

	/** @return quantidade que não coube em nenhuma origem; zero se coube tudo */
	public BigDecimal getFalta() {
		return falta;
	}
}
