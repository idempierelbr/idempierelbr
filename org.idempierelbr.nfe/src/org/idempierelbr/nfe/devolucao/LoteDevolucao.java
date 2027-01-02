package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.idempierelbr.base.model.MLBRNotaFiscal;

/**
 * O que se quer devolver de uma vez: itens de uma ou mais notas, com o mesmo motivo. Cada nota dá
 * uma devolução, gerada na própria transação.
 * <p>
 * É o estado da tela de devolução, separado dela para poder ser testado e usado por outra tela.
 */
public final class LoteDevolucao {

	/** O que aconteceu com uma das notas do lote */
	public static final class Resultado {
		private final NotaOrigem nota;
		private final ResultadoDevolucao devolucao;
		private final String erro;

		private Resultado(NotaOrigem nota, ResultadoDevolucao devolucao, String erro) {
			this.nota = nota;
			this.devolucao = devolucao;
			this.erro = erro;
		}

		public NotaOrigem getNota() {
			return nota;
		}

		/** @return documentos gerados, ou null se deu erro */
		public ResultadoDevolucao getDevolucao() {
			return devolucao;
		}

		/** @return motivo de a devolução não ter sido gerada, ou null */
		public String getErro() {
			return erro;
		}
	}

	private static final CLogger log = CLogger.getCLogger(LoteDevolucao.class);

	private final Properties ctx;
	private final boolean compra;
	/** Notas do lote, pela LBR_NotaFiscal_ID, na ordem em que entraram */
	private final Map<Integer, NotaOrigem> notas = new LinkedHashMap<Integer, NotaOrigem>();
	private final Map<ItemOrigem, BigDecimal> quantidades = new HashMap<ItemOrigem, BigDecimal>();
	private final Map<ItemOrigem, String> cfops = new HashMap<ItemOrigem, String>();

	private MotivoDevolucao motivo = MotivoDevolucao.DEVOLUCAO;
	private int C_DocType_ID;
	private int M_RMAType_ID;
	private int C_BPartner_ID;
	private int C_BPartner_Location_ID;
	private String descricao;
	private Timestamp data = TimeUtil.getDay(System.currentTimeMillis());
	private String acaoNF;

	/** @param compra true para devolver compras ao fornecedor, false para receber vendas de volta */
	public LoteDevolucao(Properties ctx, boolean compra) {
		this.ctx = ctx;
		this.compra = compra;
	}

	public boolean isCompra() {
		return compra;
	}

	// ------------------------------------------------------------ notas e itens

	/**
	 * @return a nota que fica no lote: a informada ou, se ela já estava lá, a de antes, com as
	 *         quantidades já escolhidas
	 */
	public NotaOrigem adiciona(NotaOrigem nota) {
		if (nota.isCompra() != compra)
			throw new AdempiereException(nota + (nota.isCompra() ? " é de compra" : " é de venda"));

		if (nota.getImpedimento() != null)
			throw new AdempiereException(nota + ": " + nota.getImpedimento());

		NotaOrigem existente = notas.putIfAbsent(nota.getNotaFiscal().get_ID(), nota);

		if (existente != null)
			return existente;

		// A recusa é da nota inteira: não há o que escolher
		if (motivo.isNotaInteira())
			setTudo(nota);

		return nota;
	}

	/**
	 * Põe no lote a quantidade de um produto, sem que se saiba de qual nota ele veio: a última com
	 * saldo, completando com a anterior. Conta o que já está no lote.
	 *
	 * @param quantidade na unidade de estoque
	 * @param busca      onde procurar (organização, parceiro, período)
	 * @return quantidade para a qual não há nota com saldo; zero se coube tudo
	 */
	public BigDecimal adicionaProduto(int M_Product_ID, BigDecimal quantidade, BuscaOrigem busca) {
		BigDecimal noLote = Env.ZERO;

		for (Map.Entry<ItemOrigem, BigDecimal> entry : quantidades.entrySet())
			if (entry.getKey().getLinha().getM_Product_ID() == M_Product_ID)
				noLote = noLote.add(entry.getValue());

		List<ItemOrigem> itens = new ArrayList<ItemOrigem>();

		for (ItemOrigem item : busca.getItens(M_Product_ID, quantidade.add(noLote)))
			itens.add(getDoLote(item));

		DistribuicaoDevolucao<ItemOrigem> distribuicao = new DistribuicaoDevolucao<ItemOrigem>(quantidade, itens,
				item -> item.getSaldo().subtract(getQuantidade(item)));

		for (Map.Entry<ItemOrigem, BigDecimal> entry : distribuicao.getQuantidades().entrySet()) {
			ItemOrigem item = entry.getKey();
			adiciona(item.getNota());
			setQuantidade(item, getQuantidade(item).add(entry.getValue()));
		}

		return distribuicao.getFalta();
	}

