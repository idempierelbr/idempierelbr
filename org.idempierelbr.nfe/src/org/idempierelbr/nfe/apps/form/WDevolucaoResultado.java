package org.idempierelbr.nfe.apps.form;

import java.util.List;
import java.util.function.Function;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Label;
import org.compiere.model.PO;
import org.compiere.process.DocAction;
import org.idempierelbr.nfe.devolucao.LoteDevolucao.Resultado;
import org.idempierelbr.nfe.devolucao.ResultadoDevolucao;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.A;
import org.zkoss.zul.Div;

/**
 * O que foi gerado para cada nota, com o atalho para abrir cada documento, e o que não deu certo.
 * Fica na própria aba: quem abre um documento volta e continua com os outros à mão.
 */
class WDevolucaoResultado extends Div {

	private static final long serialVersionUID = 1L;

	WDevolucaoResultado(List<Resultado> resultados, Function<Resultado, String> titulo) {
		setStyle("padding: 8px 4px;");

		for (Resultado resultado : resultados)
			appendChild(cartao(resultado, titulo.apply(resultado)));
	}

	private Div cartao(Resultado resultado, String titulo) {
		boolean erro = resultado.getErro() != null;
		Div cartao = new Div();
		cartao.setStyle("padding: 8px 10px; margin-bottom: 8px; border-left: 4px solid "
				+ (erro ? WDevolucao.COR_ERRO : WDevolucao.COR_CERTO) + "; background: rgba(128,128,128,.08);");
		cartao.appendChild(texto(titulo, "font-weight: bold;"));

		if (erro) {
			cartao.appendChild(texto("Não foi gerada: " + resultado.getErro(), "color: " + WDevolucao.COR_ERRO + ";"));
			return cartao;
		}

		ResultadoDevolucao devolucao = resultado.getDevolucao();
		cartao.appendChild(documento("Nota Fiscal", devolucao.getNotaFiscal()));
		cartao.appendChild(documento("Autorização de devolução", devolucao.getAutorizacao()));

		if (devolucao.getMovimento() != null)
			cartao.appendChild(documento(devolucao.getMovimento().isSOTrx() ? "Recebimento do cliente"
					: "Remessa ao fornecedor", devolucao.getMovimento()));

		if (devolucao.getCredito() != null)
			cartao.appendChild(documento("Fatura de crédito", devolucao.getCredito()));

		for (String aviso : devolucao.getAvisos())
			cartao.appendChild(texto("Confira: " + aviso, "color: " + WDevolucao.COR_AVISO + ";"));

		return cartao;
	}

	private static Div documento(String tipo, PO documento) {
		Div linha = new Div();
		linha.appendChild(new Label(tipo + ": "));

		A link = new A(documento.get_ValueAsString("DocumentNo"));
		int AD_Table_ID = documento.get_Table_ID();
		int Record_ID = documento.get_ID();
		link.addEventListener(Events.ON_CLICK, e -> AEnv.zoom(AD_Table_ID, Record_ID));
		linha.appendChild(link);

		String status = documento.get_ValueAsString("DocStatus");

		if (DocAction.STATUS_Drafted.equals(status))
			linha.appendChild(new Label(" (rascunho)"));
		else if (DocAction.STATUS_InProgress.equals(status))
			linha.appendChild(new Label(" (em andamento)"));

		return linha;
	}

	private static Div texto(String texto, String estilo) {
		Div linha = new Div();
		Label label = new Label(texto);
		label.setMultiline(true);
		label.setStyle(estilo);
		linha.appendChild(label);
		return linha;
	}
}
