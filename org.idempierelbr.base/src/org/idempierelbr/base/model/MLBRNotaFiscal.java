/******************************************************************************
 * Product: ADempiereLBR - ADempiere Localization Brazil                      *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.idempierelbr.base.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MCurrency;
import org.compiere.model.MDocType;
import org.compiere.model.MFactAcct;
import org.compiere.model.MImage;
import org.compiere.model.MLocation;
import org.compiere.model.MOrg;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MPeriod;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.Query;
import org.compiere.model.X_C_TaxProviderCfg;
import org.compiere.process.DocAction;
import org.compiere.process.DocOptions;
import org.compiere.process.DocumentEngine;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ServerProcessCtl;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.util.NFeContingency;
import org.idempierelbr.base.util.TextUtil;

/**
 *		Nota Fiscal Model
 */
public class MLBRNotaFiscal extends X_LBR_NotaFiscal implements DocAction, DocOptions
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	
	/** XML File Extension */
	public static final String INDIVIDUAL_FILE_EXT = "-nfe.xml";
	
	/** XML Distribution File Extension */
	public static final String DISTRIBUICAO_FILE_EXT = "-procNfe.xml";

	/** Old XML file extension **/
	public static final String DISTRIBUICAO_OLD_FILE_EXT = "-dst.xml";
	
	/** Prefix for Imported XML Files */
	public static final String IMPORTED_FILE_PREFIX = "GenNFFromXML_";

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(MLBRNotaFiscal.class);

	/** CONSTANT */
	public final static int BRAZIL = 139;
	public static final int CURRENCY_BRL = 297; // BRL C_Currency_ID
	
	/**	Tax Lines					*/
	public MLBRNotaFiscalTax[] 	m_taxes = null;
	/**	Process Message 			*/
	public String		m_processMsg = null;
	
	public static Integer GENERATE_DANFE_PROCESS_ID;
	private final static String JASPER_FILENAME = "DanfeMainPortraitA4.jasper";
	public static final String MODEL_NFE = "55";
	public static final String MODEL_NFCE = "65";


	/**************************************************************************
	 *  Default Constructor
	 *  @param Properties ctx
	 *  @param int ID (0 create new)
	 *  @param String trx
	 */
	public MLBRNotaFiscal (Properties ctx, int ID, String trxName)
	{
		super (ctx, ID, trxName);
	}	//	MLBRNotaFiscal

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRNotaFiscal (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}	//	MLBRNotaFiscal

	/**
	 * Retorna as Notas Fiscais por período (compra e venda)
	 * @param dateFrom
	 * @param dateTo
	 * @return MNotaFiscal[]
	 */
	public static MLBRNotaFiscal[] get (Timestamp dateFrom, Timestamp dateTo, String trxName)
	{
		return get (dateFrom, dateTo,null,trxName);
	}	//	get

	/**
	 * Retorna as Notas Fiscais por período (compra, venda ou ambos)
	 * @param dateFrom
	 * @param dateTo
	 * @param isSOTrx: true = venda, false = compra, null = ambos
	 * @return MNotaFiscal[]
	 */
	public static MLBRNotaFiscal[] get (Timestamp dateFrom, Timestamp dateTo, Boolean isSOTrx, String trxName)
	{
		String whereClause = "AD_Client_ID=? AND " +
							 "(CASE WHEN IsSOTrx='Y' THEN TRUNC(DateDoc) " +
							 "ELSE TRUNC(NVL(lbr_DateInOut, DateDoc)) END) BETWEEN ? AND ?";

		String orderBy = "(CASE WHEN IsSOTrx='Y' THEN TRUNC(DateDoc) ELSE TRUNC(NVL(lbr_DateInOut, DateDoc)) END)";
		//
		if (isSOTrx != null)
			whereClause += " AND IsSOTrx='" + (isSOTrx ? "Y" : "N") + "'";

		MTable table = MTable.get(Env.getCtx(), MLBRNotaFiscal.Table_Name);
		Query q =  new Query(Env.getCtx(), table, whereClause.toString(), trxName);
	          q.setOrderBy(orderBy);
		      q.setParameters(new Object[]{Env.getAD_Client_ID(Env.getCtx()),dateFrom,dateTo});

	    List<MLBRNotaFiscal> list = q.list();
	    MLBRNotaFiscal[] nfs = new MLBRNotaFiscal[list.size()];
	    return list.toArray(nfs);
	}	//	get


	public static int getLBR_NotaFiscal_ID(String DocumentNo, boolean IsSOTrx, String trx)
	{

		String sql = "SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscal " +
				     "WHERE DocumentNo = ? AND AD_Client_ID = ? " +
				     "AND IsSOTrx = ? " +
				     "ORDER BY LBR_NotaFiscal_ID desc";

		Integer LBR_NotaFiscal_ID = DB.getSQLValue (trx, sql, new Object[]{DocumentNo, Env.getAD_Client_ID(Env.getCtx()),IsSOTrx});

		//	RPS
		if (LBR_NotaFiscal_ID < 1)
			LBR_NotaFiscal_ID = DB.getSQLValue (trx, sql, new Object[]{TextUtil.lPad (DocumentNo, 12), Env.getAD_Client_ID(Env.getCtx()),IsSOTrx});
		//
		return LBR_NotaFiscal_ID;
	}	//	getLBR_NotaFiscal_ID

	/**
	 * 	Encontra a NF pelo ID de NF-e
	 *
	 * @param NFeID
	 * @return
	 */
	public static MLBRNotaFiscal getNFe (String NFeID, String trxName)
	{
		String sql =  "SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscal " +
					   "WHERE lbr_NFeID=? AND AD_Client_ID=?";

		int LBR_NotaFiscal_ID = DB.getSQLValue(trxName, sql,
				new Object[]{NFeID, Env.getAD_Client_ID(Env.getCtx())});

		if (LBR_NotaFiscal_ID > 0)
			return new MLBRNotaFiscal (Env.getCtx(), LBR_NotaFiscal_ID, trxName);
		else
		{
			log.warning("NFe " + NFeID);
			return null;
		}
	}	//	get

	/**
	 * 	Notas de Débito de Pagamento Antecipado (finNFe=6, tpNFDebito=06) autorizadas
	 * 	que já recolheram IBS/CBS do pedido ou da fatura informados.
	 *
	 * 	<p>A NF-e do fornecimento precisa referenciá-las no grupo BB/gPagAntecipado
	 * 	(NT 2025.002) para abater o imposto antecipado; sem isso, o IBS/CBS é cobrado
	 * 	duas vezes (LC 214/2025, art. 10, § 4º).
	 *
	 * @param C_Order_ID pedido, ou 0
	 * @param C_Invoice_ID fatura, ou 0
	 * @return as notas de antecipação, na ordem de emissão
	 */
	public static MLBRNotaFiscal[] getAdvancePaymentNotes (Properties ctx, int C_Order_ID,
			int C_Invoice_ID, String trxName)
	{
		if (C_Order_ID <= 0 && C_Invoice_ID <= 0)
			return new MLBRNotaFiscal[0];

		StringBuilder where = new StringBuilder("LBR_FinNFe=? AND LBR_tpNFDebito=? ")
				.append("AND LBR_NFeStatus IN ('100','150') AND LBR_NFeID IS NOT NULL AND (");

		ArrayList<Object> params = new ArrayList<Object>();
		params.add(NFeDebitCreditType.FINNFE_DEBIT);
		params.add(NFeDebitCreditType.DEBIT_ADVANCE_PAYMENT.getCode());

		if (C_Order_ID > 0) {
			where.append("C_Order_ID=?");
			params.add(Integer.valueOf(C_Order_ID));
		}

		if (C_Invoice_ID > 0) {
			if (C_Order_ID > 0)
				where.append(" OR ");

			where.append("C_Invoice_ID=?");
			params.add(Integer.valueOf(C_Invoice_ID));
		}

		where.append(")");

		List<MLBRNotaFiscal> list = new Query(ctx, Table_Name, where.toString(), trxName)
				.setParameters(params)
				.setOrderBy("DateDoc, LBR_NotaFiscal_ID")
				.list();

		return list.toArray(new MLBRNotaFiscal[list.size()]);
	}	//	getAdvancePaymentNotes

	/**
	 * 	Verifica se existe NF registrada com este número para Cliente/Fornecedor
	 *
	 * @param String DocumentNo
	 * @param int C_BPartner_ID
	 * @return true if exists or false if not
	 */
	public static boolean ifExists (String documentno, int C_BPartner_ID, boolean isSOTrx)
	{

		String sql =  "SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscal " +
					  "WHERE DocumentNo = ? AND C_BPartner_ID = ? " +
					  "AND AD_Client_ID = ? AND IsSOTrx = ?";

		int LBR_NotaFiscal_ID = DB.getSQLValue(null, sql,
				new Object[]{documentno, C_BPartner_ID,
				Env.getAD_Client_ID(Env.getCtx()), isSOTrx});

		return LBR_NotaFiscal_ID == -1 ? false : true;
	}//ifExists

	/**
	 * Extrai a Série da NF
	 *
	 * @param	String	No da NF com a Série
	 * @return	String	Série da NF
	 */
	public static String getSerieNo(String documentNo)
	{
		if (documentNo == null || documentNo.indexOf('-') == -1 ||
			documentNo.endsWith("-"))
			return "";
		//

		return documentNo.substring(1+documentNo.indexOf('-'), documentNo.length());
	}//getserieNo

	public String getSerieNo(){
		return getSerieNo(getDocumentNo());
	}
	
	/**
	 * 	Necessário para ajustar a precisão
	 * 		de casas decimais
	 */
	public void setGrandTotal (BigDecimal GrandTotal)
	{
		if (GrandTotal == null)
			GrandTotal = Env.ZERO;
		
		//	Manual de Integração 4.01 - página 152
		super.setGrandTotal(GrandTotal.setScale(2, BigDecimal.ROUND_HALF_UP));
	}	//	setGrandTotal
	
	/**
	 * 	Necessário para ajustar a precisão
	 * 		de casas decimais
	 */
	public void setTotalLines (BigDecimal TotalLines)
	{
		if (TotalLines == null)
			TotalLines = Env.ZERO;
		
		//	Manual de Integração 4.01 - página 152
		super.setTotalLines(TotalLines.setScale(2, BigDecimal.ROUND_HALF_UP));
	}	//	setTotalLines
	
	/**
	 * 	Executed before Delete operation.
	 *	@return true if record can be deleted
	 */
	protected boolean beforeDelete()
	{
		for (MLBRNotaFiscalLine nfl : getLines())
		{
			nfl.deleteEx(true);
		}
		return true;
	}	//	beforeDelete
	
	/**
	 *  getLines
	 *  @return MNotaFiscalLine[] lines
	 */
	public MLBRNotaFiscalLine[] getLines()
	{
		MTable table = MTable.get (getCtx(), MLBRNotaFiscalLine.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
	 		  query.setParameters(new Object[]{getLBR_NotaFiscal_ID()}).setOrderBy("Line");
	 	//
	 	List<MLBRNotaFiscalLine> list = query.list();
	 	return list.toArray(new MLBRNotaFiscalLine[list.size()]);
	}	//	getLines
	
	
	/**
	 * 	Get Taxes of NF
	 *	@param requery requery
	 *	@return array of taxes
	 */
	public MLBRNotaFiscalTax[] getTaxes(boolean requery)
	{
		if (m_taxes != null && !requery)
			return m_taxes;
		//
		List<MLBRNotaFiscalTax> list = new Query(getCtx(), I_LBR_NotaFiscalTax.Table_Name, "LBR_NotaFiscal_ID=?", get_TrxName())
									.setParameters(get_ID())
									.list();
		m_taxes = list.toArray(new MLBRNotaFiscalTax[list.size()]);
		return m_taxes;
	}	//	getTaxes
	
	/**
	 * 	Get Currency Precision
	 *	@return precision
	 */
	public int getPrecision()
	{
		return MCurrency.getStdPrecision(getCtx(), CURRENCY_BRL);
	}	//	getPrecision

	/**
	 * 	Indica se a nota é uma venda (saída) do ponto de vista da organização.
	 *
	 * 	LBR_NFE_OperationType guarda o tpNF de quem emitiu a nota (0 = entrada,
	 * 	1 = saída). Na nota emitida pela organização, saída é venda. Na nota de
	 * 	terceiro (importada do XML do fornecedor, por exemplo), a saída do
	 * 	emitente é uma compra da organização, e a entrada é uma venda.
	 *
	 *	@return true se a operação é de venda para a organização
	 */
	public boolean isSOTrx() {
		boolean isOut = LBR_NFE_OPERATIONTYPE_Out.equals(getLBR_NFE_OperationType());
		return isLBR_IsDocIssuedByOrg() ? isOut : !isOut;
	}
	
	/**
	 *  getNotes
	 *  @return X_LBR_NotaFiscalNote[] notes
	 */
    public X_LBR_NotaFiscalNote[] getNotes() {
    	MTable table = MTable.get (getCtx(), X_LBR_NotaFiscalNote.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
			query.setParameters(new Object[]{get_ID()});
			query.setOrderBy("LBR_NfeNoteType DESC");
	 	//
	 	List<X_LBR_NotaFiscalNote> list = query.list();
	 	return list.toArray(new X_LBR_NotaFiscalNote[list.size()]);
    }
    
    /**
	 *  getProcs
	 *  @return X_LBR_NotaFiscalProc[] procs
	 */
    public X_LBR_NotaFiscalProc[] getProcs() {
    	MTable table = MTable.get (getCtx(), X_LBR_NotaFiscalProc.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
	 		  query.setParameters(new Object[]{get_ID()});
	 	//
	 	List<X_LBR_NotaFiscalProc> list = query.list();
	 	return list.toArray(new X_LBR_NotaFiscalProc[list.size()]);
    }

	@Override
	public boolean processIt(String action) throws Exception {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine (this, getDocStatus());
		return engine.processIt (action, getDocAction());
	}

	@Override
	public boolean unlockIt() {
		if (log.isLoggable(Level.INFO)) log.info("unlockIt - " + toString());
		setProcessing(false);
		return true;
	}

	@Override
	public boolean invalidateIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	}

	@Override
	public String prepareIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		//	Std Period open?
		if (!MPeriod.isOpen(getCtx(), getDateDoc(), dt.getDocBaseType(), getAD_Org_ID()))
		{
			m_processMsg = "@PeriodClosed@";
			return DocAction.STATUS_Invalid;
		}
		
		//	Lines
		MLBRNotaFiscalLine[] lines = getLines();
		if (lines.length == 0)
		{
			m_processMsg = "@NoLines@";
			return DocAction.STATUS_Invalid;
		}
		
		// IBS/CBS: CST x cClassTrib, grupos obrigatórios sem suporte, cClassTrib x modelo e NCM aplicável
		// (aviso no pedido e na fatura, erro aqui)
		if (isLBR_IsDocIssuedByOrg())
		{
			List<String> ibscbsErrors = IBSCBSDocLineCalculator.validate(this);
			if (!ibscbsErrors.isEmpty())
			{
				m_processMsg = "IBS/CBS: " + String.join(" ", ibscbsErrors);
				return DocAction.STATUS_Invalid;
			}
		}
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		// Save everything
		this.saveEx();
		
		return DocAction.STATUS_InProgress;
	}
	
	@Override
	public boolean approveIt() {
		if (log.isLoggable(Level.INFO)) log.info("approveIt - " + toString());
		//setIsApproved(true);
		return true;
	}

	@Override
	public boolean rejectIt() {
		if (log.isLoggable(Level.INFO)) log.info("rejectIt - " + toString());
		//setIsApproved(false);
		return true;
	}

	@Override
	public String completeIt() {
		//	Just prepare
		if (DOCACTION_Prepare.equals(getDocAction()))
		{
			setProcessed(false);
			return DocAction.STATUS_InProgress;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		if (isLBR_IsDocIssuedByOrg()) {
			// SEFAZ - Generate NF-e Lot
			if (MSysConfig.getBooleanValue("LBR_SEFAZ_LOT_ON_COMPLETE", true, getAD_Client_ID(), getAD_Org_ID())) {
				log.info("Creating NF-e Lot");
				MLBRNotaFiscalLot lot = null;
				MLBRNotaFiscalLotLine lotLine = null;
				
				try {
					lot = new MLBRNotaFiscalLot(getCtx(), 0, get_TrxName());
					lot.setAD_Org_ID(this.getAD_Org_ID());
					boolean isSync = MSysConfig.getBooleanValue("LBR_SEFAZ_LOT_SYNC", true, getAD_Client_ID(), getAD_Org_ID());
					log.info("NF-e Lot is " + (isSync ? "synchronous" : "asynchronous"));
					lot.setLBR_ProcessingType(isSync ? "S" : "A");
					lot.setLBR_LotSent(false);
					lot.setLBR_LotQueried(false);
					lot.saveEx();
					
					lotLine = new MLBRNotaFiscalLotLine(getCtx(), 0, get_TrxName());
					lotLine.setAD_Org_ID(lot.getAD_Org_ID());
					lotLine.setLBR_NotaFiscalLot_ID(lot.get_ID());
					lotLine.setLBR_NotaFiscal_ID(this.get_ID());
					lotLine.saveEx();
				} catch (Exception e) {
					m_processMsg = "Couldn't create NF-e Lot";
					log.log(Level.SEVERE, m_processMsg, e);

					if (lotLine != null && lotLine.get_ID() > 0)
						lotLine.delete(true);

					if (lot != null && lot.get_ID() > 0)
						lot.delete(true);
				}

				// Contingência EPEC: o evento prévio vai ao Ambiente Nacional antes do DANFE,
				// e o lote acima só é transmitido quando a SEFAZ de origem voltar
				if (NFeContingency.TPEMIS_EPEC.equals(getLBR_NFeTpEmis())) {
					try {
						createEPECEvent();
					} catch (Exception e) {
						log.log(Level.SEVERE, "Couldn't create EPEC event", e);
					}
				}
			}
		}
		
		setProcessed(true);	
		m_processMsg = null;

		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;	
	}

	/**
	 * Cria o lote de evento com o EPEC (Evento Prévio de Emissão em Contingência) da
	 * nota, para ser enviado ao Ambiente Nacional na janela de eventos da NF-e.
	 *
	 * <p>Nota reativada e completada de novo mantém a chave: se ela já tem EPEC
	 * registrado ou ainda não enviado, não cria outro.
	 */
	private void createEPECEvent() {
		String where = MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NotaFiscal_ID + "=?"
				+ " AND " + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeID + "=?"
				+ " AND " + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeEventType + "=?"
				+ " AND (" + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeStatus + " IS NULL OR "
				+ MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeStatus + " IN ('135','136'))";
		if (new Query(getCtx(), MLBRNotaFiscalEventLine.Table_Name, where, get_TrxName())
				.setParameters(get_ID(), getLBR_NFeID(), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_EPEC)
				.match())
			return;

		MLBRNotaFiscalEvent event = new MLBRNotaFiscalEvent(getCtx(), 0, get_TrxName());
		event.setAD_Org_ID(getAD_Org_ID());
		event.saveEx();

		MLBRNotaFiscalEventLine line = new MLBRNotaFiscalEventLine(getCtx(), 0, get_TrxName());
		line.setAD_Org_ID(getAD_Org_ID());
		line.setLBR_NotaFiscalEvent_ID(event.get_ID());
		line.setLBR_NotaFiscal_ID(get_ID());
		line.setLBR_NFeEventType(MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_EPEC);
		line.setLBR_NFeEventSeqNo(1);
		try {
			line.saveEx();
		} catch (RuntimeException e) {
			event.deleteEx(true);
			throw e;
		}
	}

	@Override
	public boolean voidIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;
		
		// Check if NF-e can be voided
		if (hasImmutableStatus()) {
			m_processMsg = "It is not possible to void because it is registered on Sefaz";
			if (m_processMsg != null)
				return false;	
		}
		
		// Check if NF-e is locked by any NF-e Lot
		m_processMsg = isLockedByLot();
		if (m_processMsg != null)
			return false;

		MLBRNotaFiscalLine[] lines = getLines();
		for (int i = 0; i < lines.length; i++)
		{
			MLBRNotaFiscalLine line = lines[i];
			BigDecimal old = line.getQty();
			if (old.signum() != 0)
			{
				line.setQty(Env.ZERO);
				line.setLineNetAmt(Env.ZERO);
				line.saveEx(get_TrxName());
			}
		}
		
		// update taxes
		MLBRNotaFiscalTax[] taxes = getTaxes(true);
		for (MLBRNotaFiscalTax tax : taxes )
		{
			if ( !(tax.calculateTaxFromLines() && tax.save()) )
				return false;
		}
		
		addDescription(Msg.getMsg(getCtx(), "Voided"));
		
		/* Reactivating/Voiding must reset posted */
		MFactAcct.deleteEx(MLBRNotaFiscal.Table_ID, get_ID(), get_TrxName());
		setPosted(false);
		
		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;
		
		setProcessed(true);
		setDocAction(DOCACTION_None);
		return true;	
	}

	@Override
	public boolean closeIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;
		
		setProcessed(true);
		setDocAction(DOCACTION_None);
		
		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		
		return true;
	}

	@Override
	public boolean reverseCorrectIt() {
		return false;
	}

	@Override
	public boolean reverseAccrualIt() {
		return false;
	}

	@Override
	public boolean reActivateIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;	
				
		/* globalqss - 2317928 - Reactivating/Voiding order must reset posted */
		MFactAcct.deleteEx(MLBRNotaFiscal.Table_ID, get_ID(), get_TrxName());
		setPosted(false);
		
		// Check if NF-e can be reactivated
		if (hasImmutableStatus()) {
			m_processMsg = "It is not possible to reactivate because it is registered on Sefaz";
			return false;	
		}
		
		// Check if NF-e is locked by any NF-e Lot
		m_processMsg = isLockedByLot();
		if (m_processMsg != null)
			return false;
		
		// reactive only if is own doc
		if(isLBR_IsDocIssuedByOrg()) {
			setLBR_NFeStatus(null);

			// Nota já impressa em EPEC, FS-DA ou NFC-e off-line: a chave fica, para o XML
			// ser gerado de novo com o mesmo código numérico (cNF) do DANFE entregue
			if (!NFeContingency.isPrintedBeforeAuthorization(getLBR_NFeTpEmis()) || getLBR_ContingencyDate() == null)
				setLBR_NFeID(null);
		}
		
		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;
		
		setDocAction(DOCACTION_Complete);
		setProcessed(false);
		return true;	
	}

	@Override
	public String getSummary() {
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		//	: Grand Total = 123.00 (#1)
		sb.append(": ").
			append(Msg.translate(getCtx(),"GrandTotal")).append("=").append(getGrandTotal());
		//	 - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}

	@Override
	public String getDocumentInfo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		return dt.getNameTrl() + " " + getDocumentNo();
	}

	@Override
	public File createPDF() {
		try
		{
			File temp = File.createTempFile(get_TableName()+get_ID()+"_", ".pdf");
			return createPDF(temp);
		}
		catch (Exception e)
		{
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	}
	
	/**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return file if success
	 */
	public File createPDF (File file)
	{
		if (GENERATE_DANFE_PROCESS_ID == null) {
			GENERATE_DANFE_PROCESS_ID = getGenerateDanfeProcessID();
		}
				
		if (GENERATE_DANFE_PROCESS_ID == null || GENERATE_DANFE_PROCESS_ID <= 0)
			return null;
		
		ProcessInfo pi = new ProcessInfo("DANFE", GENERATE_DANFE_PROCESS_ID);
		pi.setRecord_ID(get_ID());
		pi.setIsBatch(true);		
		ServerProcessCtl.process(pi, null);
		
		return pi.getPDFReport();
	}
	
	/**
	 * 	Get GenerateDanfe AD_Process_ID, based on class name and entity type  
	 *	@return AD_Process_ID
	 */
	public Integer getGenerateDanfeProcessID() {
		return getGenerateDanfeProcessID(get_TrxName());
	}
	
	/**
	 * 	Get GenerateDanfe AD_Process_ID, based on class name and entity type.
	 * 
	 * 	<p>O anexo com o jasper customizado fica nesse processo. Quem imprime a
	 * 	DANFE a partir do XML, sem nota, precisa chegar nele do mesmo jeito, ou
	 * 	imprimiria com um leiaute diferente do da janela de Nota Fiscal.
	 * 
	 *	@param trxName transaction
	 *	@return AD_Process_ID
	 */
	public static Integer getGenerateDanfeProcessID(String trxName) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT AD_Process_ID FROM AD_Process ");
		sql.append("WHERE Classname = ? AND EntityType=?");

		Integer AD_Process_ID = DB.getSQLValue (trxName, sql.toString(),
				new Object[]{"org.idempierelbr.nfe.process.GenerateDanfe", "LBR"});
		
		return AD_Process_ID;
	}

	@Override
	public String getProcessMsg() {
		return m_processMsg;
	}

	@Override
	public int getDoc_User_ID() {
		return getCreatedBy();
	}

	@Override
	public int getC_Currency_ID() {
		return CURRENCY_BRL;
	}

	@Override
	public BigDecimal getApprovalAmt() {
		return getGrandTotal();
	}
	
	/**
	 * 	Add to Description
	 *	@param description text
	 */
	public void addDescription (String description)
	{
		String desc = getDescription();
		if (desc == null)
			setDescription(description);
		else
			setDescription(desc + " | " + description);
	}	//	addDescription

	@Override
	public int customizeValidActions(String docStatus, Object processing,
			String orderType, String isSOTrx, int AD_Table_ID,
			String[] docAction, String[] options, int index) {
		
		// Draft                       ..  DR/IP/IN
		if (docStatus.equals(DocumentEngine.STATUS_Drafted)
			|| docStatus.equals(DocumentEngine.STATUS_InProgress)
			|| docStatus.equals(DocumentEngine.STATUS_Invalid))
		{
			options[index++] = DocumentEngine.ACTION_Prepare;
			// options[index++] = DocumentEngine.ACTION_Close;
		}
		
		// Complete                    ..  CO
		else if (docStatus.equals(DocumentEngine.STATUS_Completed))
		{
			options[index++] = DocumentEngine.ACTION_Void;
			options[index++] = DocumentEngine.ACTION_ReActivate;
		}
		
		return index;
	}
	
	/**
	 *  Get Transportation
	 *  @return MLBRNotaFiscalTransp transp
	 */
	public MLBRNotaFiscalTransp getTransp()
	{
		MTable table = MTable.get (getCtx(), MLBRNotaFiscalTransp.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
		query.setParameters(new Object[]{getLBR_NotaFiscal_ID()});
	 	//
	 	return query.first();
	}
	
	/**
	 *  Get Payment info
	 *  @return MLBRNotaFiscalPay[] pay
	 */
	public MLBRNotaFiscalPay[] getPay()
	{
		MTable table = MTable.get (getCtx(), MLBRNotaFiscalPay.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
		query.setParameters(new Object[]{getLBR_NotaFiscal_ID()});
	 	//
	 	List<MLBRNotaFiscalPay> list = query.list();
	 	return list.toArray(new MLBRNotaFiscalPay[list.size()]);
	}
	
	/**
	 *  Get Doc Ref info
	 *  @return MLBRNotaFiscalDocRef[] doc ref
	 */
	public MLBRNotaFiscalDocRef[] getDocRefs()
	{
		MTable table = MTable.get (getCtx(), MLBRNotaFiscalDocRef.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NotaFiscal_ID=?", get_TrxName());
		query.setParameters(new Object[]{getLBR_NotaFiscal_ID()});
	 	//
	 	List<MLBRNotaFiscalDocRef> list = query.list();
	 	return list.toArray(new MLBRNotaFiscalDocRef[list.size()]);
	}
	
	/**
	 * 	Retorna o total de desconto da Nota Fiscal
	 * @return
	 */
	public BigDecimal getDiscount()
	{
		BigDecimal totalDiscount = new BigDecimal( 0 );
		
		for ( MLBRNotaFiscalLine line : getLines() ) {
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (detail != null) {
				BigDecimal discount = detail.getDiscountAmt();
				totalDiscount = totalDiscount.add( discount != null ? discount : Env.ZERO );
			}
		}
		
		return totalDiscount;
	}
	
	/**
	 * 	Valor da nota (vNF): o total sem o IBS, a CBS e o IS que, a partir de 01/03/2027, compõem o
	 * 	total com os tributos por fora (vNFTot), somados ao preço ou extraídos dele. Antes é o
	 * 	próprio total. Nota calculada antes de existir a coluna LBR_vNF: o total.
	 * 	@return valor da nota
	 */
	public BigDecimal getvNF()
	{
		return get_Value(COLUMNNAME_LBR_vNF) != null ? getLBR_vNF() : getGrandTotal();
	}
	
	/**
	 * 	O IBS, a CBS e o IS compõem o total da nota (vNFTot): nota emitida pela organização, a
	 * 	partir de 01/03/2027, no regime regular (LBR_ICMS_REGIME = TN). No Simples Nacional o total fica
	 * 	como antes (NT 2026.005).
	 * 	@return true se a nota informa o vNFTot e o vItem
	 */
	public boolean isIBSCBSInTotal()
	{
		if (!isLBR_IsDocIssuedByOrg() || getDateDoc() == null)
			return false;
		boolean regular = "TN".equals(MSysConfig.getValue("LBR_ICMS_REGIME", "TN", getAD_Client_ID(), getAD_Org_ID()));
		return TotalIBSCBS.getModo(getDateDoc().toLocalDateTime().toLocalDate(), regular, false)
				!= TotalIBSCBS.Modo.INFORMATIVO;
	}
	
	/**
	 * 	Desconto que ainda não está no valor das linhas (TotalLines) e é deduzido do
	 * 	total da nota. O desconto impresso já está no preço da linha e não entra
	 * 	({@link MLBRDocLineDetails#getDiscountInLineAmt(BigDecimal, BigDecimal, BigDecimal)})
	 * 	@return desconto a deduzir do total
	 */
	public BigDecimal getDiscountNotInLines()
	{
		BigDecimal totalDiscount = Env.ZERO;
		
		for (MLBRNotaFiscalLine line : getLines()) {
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (detail != null)
				totalDiscount = totalDiscount.add(detail.getDiscountNotInLineAmt(line.getLineNetAmt()));
		}
		
		return totalDiscount;
	}
	
	
	
	/**
	 * Get tax providers
	 * @return array of tax provider
	 */
	public MTaxProvider[] getTaxProviders()
	{
		Hashtable<Integer, MTaxProvider> providers = new Hashtable<Integer, MTaxProvider>();
		MLBRNotaFiscalLine[] lines = getLines();
		for (MLBRNotaFiscalLine line : lines)
		{
            MTax tax = new MTax(line.getCtx(), line.getC_Tax_ID(), line.get_TrxName());
            MTaxProvider provider = providers.get(tax.getC_TaxProvider_ID());
            if (provider == null)
            	providers.put(tax.getC_TaxProvider_ID(), new MTaxProvider(tax.getCtx(), tax.getC_TaxProvider_ID(), tax.get_TrxName()));
		}
		
		MTaxProvider[] retValue = new MTaxProvider[providers.size()];
		providers.values().toArray(retValue);
		return retValue;
	}
	
	protected boolean beforeSave(boolean newRecord) {
		// Validate Region (only if the doc. is issued by the client/org.)
		if (isLBR_IsDocIssuedByOrg()) {
			MOrg org = new MOrg(getCtx(), getAD_Org_ID(), get_TrxName());
			MOrgInfo orgInfo = MOrgInfo.get(getCtx(), org.get_ID(), get_TrxName());
			MLocation orgLoc = new MLocation(getCtx(), orgInfo.getC_Location_ID(), get_TrxName());
			
			if (getC_Region_ID() != orgLoc.getC_Region_ID()) {
				log.saveError("Error", Msg.parseTranslation(getCtx(), "NF-e org. region is different than selected on region field"));
				return false;
			}
		}
		
		return true;
	}

	public boolean hasImmutableStatus() {
		if (!isLBR_IsDocIssuedByOrg())
			return false;
		
		if (getLBR_NFeStatus() == null || getLBR_NFeStatus().trim().equals(""))
			return false;
		
		if (isStatusAutorizado() ||
				isStatusCancelado() ||
				isStatusDenegado())
			return true;
		
		return false;
	}
	
	public boolean isStatusAutorizado() {
		if (getLBR_NFeStatus() == null || getLBR_NFeStatus().trim().equals(""))
			return false;
		
		if (getLBR_NFeStatus().equals("100") || 	// 100 - Autorizado o uso da NF-e
				getLBR_NFeStatus().equals("150"))	// 150 - Autorizado o uso da NF-e
			return true;
		
		return false;
	}
	
	public boolean isStatusCancelado() {
		if (getLBR_NFeStatus() == null || getLBR_NFeStatus().trim().equals(""))
			return false;
		
		if (getLBR_NFeStatus().equals("101") || 	// 101 - Cancelamento de NF-e homologado
				getLBR_NFeStatus().equals("151") || // 151 - Cancelamento de NF-e homologado fora de prazo
				getLBR_NFeStatus().equals("155"))  	// 155 - Cancelamento de NF-e homologado fora de prazo
			return true;
		
		return false;
	}
	
	public boolean isStatusDenegado() {
		if (getLBR_NFeStatus() == null || getLBR_NFeStatus().trim().equals(""))
			return false;
		
		if (getLBR_NFeStatus().equals("110") || // 110 - Uso Denegado
				getLBR_NFeStatus().equals("301") || // 301 - Uso Denegado: Irregularidade fiscal do emitente
				getLBR_NFeStatus().equals("302") || // 302 - Uso Denegado: Irregularidade fiscal do destinatario
				getLBR_NFeStatus().equals("303")) 	// 303 - Uso Denegado: Destinatario nao habilitado a operar na UF
			return true;
		
		return false;
	}
	
	private String isLockedByLot() {
		MTable table = MTable.get (getCtx(), MLBRNotaFiscalLotLine.Table_Name);
		Query query =  new Query(getCtx(), table, "LBR_NFeID=?", get_TrxName());
	 		  query.setParameters(new Object[]{getLBR_NFeID()});
	 	List<MLBRNotaFiscalLotLine> list = query.list();
	 	for (MLBRNotaFiscalLotLine lotLine : list) {
	 		String error = "NF-e is in the Lot: " + lotLine.getParent().getDocumentNo();
	 		MLBRNotaFiscalLot lot = lotLine.getParent();
	 		
	 		if (lot.getLBR_ProcessingType().equals("A")) {
	 			if (lot.isLBR_LotSent() && !lot.isLBR_LotQueried())
	 				return error;
	 		}
	 		
	 		if (!lot.isLBR_LotSent()) {
	 			try {
		 			lotLine.deleteEx(false);
		 		} catch(Exception e) {
		 			return error;
		 		}
	 		}
	 	}
	 	
	 	return null;
	}	
	
	public void setProcessed (boolean processed)
	{
		super.setProcessed (processed);
		if (get_ID() == 0)
			return;
		String set = "SET Processed='"
			+ (processed ? "Y" : "N")
			+ "' WHERE LBR_NotaFiscal_ID=" + getLBR_NotaFiscal_ID();
		int noLine = DB.executeUpdateEx("UPDATE LBR_NotaFiscalLine " + set, get_TrxName());
		int noTax = DB.executeUpdateEx("UPDATE LBR_NotaFiscalTax " + set, get_TrxName());
		if (log.isLoggable(Level.FINE)) log.fine("setProcessed - " + processed + " - Lines=" + noLine + ", Tax=" + noTax);
	}	//	setProcessed
	
	

	public BigDecimal getTotalSurcharges() {
		
		BigDecimal totalSurcharges = new BigDecimal( 0 );
		
		for ( MLBRNotaFiscalLine line : getLines() ) {
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (detail != null) {
				BigDecimal surcharges = detail.getSurcharges();
				totalSurcharges = totalSurcharges.add( surcharges != null ? surcharges : Env.ZERO );
			}
		}
		
		return totalSurcharges;
	}
	
	public BigDecimal getTotalFreight() {
		
		BigDecimal totalFreight = new BigDecimal( 0 );
		
		for ( MLBRNotaFiscalLine line : getLines() ) {
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (detail != null) {
				BigDecimal freight = detail.getFreightAmt();
				totalFreight = totalFreight.add( freight != null ? freight : Env.ZERO );
			}
		}
		
		return totalFreight;
	}
	
	public BigDecimal getTotalInsurance() {
		
		BigDecimal totalInsurance = new BigDecimal( 0 );
		
		for ( MLBRNotaFiscalLine line : getLines() ) {
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (detail != null) {
				BigDecimal insurance = detail.getInsuredAmount();
				totalInsurance = totalInsurance.add( insurance != null ? insurance : Env.ZERO );
			}
		}
		
		return totalInsurance;
	}
	
	/**
	 * Get ICMS tax amt of DIFAL in Receiver UF
	 * 
	 * @return
	 */
	public BigDecimal getTotalTaxAmtDifalDest() {

		// total
		BigDecimal totalTaxAmt = Env.ZERO;
		
		// for each line, get details and ICMS lines
		for (MLBRNotaFiscalLine line : getLines()) {

			// detail
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			if (detail != null) {

				// icms line
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(detail);
				if (icmsLines != null && icmsLines.length > 0) {
					BigDecimal taxAmt = icmsLines[0].getLBR_DIFAL_TaxAmtICMSUFDest();
					totalTaxAmt = totalTaxAmt.add(taxAmt != null ? taxAmt: Env.ZERO);
				}
			}
		}
		return totalTaxAmt;
	}
	
	/**
	 * Get ICMS tax amt of DIFAL in Sender UF
	 * 
	 * @return
	 */
	public BigDecimal getTotalTaxAmtDifalRemet() {

		// total
		BigDecimal totalTaxAmt = Env.ZERO;
		
		// for each line, get details and ICMS lines
		for (MLBRNotaFiscalLine line : getLines()) {

			// detail
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			if (detail != null) {
				
				// icms line
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(detail);
				if (icmsLines != null && icmsLines.length > 0) {
					BigDecimal taxAmt = icmsLines[0].getLBR_DIFAL_TaxAmtICMSUFRemet();
					totalTaxAmt = totalTaxAmt.add(taxAmt != null ? taxAmt: Env.ZERO);
				}
			}
		}
		return totalTaxAmt;
	}
	
	/**
	 * Get ICMS tax amt of FCP
	 * 
	 * @return
	 */
	public BigDecimal getTotalTaxAmtDifalFCP() {

		// total
		BigDecimal totalTaxAmt = Env.ZERO;
		
		// for each line, get details and ICMS lines
		for (MLBRNotaFiscalLine line : getLines()) {

			// detail
			MLBRDocLineDetailsNfe detail = MLBRDocLineDetailsNfe.getOfPO(line);
			if (detail != null) {

				// icms line
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(detail);
				if (icmsLines != null && icmsLines.length > 0) {
					BigDecimal taxAmt = icmsLines[0].getLBR_DIFAL_TaxAmtFCPUFDest();
					totalTaxAmt = totalTaxAmt.add(taxAmt != null ? taxAmt: Env.ZERO);
				}
			}
		}
		return totalTaxAmt;
	}
}
