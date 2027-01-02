package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.compiere.model.MProduct;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;

/**
 * Item de uma nota que pode ser devolvido: os valores da nota, os recebimentos (ou remessas) em que
 * a mercadoria entrou (ou saiu) e o que já foi devolvido.
 * <p>
 * As quantidades estão na unidade de estoque, que é a da autorização de devolução. Para mostrar na
 * unidade da nota, use {@link #paraUnidadeNota(BigDecimal)}.
 */
public final class ItemOrigem {

	/** Quantidade do item numa linha de recebimento ou de remessa */
	public static final class Recebido {
		private final int M_InOut_ID;
		private final int M_InOutLine_ID;
		private final BigDecimal quantidade;
		private BigDecimal devolvida = Env.ZERO;

		Recebido(int M_InOut_ID, int M_InOutLine_ID, BigDecimal quantidade) {
			this.M_InOut_ID = M_InOut_ID;
			this.M_InOutLine_ID = M_InOutLine_ID;
			this.quantidade = quantidade;
		}

		public int getM_InOut_ID() {
			return M_InOut_ID;
		}

		public int getM_InOutLine_ID() {
			return M_InOutLine_ID;
		}

		public BigDecimal getSaldo() {
			return quantidade.subtract(devolvida);
		}

		/**
		 * Abate uma devolução anterior.
		 *
		 * @return o que não coube neste recebimento
		 */
		BigDecimal abate(BigDecimal quantidadeDevolvida) {
			BigDecimal usada = quantidadeDevolvida.min(getSaldo());
			devolvida = devolvida.add(usada);
			return quantidadeDevolvida.subtract(usada);
		}
	}

	private final NotaOrigem nota;
	private final MLBRNotaFiscalLine linha;
	private final MLBRDocLineDetailsNfe detalhes;
	private final List<Recebido> recebidos = new ArrayList<Recebido>();
	private BigDecimal quantidade;

	ItemOrigem(NotaOrigem nota, MLBRNotaFiscalLine linha, BigDecimal quantidade) {
		this.nota = nota;
		this.linha = linha;
		this.detalhes = MLBRDocLineDetailsNfe.getOfPO(linha);
		this.quantidade = quantidade;
	}

	void addRecebido(Recebido recebido) {
		recebidos.add(recebido);
	}

	/** Sem conversão de unidade cadastrada, a quantidade da nota é a que foi recebida */
	void fechaQuantidade() {
		if (quantidade == null)
			quantidade = soma(false);
	}

	private BigDecimal soma(boolean soDevolvida) {
		BigDecimal soma = Env.ZERO;

		for (Recebido recebido : recebidos)
			soma = soma.add(soDevolvida ? recebido.devolvida : recebido.quantidade);

		return soma;
	}

	public NotaOrigem getNota() {
		return nota;
	}

	public MLBRNotaFiscalLine getLinha() {
		return linha;
	}

	/** @return detalhes fiscais do item na nota de origem, ou null */
	public MLBRDocLineDetailsNfe getDetalhes() {
		return detalhes;
	}

	public MProduct getProduto() {
		return linha.getProduct();
	}

	public List<Recebido> getRecebidos() {
		return Collections.unmodifiableList(recebidos);
	}

	/** @return quantidade do item na nota, na unidade de estoque */
	public BigDecimal getQuantidade() {
		return quantidade;
	}

	/** @return quantidade já devolvida, na unidade de estoque */
	public BigDecimal getDevolvida() {
		return soma(true);
	}

	/** @return quantidade que ainda pode ser devolvida, na unidade de estoque */
	public BigDecimal getSaldo() {
		return soma(false).subtract(soma(true));
	}

	/** @return quantidade na unidade do item da nota, com 4 casas, como na NF-e */
	public BigDecimal paraUnidadeNota(BigDecimal quantidadeEstoque) {
		if (quantidadeEstoque == null || quantidade == null || quantidade.signum() == 0)
			return Env.ZERO;

		return linha.getQty().multiply(quantidadeEstoque).divide(quantidade, 4, RoundingMode.HALF_UP);
	}

	/**
	 * @return quantidade na unidade de estoque. O saldo digitado na unidade da nota, que pode ter
	 *         sido arredondado, volta como o saldo exato
	 */
	public BigDecimal paraUnidadeEstoque(BigDecimal quantidadeNota) {
		if (quantidadeNota == null || linha.getQty().signum() == 0)
			return Env.ZERO;

		if (quantidadeNota.compareTo(paraUnidadeNota(getSaldo())) == 0)
			return getSaldo();

		return quantidade.multiply(quantidadeNota).divide(linha.getQty(), 4, RoundingMode.HALF_UP);
	}

	/** @return CFOP do item na nota de origem, como em LBR_CFOP.Value, ou null */
	public String getCFOPNota() {
		return getCFOP(detalhes != null ? detalhes.getLBR_CFOP_ID() : 0);
	}

	/** @return CFOP próprio da entrada, na nota do fornecedor, ou null */
	public String getCFOPEntrada() {
		return getCFOP(detalhes != null ? detalhes.get_ValueAsInt("LBR_OwnCFOP_ID") : 0);
	}

	private String getCFOP(int LBR_CFOP_ID) {
		return LBR_CFOP_ID <= 0 ? null : new MLBRCFOP(linha.getCtx(), LBR_CFOP_ID, linha.get_TrxName()).getValue();
	}

	@Override
	public String toString() {
		return nota + ", item " + linha.getLine();
	}
}
