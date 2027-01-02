package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * Liga os itens das notas às linhas de recebimento (ou de remessa) da mercadoria.
 * <p>
 * A nota do fornecedor só se liga ao pedido ou à fatura pelo cabeçalho, e um pedido pode ter várias
 * notas e vários recebimentos. Por isso, todas as notas do pedido são casadas de uma vez com todos
 * os recebimentos dele, do vínculo mais certo para o menos certo. Item e recebimento entram na
 * ordem de data, e o que já foi casado não é usado de novo.
 */
public final class CasamentoItens {

	/** Item de uma nota */
	public static final class Item {
		private final int id;
		private final int M_InOut_ID;
		private final int M_Product_ID;
		private final int C_OrderLine_ID;
		private final BigDecimal quantidade;

		/**
		 * @param id             identificador do item
		 * @param M_InOut_ID     recebimento ou remessa da nota, se ela informar; senão, 0
		 * @param M_Product_ID   produto
		 * @param C_OrderLine_ID linha do pedido, se o item informar; senão, 0
		 * @param quantidade     quantidade na unidade de estoque; null se não houver conversão
		 */
		public Item(int id, int M_InOut_ID, int M_Product_ID, int C_OrderLine_ID, BigDecimal quantidade) {
			this.id = id;
			this.M_InOut_ID = M_InOut_ID;
			this.M_Product_ID = M_Product_ID;
			this.C_OrderLine_ID = C_OrderLine_ID;
			this.quantidade = quantidade;
		}
	}

	/** Linha de recebimento ou de remessa */
	public static final class Movimento {
		private final int M_InOutLine_ID;
		private final int M_InOut_ID;
		private final int M_Product_ID;
		private final int C_OrderLine_ID;
		private final BigDecimal quantidade;

		/** @param quantidade quantidade na unidade de estoque */
		public Movimento(int M_InOutLine_ID, int M_InOut_ID, int M_Product_ID, int C_OrderLine_ID,
				BigDecimal quantidade) {
			this.M_InOutLine_ID = M_InOutLine_ID;
			this.M_InOut_ID = M_InOut_ID;
			this.M_Product_ID = M_Product_ID;
			this.C_OrderLine_ID = C_OrderLine_ID;
			this.quantidade = quantidade;
		}

		public int getM_InOutLine_ID() {
			return M_InOutLine_ID;
		}

		public int getM_InOut_ID() {
			return M_InOut_ID;
		}
	}

	/** Quantidade de um item que está numa linha de recebimento */
	public static final class Parte {
		private final Movimento movimento;
		private BigDecimal quantidade;

		private Parte(Movimento movimento, BigDecimal quantidade) {
			this.movimento = movimento;
			this.quantidade = quantidade;
		}

		public Movimento getMovimento() {
			return movimento;
		}

		public BigDecimal getQuantidade() {
			return quantidade;
		}
	}

	private final Map<Integer, List<Parte>> partes = new LinkedHashMap<Integer, List<Parte>>();
	private final Map<Integer, BigDecimal> faltaItem = new LinkedHashMap<Integer, BigDecimal>();
	private final Map<Integer, BigDecimal> sobraMovimento = new LinkedHashMap<Integer, BigDecimal>();

	public CasamentoItens(List<Item> itens, List<Movimento> movimentos) {
		for (Item item : itens)
			faltaItem.put(item.id, item.quantidade);

		for (Movimento movimento : movimentos)
			sobraMovimento.put(movimento.M_InOutLine_ID, movimento.quantidade);

		BiPredicate<Item, Movimento> produto = (i, m) -> i.M_Product_ID == m.M_Product_ID;
		BiPredicate<Item, Movimento> documento = produto.and((i, m) -> i.M_InOut_ID > 0 && i.M_InOut_ID == m.M_InOut_ID);
		BiPredicate<Item, Movimento> linhaPedido = produto
				.and((i, m) -> i.C_OrderLine_ID > 0 && i.C_OrderLine_ID == m.C_OrderLine_ID);
		// Linhas de pedido conhecidas e diferentes são outra venda do mesmo produto
		BiPredicate<Item, Movimento> soProduto = produto
				.and((i, m) -> i.C_OrderLine_ID <= 0 || m.C_OrderLine_ID <= 0 || i.C_OrderLine_ID == m.C_OrderLine_ID);

		for (BiPredicate<Item, Movimento> vinculo : List.of(documento, linhaPedido, soProduto)) {
			casa(itens, movimentos, vinculo.and(this::isMesmaQuantidade));
			casa(itens, movimentos, vinculo);
		}
	}

	/** O item inteiro e o recebimento inteiro, ainda sem uso, têm a mesma quantidade */
	private boolean isMesmaQuantidade(Item item, Movimento movimento) {
		return item.quantidade != null && item.quantidade.compareTo(movimento.quantidade) == 0
				&& item.quantidade.compareTo(faltaItem.get(item.id)) == 0
				&& movimento.quantidade.compareTo(sobraMovimento.get(movimento.M_InOutLine_ID)) == 0;
	}

	private void casa(List<Item> itens, List<Movimento> movimentos, BiPredicate<Item, Movimento> vinculo) {
		for (Item item : itens) {
			for (Movimento movimento : movimentos) {
				if (isCompleto(item))
					break;

				BigDecimal sobra = sobraMovimento.get(movimento.M_InOutLine_ID);

				if (sobra.signum() <= 0 || !vinculo.test(item, movimento))
					continue;

				BigDecimal falta = faltaItem.get(item.id);
				// Sem conversão de unidade, o item é o que foi recebido: fica com a linha inteira
				BigDecimal usada = falta == null ? sobra : falta.min(sobra);
				sobraMovimento.put(movimento.M_InOutLine_ID, sobra.subtract(usada));

				if (falta != null)
					faltaItem.put(item.id, falta.subtract(usada));

				partes.computeIfAbsent(item.id, k -> new ArrayList<Parte>()).add(new Parte(movimento, usada));
			}
		}
	}

	/** O item já tem recebimento para toda a quantidade; sem conversão de unidade, basta um */
	private boolean isCompleto(Item item) {
		BigDecimal falta = faltaItem.get(item.id);
		return falta == null ? partes.containsKey(item.id) : falta.signum() <= 0;
	}

	/** @return recebimentos do item, com a quantidade de cada um; lista vazia se não foi recebido */
	public List<Parte> getPartes(int id) {
		return Collections.unmodifiableList(partes.getOrDefault(id, Collections.emptyList()));
	}
}
