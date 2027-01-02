package org.idempierelbr.nfe.devolucao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MRMA;
import org.idempierelbr.base.model.MLBRNotaFiscal;

/** Documentos gerados por uma devolução, e o que convém conferir neles */
public final class ResultadoDevolucao {

	MRMA autorizacao;
	MInOut movimento;
	MInvoice credito;
	MLBRNotaFiscal notaFiscal;
	final List<String> avisos = new ArrayList<String>();

	ResultadoDevolucao() {
	}

	/** @return autorização de devolução */
	public MRMA getAutorizacao() {
		return autorizacao;
	}

	/** @return remessa ao fornecedor ou recebimento do cliente, ou null se o tipo não movimenta estoque */
	public MInOut getMovimento() {
		return movimento;
	}

	/** @return fatura de crédito, ou null se a devolução não gera crédito */
	public MInvoice getCredito() {
		return credito;
	}

	public MLBRNotaFiscal getNotaFiscal() {
		return notaFiscal;
	}

	public List<String> getAvisos() {
		return Collections.unmodifiableList(avisos);
	}
}
