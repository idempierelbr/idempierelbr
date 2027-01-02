package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.compiere.model.MBPartner;
import org.compiere.process.DocAction;
import org.compiere.util.TimeUtil;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.util.TextUtil;

/**
 * O que devolver de uma nota, e por quê. Cada nota de origem dá uma NF de devolução: a SEFAZ aceita
 * só uma nota referenciada (rejeição 255), e é a referência que liga os valores à operação anulada.
 */
public final class SolicitacaoDevolucao {

	private final NotaOrigem nota;
	private final MotivoDevolucao motivo;
	private final Map<ItemOrigem, BigDecimal> quantidades = new LinkedHashMap<ItemOrigem, BigDecimal>();
	private final Map<ItemOrigem, String> cfops = new HashMap<ItemOrigem, String>();

	private int C_DocType_ID;
	private int M_RMAType_ID;
	private int SalesRep_ID;
	private int C_BPartner_ID;
	private int C_BPartner_Location_ID;
	private String descricao;
	private Timestamp data = TimeUtil.getDay(System.currentTimeMillis());
	private String acaoNF = DocAction.ACTION_None;

	public SolicitacaoDevolucao(NotaOrigem nota, MotivoDevolucao motivo) {
		if (nota == null || motivo == null)
			throw new IllegalArgumentException("Informe a nota de origem e o motivo da devolução");

		this.nota = nota;
		this.motivo = motivo;
	}

	/** @param quantidade na unidade de estoque; zero ou null tira o item */
	public SolicitacaoDevolucao setQuantidade(ItemOrigem item, BigDecimal quantidade) {
		if (item.getNota() != nota)
			throw new IllegalArgumentException(item + " não é da nota " + nota);

		if (quantidade == null || quantidade.signum() <= 0)
			quantidades.remove(item);
		else
			quantidades.put(item, quantidade);

		return this;
	}

	/** Devolve todo o saldo da nota */
	public SolicitacaoDevolucao setTudo() {
		for (ItemOrigem item : nota.getItens())
			setQuantidade(item, item.getSaldo());

		return this;
	}

	/** @param cfop CFOP escolhido por quem devolve, com o ponto; null volta ao sugerido */
	public SolicitacaoDevolucao setCFOP(ItemOrigem item, String cfop) {
		if (isVazio(cfop))
			cfops.remove(item);
		else
			cfops.put(item, cfop.trim());

		return this;
	}

	/** @param C_DocType_ID tipo da autorização de devolução ({@link TipoDocumentoDevolucao}) */
	public SolicitacaoDevolucao setC_DocType_ID(int C_DocType_ID) {
		this.C_DocType_ID = C_DocType_ID;
		return this;
	}

	public SolicitacaoDevolucao setM_RMAType_ID(int M_RMAType_ID) {
		this.M_RMAType_ID = M_RMAType_ID;
		return this;
	}

	public SolicitacaoDevolucao setSalesRep_ID(int SalesRep_ID) {
		this.SalesRep_ID = SalesRep_ID;
		return this;
	}

	/** Parceiro da devolução, quando não é o da nota: a NFC-e não identifica o consumidor */
	public SolicitacaoDevolucao setParceiro(int C_BPartner_ID, int C_BPartner_Location_ID) {
		this.C_BPartner_ID = C_BPartner_ID;
		this.C_BPartner_Location_ID = C_BPartner_Location_ID;
		return this;
	}

	public SolicitacaoDevolucao setDescricao(String descricao) {
		this.descricao = descricao;
		return this;
	}

	public SolicitacaoDevolucao setData(Timestamp data) {
		this.data = data;
		return this;
	}

	/** @param acaoNF ação a executar na NF gerada: nenhuma (padrão), preparar ou completar */
	public SolicitacaoDevolucao setAcaoNF(String acaoNF) {
		this.acaoNF = isVazio(acaoNF) ? DocAction.ACTION_None : acaoNF;
		return this;
	}

	// ------------------------------------------------------------ conferência

	/** @return CFOP do item na devolução, com o ponto, ou null se depende da configuração */
	public String getCFOP(ItemOrigem item) {
		String escolhido = cfops.get(item);
		return escolhido != null ? escolhido
				: CFOPDevolucao.sugere(motivo, nota.isCompra(), item.getCFOPNota(), item.getCFOPEntrada());
	}

