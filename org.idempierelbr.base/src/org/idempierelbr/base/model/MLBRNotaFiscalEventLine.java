package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MDocType;
import org.compiere.model.MSysConfig;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.idempierelbr.base.util.NFeCancellation;
import org.idempierelbr.base.util.NFeContingency;

public class MLBRNotaFiscalEventLine extends X_LBR_NotaFiscalEventLine {
	
	/** Parent					*/
	private MLBRNotaFiscalEvent m_parent = null;

	/**
	 * 
	 */
	private static final long serialVersionUID = 4460131292488970599L;

	public MLBRNotaFiscalEventLine(Properties ctx,
			int LBR_NotaFiscalEventLine_ID, String trxName) {
		super(ctx, LBR_NotaFiscalEventLine_ID, trxName);
	}

	public MLBRNotaFiscalEventLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * 	Get Parent
	 *	@return parent
	 */
	public MLBRNotaFiscalEvent getParent()
	{
		if (m_parent == null)
			m_parent = new MLBRNotaFiscalEvent (getCtx(), getLBR_NotaFiscalEvent_ID(), get_TrxName());
		return m_parent;
	}	//	getParent
	
	/**
	 * 	Próxima sequência para uma manifestação do destinatário.
	 * 
	 * 	<p>O nSeqEvento é contado por chave de acesso e tipo de evento: a
	 * 	primeira manifestação de um tipo é 1, e só uma retificação do mesmo tipo
	 * 	sobre a mesma nota avança o número. Contam tanto as manifestações que
	 * 	enviamos quanto as que chegaram pela Distribuição de DF-e — uma
	 * 	manifestação dada pelo portal da SEFAZ volta por lá.
	 * 
	 * 	@param LBR_NFeID chave de acesso
	 * 	@param tipoManifestacao tpEvento da manifestação
	 * 	@return a sequência a usar, sempre >= 1
	 */
	public static int getNextManifestSeqNo(Properties ctx, String LBR_NFeID,
			String tipoManifestacao, String trxName) {

		if (LBR_NFeID == null || tipoManifestacao == null)
			return 1;

		int AD_Client_ID = Env.getAD_Client_ID(ctx);

		int sent = DB.getSQLValueEx(trxName,
				"SELECT COALESCE(MAX(LBR_NFeEventSeqNo),0) FROM LBR_NotaFiscalEventLine"
				+ " WHERE AD_Client_ID=? AND LBR_NFeID=? AND LBR_TipoDeManifestacao=?",
				AD_Client_ID, LBR_NFeID, tipoManifestacao);

		int received = DB.getSQLValueEx(trxName,
				"SELECT COALESCE(MAX(LBR_EventSeqNo),0) FROM LBR_NotaFiscalEventRec"
				+ " WHERE AD_Client_ID=? AND LBR_NFeID=? AND LBR_EventCode=?",
				AD_Client_ID, LBR_NFeID, tipoManifestacao);

		return Math.max(Math.max(sent, received), 0) + 1;
	}

	/**
	 * 	Confere se a linha pode cancelar a nota, conforme a SysConfig LBR_NFE_CANCEL da
	 * 	organização. Vale para a NF-e e a NFC-e; os outros eventos passam.
	 * 
	 * 	<p>É conferido ao salvar a linha e de novo no envio do lote, porque a linha pode
	 * 	ter sido criada antes da trava ou dentro do prazo e enviada depois dele.
	 * 
	 * 	@return a mensagem de recusa, ou null se o cancelamento é permitido
	 */
	public String getCancellationError() {
		if (!LBR_NFEEVENTTYPE_Cancellation.equals(getLBR_NFeEventType()))
			return null;

		String policy = MSysConfig.getValue(NFeCancellation.SYSCONFIG, NFeCancellation.BLOCKED,
				getAD_Client_ID(), getAD_Org_ID());
		MLBRNotaFiscal nf = getNotaFiscal();

		return NFeCancellation.getError(policy, nf != null ? nf.getLBR_NFeModel() : null, getAuthorizedOn(nf),
				new Timestamp(System.currentTimeMillis()));
	}

	/**
	 * 	@return a nota emitida da linha, ou null se ela não tem (manifestação, por exemplo)
	 */
	private MLBRNotaFiscal getNotaFiscal() {
		return getLBR_NotaFiscal_ID() > 0
				? new MLBRNotaFiscal(getCtx(), getLBR_NotaFiscal_ID(), get_TrxName()) : null;
	}

	/**
	 * 	Hora em que a SEFAZ recebeu o lote que autorizou a nota. A nota autorizada fora
	 * 	do LBR não tem lote: conta da emissão, que é anterior.
	 */
	private Timestamp getAuthorizedOn(MLBRNotaFiscal nf) {
		if (nf == null)
			return null;

		Timestamp authorizedOn = DB.getSQLValueTSEx(get_TrxName(),
				"SELECT MIN(l.LBR_LotSentOn) FROM LBR_NotaFiscalLotLine ll"
				+ " INNER JOIN LBR_NotaFiscalLot l ON (l.LBR_NotaFiscalLot_ID=ll.LBR_NotaFiscalLot_ID)"
				+ " WHERE ll.LBR_NotaFiscal_ID=? AND ll.LBR_NFeID=? AND ll.LBR_NFeStatus IN ('100','150')",
				nf.get_ID(), nf.getLBR_NFeID());

		return authorizedOn != null ? authorizedOn : nf.getDateDoc();
	}

