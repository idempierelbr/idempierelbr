package org.idempierelbr.nfe.apps.form;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.ClientInfo;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Column;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_M_RMAType;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.devolucao.BuscaOrigem;
import org.idempierelbr.nfe.devolucao.BuscaProduto;
import org.idempierelbr.nfe.devolucao.ItemOrigem;
import org.idempierelbr.nfe.devolucao.LoteDevolucao;
import org.idempierelbr.nfe.devolucao.LoteDevolucao.Resultado;
import org.idempierelbr.nfe.devolucao.MotivoDevolucao;
import org.idempierelbr.nfe.devolucao.NotaOrigem;
import org.idempierelbr.nfe.devolucao.PreviaDevolucao;
import org.idempierelbr.nfe.devolucao.SolicitacaoDevolucao;
import org.idempierelbr.nfe.devolucao.TipoDocumentoDevolucao;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.A;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Cell;
import org.zkoss.zul.Center;
import org.zkoss.zul.Checkbox;
import org.zkoss.zul.Columns;
import org.zkoss.zul.Decimalbox;
import org.zkoss.zul.Div;
import org.zkoss.zul.North;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.South;
import org.zkoss.zul.Vlayout;
import org.zkoss.zul.West;

/**
 * Devolução de compra ou de venda a partir da nota de origem.
 * <p>
 * Dois caminhos levam aos mesmos itens: pela nota (número, chave, pedido ou parceiro) ou pelo
 * produto, para quem tem a mercadoria na mão e não sabe de qual nota ela veio. Cada nota mostra os
 * itens, o que vai sair na NF de devolução e o que falta acertar. Um botão gera todos os
 * documentos.
 * <p>
 * A tela só mostra e pergunta: as regras estão em {@link LoteDevolucao} e no pacote dele.
 */
public class WDevolucao implements IFormController, EventListener<Event> {

	static final String COR_ERRO = "#c0392b";
	static final String COR_AVISO = "#b9770e";
	static final String COR_CERTO = "#27ae60";

	private static final CLogger log = CLogger.getCLogger(WDevolucao.class);

	/** Notas e produtos mostrados numa busca */
	private static final int MAX_NOTAS = 50;
	private static final int MAX_PRODUTOS = 50;
	private static final int TAMANHO_CHAVE = 44;
	private static final int COLUNAS = 9;

	private static final String EVENTO_GERAR = "onGerarDevolucao";

	private final WDevolucaoForm form;
	private LoteDevolucao lote;
	/** Notas que entraram pelo produto: mostram só os itens escolhidos, até que se peça o resto */
	private final Set<NotaOrigem> resumidas = new HashSet<NotaOrigem>();
	private final List<CartaoNota> cartoes = new ArrayList<CartaoNota>();

	/** Organização das notas da lista, para voltar a ela se a pessoa desistir da troca */
	private int orgAtual;
	/** Largura da tela no último desenho */
	private int largura;

	private DecimalFormat formatoValor;
	private DecimalFormat formatoQuantidade;
	private SimpleDateFormat formatoData;

	// busca
	private final Radio radioCompra = new Radio("Devolver compra ao fornecedor");
	private final Radio radioVenda = new Radio("Receber devolução de venda do cliente");
	private final Label labelParceiro = new Label();
	private WEditor editorParceiro;
	private final Textbox textoNota = new Textbox();
	private final Textbox textoPedido = new Textbox();
	private final WDateEditor editorDe = new WDateEditor("DateFrom", false, false, true, "Emissão de");
	private final WDateEditor editorAte = new WDateEditor("DateTo", false, false, true, "Emissão até");
	private final Textbox textoProduto = new Textbox();
	private final Decimalbox caixaQuantidade = new Decimalbox(BigDecimal.ONE);

	// dados da devolução
	private Listbox listaOrg;
	private final Listbox listaMotivo = ListboxFactory.newDropdownListbox();
	private final Listbox listaTipo = ListboxFactory.newDropdownListbox();
	private final Listbox listaTipoRMA = ListboxFactory.newDropdownListbox();
	private final Listbox listaAcao = ListboxFactory.newDropdownListbox();
	private final WDateEditor editorData = new WDateEditor("DateDoc", true, false, true, "Data");
	private final Textbox textoDescricao = new Textbox();
	private final Label semTipo = new Label();
	private WEditor editorCliente;
	private Row linhaCliente;
	private Row linhaTipoRMA;

	// itens e rodapé
	private Rows linhas;
	/** Documentos da última geração, até que outra devolução comece */
	private final Div resultado = new Div();
	private final Div vazio = new Div();
	private final Label textoVazio = new Label();
	private final Label resumo = new Label();
	private final ConfirmPanel botoes = new ConfirmPanel(true, false, true, false, false, false);

	public WDevolucao() {
		form = new WDevolucaoForm(this);
		LayoutUtils.addSclass("tab-editor-form", form);
	}

	@Override
	public ADForm getForm() {
		return form;
	}

	private int getWindowNo() {
		return form.getWindowNo();
	}

	void initForm() {
		try {
			formatoValor = DisplayType.getNumberFormat(DisplayType.Amount, Env.getLanguage(Env.getCtx()));
			formatoQuantidade = DisplayType.getNumberFormat(DisplayType.Quantity, Env.getLanguage(Env.getCtx()));
			formatoData = DisplayType.getDateFormat(DisplayType.Date, Env.getLanguage(Env.getCtx()));
			lote = new LoteDevolucao(Env.getCtx(), true);
			monta();
			atualizaOperacao();
			form.addEventListener(EVENTO_GERAR, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "WDevolucao.initForm", e);
			throw new AdempiereException("Não foi possível abrir a tela de devolução: " + e.getLocalizedMessage(), e);
		}
	}

	// ------------------------------------------------------------ montagem