	/** @return o que impede de gerar a devolução, para mostrar a quem devolve; vazia se nada impede */
	public List<String> getErros() {
		List<String> erros = new ArrayList<String>();

		if (nota.getImpedimento() != null) {
			erros.add(nota.getImpedimento());
			return erros;
		}

		if (quantidades.isEmpty())
			erros.add("Informe a quantidade de ao menos um item");

		List<String> definidos = new ArrayList<String>();

		for (Map.Entry<ItemOrigem, BigDecimal> entry : quantidades.entrySet()) {
			ItemOrigem item = entry.getKey();
			String prefixo = "Item " + item.getLinha().getLine() + " (" + item.getProduto().getValue() + "): ";

			if (entry.getValue().compareTo(item.getSaldo()) > 0)
				erros.add(prefixo + "a quantidade é maior que o saldo a devolver ("
						+ TextUtil.bigdecimalToString(item.paraUnidadeNota(item.getSaldo()), 4) + ")");

			if (item.getDetalhes() == null)
				erros.add(prefixo + "a nota não tem os dados fiscais do item");

			String cfop = getCFOP(item);

			if (cfop != null)
				definidos.add(cfop);
		}

		if (!definidos.isEmpty() && CFOPDevolucao.getFinalidade(motivo, definidos) == null)
			erros.add("Os itens têm CFOP de devolução e de outras operações (" + String.join(", ", definidos)
					+ "), e a SEFAZ não aceita os dois na mesma nota. Gere uma devolução para cada");

		if (motivo == MotivoDevolucao.RECUSA && nota.isCompra())
			erros.add("A recusa na entrega é de uma venda. Para recusar uma compra, não a receba: quem emite a nota"
					+ " de retorno é o fornecedor");
		else if (motivo.isNotaInteira() && !isNotaInteira())
			erros.add("O motivo " + motivo + " é só para a nota inteira. Se parte foi entregue, use "
					+ MotivoDevolucao.DEVOLUCAO);

		if (!isParceiroIdentificado())
			erros.add("Informe o cliente: a nota não identifica o consumidor, e a devolução precisa do CPF ou CNPJ");

		if (C_DocType_ID <= 0)
			erros.add("Informe o tipo de documento da autorização de devolução");

		return erros;
	}

	/** @return o que convém conferir antes de gerar; não impede a devolução */
	public List<String> getAvisos() {
		List<String> avisos = new ArrayList<String>();

		for (ItemOrigem item : quantidades.keySet()) {
			String prefixo = "Item " + item.getLinha().getLine() + " (" + item.getProduto().getValue() + "): ";

			if (getCFOP(item) == null)
				avisos.add(prefixo + "a operação " + item.getCFOPNota()
						+ " não tem um CFOP certo de devolução. Vale o da configuração do tipo de documento");

			if (nota.isCompra() && item.getDetalhes() != null)
				for (MLBRDocLineICMS icms : MLBRDocLineICMS.getOfDetails(item.getDetalhes()))
					if (TextUtil.match(icms.getLBR_ICMS_TaxStatusSN(), MLBRDocLineICMS.CSOSN_101,
							MLBRDocLineICMS.CSOSN_201))
						avisos.add(prefixo + "o fornecedor é do Simples e transferiu crédito de ICMS. Se ele foi"
								+ " aproveitado, tem de ser estornado na apuração");
		}

		return avisos;
	}

	private boolean isNotaInteira() {
		for (ItemOrigem item : nota.getItens()) {
			BigDecimal quantidade = quantidades.get(item);

			if (quantidade == null || item.getDevolvida().signum() != 0
					|| quantidade.compareTo(item.getQuantidade()) != 0)
				return false;
		}

		return true;
	}

	private boolean isParceiroIdentificado() {
		if (C_BPartner_ID > 0 || !MLBRNotaFiscal.MODEL_NFCE.equals(nota.getNotaFiscal().getLBR_NFeModel()))
			return true;

		MBPartner parceiro = new MBPartner(nota.getCtx(), nota.getNotaFiscal().getC_BPartner_ID(),
				nota.getNotaFiscal().get_TrxName());
		return !isVazio(parceiro.get_ValueAsString("LBR_CPF")) || !isVazio(parceiro.get_ValueAsString("LBR_CNPJ"));
	}

	/** @return valor das mercadorias devolvidas, antes de desconto, frete e impostos */
	public BigDecimal getValor(ItemOrigem item) {
		BigDecimal quantidade = quantidades.get(item);

		if (quantidade == null || item.getDetalhes() == null)
			return BigDecimal.ZERO;

		return new RateioDevolucao(item.getQuantidade(), item.getDevolvida(), quantidade)
				.valor(item.getDetalhes().getLBR_GrossAmt());
	}

	private static boolean isVazio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}

	// ------------------------------------------------------------ leitura

	public NotaOrigem getNota() {
		return nota;
	}

	public MotivoDevolucao getMotivo() {
		return motivo;
	}

	/** @return itens a devolver e a quantidade de cada um, na unidade de estoque */
	public Map<ItemOrigem, BigDecimal> getQuantidades() {
		return Collections.unmodifiableMap(quantidades);
	}

	public int getC_DocType_ID() {
		return C_DocType_ID;
	}

	public int getM_RMAType_ID() {
		return M_RMAType_ID;
	}

	public int getSalesRep_ID() {
		return SalesRep_ID;
	}

	public int getC_BPartner_ID() {
		return C_BPartner_ID;
	}

	public int getC_BPartner_Location_ID() {
		return C_BPartner_Location_ID;
	}

	public String getDescricao() {
		return descricao;
	}

	public Timestamp getData() {
		return data;
	}

	public String getAcaoNF() {
		return acaoNF;
	}
}