	protected boolean beforeSave(boolean newRecord) {
		if (!newRecord)
			return true;
		
		MLBRNotaFiscalEvent lot = getParent();
		MLBRNotaFiscalEventLine[] lines = lot.getLines();
		
		// Adjust same org from parent
		setAD_Org_ID(lot.getAD_Org_ID());

		String cancellationError = getCancellationError();
		if (cancellationError != null) {
			log.saveError("Error", cancellationError);
			return false;
		}

		// O EPEC vai para o Ambiente Nacional, e os outros eventos da NF-e emitida
		// vão para a SEFAZ autorizadora: não cabem no mesmo lote
		boolean isEPEC = LBR_NFEEVENTTYPE_EPEC.equals(getLBR_NFeEventType());
		for (MLBRNotaFiscalEventLine other : lines) {
			if (isEPEC != LBR_NFEEVENTTYPE_EPEC.equals(other.getLBR_NFeEventType())) {
				log.saveError("Error", "O EPEC vai para o Ambiente Nacional e não pode estar no mesmo lote de outros eventos.");
				return false;
			}
		}

		if (isEPEC) {
			MLBRNotaFiscal nf = getLBR_NotaFiscal_ID() > 0
					? new MLBRNotaFiscal(getCtx(), getLBR_NotaFiscal_ID(), get_TrxName()) : null;
			if (nf == null || !MLBRNotaFiscal.MODEL_NFE.equals(nf.getLBR_NFeModel())
					|| !NFeContingency.TPEMIS_EPEC.equals(nf.getLBR_NFeTpEmis())) {
				log.saveError("Error", "O EPEC só vale para NF-e (modelo 55) emitida em contingência EPEC (forma de emissão 4).");
				return false;
			}
		}
		
		if (getLBR_NotaFiscal_ID() > 0) {
			// Check consistency with Lot Org
			MLBRNotaFiscal thisNf = new MLBRNotaFiscal(getCtx(), getLBR_NotaFiscal_ID(), get_TrxName());
			
			if (thisNf.getAD_Org_ID() != getAD_Org_ID()) {
				log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e org. is different than Lot org."));
				return false;
			}
			
			// Check if NF-e can be added to a Lot
			/*if (!thisNf.isStatusAutorizado()) {
				log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e can't be added to a Lot"));
				return false;
			}*/
			
			// Check consistency with other lines
			if (lines.length > 0) {
				MLBRNotaFiscal firstNf = new MLBRNotaFiscal(getCtx(), lines[0].getLBR_NotaFiscal_ID(), get_TrxName());
				MDocType firstNfDocType = new MDocType(getCtx(), firstNf.getC_DocType_ID(), get_TrxName());
				MDocType thisNfDocType = new MDocType(getCtx(), thisNf.getC_DocType_ID(), get_TrxName());
				
				// Doc Type Environment
				if (!firstNfDocType.get_Value("LBR_NFeEnv").equals(thisNfDocType.get_Value("LBR_NFeEnv"))) {
					log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e in a Lot should have a same Sefaz NF-e Environment"));
					return false;
				}
				
				// NFe Issue Type
				if (!firstNf.get_Value("LBR_NFeTpEmis").equals(thisNf.get_Value("LBR_NFeTpEmis"))) {
					log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e in a Lot should have a same Issue Type"));
					return false;
				}
			}
			
			// Fill in NF-e ID
			setLBR_NFeID(thisNf.getLBR_NFeID());
		}
		
		if (getLBR_NFeXML_ID() > 0) {
			// Check consistency with Lot Org
			MLBRNFeXML nfeXML = new MLBRNFeXML(getCtx(), getLBR_NFeXML_ID(), get_TrxName());

			if (nfeXML.getAD_Org_ID() != getAD_Org_ID()) {
				log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e XML org. is different than Lot org."));
				return false;
			}
			
			// Fill in NF-e ID
			setLBR_NFeID(nfeXML.getLBR_NFeID());
		}

		// O envio é um passo separado: quem salvou ainda pode excluir o evento
		if (LBR_NFEEVENTTYPE_Cancellation.equals(getLBR_NFeEventType())) {
			MLBRNotaFiscal nf = getNotaFiscal();
			log.saveWarning("Warning", NFeCancellation.getWarning(nf != null ? nf.getLBR_NFeModel() : null));
		}
		
		return true;
	}
	
	protected boolean beforeDelete() {
		if (getParent().isLBR_LotSent()) {
			log.log(Level.SEVERE, "NF-e Event Lot had been sent to Sefaz, and thus can not be deleted");
			return false;
		}
		
		return true;
	}

}