	private void monta() {
		ZKUpdateUtil.setWidth(form, "100%");
		ZKUpdateUtil.setHeight(form, "100%");
		form.setStyle("position: relative; padding: 0; margin: 0");

		Borderlayout layout = new Borderlayout();
		LayoutUtils.addSclass("tab-editor-form-content", layout);
		ZKUpdateUtil.setWidth(layout, "100%");
		ZKUpdateUtil.setHeight(layout, "100%");
		form.appendChild(layout);

		North topo = new North();
		topo.setSplittable(false);
		layout.appendChild(topo);
		topo.appendChild(montaBusca());

		West lado = new West();
		lado.setTitle("Dados da devolução");
		lado.setSplittable(true);
		lado.setCollapsible(true);
		lado.setAutoscroll(true);
		ZKUpdateUtil.setWidth(lado, "290px");
		lado.setOpen(!ClientInfo.maxWidth(ClientInfo.MEDIUM_WIDTH - 1));
		layout.appendChild(lado);
		lado.appendChild(montaDados());

		Center centro = new Center();
		centro.setAutoscroll(true);
		layout.appendChild(centro);
		centro.appendChild(montaItens());

		South rodape = new South();
		rodape.setSplittable(false);
		layout.appendChild(rodape);
		Vlayout pe = new Vlayout();
		pe.setStyle("padding: 4px 8px;");
		resumo.setStyle("font-weight: bold;");
		pe.appendChild(resumo);
		botoes.getOKButton().setLabel("Gerar devolução");
		botoes.getButton(ConfirmPanel.A_RESET).setLabel("Limpar");
		botoes.getButton(ConfirmPanel.A_CANCEL).setLabel("Fechar");
		botoes.addActionListener(this);
		pe.appendChild(botoes);
		rodape.appendChild(pe);

		// A busca muda de altura quando os campos passam para a linha de baixo. Só a largura conta:
		// no celular, abrir o teclado também avisa, e redesenhar tiraria o cursor do campo
		largura = ClientInfo.get().desktopWidth;
		ClientInfo.onClientInfo(form, () -> {
			if (largura != ClientInfo.get().desktopWidth) {
				largura = ClientInfo.get().desktopWidth;
				layout.invalidate();
			}
		});
	}

	private Component montaBusca() {
		Vlayout busca = new Vlayout();
		busca.setStyle("padding: 8px;");

		Radiogroup operacao = new Radiogroup();
		operacao.appendChild(radioCompra);
		operacao.appendChild(radioVenda);
		radioCompra.setSelected(true);
		radioVenda.setStyle("margin-left: 16px;");
		operacao.addEventListener(Events.ON_CHECK, this);

		editorParceiro = novoParceiro();
		ZKUpdateUtil.setWidth((HtmlBasedComponent) editorParceiro.getComponent(), "280px");
		busca.appendChild(faixa(operacao, labelParceiro, editorParceiro.getComponent()));

		textoNota.setPlaceholder("Número da nota ou chave de acesso");
		textoNota.setTooltiptext("Aceita o leitor de código de barras do DANFE."
				+ " Em branco, a busca traz as últimas notas do parceiro ou do período");
		ZKUpdateUtil.setWidth(textoNota, "330px");
		textoPedido.setPlaceholder("Número do pedido");
		ZKUpdateUtil.setWidth(textoPedido, "130px");
		Button botaoNota = botao("Buscar nota", e -> buscaNota());
		textoNota.addEventListener(Events.ON_OK, e -> executa(this::buscaNota));
		textoPedido.addEventListener(Events.ON_OK, e -> executa(this::buscaNota));
		busca.appendChild(faixa(titulo("Tenho a nota"), textoNota, textoPedido, new Label("Emissão de"),
				editorDe.getComponent(), new Label("até"), editorAte.getComponent(), botaoNota));

		textoProduto.setPlaceholder("Código, EAN, código do fornecedor ou nome");
		textoProduto.setTooltiptext("O sistema sugere a última nota do produto com saldo para devolver."
				+ " Se não bastar, completa com a anterior");
		ZKUpdateUtil.setWidth(textoProduto, "330px");
		caixaQuantidade.setFormat("#,##0.####");
		ZKUpdateUtil.setWidth(caixaQuantidade, "90px");
		Button botaoProduto = botao("Adicionar produto", e -> buscaProduto());
		textoProduto.addEventListener(Events.ON_OK, e -> executa(this::buscaProduto));
		caixaQuantidade.addEventListener(Events.ON_OK, e -> executa(this::buscaProduto));
		busca.appendChild(faixa(titulo("Só sei o produto"), textoProduto, new Label("Quantidade"), caixaQuantidade,
				botaoProduto));

		return busca;
	}