	/**
	 * Troca a nota da qual um item é devolvido.
	 *
	 * @return quantidade que não coube na outra nota e continua na atual
	 */
	public BigDecimal troca(ItemOrigem de, ItemOrigem para) {
		ItemOrigem destino = getDoLote(para);

		if (destino == de)
			return getQuantidade(de);

		adiciona(destino.getNota());

		BigDecimal quantidade = getQuantidade(de);
		BigDecimal movida = quantidade.min(destino.getSaldo().subtract(getQuantidade(destino)));
		setQuantidade(destino, getQuantidade(destino).add(movida));
		setQuantidade(de, quantidade.subtract(movida));

		if (getItensEscolhidos(de.getNota()).isEmpty())
			remove(de.getNota());

		return quantidade.subtract(movida);
	}

	/** O mesmo item, na nota que já está no lote: a busca carrega outra cópia dela */
	private ItemOrigem getDoLote(ItemOrigem item) {
		NotaOrigem nota = notas.get(item.getNota().getNotaFiscal().get_ID());

		if (nota != null)
			for (ItemOrigem doLote : nota.getItens())
				if (doLote.getLinha().get_ID() == item.getLinha().get_ID())
					return doLote;

		return item;
	}

	public void remove(NotaOrigem nota) {
		notas.remove(nota.getNotaFiscal().get_ID());
		quantidades.keySet().removeIf(item -> item.getNota() == nota);
		cfops.keySet().removeIf(item -> item.getNota() == nota);
	}

	public void limpa() {
		notas.clear();
		quantidades.clear();
		cfops.clear();
	}

	public List<NotaOrigem> getNotas() {
		return new ArrayList<NotaOrigem>(notas.values());
	}

	/** @param quantidade na unidade de estoque; zero ou null tira o item da devolução */
	public void setQuantidade(ItemOrigem item, BigDecimal quantidade) {
		if (quantidade == null || quantidade.signum() <= 0)
			quantidades.remove(item);
		else
			quantidades.put(item, quantidade);
	}

	public void setTudo(NotaOrigem nota) {
		for (ItemOrigem item : nota.getItens())
			setQuantidade(item, item.getSaldo());
	}

	/** @return quantidade a devolver, na unidade de estoque; zero se o item não foi escolhido */
	public BigDecimal getQuantidade(ItemOrigem item) {
		return quantidades.getOrDefault(item, Env.ZERO);
	}

	public List<ItemOrigem> getItensEscolhidos(NotaOrigem nota) {
		List<ItemOrigem> itens = new ArrayList<ItemOrigem>();

		for (ItemOrigem item : nota.getItens())
			if (quantidades.containsKey(item))
				itens.add(item);

		return itens;
	}

	/** @param cfop CFOP escolhido por quem devolve, com o ponto; null volta ao sugerido */
	public void setCFOP(ItemOrigem item, String cfop) {
		if (cfop == null || cfop.trim().isEmpty())
			cfops.remove(item);
		else
			cfops.put(item, cfop.trim());
	}

	// ------------------------------------------------------------ dados da devolução

	public MotivoDevolucao getMotivo() {
		return motivo;
	}

	/** Muda o motivo. Os CFOP escolhidos eram do motivo anterior, e voltam aos sugeridos */
	public void setMotivo(MotivoDevolucao motivo) {
		this.motivo = motivo;
		cfops.clear();

		if (motivo.isNotaInteira())
			for (NotaOrigem nota : notas.values())
				setTudo(nota);
	}

	public void setC_DocType_ID(int C_DocType_ID) {
		this.C_DocType_ID = C_DocType_ID;
	}

	public void setM_RMAType_ID(int M_RMAType_ID) {
		this.M_RMAType_ID = M_RMAType_ID;
	}

