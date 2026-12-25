package org.idempierelbr.nfs.process;

import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.concurrent.TimeoutException;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.util.NFSUtils;

/**
 * Gera o DANFE da NFS-e e permite consultar a nota nacional antes da impressão.
 *
 * @author pablo 21/06/2016 pblobp@gmail.com
 */
public class ProcPrintDANFE extends SvrProcess {

	/**
	 * Prepare - e.g., get Parameters.
	 */
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	} // prepare

	/**
	 * Do it
	 *
	 * @return info
	 * @throws Exception
	 */
	protected String doIt() throws Exception {

		if (getRecord_ID() < 1)
			throw new AdempiereException("Selecione uma NFS-e.");

		MLBRNFS nota = new MLBRNFS(getCtx(), getRecord_ID(), get_TrxName());
		boolean consultar = false;
		MLBRNFSConfig config = nota.getNFSConfig();
		if (config != null && MLBRNFSConfig.NFS_MODEL_NACIONAL.equals(config.getLBR_NFSModel())
				&& nota.isLBR_IsDocIssuedByOrg() && MLBRNFS.DOCSTATUS_Completed.equals(nota.getDocStatus())) {
			consultar = !nota.hasImmutableStatus();
			if (!consultar && processUI != null) {
				CompletableFuture<Boolean> resposta = new CompletableFuture<>();
				processUI.ask("Consultar a situação na Sefin antes de imprimir o DANFSe?", resposta::complete);
				
				try {
					consultar = Boolean.TRUE.equals(resposta.get(90, TimeUnit.SECONDS));
				} catch (TimeoutException e) {
					log.warning("Sem resposta. Imprimindo sem consultar a Sefin.");
				}
			}
		}
		imprimir(nota, config, consultar);
		return consultar ? "NFS-e consultada e DANFSe gerado." : "DANFE gerado.";
	}

	public static void process(Properties ctx, int LBR_NFS_ID, String trxName) throws Exception {
		MLBRNFS nota = new MLBRNFS(ctx, LBR_NFS_ID, trxName);
		imprimir(nota, nota.getNFSConfig(), false);
	}

	private static void imprimir(MLBRNFS nota, MLBRNFSConfig config, boolean consultar) throws Exception {
		if (!MLBRNFS.DOCSTATUS_Completed.equals(nota.getDocStatus())
				|| (!consultar && !nota.hasImmutableStatus()))
			throw new AdempiereException("Estado da NFS-e inválido para impressão.");

		if (config == null || config.getLBR_NFSModel() == null)
			throw new AdempiereException("Configure o modelo de NFS-e no tipo de documento.");
		INFSe emissor = NFSUtils.getNFSeInstance(config.getLBR_NFSModel());
		if (emissor == null)
			throw new AdempiereException("Plugin não encontrado para o modelo de NFS-e " + config.getLBR_NFSModel());
		if (consultar)
			emissor.queryNFSeByRPS(nota);
		emissor.printDANFE(nota);
	}
}