	private Grid montaDados() {
		Grid grid = GridFactory.newGridLayout();
		Columns colunas = new Columns();
		grid.appendChild(colunas);
		Column coluna = new Column();
		coluna.setHflex("min");
		coluna.setAlign("right");
		colunas.appendChild(coluna);
		coluna = new Column();
		coluna.setHflex("1");
		colunas.appendChild(coluna);
		Rows rows = new Rows();
		grid.appendChild(rows);

		listaOrg = novaListaOrg();
		listaOrg.addEventListener(Events.ON_SELECT, this);
		linha(rows, Msg.getElement(Env.getCtx(), "AD_Org_ID"), listaOrg);

		listaMotivo.addEventListener(Events.ON_SELECT, this);
		linha(rows, "Motivo", listaMotivo);

		Vlayout tipo = new Vlayout();
		ZKUpdateUtil.setHflex(listaTipo, "1");
		semTipo.setStyle("color: " + COR_ERRO + ";");
		semTipo.setMultiline(true);
		tipo.appendChild(listaTipo);
		tipo.appendChild(semTipo);
		listaTipo.addEventListener(Events.ON_SELECT, this);
		linha(rows, Msg.getElement(Env.getCtx(), "C_DocType_ID"), tipo);

		editorCliente = novoParceiro();
		editorCliente.addValueChangeListener(e -> {
			lote.setParceiro(getID(editorCliente), 0);
			atualizaCartoes();
		});
		linhaCliente = linha(rows, "Cliente da devolução", editorCliente.getComponent());
		((HtmlBasedComponent) editorCliente.getComponent())
			.setTooltiptext("A NFC-e não identifica o consumidor, e a nota de devolução precisa do CPF ou CNPJ dele");

		for (PO tipoRMA : new Query(Env.getCtx(), X_M_RMAType.Table_Name, null, null).setClient_ID()
				.setOnlyActiveRecords(true).setOrderBy("Name").list())
			listaTipoRMA.addItem(new KeyNamePair(tipoRMA.get_ID(), tipoRMA.get_ValueAsString("Name")));

		if (listaTipoRMA.getItemCount() > 0)
			listaTipoRMA.setSelectedIndex(0);

		listaTipoRMA.addEventListener(Events.ON_SELECT, this);
		linhaTipoRMA = linha(rows, Msg.getElement(Env.getCtx(), "M_RMAType_ID"), listaTipoRMA);
		linhaTipoRMA.setVisible(listaTipoRMA.getItemCount() > 1);

		editorData.setValue(new Timestamp(System.currentTimeMillis()));
		editorData.addValueChangeListener(e -> lote.setData((Timestamp) editorData.getValue()));
		linha(rows, Msg.getElement(Env.getCtx(), "DateDoc"), editorData.getComponent());

		textoDescricao.setRows(2);
		textoDescricao.setMaxlength(255);
		textoDescricao.addEventListener(Events.ON_CHANGE, e -> lote.setDescricao(textoDescricao.getValue()));
		linha(rows, Msg.getElement(Env.getCtx(), "Description"), textoDescricao);

		listaAcao.addItem(new ValueNamePair(DocAction.ACTION_None, "Deixar em rascunho"));
		listaAcao.addItem(new ValueNamePair(DocAction.ACTION_Prepare, "Preparar"));
		listaAcao.addItem(new ValueNamePair(DocAction.ACTION_Complete, "Completar"));
		listaAcao.setSelectedIndex(0);
		listaAcao.setTooltiptext("Ao completar, a transmissão à SEFAZ segue a configuração da empresa");
		listaAcao.addEventListener(Events.ON_SELECT, this);
		linha(rows, "Nota Fiscal gerada", listaAcao);

		return grid;
	}

	private Component montaItens() {
		Vlayout painel = new Vlayout();
		painel.setStyle("padding: 0 4px;");
		painel.appendChild(resultado);
		textoVazio.setMultiline(true);
		textoVazio.setStyle("color: #777;");
		vazio.setStyle("padding: 32px; text-align: center;");
		vazio.appendChild(textoVazio);
		painel.appendChild(vazio);

		Grid grid = GridFactory.newGridLayout();
		ZKUpdateUtil.setWidth(grid, "100%");
		// Em tela estreita, rola para o lado em vez de espremer o nome do produto
		grid.setStyle("min-width: 740px;");
		Columns colunas = new Columns();
		colunas.setSizable(true);
		grid.appendChild(colunas);
		coluna(colunas, "", "34px", "center");
		coluna(colunas, "Produto", null, null);
		coluna(colunas, "Qtd. da nota", "95px", "right");
		coluna(colunas, "Já devolvida", "85px", "right");
		coluna(colunas, "Saldo", "70px", "right");
		coluna(colunas, "Devolver", "90px", "right");
		coluna(colunas, "CFOP", "72px", null);
		coluna(colunas, "Valor", "95px", "right");
		coluna(colunas, "", "88px", "center");
		linhas = new Rows();
		grid.appendChild(linhas);
		Div rolagem = new Div();
		rolagem.setStyle("overflow-x: auto;");
		rolagem.appendChild(grid);
		painel.appendChild(rolagem);
		return painel;
	}

	private static void coluna(Columns colunas, String titulo, String largura, String alinhamento) {
		Column coluna = new Column(titulo);

		if (largura != null)
			coluna.setWidth(largura);
		else
			coluna.setHflex("1");

		if (alinhamento != null)
			coluna.setAlign(alinhamento);

		colunas.appendChild(coluna);
	}

	private static Row linha(Rows rows, String titulo, Component campo) {
		Row row = new Row();

		if (campo instanceof HtmlBasedComponent)
			ZKUpdateUtil.setHflex((HtmlBasedComponent) campo, "1");

		row.appendChild(new Label(titulo).rightAlign());
		row.appendChild(campo);
		rows.appendChild(row);
		return row;
	}

	/** Campos lado a lado, que passam para a linha de baixo em tela estreita */
	private static Div faixa(Component... componentes) {
		Div faixa = new Div();
		faixa.setStyle("display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; margin-bottom: 4px;");

		for (Component componente : componentes)
			faixa.appendChild(componente);

		return faixa;
	}

	private static Label titulo(String texto) {
		Label label = new Label(texto);
		label.setStyle("font-weight: bold; min-width: 120px;");
		return label;
	}

	private Button botao(String texto, EventListener<Event> acao) {
		Button botao = new Button(texto);
		botao.addEventListener(Events.ON_CLICK, e -> executa(() -> acao.onEvent(e)));
		return botao;
	}

	/** Ação de uma nota ou de um item: mais leve que um botão, porque se repete na lista */
	private A link(String texto, EventListener<Event> acao) {
		A link = new A(texto);
		link.setStyle("white-space: nowrap;");
		link.addEventListener(Events.ON_CLICK, e -> executa(() -> acao.onEvent(e)));
		return link;
	}

	private WEditor novoParceiro() {
		try {
			MLookup lookup = MLookupFactory.get(Env.getCtx(), getWindowNo(), 0, DisplayType.Search,
					Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, false, null);
			return new WSearchEditor("C_BPartner_ID", false, false, true, lookup);
		} catch (Exception e) {
			throw new AdempiereException(e);
		}
	}