	/** Parceiro das notas que não identificam o consumidor; as outras ficam com o delas */
	public void setParceiro(int C_BPartner_ID, int C_BPartner_Location_ID) {
		this.C_BPartner_ID = C_BPartner_ID;
		this.C_BPartner_Location_ID = C_BPartner_Location_ID;
	}

	/** @return true se alguma nota não identifica o consumidor, que então tem de ser informado */
	public boolean isParceiroNecessario() {
		for (NotaOrigem nota : notas.values())
			if (!nota.isParceiroIdentificado())
				return true;

		return false;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public void setData(Timestamp data) {
		this.data = data;
	}

	/** @param acaoNF ação a executar nas NF geradas: nenhuma (padrão), preparar ou completar */
	public void setAcaoNF(String acaoNF) {
		this.acaoNF = acaoNF;
	}

	// ------------------------------------------------------------ geração

	/** @return o pedido de devolução de uma nota do lote, com o que foi escolhido até agora */
	public SolicitacaoDevolucao getSolicitacao(NotaOrigem nota) {
		return getSolicitacao(nota, nota);
	}

	private SolicitacaoDevolucao getSolicitacao(NotaOrigem nota, NotaOrigem carregada) {
		// A nota pode ter sido cancelada ou devolvida depois de entrar no lote
		if (carregada.getImpedimento() != null)
			throw new AdempiereException(carregada.getImpedimento());

		SolicitacaoDevolucao solicitacao = new SolicitacaoDevolucao(carregada, motivo)
			.setC_DocType_ID(C_DocType_ID)
			.setM_RMAType_ID(M_RMAType_ID)
			.setDescricao(descricao)
			.setData(data)
			.setAcaoNF(acaoNF);

		if (!nota.isParceiroIdentificado())
			solicitacao.setParceiro(C_BPartner_ID, C_BPartner_Location_ID);

		for (ItemOrigem item : getItensEscolhidos(nota)) {
			ItemOrigem itemCarregado = carregada == nota ? item : carregada.getItem(item.getLinha().get_ID());

			if (itemCarregado == null)
				throw new AdempiereException(item + " não está mais na nota");

			solicitacao.setQuantidade(itemCarregado, getQuantidade(item));
			solicitacao.setCFOP(itemCarregado, cfops.get(item));
		}

		return solicitacao;
	}

	/**
	 * Gera a devolução de uma nota do lote. Recarrega a nota na transação: o saldo mostrado na
	 * tela pode ter sido devolvido por outra pessoa.
	 */
	public ResultadoDevolucao gera(NotaOrigem nota, String trxName) {
		int LBR_NotaFiscal_ID = nota.getNotaFiscal().get_ID();

		// Duas pessoas devolvendo a mesma nota: a segunda espera e vê o saldo que sobrou
		DB.getSQLValueEx(trxName, "SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscal WHERE LBR_NotaFiscal_ID=? FOR UPDATE",
				LBR_NotaFiscal_ID);

		return GeradorDevolucao.gera(
				getSolicitacao(nota, new NotaOrigem(new MLBRNotaFiscal(ctx, LBR_NotaFiscal_ID, trxName))));
	}

	/**
	 * Gera a devolução de cada nota com item escolhido. As que derem certo saem do lote; as outras
	 * ficam, para corrigir e tentar de novo.
	 */
	public List<Resultado> gera() {
		List<Resultado> resultados = new ArrayList<Resultado>();

		for (NotaOrigem nota : getNotas()) {
			if (getItensEscolhidos(nota).isEmpty())
				continue;

			Trx trx = Trx.get(Trx.createTrxName("Devolucao"), true);
			trx.setDisplayName(getClass().getName() + "_gera");

			try {
				ResultadoDevolucao devolucao = gera(nota, trx.getTrxName());
				trx.commit(true);
				remove(nota);
				resultados.add(new Resultado(nota, devolucao, null));
			} catch (Exception e) {
				trx.rollback();
				log.log(Level.SEVERE, "Devolução não gerada: " + nota, e);
				resultados.add(new Resultado(nota, null,
						e.getLocalizedMessage() != null ? e.getLocalizedMessage() : e.toString()));
			} finally {
				trx.close();
			}
		}

		return resultados;
	}
}
