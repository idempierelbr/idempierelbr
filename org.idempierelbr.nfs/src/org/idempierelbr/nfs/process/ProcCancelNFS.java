package org.idempierelbr.nfs.process;

import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MSysConfig;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.idempierelbr.base.model.CancelamentoNacional;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.util.NFSUtils;
import org.idempierelbr.nfs.util.NFSeCancellation;

/**
 * Process to cancel NFS
 *
 * @author pablo 21/06/2016 pblobp@gmail.com
 */
public class ProcCancelNFS extends SvrProcess {

	private String motivoCancel = "1";
	private String motivoNacional;
	private String justificativa;
	
	/**
	 * Prepare - e.g., get Parameters.
	 */
	protected void prepare() {
		for (ProcessInfoParameter parametro : getParameter()) {
			if (parametro.getParameter() == null)
				continue;
			switch (parametro.getParameterName()) {
			case MLBRNFS.COLUMNNAME_LBR_MotivoCancelamentoNFS:
				motivoCancel = parametro.getParameterAsString();
				break;
			case MLBRNFS.COLUMNNAME_LBR_NFSeCancelMotivo:
				motivoNacional = parametro.getParameterAsString();
				break;
			case MLBRNFS.COLUMNNAME_LBR_JustificativaCancelamentoNFS:
				justificativa = parametro.getParameterAsString();
				break;
			default:
				log.log(Level.SEVERE, "Parâmetro desconhecido: " + parametro.getParameterName());
			}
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
			throw new AdempiereException("Selecione uma NFS-e para cancelar.");

		checkPolicy(new MLBRNFS(getCtx(), getRecord_ID(), get_TrxName()));
		if (processUI != null && !isConfirmed())
			return "NFS-e não cancelada: o cancelamento não foi confirmado.";

		process(getCtx(), getRecord_ID(), motivoCancel, motivoNacional, justificativa, get_TrxName());
		return "Cancelamento da NFS-e enviado com sucesso!";
	}

	/** Avisa da multa antes do envio. Sem resposta, não cancela. */
	private boolean isConfirmed() throws Exception {
		CompletableFuture<Boolean> resposta = new CompletableFuture<>();
		processUI.ask(NFSeCancellation.CONFIRMATION, resposta::complete);
		try {
			return Boolean.TRUE.equals(resposta.get(90, TimeUnit.SECONDS));
		} catch (TimeoutException e) {
			return false;
		}
	}

	/** Confere a SysConfig LBR_NFSE_CANCEL da organização da nota. */
	private static void checkPolicy(MLBRNFS nfs) {
		String erro = NFSeCancellation.getError(MSysConfig.getValue(NFSeCancellation.SYSCONFIG,
				NFSeCancellation.BLOCKED, nfs.getAD_Client_ID(), nfs.getAD_Org_ID()));
		if (erro != null)
			throw new AdempiereException(erro);
	}

	/** Mantém a assinatura usada pelos modelos municipais. */
	public static void process(Properties ctx, int LBR_NFS_ID, String motivoCancel, String trxName)
			throws Exception {

		process(ctx, LBR_NFS_ID, motivoCancel, null, null, trxName);
	}

	public static void process(Properties ctx, int LBR_NFS_ID, String motivoCancel,
			String motivoNacional, String justificativa, String trxName) throws Exception {
		MLBRNFS nfs = new MLBRNFS(ctx, LBR_NFS_ID, trxName);
		checkPolicy(nfs);

		//
		if (!MLBRNFS.DOCSTATUS_Completed.equals(nfs.getDocStatus()))
			throw new AdempiereException("NFS-e inválida!");

		//
		if (MLBRNFS.LBR_NFSESTATUS_Cancelado.equals(nfs.getLBR_NFSeStatus()))
			throw new AdempiereException("NFS-e já foi cancelada!");

		// 
		if (!nfs.hasImmutableStatus())
			throw new AdempiereException("A NFS-e precisa ter sido emitida pela organização e transmitida.");

		MLBRNFSConfig config = nfs.getNFSConfig();
		if (config == null || config.getLBR_NFSModel() == null)
			throw new AdempiereException("Configure o modelo de NFS-e no tipo de documento.");

		String modelo = config.getLBR_NFSModel();
		INFSe emissor = NFSUtils.getNFSeInstance(modelo);
		if (emissor == null)
			throw new AdempiereException("Plugin não encontrado para o modelo de NFS-e " + modelo);

		if (MLBRNFSConfig.NFS_MODEL_NACIONAL.equals(modelo)) {
			// Valide antes dos setters, pois PO pode truncar valores acima do limite.
			CancelamentoNacional motivo = new CancelamentoNacional(motivoNacional, justificativa);
			nfs.setLBR_NFSeCancelMotivo(motivo.codigo());
			nfs.setLBR_JustificativaCancelamentoNFS(motivo.justificativa());
		} else if (motivoCancel != null) {
			nfs.setLBR_MotivoCancelamentoNFS(motivoCancel);
			nfs.saveEx();
		}
		emissor.cancelNFSe(nfs);
	}
}