	/** As organizações que o papel enxerga. A nota e os documentos são de uma só */
	private Listbox novaListaOrg() {
		Listbox lista = ListboxFactory.newDropdownListbox();
		MRole role = MRole.getDefault();

		for (MOrg org : new Query(Env.getCtx(), MOrg.Table_Name, "AD_Org_ID>0 AND IsSummary='N'", null).setClient_ID()
				.setOnlyActiveRecords(true).setOrderBy("Name").<MOrg>list())
			if (role.isOrgAccess(org.getAD_Org_ID(), true))
				lista.addItem(new KeyNamePair(org.getAD_Org_ID(), org.getName()));

		if (lista.getItemCount() > 0) {
			lista.setSelectedKeyNamePair(new KeyNamePair(Env.getAD_Org_ID(Env.getCtx()), ""));

			if (lista.getSelectedIndex() < 0)
				lista.setSelectedIndex(0);
		}

		return lista;
	}

	// ------------------------------------------------------------ eventos

	private interface Acao {
		void executa() throws Exception;
	}

	/** O erro de regra vira mensagem; o inesperado também vai para o log */
	private void executa(Acao acao) {
		try {
			acao.executa();
		} catch (AdempiereException e) {
			Dialog.error(getWindowNo(), "", e.getLocalizedMessage());
		} catch (Exception e) {
			log.log(Level.SEVERE, "Devolução", e);
			Dialog.error(getWindowNo(), "", e.getLocalizedMessage() != null ? e.getLocalizedMessage() : e.toString());
		}
	}

	@Override
	public void onEvent(Event event) throws Exception {
		Component alvo = event.getTarget();

		if (EVENTO_GERAR.equals(event.getName()))
			gera();
		else if (Events.ON_CHECK.equals(event.getName()))
			mudaOperacao();
		else if (alvo == listaOrg)
			mudaOrg();
		else if (alvo == listaMotivo)
			mudaMotivo();
		else if (alvo == listaTipo || alvo == listaTipoRMA || alvo == listaAcao)
			mudaOpcoes();
		else if (ConfirmPanel.A_OK.equals(alvo.getId()))
			executa(this::confirma);
		else if (ConfirmPanel.A_RESET.equals(alvo.getId()))
			limpa();
		else if (ConfirmPanel.A_CANCEL.equals(alvo.getId()))
			SessionManager.getAppDesktop().closeActiveWindow();
	}

	private void mudaOperacao() {
		if (radioCompra.isSelected() == lote.isCompra())
			return;

		perguntaSePerde("As notas da lista são " + (lote.isCompra() ? "de compra" : "de venda")
				+ ". Trocar a operação tira todas da lista.", this::atualizaOperacao, () -> {
					radioCompra.setSelected(lote.isCompra());
					radioVenda.setSelected(!lote.isCompra());
				});
	}

	private void mudaOrg() {
		perguntaSePerde("As notas da lista são de outra organização. Trocar a organização tira todas da lista.",
				() -> {
					lote.limpa();
					atualizaTipos();
					atualizaLista();
				}, () -> listaOrg.setSelectedKeyNamePair(new KeyNamePair(orgAtual, "")));
	}

	private void perguntaSePerde(String pergunta, Runnable sim, Runnable nao) {
		if (lote.getNotas().isEmpty()) {
			sim.run();
			return;
		}

		Dialog.ask(getWindowNo(), "", pergunta + "\n\nContinuar?", resposta -> {
			if (Boolean.TRUE.equals(resposta))
				sim.run();
			else
				nao.run();
		});
	}

	private void atualizaOperacao() {
		boolean compra = radioCompra.isSelected();
		MotivoDevolucao motivo = getMotivo();
		lote = new LoteDevolucao(Env.getCtx(), compra);
		lote.setDescricao(textoDescricao.getValue());
		lote.setData((Timestamp) editorData.getValue());
		Env.setContext(Env.getCtx(), getWindowNo(), "IsSOTrx", !compra);

		labelParceiro.setValue(compra ? "Fornecedor" : "Cliente");
		editorParceiro.setValue(null);
		editorCliente.setValue(null);
		textoVazio.setValue("Busque a nota " + (compra ? "de compra" : "de venda")
				+ " que será devolvida. Se não souber qual é, informe o produto:"
				+ "\no sistema sugere a última nota com saldo para devolver."
				+ (compra ? "" : "\nPelo produto, informe também o cliente."));

		listaMotivo.removeAllItems();

		for (MotivoDevolucao opcao : MotivoDevolucao.values())
			// Quem recusa uma compra não a recebe: a nota de retorno é do fornecedor
			if (!compra || opcao != MotivoDevolucao.RECUSA)
				listaMotivo.addItem(new ValueNamePair(opcao.name(), opcao.getDescricao()));

		listaMotivo.setSelectedValueNamePair(new ValueNamePair(motivo != null ? motivo.name() : "", ""));

		if (listaMotivo.getSelectedIndex() < 0)
			listaMotivo.setSelectedIndex(0);

		lote.setMotivo(getMotivo());
		mudaOpcoes();
		atualizaTipos();
		atualizaLista();
	}

	private MotivoDevolucao getMotivo() {
		ValueNamePair opcao = listaMotivo.getSelectedItem() == null ? null
				: listaMotivo.getSelectedItem().toValueNamePair();
		return opcao == null ? null : MotivoDevolucao.valueOf(opcao.getValue());
	}

	private void mudaMotivo() {
		lote.setMotivo(getMotivo());

		if (getMotivo().isNotaInteira())
			resumidas.clear();

		atualizaTipos();
		atualizaLista();
	}

	private void mudaOpcoes() {
		lote.setC_DocType_ID(getID(listaTipo));
		lote.setM_RMAType_ID(getID(listaTipoRMA));
		lote.setAcaoNF(listaAcao.getSelectedItem().toValueNamePair().getValue());
		atualizaCartoes();
	}

