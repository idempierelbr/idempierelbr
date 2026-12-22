package org.idempierelbr.nfe.process;

import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.idempierelbr.base.model.MLBRDI;
import org.idempierelbr.base.model.MLBRPUCOMEXConfig;
import org.idempierelbr.nfe.pucomex.DUIMPDocument;
import org.idempierelbr.nfe.pucomex.DUIMPImportService;
import org.idempierelbr.nfe.pucomex.PUCOMEXClient;

/**
 * Busca uma DUIMP no Portal Único Siscomex e grava na Declaração de Importação, com itens e
 * tributos. Rodar de novo atualiza a declaração (retificação ou desembaraço).
 *
 * <p>A cidade, a UF e a via de transporte são parâmetros porque a API não as informa, e a NF-e as
 * exige.
 *
 * @author Alan Lescano
 */
public class ImportDUIMP extends SvrProcess {

	private int p_AD_Org_ID = 0;
	private String p_LBR_DI_No = null;
	private int p_C_Region_ID = 0;
	private int p_C_City_ID = 0;
	private String p_LBR_DI_TranspType = null;

	@Override
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			String name = para.getParameterName();

			if (para.getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (name.equals("LBR_DI_No"))
				p_LBR_DI_No = para.getParameterAsString();
			else if (name.equals("C_Region_ID"))
				p_C_Region_ID = para.getParameterAsInt();
			else if (name.equals("C_City_ID"))
				p_C_City_ID = para.getParameterAsInt();
			else if (name.equals("LBR_DI_TranspType"))
				p_LBR_DI_TranspType = para.getParameterAsString();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception {
		MLBRPUCOMEXConfig config = MLBRPUCOMEXConfig.get(getCtx(), p_AD_Org_ID, get_TrxName());
		if (config == null)
			throw new AdempiereException("Cadastre a Configuração do Portal Único (PUCOMEX) desta organização, com o "
					+ "Client-Id e o Client-Secret gerados no Portal Único Siscomex.");

		DUIMPImportService service = new DUIMPImportService(getCtx(), new PUCOMEXClient(config), get_TrxName());

		statusUpdate("Consultando a DUIMP no Portal Único...");
		DUIMPDocument duimp = service.fetch(p_LBR_DI_No);

		statusUpdate("Gravando a declaração...");
		MLBRDI di = service.save(duimp, p_AD_Org_ID, p_C_Region_ID, p_C_City_ID, p_LBR_DI_TranspType);

		for (String warning : service.getWarnings())
			addLog(warning);
		addBufferLog(di.getLBR_DI_ID(), di.getDateDoc(), null, "DUIMP " + di.getLBR_DI_No() + ", versão "
				+ di.getLBR_DUIMPVersion(), MLBRDI.Table_ID, di.getLBR_DI_ID());

		return "DUIMP " + di.getLBR_DI_No() + " importada com " + duimp.items.size() + " item(ns)"
				+ (config.isProduction() ? "" : ", do ambiente de treinamento") + ".";
	}
}
