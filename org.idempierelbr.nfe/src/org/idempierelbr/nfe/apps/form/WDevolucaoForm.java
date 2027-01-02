package org.idempierelbr.nfe.apps.form;

import org.adempiere.webui.panel.ADForm;

/** Aba que hospeda a tela de devolução ({@link WDevolucao}) */
public class WDevolucaoForm extends ADForm {

	private static final long serialVersionUID = 1L;

	private final WDevolucao controller;

	public WDevolucaoForm(WDevolucao controller) {
		this.controller = controller;
	}

	@Override
	protected void initForm() {
		controller.initForm();
	}
}