	/** Os tipos de documento que servem para o motivo, na organização */
	private void atualizaTipos() {
		int anterior = getID(listaTipo);
		orgAtual = getID(listaOrg);
		listaTipo.removeAllItems();

		for (MDocType tipo : TipoDocumentoDevolucao.getTipos(Env.getCtx(), orgAtual, lote.isCompra(),
				lote.getMotivo(), null))
			listaTipo.addItem(new KeyNamePair(tipo.get_ID(), tipo.get_Translation("Name")));

		boolean nenhum = listaTipo.getItemCount() == 0;
		listaTipo.setVisible(!nenhum);
		semTipo.setVisible(nenhum);
		semTipo.setValue("Nenhum tipo de documento de autorização de devolução "
				+ (lote.isCompra() ? "ao fornecedor" : "do cliente") + " tem CFOP para este motivo");

		if (!nenhum) {
			listaTipo.setSelectedKeyNamePair(new KeyNamePair(anterior, ""));

			if (listaTipo.getSelectedIndex() < 0)
				listaTipo.setSelectedIndex(0);
		}

		lote.setC_DocType_ID(getID(listaTipo));
	}

	private void limpa() {
		perguntaSePerde("Tirar todas as notas da lista?", () -> {
			lote.limpa();
			textoNota.setValue("");
			textoPedido.setValue("");
			textoProduto.setValue("");
			caixaQuantidade.setValue(BigDecimal.ONE);
			editorParceiro.setValue(null);
			editorDe.setValue(null);
			editorAte.setValue(null);
			atualizaLista();
			textoNota.setFocus(true);
		}, () -> { });
	}

	// ------------------------------------------------------------ busca pela nota

	private BuscaOrigem novaBusca() {
		return new BuscaOrigem(Env.getCtx(), lote.isCompra(), null)
			.setAD_Org_ID(getID(listaOrg))
			.setC_BPartner_ID(getID(editorParceiro))
			.setPeriodo((Timestamp) editorDe.getValue(), (Timestamp) editorAte.getValue());
	}

	private void buscaNota() {
		String texto = Objects.toString(textoNota.getValue(), "").trim();
		String digitos = texto.replaceAll("\\D", "");
		BuscaOrigem busca = novaBusca();

		if (digitos.length() == TAMANHO_CHAVE)
			// A chave basta: nenhum outro filtro pode escondê-la
			busca = new BuscaOrigem(Env.getCtx(), lote.isCompra(), null).setChave(digitos);
		else
			busca.setNumero(texto).setC_Order_ID(getC_Order_ID());

		List<NotaOrigem> notas = busca.getNotas(MAX_NOTAS);

		if (notas.isEmpty())
			throw new AdempiereException("Nenhuma nota " + (lote.isCompra() ? "de compra" : "de venda")
					+ " encontrada na organização " + MOrg.get(Env.getCtx(), getID(listaOrg)).getName()
					+ ". Confira o que foi informado, a organização"
					+ (lote.isCompra() ? " e se a nota do fornecedor já foi importada" : ""));

		if (notas.size() == 1) {
			adiciona(notas);
			return;
		}

		AEnv.showCenterScreen(new WDevolucaoEscolha<NotaOrigem>("Notas encontradas",
				"Marque as notas a devolver" + (notas.size() == MAX_NOTAS
						? ". Só as " + MAX_NOTAS + " mais recentes aparecem: filtre para ver outras" : ""),
				notas, getColunasNota(), nota -> nota.getImpedimento() == null, true,
				escolhidas -> executa(() -> adiciona(escolhidas))));
	}

	private List<WDevolucaoEscolha.Coluna<NotaOrigem>> getColunasNota() {
		return Arrays.asList(
				new WDevolucaoEscolha.Coluna<NotaOrigem>("Nota", "130px", false, NotaOrigem::toString),
				new WDevolucaoEscolha.Coluna<NotaOrigem>("Parceiro", null, false, WDevolucao::getParceiro),
				new WDevolucaoEscolha.Coluna<NotaOrigem>("Emissão", "90px", false,
						nota -> data(nota.getNotaFiscal().getDateDoc())),
				new WDevolucaoEscolha.Coluna<NotaOrigem>("Valor", "110px", true,
						nota -> formatoValor.format(nota.getNotaFiscal().getGrandTotal())),
				new WDevolucaoEscolha.Coluna<NotaOrigem>("Situação", "260px", false, WDevolucao::getSituacao));
	}

	private static String getSituacao(NotaOrigem nota) {
		if (nota.getImpedimento() != null)
			return nota.getImpedimento();

		for (ItemOrigem item : nota.getItens())
			if (item.getDevolvida().signum() > 0)
				return "Devolvida em parte";

		return "Nada devolvido";
	}

	private int getC_Order_ID() {
		String numero = Objects.toString(textoPedido.getValue(), "").trim();

		if (numero.isEmpty())
			return 0;

		int C_Order_ID = new Query(Env.getCtx(), MOrder.Table_Name, "DocumentNo=? AND IsSOTrx=?", null)
			.setParameters(numero, !lote.isCompra())
			.setClient_ID()
			.setApplyAccessFilter(true)
			.setOrderBy("DateOrdered DESC")
			.firstId();

		if (C_Order_ID <= 0)
			throw new AdempiereException("Pedido " + numero + " não encontrado");

		return C_Order_ID;
	}

	private void adiciona(List<NotaOrigem> notas) {
		for (NotaOrigem nota : notas) {
			int AD_Org_ID = nota.getNotaFiscal().getAD_Org_ID();

			if (AD_Org_ID != getID(listaOrg))
				throw new AdempiereException(nota + " é da organização " + MOrg.get(Env.getCtx(), AD_Org_ID).getName()
						+ ". Troque a organização para devolvê-la");

			resumidas.remove(lote.adiciona(nota));
		}

		textoNota.setValue("");
		atualizaLista();
		textoNota.setFocus(true);
	}

	// ------------------------------------------------------------ busca pelo produto

