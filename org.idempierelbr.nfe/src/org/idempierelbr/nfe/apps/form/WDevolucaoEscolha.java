package org.idempierelbr.nfe.apps.form;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListHead;
import org.adempiere.webui.component.ListHeader;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Listcell;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Vlayout;

/**
 * Lista para escolher uma ou mais opções: as notas de uma busca, os produtos parecidos ou as
 * outras notas de um item.
 *
 * @param <T> o que se escolhe
 */
class WDevolucaoEscolha<T> extends Window implements EventListener<Event> {

	private static final long serialVersionUID = 1L;

	/** Coluna da lista: o título e o texto de cada opção */
	static final class Coluna<T> {
		final String titulo;
		final String largura;
		final boolean numero;
		final Function<T, String> texto;

		/** @param largura largura fixa, ou null para dividir o que sobrar */
		Coluna(String titulo, String largura, boolean numero, Function<T, String> texto) {
			this.titulo = titulo;
			this.largura = largura;
			this.numero = numero;
			this.texto = texto;
		}
	}

	private final Consumer<List<T>> aoEscolher;
	private final Listbox lista = new Listbox();
	private final ConfirmPanel botoes = new ConfirmPanel(true);

	/**
	 * @param instrucao  o que fazer, acima da lista
	 * @param habilitada diz se a opção pode ser escolhida; as outras aparecem, mas desabilitadas
	 * @param varias     true para escolher mais de uma
	 * @param aoEscolher recebe as escolhidas; não é chamado se a pessoa cancelar
	 */
	WDevolucaoEscolha(String titulo, String instrucao, List<T> opcoes, List<Coluna<T>> colunas,
			Predicate<T> habilitada, boolean varias, Consumer<List<T>> aoEscolher) {
		this.aoEscolher = aoEscolher;

		setTitle(titulo);
		setBorder("normal");
		setClosable(true);
		setSizable(true);
		ZKUpdateUtil.setWindowWidthX(this, 860);
		ZKUpdateUtil.setWindowHeightX(this, 460);

		Vlayout layout = new Vlayout();
		layout.setStyle("padding: 8px; height: 100%; box-sizing: border-box;");
		appendChild(layout);
		layout.appendChild(new Label(instrucao));

		lista.setCheckmark(varias);
		lista.setMultiple(varias);
		ZKUpdateUtil.setWidth(lista, "100%");
		ZKUpdateUtil.setVflex(lista, "1");
		ListHead cabecalho = new ListHead();
		cabecalho.setSizable(true);

		for (Coluna<T> coluna : colunas) {
			ListHeader header = new ListHeader(coluna.titulo);

			if (coluna.largura != null)
				header.setWidth(coluna.largura);
			else
				header.setHflex("1");

			if (coluna.numero)
				header.setAlign("right");

			cabecalho.appendChild(header);
		}

		lista.appendChild(cabecalho);

		for (T opcao : opcoes) {
			ListItem item = new ListItem();
			item.setValue(opcao);

			for (Coluna<T> coluna : colunas)
				item.appendChild(new Listcell(coluna.texto.apply(opcao)));

			if (!habilitada.test(opcao)) {
				item.setDisabled(true);
				item.setSelectable(false);
				item.setStyle("color: #888;");
			} else if (!varias) {
				item.addEventListener(Events.ON_DOUBLE_CLICK, this);
			}

			lista.appendChild(item);
		}

		layout.appendChild(lista);
		botoes.addActionListener(this);
		layout.appendChild(botoes);

		addEventListener(Events.ON_OK, this);
		addEventListener(Events.ON_CANCEL, this);
	}

	@Override
	public void onEvent(Event event) throws Exception {
		if (Events.ON_CANCEL.equals(event.getName()) || ConfirmPanel.A_CANCEL.equals(event.getTarget().getId())) {
			dispose();
			return;
		}

		List<T> escolhidas = new ArrayList<T>();

		for (Listitem item : lista.getSelectedItems()) {
			@SuppressWarnings("unchecked")
			T opcao = (T) item.getValue();
			escolhidas.add(opcao);
		}

		if (escolhidas.isEmpty())
			return;

		dispose();
		aoEscolher.accept(escolhidas);
	}
}
