package org.idempierelbr.nfe.devolucao;

/**
 * Motivo da devolução, escolhido por quem devolve. Ele define o CFOP ({@link CFOPDevolucao}),
 * a finalidade da NF-e e se a operação gera crédito (fatura de crédito).
 */
public enum MotivoDevolucao {

	/** Devolução de compra ao fornecedor ou de venda pelo cliente */
	DEVOLUCAO("Devolução", true),

	/**
	 * Remessa para conserto ou troca em garantia (x.915). Não é devolução para a SEFAZ: a
	 * mercadoria continua da empresa, então não há crédito.
	 */
	CONSERTO("Conserto ou garantia", false),

	/** Devolução física de mercadoria em consignação, ainda não faturada (x.918) */
	CONSIGNACAO("Devolução de consignação", true),

	/**
	 * Devolução simbólica da mercadoria em consignação que foi vendida (x.919). Só encerra a
	 * consignação: o faturamento vem na nota de venda do consignante, e não há crédito.
	 */
	CONSIGNACAO_SIMBOLICA("Devolução simbólica de consignação", false),

	/**
	 * Recusa total na entrega ou destinatário não localizado. Desde a NT 2025.002-RTC é Nota de
	 * Crédito (finNFe=5, tpNFCredito=03), e não devolução, e vale só para a nota inteira.
	 */
	RECUSA("Recusa na entrega", true);

	private final String descricao;
	private final boolean creditoAdmitido;

	private MotivoDevolucao(String descricao, boolean creditoAdmitido) {
		this.descricao = descricao;
		this.creditoAdmitido = creditoAdmitido;
	}

	public String getDescricao() {
		return descricao;
	}

	/**
	 * @return true se o motivo admite fatura de crédito. Ela só sai se a nota de origem tiver
	 *         sido faturada e se o tipo de documento da autorização indicar o da fatura.
	 */
	public boolean isCreditoAdmitido() {
		return creditoAdmitido;
	}

	/** @return true se o motivo só vale para a nota inteira */
	public boolean isNotaInteira() {
		return this == RECUSA;
	}

	@Override
	public String toString() {
		return descricao;
	}
}