	private void buscaProduto() {
		BigDecimal quantidade = caixaQuantidade.getValue();

		if (quantidade == null || quantidade.signum() <= 0)
			throw new AdempiereException("Informe a quantidade a devolver");

		if (Util.isEmpty(textoProduto.getValue(), true))
			throw new AdempiereException("Informe o produto");

		// Sem o cliente, a sugestão seria a última venda do produto para qualquer pessoa
		if (!lote.isCompra() && getID(editorParceiro) <= 0)
			throw new AdempiereException("Informe o cliente que está devolvendo o produto");

		List<MProduct> produtos = BuscaProduto.busca(Env.getCtx(), textoProduto.getValue(),
				lote.isCompra() ? getID(editorParceiro) : 0, MAX_PRODUTOS, null);

		if (produtos.isEmpty())
			throw new AdempiereException("Nenhum produto encontrado com \"" + textoProduto.getValue().trim() + "\"");

		if (produtos.size() == 1) {
			adicionaProduto(produtos.get(0), quantidade);
			return;
		}

		AEnv.showCenterScreen(new WDevolucaoEscolha<MProduct>("Produtos encontrados", "Escolha o produto a devolver",
				produtos,
				Arrays.asList(
						new WDevolucaoEscolha.Coluna<MProduct>("Código", "160px", false, MProduct::getValue),
						new WDevolucaoEscolha.Coluna<MProduct>("Produto", null, false, MProduct::getName),
						new WDevolucaoEscolha.Coluna<MProduct>("EAN", "140px", false, MProduct::getUPC),
						new WDevolucaoEscolha.Coluna<MProduct>("UDM", "60px", false,
								produto -> getUnidade(produto.getC_UOM_ID()))),
				produto -> true, false,
				escolhidos -> executa(() -> adicionaProduto(escolhidos.get(0), quantidade))));
	}

	private void adicionaProduto(MProduct produto, BigDecimal quantidade) {
		Set<NotaOrigem> antes = new HashSet<NotaOrigem>(lote.getNotas());
		BigDecimal falta = lote.adicionaProduto(produto.get_ID(), quantidade, novaBusca());

		for (NotaOrigem nota : lote.getNotas())
			if (!antes.contains(nota))
				resumidas.add(nota);

		atualizaLista();

		if (falta.signum() > 0)
			Dialog.warn(getWindowNo(), "", (falta.compareTo(quantidade) == 0 ? "Não há nota" : "Faltou nota para "
					+ formatoQuantidade.format(falta) + " " + getUnidade(produto.getC_UOM_ID()) + ": não há outra")
					+ (lote.isCompra() ? " de compra" : " de venda para este cliente") + " com saldo para devolver de "
					+ produto.getName(), null);

		if (falta.compareTo(quantidade) < 0) {
			textoProduto.setValue("");
			caixaQuantidade.setValue(BigDecimal.ONE);
		}

		textoProduto.setFocus(true);
	}

	private void trocaNota(ItemOrigem item) {
		List<ItemOrigem> outras = new ArrayList<ItemOrigem>();
		BuscaOrigem busca = new BuscaOrigem(Env.getCtx(), lote.isCompra(), null).setAD_Org_ID(getID(listaOrg));

		// Na venda, a nota tem de ser do mesmo cliente
		if (!lote.isCompra())
			busca.setC_BPartner_ID(item.getNota().getNotaFiscal().getC_BPartner_ID());

		for (ItemOrigem outro : busca.getItens(item.getLinha().getM_Product_ID(), null))
			if (outro.getLinha().get_ID() != item.getLinha().get_ID())
				outras.add(outro);

		if (outras.isEmpty())
			throw new AdempiereException("Não há outra nota com saldo para devolver de " + item.getProduto().getName());

		AEnv.showCenterScreen(new WDevolucaoEscolha<ItemOrigem>("Trocar a nota de " + item.getProduto().getName(),
				"Escolha de qual nota o produto será devolvido", outras,
				Arrays.asList(
						new WDevolucaoEscolha.Coluna<ItemOrigem>("Nota", "130px", false, i -> i.getNota().toString()),
						new WDevolucaoEscolha.Coluna<ItemOrigem>("Parceiro", null, false,
								i -> getParceiro(i.getNota())),
						new WDevolucaoEscolha.Coluna<ItemOrigem>("Emissão", "90px", false,
								i -> data(i.getNota().getNotaFiscal().getDateDoc())),
						new WDevolucaoEscolha.Coluna<ItemOrigem>("Saldo", "100px", true,
								i -> formatoQuantidade.format(i.paraUnidadeNota(i.getSaldo()))),
						new WDevolucaoEscolha.Coluna<ItemOrigem>("UDM", "60px", false,
								i -> getUnidade(i.getLinha().getC_UOM_ID())),
						new WDevolucaoEscolha.Coluna<ItemOrigem>("Preço", "110px", true,
								i -> formatoValor.format(i.getLinha().getPriceActual()))),
				i -> true, false, escolhidos -> executa(() -> {
					Set<NotaOrigem> antes = new HashSet<NotaOrigem>(lote.getNotas());
					BigDecimal ficou = lote.troca(item, escolhidos.get(0));

					for (NotaOrigem nota : lote.getNotas())
						if (!antes.contains(nota))
							resumidas.add(nota);

					atualizaLista();

					if (ficou.signum() > 0)
						Dialog.info(getWindowNo(), "", "A nota escolhida não tinha saldo para tudo: o resto continua na "
								+ item.getNota());
				})));
	}

	// ------------------------------------------------------------ lista de itens

	/** Remonta a lista inteira: só quando uma nota entra ou sai, para não tirar o cursor do campo */
	private void atualizaLista() {
		linhas.getChildren().clear();
		cartoes.clear();
		resumidas.retainAll(lote.getNotas());

		resultado.getChildren().clear();

		for (NotaOrigem nota : lote.getNotas())
			cartoes.add(new CartaoNota(nota));

		boolean semNotas = cartoes.isEmpty();
		vazio.setVisible(semNotas);
		linhas.getGrid().setVisible(!semNotas);
		linhaCliente.setVisible(lote.isParceiroNecessario());

		// Quem buscou pelo cliente já disse quem está devolvendo
		if (lote.isParceiroNecessario() && getID(editorCliente) <= 0 && getID(editorParceiro) > 0) {
			editorCliente.setValue(editorParceiro.getValue());
			lote.setParceiro(getID(editorCliente), 0);
		}

		atualizaCartoes();
	}

	private void atualizaCartoes() {
		BigDecimal total = Env.ZERO;
		int notas = 0;
		int itens = 0;
		boolean pronto = true;

		for (CartaoNota cartao : cartoes) {
			cartao.atualiza();

			if (cartao.escolhidos == 0)
				continue;

			notas++;
			itens += cartao.escolhidos;
			total = total.add(cartao.total);
			pronto &= cartao.pronto;
		}

		resumo.setValue(notas == 0 ? "Nenhum item escolhido"
				: (notas == 1 ? "1 nota de devolução" : notas + " notas de devolução") + ", "
						+ (itens == 1 ? "1 item" : itens + " itens") + ", total previsto de R$ "
						+ formatoValor.format(total));
		botoes.getOKButton().setDisabled(notas == 0 || !pronto);
	}

	/** Uma nota de origem na lista: o cabeçalho, os itens e a prévia da devolução dela */
	private final class CartaoNota {
		private final NotaOrigem nota;
		private final List<LinhaItem> itens = new ArrayList<LinhaItem>();
		private final Label previa = new Label();
		private final Label mensagens = new Label();
		private int escolhidos;
		private BigDecimal total = Env.ZERO;
		private boolean pronto;

		private CartaoNota(NotaOrigem nota) {
			this.nota = nota;
			MLBRNotaFiscal nf = nota.getNotaFiscal();

			Label titulo = new Label(nota + "  ·  " + getParceiro(nota) + "  ·  " + data(nf.getDateDoc()) + "  ·  R$ "
					+ formatoValor.format(nf.getGrandTotal()));
			titulo.setStyle("font-weight: bold; flex: 1;");
			Div cabecalho = faixa(titulo);

			if (!lote.getMotivo().isNotaInteira())
				cabecalho.appendChild(link("Devolver tudo", e -> {
					lote.setTudo(nota);
					resumidas.remove(nota);
					atualizaLista();
				}));

			if (resumidas.contains(nota) && nota.getItens().size() > lote.getItensEscolhidos(nota).size())
				cabecalho.appendChild(link("Ver todos os itens", e -> {
					resumidas.remove(nota);
					atualizaLista();
				}));

			cabecalho.appendChild(link("Abrir nota", e -> AEnv.zoom(MLBRNotaFiscal.Table_ID, nf.get_ID())));
			cabecalho.appendChild(link("Tirar da lista", e -> {
				lote.remove(nota);
				atualizaLista();
			}));
			linhaInteira(cabecalho, "background: rgba(128,128,128,.15);");

			for (ItemOrigem item : nota.getItens())
				if (!resumidas.contains(nota) || lote.getQuantidade(item).signum() > 0)
					itens.add(new LinhaItem(this, item));

			Vlayout pe = new Vlayout();
			mensagens.setMultiline(true);
			pe.appendChild(previa);
			pe.appendChild(mensagens);
			linhaInteira(pe, "border-bottom: 2px solid rgba(128,128,128,.4);");
		}

		private void linhaInteira(Component conteudo, String estilo) {
			Row row = new Row();
			row.setStyle(estilo);
			Cell celula = new Cell();
			celula.setColspan(COLUNAS);
			celula.setAlign("left");
			celula.appendChild(conteudo);
			row.appendChild(celula);
			linhas.appendChild(row);
		}

		private void atualiza() {
			SolicitacaoDevolucao solicitacao = lote.getSolicitacao(nota);
			escolhidos = solicitacao.getQuantidades().size();

			for (LinhaItem linha : itens)
				linha.atualiza(solicitacao);

			if (escolhidos == 0) {
				total = Env.ZERO;
				pronto = true;
				previa.setValue("Informe a quantidade dos itens que serão devolvidos");
				previa.setVisible(true);
				mensagens.setVisible(false);
				return;
			}

			PreviaDevolucao valores = new PreviaDevolucao(solicitacao);
			total = valores.getTotal();
			previa.setValue(descreve(valores));
			previa.setVisible(total.signum() != 0);

			List<String> erros = solicitacao.getErros();
			List<String> textos = erros.isEmpty() ? solicitacao.getAvisos() : erros;
			pronto = erros.isEmpty();
			mensagens.setValue(String.join("\n", textos));
			mensagens.setStyle("color: " + (pronto ? COR_AVISO : COR_ERRO) + ";");
			mensagens.setVisible(!textos.isEmpty());
		}
	}

	/** Só o que tem valor: numa nota comum, são as mercadorias, o ICMS e o total */
	private String descreve(PreviaDevolucao valores) {
		List<String> partes = new ArrayList<String>();
		parte(partes, "Mercadorias", valores.getMercadorias());
		parte(partes, "Desconto", valores.getDesconto());
		parte(partes, "Frete, seguro e outras", valores.getDespesas());
		parte(partes, "ICMS", valores.getICMS());
		parte(partes, "ICMS-ST", valores.getICMSST());
		parte(partes, "IPI", valores.getIPI());
		parte(partes, "IBS/CBS", valores.getIBSCBS());
		parte(partes, "IS", valores.getIS());
		partes.add("Total previsto da NF R$ " + formatoValor.format(valores.getTotal()));
		return partes.stream().collect(Collectors.joining("  ·  "));
	}

	private void parte(List<String> partes, String nome, BigDecimal valor) {
		if (valor.signum() != 0)
			partes.add(nome + " " + formatoValor.format(valor));
	}

	/** Um item da nota. A quantidade é mostrada e digitada na unidade da nota, como está no DANFE */
	private final class LinhaItem {
		private final ItemOrigem item;
		private final Checkbox marca = new Checkbox();
		private final Decimalbox devolver = new Decimalbox();
		private final Textbox cfop = new Textbox();
		private final Label valor = new Label();
		private final A troca;

		private LinhaItem(CartaoNota cartao, ItemOrigem item) {
			this.item = item;
			boolean fixo = lote.getMotivo().isNotaInteira() || item.getSaldo().signum() <= 0;

			marca.setDisabled(fixo);
			marca.addEventListener(Events.ON_CHECK,
					e -> setQuantidade(marca.isChecked() ? item.getSaldo() : Env.ZERO));
			devolver.setFormat("#,##0.####");
			devolver.setDisabled(fixo);
			ZKUpdateUtil.setHflex(devolver, "1");
			devolver.addEventListener(Events.ON_CHANGE, e -> executa(() -> {
				BigDecimal quantidade = devolver.getValue();

				if (quantidade != null && quantidade.signum() < 0)
					quantidade = Env.ZERO;

				setQuantidade(item.paraUnidadeEstoque(quantidade));
			}));
			cfop.setMaxlength(5);
			ZKUpdateUtil.setHflex(cfop, "1");
			cfop.setPlaceholder("Config.");
			cfop.setTooltiptext("CFOP da devolução, sugerido pelo da nota. Em branco, volta ao sugerido");
			cfop.addEventListener(Events.ON_CHANGE, e -> executa(this::mudaCFOP));
			troca = link("Trocar nota", e -> trocaNota(item));
			troca.setTooltiptext("Devolver este produto de outra nota");

			Row row = new Row();
			row.appendChild(marca);
			row.appendChild(new Label(item.getProduto().getValue() + " - " + item.getProduto().getName()));
			row.appendChild(new Label(formatoQuantidade.format(item.getLinha().getQty()) + " "
					+ getUnidade(item.getLinha().getC_UOM_ID())));
			row.appendChild(new Label(formatoQuantidade.format(item.paraUnidadeNota(item.getDevolvida()))));
			row.appendChild(new Label(formatoQuantidade.format(item.paraUnidadeNota(item.getSaldo()))));
			row.appendChild(devolver);
			row.appendChild(cfop);
			row.appendChild(valor);
			row.appendChild(troca);
			linhas.appendChild(row);
		}

		private void setQuantidade(BigDecimal quantidade) {
			lote.setQuantidade(item, quantidade);
			atualizaCartoes();
		}

		private void mudaCFOP() {
			String digitos = Objects.toString(cfop.getValue(), "").replaceAll("\\D", "");

			if (digitos.isEmpty()) {
				lote.setCFOP(item, null);
				atualizaCartoes();
				return;
			}

			String codigo = digitos.length() == 4 ? digitos.charAt(0) + "." + digitos.substring(1) : digitos;
			boolean sentidoCerto = TextUtil.match(digitos.substring(0, 1),
					lote.isCompra() ? new String[] { "5", "6", "7" } : new String[] { "1", "2", "3" });
			boolean existe = digitos.length() == 4 && MLBRCFOP.getCFOP(Env.getCtx(), codigo, null) != null;

			if (existe && sentidoCerto)
				lote.setCFOP(item, codigo);

			// Volta ao anterior se o digitado não serve
			atualizaCartoes();

			if (!existe)
				throw new AdempiereException("O CFOP " + codigo + " não existe no cadastro");

			if (!sentidoCerto)
				throw new AdempiereException("O CFOP " + codigo + " é de " + (lote.isCompra() ? "entrada" : "saída")
						+ ", e esta devolução é uma " + (lote.isCompra() ? "saída" : "entrada"));
		}

		private void atualiza(SolicitacaoDevolucao solicitacao) {
			BigDecimal quantidade = lote.getQuantidade(item);
			boolean escolhido = quantidade.signum() > 0;
			marca.setChecked(escolhido);
			devolver.setValue(escolhido ? item.paraUnidadeNota(quantidade) : null);
			cfop.setValue(Objects.toString(solicitacao.getCFOP(item), ""));
			cfop.setDisabled(!escolhido);
			valor.setValue(escolhido ? formatoValor.format(solicitacao.getValor(item)) : "");
			troca.setVisible(escolhido && !lote.getMotivo().isNotaInteira());
		}
	}

	// ------------------------------------------------------------ geração

	private void confirma() {
		atualizaCartoes();

		if (botoes.getOKButton().isDisabled())
			throw new AdempiereException("Acerte o que está em vermelho antes de gerar");

		Dialog.ask(getWindowNo(), "", resumo.getValue() + ".\n\nSerão gerados a autorização de devolução, "
				+ (lote.isCompra() ? "a remessa ao fornecedor" : "o recebimento do cliente")
				+ (lote.getMotivo().isCreditoAdmitido() ? ", a fatura de crédito" : "")
				+ " e a Nota Fiscal. Continuar?", resposta -> {
					if (!Boolean.TRUE.equals(resposta))
						return;

					// O segundo pedido ao servidor deixa o aviso aparecer antes do trabalho
					botoes.getOKButton().setDisabled(true);
					Clients.showBusy("Gerando a devolução...");
					Events.echoEvent(EVENTO_GERAR, form, null);
				});
	}

	private void gera() {
		List<Resultado> resultados;

		try {
			resultados = lote.gera();
		} finally {
			Clients.clearBusy();
		}

		atualizaLista();

		resultado.appendChild(new WDevolucaoResultado(resultados,
				gerado -> lote.getMotivo().getDescricao() + " da " + gerado.getNota() + "  ·  "
						+ getParceiro(gerado.getNota())));
		vazio.setVisible(false);
	}

	// ------------------------------------------------------------ apoio

	private static String getParceiro(NotaOrigem nota) {
		MBPartner parceiro = MBPartner.get(Env.getCtx(), nota.getNotaFiscal().getC_BPartner_ID());
		return parceiro != null ? parceiro.getName() : "";
	}

	private static String getUnidade(int C_UOM_ID) {
		return C_UOM_ID > 0 ? MUOM.get(Env.getCtx(), C_UOM_ID).get_Translation("UOMSymbol") : "";
	}

	private String data(Timestamp data) {
		return data == null ? "" : formatoData.format(data);
	}

	private static int getID(Listbox lista) {
		return lista.getSelectedItem() == null ? 0 : lista.getSelectedItem().toKeyNamePair().getKey();
	}

	private static int getID(WEditor editor) {
		return editor.getValue() instanceof Number ? ((Number) editor.getValue()).intValue() : 0;
	}
}
