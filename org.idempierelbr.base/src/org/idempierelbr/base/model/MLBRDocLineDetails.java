package org.idempierelbr.base.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.adempiere.model.POWrapper;
import org.compiere.model.I_M_InOut;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTax;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.ibscbs.IBSCBSCalculator;
import org.idempierelbr.base.ibscbs.SimplesNacionalIBSCBS;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.util.ICMSImportacao;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.base.wrapper.I_W_C_BPartner;
import org.idempierelbr.base.wrapper.I_W_C_Tax;
import org.idempierelbr.base.wrapper.I_W_M_Product;

/**
 * 	Detalhes fiscais da linha de um documento: pedido, fatura, autorização de devolução (RMA),
 * 	Nota Fiscal ou NFS-e. O documento é o que está preenchido (C_OrderLine_ID, C_InvoiceLine_ID,
 * 	M_RMALine_ID, LBR_NotaFiscalLine_ID ou LBR_NFS_ID), e não a classe: o iDempiere pode carregar
 * 	o registro com qualquer uma das subclasses.
 * 	<p>
 * 	O recálculo dos impostos do pedido, da fatura e da RMA ao gravar fica em
 * 	{@link MLBRDocLineDetailsTax}. Um registro instanciado diretamente por esta classe não
 * 	recalcula, e há plugins que contam com isso; {@link #createFromPO} e {@link #getOfPO}
 * 	devolvem um que recalcula.
 */
public class MLBRDocLineDetails extends X_LBR_DocLine_Details implements IDocLineDetails
{
	/**
	 * 
	 */
	private static final long serialVersionUID = -697605258747714507L;

	private static final CLogger log = CLogger.getCLogger(MLBRDocLineDetails.class);
	public MLBRDocLineDetails m_DetailsFrom = null;

	/**	SysConfig: o IBS e a CBS compõem a base do ICMS próprio, a partir de 01/03/2027 (por organização)	*/
	public static final String SYSCONFIG_ICMS_BASE_INCLUDES_IBSCBS = "LBR_ICMS_BASE_INCLUDES_IBSCBS";

	/**	Máximo de passes do cálculo da linha com o IBS/CBS/IS extraído do preço ou na base do ICMS	*/
	private static final int MAX_PASSES = 10;
	/** Código de Enquadramento Legal do IPI: tributação normal, outros */
	private static final int IPI_REGARDINGCODE_NORMAL = 999;

	/**	Modo do IBS/CBS/IS no total, durante o {@link #calculateChildren}	*/
	private TotalIBSCBS.Modo m_totalMode = null;
	/**	IBS + CBS + IS extraídos do preço no passe atual do {@link #calculateChildren} (null: sem extração)	*/
	private BigDecimal m_ibscbsExtracted = null;
	/**	IBS + CBS somados à base do ICMS no passe atual do {@link #calculateChildren} (null: fora da base)	*/
	private BigDecimal m_icmsBaseIBSCBS = null;

	/**
	 *  Default Constructor
	 *  @param Properties ctx
	 *  @param int ID (0 create new)
	 *  @param String trx
	 */
	public MLBRDocLineDetails (Properties ctx, int LBR_DocLine_Details_ID, String trxName)
	{
		super (ctx, LBR_DocLine_Details_ID, trxName);
	}

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRDocLineDetails (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}
	
	/**
	 * 	Create new Doc Line Details record from a given PO.
	 * 	@param po line
	 *	@return existing details of the line or a new one, not saved
	 */
	public static MLBRDocLineDetails createFromPO (PO po)
	{
		return MLBRDocLineDetailsTax.createFromPO(po);
	}
	
	/**
	 * 	Get Brazilian Doc Line Details of a given PO.
	 * 	@param po persistent object
	 *	@return details or null
	 */
	public static MLBRDocLineDetails getOfPO (PO po)
	{
		return MLBRDocLineDetailsTax.getOfPO(po);
	}
	
	/**
	 * 	Get the ID of the Brazilian Doc Line Details of a given PO.
	 * 	@param po persistent object
	 *	@return LBR_DocLine_Details_ID or -1 if not found
	 */
	protected static int getIDOfPO (PO po)
	{
		return DB.getSQLValue(po.get_TrxName(), "SELECT LBR_DocLine_Details_ID"
				+ " FROM LBR_DocLine_Details"
				+ " WHERE " + po.get_TableName() + "_ID=?", po.get_ID());
	}
	
	/**
	 * 	Link this new record to a given PO.
	 * 	@param po line
	 */
	protected void setPO (PO po)
	{
		setAD_Org_ID(po.getAD_Org_ID());
		set_ValueOfColumn(po.get_TableName() + "_ID", po.get_ID());
	}
	
	public BigDecimal getDiscountAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DiscountAmt);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getFreightAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FreightAmt);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getInsuredAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InsuredAmount);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getLBR_GrossAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_GrossAmt);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getLBR_PriceTax () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_PriceTax);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getLBR_QtyTax () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_QtyTax);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getSurcharges () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Surcharges);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	public BigDecimal getTaxLineTotal () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TaxLineTotal);
		
		if (bd == null)
			return Env.ZERO;
		
		return bd;
	}
	
	/**
	 * 	Calculate the discount amount
	 * 	@param qty quantity of a product (base UOM)
	 * 	@param priceList
	 * 	@param lineNetAmt
	 * 	@return Calculated amount
	 */
	public BigDecimal calculateDiscountAmt(BigDecimal qty, BigDecimal priceList, BigDecimal lineNetAmt) {
		BigDecimal priceListTotal = priceList.multiply(qty).setScale(2, RoundingMode.HALF_UP);
		BigDecimal discount = priceListTotal.subtract(lineNetAmt);
		
		if (discount.signum() == 1)
			return discount.setScale(2, RoundingMode.HALF_UP);
		else
			return Env.ZERO;
	}
	
	/**
	 * 	Parte do desconto que já está no valor da linha (LineNetAmt).
	 * 	<p>
	 * 	Com desconto impresso, a linha já vem com o preço descontado, o valor bruto
	 * 	(LBR_GrossAmt) é o da lista de preços e o desconto é a diferença: ele está todo na
	 * 	linha. Sem desconto impresso, o valor bruto é o da linha, e o desconto digitado nos
	 * 	detalhes ainda tem de ser deduzido do total. A parte na linha é a diferença entre o
	 * 	valor bruto e o valor da linha, limitada a zero e ao desconto.
	 * 	@param grossAmt valor bruto (LBR_GrossAmt)
	 * 	@param lineNetAmt valor da linha do documento (LineNetAmt)
	 * 	@param discountAmt desconto (DiscountAmt)
	 * 	@return desconto já deduzido do valor da linha, com o sinal do desconto
	 */
	public static BigDecimal getDiscountInLineAmt(BigDecimal grossAmt, BigDecimal lineNetAmt, BigDecimal discountAmt) {
		if (discountAmt == null || discountAmt.signum() == 0 || grossAmt == null || lineNetAmt == null)
			return Env.ZERO;
		
		BigDecimal inLine = grossAmt.subtract(lineNetAmt);
		
		if (discountAmt.signum() > 0)
			return inLine.max(Env.ZERO).min(discountAmt);
		
		return inLine.min(Env.ZERO).max(discountAmt);
	}
	
	/**
	 * 	Desconto que ainda não está no valor da linha e tem de ser deduzido do total do
	 * 	documento ({@link #getDiscountInLineAmt(BigDecimal, BigDecimal, BigDecimal)})
	 * 	@param lineNetAmt valor da linha do documento (LineNetAmt)
	 * 	@return desconto a deduzir do total
	 */
	public BigDecimal getDiscountNotInLineAmt(BigDecimal lineNetAmt) {
		return getDiscountAmt().subtract(getDiscountInLineAmt(getLBR_GrossAmt(), lineNetAmt, getDiscountAmt()));
	}
	
	/**
	 * 	Delete all children (taxes) of Doc Line Details
	 */
	public void deleteChildren() {
		PO[] poArray = MLBRDocLineIBSCBS.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineIS.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineICMS.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineIPI.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLinePIS.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineCOFINS.getOfDetails(this);
		
		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineImportTax.getOfDetails(this);
		
		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineISSQN.getOfDetails(this);
		
		for (PO po : poArray) {
			po.deleteEx(true);
		}
		
		poArray = MLBRDocLineOTHER.getOfDetails(this);

		for (PO po : poArray) {
			po.deleteEx(true);
		}
	}
	
	/**
	 * 	Delete every tax child EXCEPT IBS/CBS. Used by the Reforma Tributária
	 * 	Débito/Crédito notes (finNFe 5/6), which may only carry IBS/CBS — so no
	 * 	residual ICMS/PIS/COFINS/IPI/IS/etc. records are left for apuração reports.
	 */
	public void deleteNonIBSCBSChildren() {
		PO[] poArray = MLBRDocLineIS.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineICMS.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineIPI.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLinePIS.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineCOFINS.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineImportTax.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineISSQN.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);

		poArray = MLBRDocLineOTHER.getOfDetails(this);
		for (PO po : poArray)
			po.deleteEx(true);
	}

	protected boolean beforeDelete() {
		deleteChildren();
		return true;
	}
	
	
	
	/**
	 * 	Obtém o Produto associado a esta linha (via Order Line, Invoice Line, RMA Line
	 * 	ou linha da Nota Fiscal).
	 *	@return MProduct ou null se não houver produto
	 */
	public MProduct getProduct() {
		int M_Product_ID = 0;

		if (getC_OrderLine_ID() > 0)
			M_Product_ID = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).getM_Product_ID();
		else if (getC_InvoiceLine_ID() > 0)
			M_Product_ID = new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).getM_Product_ID();
		else if (getM_RMALine_ID() > 0)
			M_Product_ID = new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName()).getM_Product_ID();
		else if (getLBR_NotaFiscalLine_ID() > 0)
			M_Product_ID = new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getM_Product_ID();

		if (M_Product_ID > 0)
			return MProduct.get(getCtx(), M_Product_ID);

		return null;
	}

	/**
	 * 	Obtém a data do documento destes detalhes (pedido, fatura, autorização de devolução
	 * 	ou Nota Fiscal), a mesma usada no cálculo dos impostos.
	 *	@return data do documento ou null se não houver documento
	 */
	public Timestamp getDocumentDate() {
		if (getC_OrderLine_ID() > 0)
			return new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).getParent().getDateOrdered();
		else if (getC_InvoiceLine_ID() > 0)
			return new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).getParent().getDateInvoiced();
		else if (getM_RMALine_ID() > 0) {
			I_M_InOut inOut = new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName()).getParent().getInOut();
			return inOut != null ? inOut.getMovementDate() : null;
		}
		else if (getLBR_NotaFiscalLine_ID() > 0)
			return new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getParent().getDateDoc();

		return null;
	}

	/**
	 * 	Como o IBS, a CBS e o IS da linha entram no total do documento ({@link TotalIBSCBS}): a
	 * 	partir de 01/03/2027, no regime regular, somados ao preço ou extraídos dele.
	 * 	<p>
	 * 	O emitente do documento fiscal é a organização na venda, na devolução e na Nota Fiscal
	 * 	emitida por ela, e o fornecedor na compra, suposto do regime regular. A Nota Fiscal de
	 * 	terceiro fica como está, porque os valores dela vêm do XML. A data é a do cálculo do
	 * 	IBS/CBS ({@link #getDocumentDate()}). O preço inclui os tributos quando a lista de preços
	 * 	do documento inclui. Na Nota Fiscal, que sempre é gravada com imposto incluído, vale o
	 * 	documento de origem, e sem origem o preço não inclui.
	 * 	@return modo; informativo nos detalhes fora do motor do IBS/CBS (NFS)
	 */
	public TotalIBSCBS.Modo getIBSCBSTotalMode() {
		if (m_totalMode != null)
			return m_totalMode;
		if (!IBSCBSDocLineCalculator.isApplicable(this))
			return TotalIBSCBS.Modo.INFORMATIVO;

		Timestamp date = null;
		boolean taxIncluded = false;
		boolean regularIssuer = true;

		if (getC_OrderLine_ID() > 0) {
			MOrder order = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).getParent();
			date = order.getDateOrdered();
			taxIncluded = order.isTaxIncluded();
			regularIssuer = !order.isSOTrx() || isRegularRegime();
		} else if (getC_InvoiceLine_ID() > 0) {
			MInvoice invoice = new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).getParent();
			date = invoice.getDateInvoiced();
			taxIncluded = invoice.isTaxIncluded();
			regularIssuer = !invoice.isSOTrx() || isRegularRegime();
		} else if (getM_RMALine_ID() > 0) {
			MRMA rma = new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName()).getParent();
			I_M_InOut inOut = rma.getInOut();
			date = inOut != null ? inOut.getMovementDate() : null;
			taxIncluded = rma.isTaxIncluded();
			regularIssuer = isRegularRegime();
		} else if (getLBR_NotaFiscalLine_ID() > 0) {
			MLBRNotaFiscal nf = new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getParent();
			if (!nf.isLBR_IsDocIssuedByOrg())
				return TotalIBSCBS.Modo.INFORMATIVO;
			date = nf.getDateDoc();
			if (nf.getC_Invoice_ID() > 0)
				taxIncluded = new MInvoice(getCtx(), nf.getC_Invoice_ID(), get_TrxName()).isTaxIncluded();
			else if (nf.getC_Order_ID() > 0)
				taxIncluded = new MOrder(getCtx(), nf.getC_Order_ID(), get_TrxName()).isTaxIncluded();
			else if (nf.getM_RMA_ID() > 0)
				taxIncluded = new MRMA(getCtx(), nf.getM_RMA_ID(), get_TrxName()).isTaxIncluded();
			regularIssuer = isRegularRegime();
		}

		if (date == null)
			return TotalIBSCBS.Modo.INFORMATIVO;
		return TotalIBSCBS.getModo(date.toLocalDateTime().toLocalDate(), regularIssuer, taxIncluded);
	}

	/**
	 * 	@return true se o IBS/CBS/IS da linha compõe o total do documento (vNFTot), somado ao
	 * 	preço ou extraído dele
	 */
	public boolean isIBSCBSInTotal() {
		return getIBSCBSTotalMode() != TotalIBSCBS.Modo.INFORMATIVO;
	}

	/**
	 * 	@return true se o IBS/CBS/IS da linha foi extraído do preço (lista de preços com imposto)
	 */
	public boolean isIBSCBSExtracted() {
		return getIBSCBSTotalMode() == TotalIBSCBS.Modo.EXTRAIDO;
	}

	/**
	 * 	O IBS e a CBS compõem a base do ICMS próprio quando a SysConfig
	 * 	LBR_ICMS_BASE_INCLUDES_IBSCBS da organização está ligada, a partir de 01/03/2027, no regime
	 * 	regular. A LC 214/2025 só tira o ICMS da base do IBS/CBS (art. 12, § 2º, V) e não trata
	 * 	do caminho inverso. Fiscos estaduais, como o de SP (Resposta à Consulta 32.303/2025) e o
	 * 	do ES (Parecer Normativo 770/2026), exigem a inclusão. O IS, o ICMS-ST e o DIFAL ficam
	 * 	como antes.
	 */
	private boolean isICMSBaseWithIBSCBS(TotalIBSCBS.Modo mode) {
		return mode != TotalIBSCBS.Modo.INFORMATIVO
				&& MSysConfig.getBooleanValue(SYSCONFIG_ICMS_BASE_INCLUDES_IBSCBS, false, getAD_Client_ID(), getAD_Org_ID());
	}

	/**
	 * 	@return true se o cálculo da linha se repete até o IBS/CBS/IS fechar
	 * 	({@link #calculateChildren}): IBS/CBS/IS extraído do preço ou IBS/CBS na base do ICMS
	 */
	public boolean isIBSCBSIterative() {
		TotalIBSCBS.Modo mode = getIBSCBSTotalMode();
		return mode == TotalIBSCBS.Modo.EXTRAIDO || isICMSBaseWithIBSCBS(mode);
	}

	/**
	 * 	@return true se a organização é do regime normal do ICMS (LBR_ICMS_REGIME = TN, CRT 3),
	 * 	que no LBR é o regime regular do IBS/CBS
	 */
	private boolean isRegularRegime() {
		return "TN".equals(MSysConfig.getValue("LBR_ICMS_REGIME", "TN", getAD_Client_ID(), getAD_Org_ID()));
	}

	/**
	 * 	A organização emite o documento fiscal da linha como optante do Simples Nacional, sem o
	 * 	regime regular do IBS/CBS (LBR_ICMS_REGIME = SN, CRT 1), a partir de 01/03/2027. A organização
	 * 	emite na venda, na devolução e na Nota Fiscal emitida por ela, como em
	 * 	{@link #getIBSCBSTotalMode()}.
	 * 	<p>
	 * 	Nesse caso o IBS/CBS não é calculado pelo regime regular (o XML não leva o gIBSCBS): a
	 * 	linha leva o código de atividade e o IBS/CBS do Simples (gTribSN, NT 2026.005 v1.01).
	 */
	public boolean isSimplesNacionalIssuer() {
		if (!IBSCBSDocLineCalculator.isApplicable(this) || isRegularRegime())
			return false;

		boolean issuedByOrg = false;
		Timestamp date = null;
		if (getC_OrderLine_ID() > 0) {
			MOrder order = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).getParent();
			issuedByOrg = order.isSOTrx();
			date = order.getDateOrdered();
		} else if (getC_InvoiceLine_ID() > 0) {
			MInvoice invoice = new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).getParent();
			issuedByOrg = invoice.isSOTrx();
			date = invoice.getDateInvoiced();
		} else if (getM_RMALine_ID() > 0) {
			issuedByOrg = true;
			date = getDocumentDate();
		} else if (getLBR_NotaFiscalLine_ID() > 0) {
			MLBRNotaFiscal nf = new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getParent();
			issuedByOrg = nf.isLBR_IsDocIssuedByOrg();
			date = nf.getDateDoc();
		}

		return issuedByOrg && date != null && TotalIBSCBS.isCobrado(date.toLocalDateTime().toLocalDate());
	}

	/**
	 * 	@return IBS da UF + IBS do município + CBS da linha, com sinal
	 */
	public BigDecimal getIBSCBSAmt() {
		BigDecimal amt = Env.ZERO;
		for (MLBRDocLineIBSCBS ibscbs : MLBRDocLineIBSCBS.getOfDetails(this)) {
			if (ibscbs.getLBR_IBS_UF_TaxAmt() != null)
				amt = amt.add(ibscbs.getLBR_IBS_UF_TaxAmt());
			if (ibscbs.getLBR_IBS_Mun_TaxAmt() != null)
				amt = amt.add(ibscbs.getLBR_IBS_Mun_TaxAmt());
			if (ibscbs.getLBR_CBS_TaxAmt() != null)
				amt = amt.add(ibscbs.getLBR_CBS_TaxAmt());
		}
		return amt;
	}

	/**
	 * 	@return IS da linha, com sinal
	 */
	public BigDecimal getISAmt() {
		BigDecimal amt = Env.ZERO;
		for (MLBRDocLineIS is : MLBRDocLineIS.getOfDetails(this))
			if (is.getLBR_TaxAmt() != null)
				amt = amt.add(is.getLBR_TaxAmt());
		return amt;
	}

	/**
	 * 	IBS + CBS + IS que compõem o total do documento ({@link #isIBSCBSInTotal()}), somados ao
	 * 	preço ou extraídos dele. O valor da nota sem eles (vNF) é o total menos este valor.
	 * 	@return valor com sinal; zero quando o IBS/CBS/IS é só informativo
	 */
	public BigDecimal getIBSCBSInTotalAmt() {
		if (!isIBSCBSInTotal())
			return Env.ZERO;
		return getIBSCBSAmt().add(getISAmt());
	}

	/**
	 * 	Valor dos produtos, desconto, frete, seguro e outras despesas da linha sem o IBS/CBS/IS
	 * 	extraído do preço ({@link #isIBSCBSExtracted()}), como vão no XML. Sem extração, os
	 * 	valores gravados.
	 * 	@return valores sem sinal
	 */
	public TotalIBSCBS.Liquido getNetAmounts() {
		return getNetAmounts(isIBSCBSExtracted() ? getIBSCBSAmt().add(getISAmt()).abs() : Env.ZERO);
	}

	/**
	 * 	@param extracted IBS + CBS + IS extraídos, sem sinal
	 */
	private TotalIBSCBS.Liquido getNetAmounts(BigDecimal extracted) {
		return TotalIBSCBS.liquido(getLBR_GrossAmt().abs(), getDiscountAmt().abs(), getFreightAmt().abs(),
				getInsuredAmount().abs(), getSurcharges().abs(), extracted);
	}

	/**
	 * 	Populate the Doc Line Details with values from PO.
	 * 	@param po document line (order, invoice, RMA, Nota Fiscal or NFS-e), or order or invoice
	 */
	public void populateFromPO(PO po) {
		if (po instanceof MOrderLine || po instanceof MInvoiceLine || po instanceof MRMALine)
			populateFromDocLine(po);
		else if (po instanceof MLBRNotaFiscalLine)
			populateFromNotaFiscalLine(po);
		else if (po instanceof MLBRNFS)
			populateFromNFS(po);
		else if (po instanceof MOrder || po instanceof MInvoice) {
			setPOReference(po.get_ValueAsString("POReference"));
			set_Value("LBR_POReferenceLine", null);
		}
	}
	
	/**
	 * 	Populate with values from C_OrderLine, C_InvoiceLine or M_RMALine
	 */
	private void populateFromDocLine(PO po) {
		setAD_Org_ID(po.getAD_Org_ID());
		MProduct product = new MProduct(po.getCtx(), po.get_ValueAsInt("M_Product_ID"), po.get_TrxName());
		
		setProductData(product, product.get_ID() > 0 ? getFiscalProductName(product, po) : null);
		setProductClassification(product);
		
		// Common data from C_OrderLine and C_InvoiceLine
		if (po instanceof MOrderLine || po instanceof MInvoiceLine) {
			setLBR_QtyTax((BigDecimal)po.get_Value("QtyEntered"));
			setLBR_UOMTax_ID(po.get_ValueAsInt("C_UOM_ID"));
			setLBR_PriceTax((BigDecimal)po.get_Value("PriceEntered"));
			
			// Discount
			if (isDiscountPrinted(po)) {
				setDiscountAmt(
						calculateDiscountAmt(
								(BigDecimal)po.get_Value(po instanceof MOrderLine ? "QtyOrdered" : "QtyInvoiced"),
								(BigDecimal)po.get_Value("PriceList"),
								(BigDecimal)po.get_Value("LineNetAmt")
						)
				);
			} else {
				setDiscountAmt(Env.ZERO);
			}
			
			if (po instanceof MOrderLine)
				setPOReference(((MOrderLine) po).getParent().getPOReference());
			else
				setPOReference(((MInvoiceLine) po).getParent().getPOReference());
		} else { // Data from M_RMALine
			setLBR_QtyTax((BigDecimal)po.get_Value("Qty"));
			setLBR_UOMTax_ID(product.get_ValueAsInt("C_UOM_ID"));
			setLBR_PriceTax((BigDecimal)po.get_Value("Amt"));
		}
		
		setGrossAmtFromNet((BigDecimal)po.get_Value("LineNetAmt"));
	}
	
	/**
	 * 	Populate with values from LBR_NotaFiscalLine
	 */
	private void populateFromNotaFiscalLine(PO po) {
		setAD_Org_ID(po.getAD_Org_ID());
		MProduct product = new MProduct(po.getCtx(), po.get_ValueAsInt("M_Product_ID"), po.get_TrxName());
		
		// Na nota de terceiro, a descrição não é da organização
		if (product.get_ID() > 0 && ((MLBRNotaFiscalLine) po).getParent().isLBR_IsDocIssuedByOrg())
			setProductData(product, getFiscalProductName(product, po));
		else
			setProductData(product, product.getName());
		setProductClassification(product);
		
		// Unidade tributável na mesma unidade da quantidade e do preço copiados da
		// linha, como no pedido e na fatura
		setLBR_QtyTax((BigDecimal)po.get_Value("Qty"));
		setLBR_UOMTax_ID(po.get_ValueAsInt("C_UOM_ID"));
		setLBR_PriceTax((BigDecimal)po.get_Value("PriceActual"));
		
		setGrossAmtFromNet((BigDecimal)po.get_Value("LineNetAmt"));
	}
	
	/**
	 * 	Populate with values from LBR_NFS
	 */
	private void populateFromNFS(PO po) {
		setAD_Org_ID(po.getAD_Org_ID());
		MProduct product = new MProduct(po.getCtx(), po.get_ValueAsInt("M_Product_ID"), po.get_TrxName());
		setProductData(product, product.getName());
		
		if (product.get_ID() > 0)
			setLBR_UOMTax_ID(product.get_ValueAsInt("C_UOM_ID"));
		else
			setProductClassification(product);
		
		setLBR_QtyTax((BigDecimal)po.get_Value("Qty"));
		setLBR_PriceTax((BigDecimal)po.get_Value("Price"));
		
		setGrossAmtFromNet((BigDecimal)po.get_Value("TotalLines"));
	}
	
	/**
	 * 	Set product value, name and taxation type, or clear them if there is no product
	 * 	@param product product (ID 0 if the line has none)
	 * 	@param name product name in the fiscal document
	 */
	private void setProductData(MProduct product, String name) {
		if (product.get_ID() > 0) {
			setProductValue(product.getValue());
			setProductName(name);
			
			if (product.getProductType().equals(MProduct.PRODUCTTYPE_Service))
				setLBR_TaxationType(LBR_TAXATIONTYPE_ISSQN);
			else
				setLBR_TaxationType(LBR_TAXATIONTYPE_ICMS);
		} else {
			setProductValue(null);
			setProductName(null);
			setLBR_TaxationType(null);
		}
	}
	
	/**
	 * 	Set NCM and UPC of the product, or clear them if there is no product
	 * 	@param product product (ID 0 if the line has none)
	 */
	private void setProductClassification(MProduct product) {
		if (product.get_ID() > 0) {
			setLBR_NCM_ID(POWrapper.create(product, I_W_M_Product.class).getLBR_NCM_ID());
			setLBR_UPCTax(product.getUPC());
		} else {
			setLBR_NCM_ID(0);
			setLBR_UPCTax(null);
		}
	}
	
	/**
	 * 	Calculate gross amount
	 * 	@param lineNetAmt line amount, net of discount
	 */
	private void setGrossAmtFromNet(BigDecimal lineNetAmt) {
		setLBR_GrossAmt(lineNetAmt.add(getDiscountAmt()));
	}
	
	/**
	 * 	Determine if PO prints discount
	 * 	@param po persistent object (doc line)
	 * 	@return true if is printed
	 */
	public boolean isDiscountPrinted(PO po) {
		if (po instanceof MOrderLine) {
			MOrder order = ((MOrderLine)po).getParent();
			return order.isDiscountPrinted();
		} else if (po instanceof MInvoiceLine) {
			MInvoice invoice = ((MInvoiceLine)po).getParent();
			return invoice.isDiscountPrinted();
		}
		
		return false;
	}
	
	/**
	 * 	Calculate brazilian taxes
	 * 	@param po document (order, invoice, RMA, Nota Fiscal or NFS-e); null to use the parent of the line
	 * 	@param poLine line to be processed; the document itself for NFS-e
	 * 	@return error message or null
	 */
	public String calculateTaxes (PO po, PO poLine) {
		if (getLBR_Tax_ID() <= 0)
			return null;
		
		if (MOrderLine.Table_Name.equals(poLine.get_TableName())) {
			MOrder order = po != null ? (MOrder) po : ((MOrderLine) poLine).getParent();
			calculateTaxes(order.isTaxIncluded(), order.getDateOrdered(),
					order.get_ValueAsString("LBR_TransactionType"), false);
		} else if (MInvoiceLine.Table_Name.equals(poLine.get_TableName())) {
			MInvoice invoice = po != null ? (MInvoice) po : ((MInvoiceLine) poLine).getParent();
			calculateTaxes(invoice.isTaxIncluded(), invoice.getDateInvoiced(),
					invoice.get_ValueAsString("LBR_TransactionType"), true);
		} else if (MRMALine.Table_Name.equals(poLine.get_TableName())) {
			MRMA rma = po != null ? (MRMA) po : ((MRMALine) poLine).getParent();
			
			// default re-sale
			String transactionType = "RES";
			
			// get from order
			if (rma.getInOut() != null && rma.getInOut().getC_Order_ID() > 0) {
				MOrder order = new MOrder(getCtx(), rma.getInOut().getC_Order_ID(), get_TrxName());
				if (!order.get_ValueAsString("LBR_TransactionType").isEmpty())
					transactionType = order.get_ValueAsString("LBR_TransactionType");
			}
			
			calculateTaxes(rma.isTaxIncluded(), rma.getInOut().getMovementDate(), transactionType, true);
		} else if (MLBRNotaFiscalLine.Table_Name.equals(poLine.get_TableName())) {
			MLBRNotaFiscal nf = po != null ? (MLBRNotaFiscal) po : ((MLBRNotaFiscalLine) poLine).getParent();
			calculateTaxes(nf.isTaxIncluded(), nf.getDateDoc(), nf.get_ValueAsString("LBR_TransactionType"), false);
			
			MLBRDILine diLine = getDILine();
			if (diLine != null)
				applyDITaxes(diLine);
		} else if (MLBRNFS.Table_Name.equals(poLine.get_TableName())) {
			MLBRNFS nfs = (MLBRNFS) poLine;
			calculateTaxes(nfs.isTaxIncluded(), nfs.getDateDoc(), nfs.getLBR_TransactionType(), false);
		}
		
		return null;
	}
	
	/**
	 * 	Calculate the tax transaction of the line with the amounts of these details
	 * 	@param isTaxIncluded price list with tax included
	 * 	@param dateDoc document date
	 * 	@param transactionType LBR_TransactionType
	 * 	@param isSignedCharges freight, insurance and other charges follow the sign of the quantity
	 * 		(reversal of invoice and RMA)
	 */
	private void calculateTaxes (boolean isTaxIncluded, Timestamp dateDoc, String transactionType, boolean isSignedCharges) {
		BigDecimal sign = isSignedCharges && getLBR_QtyTax().signum() < 0 ? Env.ONE.negate() : Env.ONE;
		
		Map<String, BigDecimal> params = new HashMap<String, BigDecimal>();
		params.put(MLBRTax.SISCOMEX, getLBR_SiscomexAmt().multiply(sign));
		params.put(MLBRTax.INSURANCE, getInsuredAmount().multiply(sign));
		params.put(MLBRTax.FREIGHT, getFreightAmt().multiply(sign));
		params.put(MLBRTax.OTHERCHARGES, getSurcharges().multiply(sign));
		params.put(MLBRTax.QTY, getLBR_QtyTax());
		params.put(MLBRTax.AMT, getLBR_GrossAmt().subtract(getDiscountAmt()));
		
		MLBRTax tax = new MLBRTax (getCtx(), getLBR_Tax_ID(), get_TrxName());
		setIBSCBSParams(params);
		tax.calculate (isTaxIncluded, dateDoc, params, transactionType);
	}
	
	/**
	 * 	Item da declaração de importação (DUIMP) que originou a linha da Nota Fiscal destes
	 * 	detalhes. Quando existe, o II, o IPI, o PIS, a COFINS, o IBS e a CBS são os da declaração, e
	 * 	só o ICMS é calculado aqui.
	 * 	@return item, ou null se a linha não veio de uma declaração de importação
	 */
	public MLBRDILine getDILine() {
		if (getLBR_NotaFiscalLine_ID() <= 0)
			return null;

		int LBR_DI_Line_ID = new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName())
				.getLBR_DI_Line_ID();
		return LBR_DI_Line_ID > 0 ? new MLBRDILine(getCtx(), LBR_DI_Line_ID, get_TrxName()) : null;
	}

	/**
	 * 	Troca, nas linhas de imposto da transação, os valores calculados pelas fórmulas pelos da
	 * 	declaração de importação, e calcula o ICMS sobre a soma deles ({@link ICMSImportacao}). O
	 * 	IBS e a CBS são tratados no {@link #calculateIBSCBS}.
	 * 	<p>
	 * 	O II e o IPI somam ao total da nota. PIS, COFINS e ICMS não: o vNF só aceita vProd, vFrete,
	 * 	vSeg, vOutro, vII e vIPI (rejeição 610), e eles não vão no vOutro.
	 */
	private void applyDITaxes(MLBRDILine diLine) {
		MLBRTaxLine icms = null;

		for (MLBRTaxLine tl : new MLBRTax(getCtx(), getLBR_Tax_ID(), get_TrxName()).getLines()) {
			String taxName = tl.getLBR_TaxName().getName().trim();
			if ("ICMSPROD".equalsIgnoreCase(taxName)) {
				icms = tl;
				continue;
			}

			String taxType = MLBRDILineTax.getTaxTypeOfTaxName(taxName);
			if (taxType == null || MLBRDILineTax.isIBSCBS(taxType))
				continue;

			MLBRDILineTax diTax = diLine.getTax(taxType);
			tl.setIsTaxIncluded(!MLBRDILineTax.LBR_DI_TAXTYPE_ImpostoDeImportaçãoII.equals(taxType)
					&& !MLBRDILineTax.LBR_DI_TAXTYPE_IPI.equals(taxType));
			tl.setLBR_TaxRate(diTax != null ? diTax.getLBR_TaxRate() : Env.ZERO);
			tl.setLBR_TaxBaseAmt(diTax != null ? diTax.getLBR_TaxBaseAmt() : Env.ZERO);
			tl.setLBR_TaxAmt(diTax != null ? diTax.getTaxAmt() : Env.ZERO);
			tl.saveEx();
		}

		if (icms == null)
			return;

		BigDecimal sum = diLine.getICMSBaseSum();
		if (m_icmsBaseIBSCBS != null)
			sum = sum.add(m_icmsBaseIBSCBS);

		BigDecimal base = ICMSImportacao.calcularBase(sum, icms.getLBR_TaxRate(), icms.getLBR_TaxBase());
		icms.setIsTaxIncluded(true);
		icms.setLBR_TaxBaseAmt(base);
		icms.setLBR_TaxAmt(ICMSImportacao.calcularValor(base, icms.getLBR_TaxRate()));
		icms.saveEx();
	}

	/**
	 * 	Descrição do produto no documento fiscal: o nome do produto ou, com a SysConfig
	 * 	LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED, o da categoria dele.
	 * 	@param product produto
	 * 	@param po linha do documento
	 * 	@return descrição
	 */
	protected static String getFiscalProductName(MProduct product, PO po) {
		if (MSysConfig.getBooleanValue("LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED", false, po.getAD_Client_ID(), po.getAD_Org_ID()))
			return product.getM_Product_Category().getName();
		
		return product.getName();
	}
	
	/**
	 * 	Ajusta os parâmetros do cálculo dos impostos da linha ({@link MLBRTax#calculate}) ao passe
	 * 	atual do {@link #calculateChildren}. Com o IBS/CBS/IS extraído do preço, o valor da linha,
	 * 	o frete, o seguro e as outras despesas saem sem ele. Com o IBS e a CBS na base do ICMS,
	 * 	informa o valor a somar ({@link MLBRTax#IBSCBS}). Fora do {@link #calculateChildren}, não
	 * 	muda nada.
	 * 	@param params parâmetros já preenchidos com os valores da linha
	 */
	public void setIBSCBSParams(Map<String, BigDecimal> params) {
		if (m_ibscbsExtracted != null) {
			TotalIBSCBS.Liquido net = getNetAmounts(m_ibscbsExtracted);
			params.put(MLBRTax.AMT, signed(params.get(MLBRTax.AMT), net.getvProd().subtract(net.getvDesc())));
			params.put(MLBRTax.FREIGHT, signed(params.get(MLBRTax.FREIGHT), net.getvFrete()));
			params.put(MLBRTax.INSURANCE, signed(params.get(MLBRTax.INSURANCE), net.getvSeg()));
			params.put(MLBRTax.OTHERCHARGES, signed(params.get(MLBRTax.OTHERCHARGES), net.getvOutro()));
		}
		if (m_icmsBaseIBSCBS != null)
			params.put(MLBRTax.IBSCBS, signed(params.get(MLBRTax.AMT), m_icmsBaseIBSCBS));
	}

	/**
	 * 	@return o valor com o sinal da referência (negativo no estorno)
	 */
	private static BigDecimal signed(BigDecimal reference, BigDecimal value) {
		return reference != null && reference.signum() < 0 ? value.negate() : value;
	}

	/**
	 * 	Calcula os impostos da linha e cria os filhos: calcula as linhas de imposto da transação,
	 * 	soma por imposto ({@link #processTax}) e cria os filhos ({@link #createChildren}).
	 * 	<p>
	 * 	A partir de 2027, no regime regular, o IBS/CBS/IS e os demais impostos podem depender
	 * 	uns dos outros. Extraído do preço (lista de preços com imposto), o IBS/CBS/IS reduz o
	 * 	valor sobre o qual os demais são calculados, e o ICMS sai da base do IBS/CBS. Com a
	 * 	SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS, o IBS e a CBS compõem a base do ICMS. Nesses
	 * 	casos o cálculo se repete, partindo do IBS/CBS/IS do passe anterior, até ele não mudar.
	 * 	Nos demais, é um passe só, como antes.
	 *
	 * 	@param calculateTaxes cálculo das linhas de imposto da transação (MLBRTax.calculate) com os
	 * 		valores da linha, que chama {@link #setIBSCBSParams} nos parâmetros
	 * 	@param C_Tax_ID imposto da linha
	 * 	@param product produto
	 * 	@param C_BPartner_ID parceiro
	 * 	@param C_BPartnerLocationTo_ID endereço do parceiro
	 * 	@param LBR_TransactionType tipo de transação
	 * 	@param dateDoc data do documento
	 */
	public void calculateChildren(Runnable calculateTaxes, int C_Tax_ID, MProduct product, int C_BPartner_ID,
			int C_BPartnerLocationTo_ID, String LBR_TransactionType, Timestamp dateDoc) {
		TotalIBSCBS.Modo mode = getIBSCBSTotalMode();
		boolean extracted = mode == TotalIBSCBS.Modo.EXTRAIDO;
		boolean icmsBase = isICMSBaseWithIBSCBS(mode);
		List<String> passes = new ArrayList<String>();

		m_totalMode = mode;
		m_ibscbsExtracted = null;
		m_icmsBaseIBSCBS = null;
		try {
			for (int pass = 1; ; pass++) {
				deleteChildren();
				Map<Integer, Object[]> taxes = new HashMap<Integer, Object[]>();
				calculateTaxes.run();
				MLBRTax tax = new MLBRTax(getCtx(), getLBR_Tax_ID(), get_TrxName());
				processTax(taxes, tax, C_Tax_ID);
				createChildren(taxes, tax, C_Tax_ID, product, C_BPartner_ID, C_BPartnerLocationTo_ID,
						LBR_TransactionType, dateDoc);

				if (!extracted && !icmsBase)
					return;

				BigDecimal ibscbs = getIBSCBSAmt().abs();
				BigDecimal total = ibscbs.add(getISAmt().abs());
				boolean converged = pass > 1
						&& (!extracted || total.compareTo(m_ibscbsExtracted) == 0)
						&& (!icmsBase || ibscbs.compareTo(m_icmsBaseIBSCBS) == 0);
				if (converged)
					return;

				// O arredondamento pode alternar entre dois valores: fica o último passe
				String key = total + "/" + ibscbs;
				if (passes.contains(key) || pass >= MAX_PASSES) {
					log.fine("IBS/CBS/IS da linha sem convergência em " + pass + " passes: " + passes);
					return;
				}
				passes.add(key);

				// No primeiro passe, calculado sobre o preço cheio, estima o valor extraído
				BigDecimal factor = Env.ONE;
				if (extracted && pass == 1 && total.signum() != 0) {
					BigDecimal estimate = TotalIBSCBS.estimarExtraido(getNetAmounts(Env.ZERO).getTotal(), total);
					factor = estimate.divide(total, 17, RoundingMode.HALF_UP);
				}
				m_ibscbsExtracted = extracted ? total.multiply(factor).setScale(2, RoundingMode.HALF_UP) : null;
				m_icmsBaseIBSCBS = icmsBase ? ibscbs.multiply(factor).setScale(2, RoundingMode.HALF_UP) : null;
			}
		} finally {
			m_totalMode = null;
			m_ibscbsExtracted = null;
			m_icmsBaseIBSCBS = null;
		}
	}

	/**
	 * 	Os detalhes copiados de outro documento ({@link #copyFrom}) são calculados de novo, em vez
	 * 	de copiar os filhos, quando o IBS/CBS é de outro período e, neste, o cálculo da linha se repete
	 * 	({@link #isIBSCBSIterative()}): o ICMS e os demais impostos mudam junto com o IBS/CBS.
	 * 	@param detailsFrom detalhes de onde a linha foi copiada
	 * 	@return true se a linha deve ser calculada de novo
	 */
	public boolean isRecalculatedOnCopy(MLBRDocLineDetails detailsFrom) {
		return isIBSCBSOfAnotherPeriod(detailsFrom) && isIBSCBSIterative();
	}

	/**
	 * 	Create all children (taxes) of Doc Line Details
	 */
	public void createChildren(Map<Integer, Object[]> taxes, MLBRTax tax,
			int C_Tax_ID, MProduct product, int C_BPartner_ID,
			int C_BPartnerLocationTo_ID, String LBR_TransactionType,
			Timestamp dateDoc) {
		
		// IBS/CBS calculado pelo motor depois dos demais impostos, pois a base desconta ICMS, PIS, COFINS...
		boolean ibscbsEngine = IBSCBSDocLineCalculator.isApplicable(this);
		Map<MLBRTaxLine, Integer> ibscbsLines = new LinkedHashMap<MLBRTaxLine, Integer>();
		List<MLBRTaxLine> withholdings = new ArrayList<MLBRTaxLine>();
		
		for (MLBRTaxLine tl : tax.getLines()) {
			//if (tl.getLBR_TaxAmt() == null || tl.getLBR_TaxAmt().compareTo(Env.ZERO) == 0 || !tl.isLBR_PostTax())
			if (!tl.isLBR_PostTax())
				continue;
			
			Integer key = tl.getChild_Tax_ID(C_Tax_ID);
			
			if (key <= 0)
				continue;
			else if (taxes.containsKey(key)) {
				// Retenção não é o tributo próprio do grupo (PIS retido não é o PIS da operação):
				// é gravada depois dos demais, sem sobrescrever o tributo próprio
				if (MLBRTaxName.isWithholding(getCtx(), tl.getLBR_TaxName_ID())) {
					withholdings.add(tl);
					continue;
				}
				
				MTax taxChild = new MTax(getCtx(), key, get_TrxName());
				I_W_C_Tax taxChildW = POWrapper.create(taxChild, I_W_C_Tax.class);
				
				// Try to get Tax Status through Name field
				X_LBR_TaxStatus taxStatus = new X_LBR_TaxStatus(getCtx(), tl.getLBR_TaxStatus_ID(), get_TrxName());

				// Some taxes requires Tax Status
				if ((taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME)) &&					
						(taxStatus.getName() == null || taxStatus.getName().isEmpty())) {
					log.warning("Couldn't find a valid Tax Status for " + tl + ". An entry won't be created.");
					continue;
				}
				
				// Try to get Tax Base Type through Name field
				X_LBR_TaxBaseType taxBaseType = new X_LBR_TaxBaseType(getCtx(), tl.getLBR_TaxBaseType_ID(), get_TrxName());
				Integer taxBaseTypeCode = null;
				
				try {
					taxBaseTypeCode = new Integer(taxBaseType.getValue());
				} catch (Exception e) {
					log.fine("Couldn't get Tax Base Type for " + tl);
				}
				
				if (taxBaseTypeCode == null ||
						(taxBaseTypeCode != null && !(taxBaseTypeCode == MLBRTax.TYPE_RATE_OR_IVA ||
							taxBaseTypeCode == MLBRTax.TYPE_TARIFF ||
							taxBaseTypeCode == MLBRTax.TYPE_LIST_MAX ||
							taxBaseTypeCode == MLBRTax.TYPE_AMOUNT ||
							taxBaseTypeCode == MLBRTax.TYPE_LIST_POSITIVE ||
							taxBaseTypeCode == MLBRTax.TYPE_LIST_NEUTRAL ||
							taxBaseTypeCode == MLBRTax.TYPE_LIST_NEGATIVE))) {
					taxBaseTypeCode = MLBRTax.TYPE_RATE_OR_IVA;
					log.info("A default Tax Base Type will be used for " + tl);
				}
				
				// ICMS or ICMS-ST
				if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME)) {
					
					createICMS(taxStatus.getName(), taxBaseTypeCode, tl, product, taxChildW, 
							C_BPartner_ID, C_BPartnerLocationTo_ID, LBR_TransactionType, dateDoc);
				} 
				// IPI
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME)) {
					createIPI(taxStatus.getName(), tl);
				}
				// PIS
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME)) {
					createPIS(taxStatus.getName(), tl);
				}
				// COFINS
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME)) {
					createCOFINS(taxStatus.getName(), tl);
				}
				// Import Tax
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME)) {
					createImportTax(tl);
				}
				// ISSQN
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME)) {
					createISSQN(tl, product);
				}
				// OTHERS
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IR_NAME)) {
					createOTHER(tl, taxChildW.getLBR_TaxGroup_ID());
				}
				// IBS/CBS
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME) ||
						taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME)) {					
					
					if (ibscbsEngine)
						ibscbsLines.put(tl, taxChildW.getLBR_TaxGroup_ID());
					else
						createIBSCBS(tl);
				} 
				// IS
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME)) {					
					createIS(tl);
				} 
			}
		}

		if (!ibscbsLines.isEmpty())
			calculateIBSCBS(ibscbsLines, product, dateDoc);

		if (!withholdings.isEmpty())
			createWithholdings(withholdings);
	}

	/**
	 * 	Recalcula só o IBS/CBS da linha com o motor, a partir dos valores gravados nos detalhes
	 * 	e dos demais impostos já calculados. ICMS, IPI, PIS, COFINS e os outros filhos não mudam.
	 * 	<p>
	 * 	A base unificada do IBS/CBS soma frete, seguro e outras despesas e desconta o desconto,
	 * 	o ICMS e, até 28/02/2027, o PIS e a COFINS. Chame este método depois de alterar um desses valores
	 * 	sem recalcular a linha inteira, como um processo que troca a CST do ICMS ou zera o PIS.
	 * 	Frete, seguro e outras despesas gravados nos detalhes já disparam o recálculo sozinhos.
	 * 	<p>
	 * 	A natureza do IBS/CBS (somado ao preço ou não) segue a data do documento. A partir de
	 * 	2027, com o IBS/CBS/IS extraído do preço ou na base do ICMS ({@link #isIBSCBSIterative()}),
	 * 	o ICMS também depende dele e não é recalculado aqui: os detalhes calculam a linha inteira
	 * 	de novo quando frete, seguro ou outras despesas mudam.
	 * 	<p>
	 * 	Não atualiza os impostos do cabeçalho do documento. No pedido e na fatura eles são
	 * 	recalculados ao preparar; na Nota Fiscal, use o NFeLineUtil.updateHeaderTax.
	 *
	 * 	@return true se a linha tem IBS/CBS calculado pelo motor e ele foi recalculado
	 */
	public boolean recalculateIBSCBS() {
		if (getLBR_Tax_ID() <= 0 || !IBSCBSDocLineCalculator.isApplicable(this))
			return false;

		int C_Tax_ID = getSourceC_Tax_ID();
		if (C_Tax_ID <= 0)
			return false;

		Map<MLBRTaxLine, Integer> ibscbsLines = getIBSCBSLines(new MLBRTax(getCtx(), getLBR_Tax_ID(), get_TrxName()),
				C_Tax_ID);
		if (ibscbsLines.isEmpty())
			return false;

		MProduct product = getProduct();
		Timestamp dateDoc = getDocumentDate();
		TotalIBSCBS.Modo mode = getIBSCBSTotalMode();
		List<BigDecimal> passes = new ArrayList<BigDecimal>();

		m_totalMode = mode;
		try {
			// Extraído do preço, o IBS/CBS/IS sai da própria base: repete até fechar, como no
			// calculateChildren, mas só o IBS/CBS
			for (int pass = 1; ; pass++) {
				calculateIBSCBS(ibscbsLines, product, dateDoc);
				if (mode != TotalIBSCBS.Modo.EXTRAIDO)
					break;

				BigDecimal total = getIBSCBSAmt().abs().add(getISAmt().abs());
				if ((pass > 1 && total.compareTo(m_ibscbsExtracted) == 0) || passes.contains(total) || pass >= MAX_PASSES)
					break;
				passes.add(total);
				m_ibscbsExtracted = pass == 1 ? TotalIBSCBS.estimarExtraido(getNetAmounts(Env.ZERO).getTotal(), total) : total;
			}
		} finally {
			m_totalMode = null;
			m_ibscbsExtracted = null;
		}
		return true;
	}

	/**
	 * 	Linhas de CBS, IBS da UF e IBS do município da transação de impostos, com o grupo do
	 * 	tributo, pelo mesmo critério do {@link #createChildren}.
	 */
	private Map<MLBRTaxLine, Integer> getIBSCBSLines(MLBRTax tax, int C_Tax_ID) {
		Map<MLBRTaxLine, Integer> ibscbsLines = new LinkedHashMap<MLBRTaxLine, Integer>();

		for (MLBRTaxLine tl : tax.getLines()) {
			if (!tl.isLBR_PostTax())
				continue;

			int key = tl.getChild_Tax_ID(C_Tax_ID);
			if (key <= 0)
				continue;

			int LBR_TaxGroup_ID = POWrapper.create(new MTax(getCtx(), key, get_TrxName()), I_W_C_Tax.class)
					.getLBR_TaxGroup_ID();
			if (LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME)
					|| LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME)
					|| LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME))
				ibscbsLines.put(tl, LBR_TaxGroup_ID);
		}

		return ibscbsLines;
	}

	/**
	 * 	Imposto (C_Tax) da linha do documento destes detalhes
	 */
	private int getSourceC_Tax_ID() {
		if (getC_OrderLine_ID() > 0)
			return new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).getC_Tax_ID();
		else if (getC_InvoiceLine_ID() > 0)
			return new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).getC_Tax_ID();
		else if (getM_RMALine_ID() > 0)
			return new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName()).getC_Tax_ID();
		else if (getLBR_NotaFiscalLine_ID() > 0)
			return new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getC_Tax_ID();
		else if (getLBR_NFS_ID() > 0)
			return DB.getSQLValueEx(get_TrxName(), "SELECT C_Tax_ID FROM LBR_NFS WHERE LBR_NFS_ID=?", getLBR_NFS_ID());

		return 0;
	}

	/**
	 * 	Tributos retidos na linha: as linhas de imposto de retenção ({@link MLBRTaxName#isWithholding()})
	 * 	com valor, marcadas para lançar e com imposto filho no imposto (C_Tax) da linha. Sem o
	 * 	imposto filho a retenção não tem conta para ser lançada, e não é considerada.
	 * 	<p>
	 * 	As linhas de imposto são a fonte da retenção: PIS e COFINS retidos não têm registro filho
	 * 	próprio, e o PIS, a COFINS e o ISS dos filhos são os tributos próprios da operação.
	 * 	@return linhas de imposto de retenção, com valor negativo na operação normal
	 */
	public List<MLBRTaxLine> getWithholdings() {
		List<MLBRTaxLine> list = new ArrayList<MLBRTaxLine>();
		if (getLBR_Tax_ID() <= 0)
			return list;

		int C_Tax_ID = getSourceC_Tax_ID();
		if (C_Tax_ID <= 0)
			return list;

		for (MLBRTaxLine tl : new MLBRTax(getCtx(), getLBR_Tax_ID(), get_TrxName()).getLines()) {
			if (!tl.isLBR_PostTax() || tl.getLBR_TaxAmt() == null || tl.getLBR_TaxAmt().signum() == 0)
				continue;
			if (!MLBRTaxName.isWithholding(getCtx(), tl.getLBR_TaxName_ID()))
				continue;
			if (tl.getChild_Tax_ID(C_Tax_ID) <= 0)
				continue;
			list.add(tl);
		}
		return list;
	}

	/**
	 * 	Soma das retenções da linha ({@link #getWithholdings()}), negativa na operação normal.
	 * 	Deduz do total do documento financeiro (pedido, fatura, autorização de devolução), que é
	 * 	o valor a pagar ou a receber. O valor da Nota Fiscal (vNF) e da NFS-e é o bruto, sem
	 * 	essa dedução.
	 */
	public BigDecimal getWithholdingAmt() {
		BigDecimal amt = Env.ZERO;
		for (MLBRTaxLine tl : getWithholdings())
			amt = amt.add(tl.getLBR_TaxAmt());
		return amt;
	}

	/**
	 * 	Grava as retenções nos registros filhos, para consulta e para o XML: IR, INSS e CSLL no
	 * 	registro de outros tributos, e o ISS retido no registro do ISS próprio. PIS e COFINS
	 * 	retidos ficam só nas linhas de imposto.
	 */
	private void createWithholdings(List<MLBRTaxLine> withholdings) {
		MLBRDocLineOTHER other = null;
		for (MLBRTaxLine tl : withholdings) {
			MLBRTaxName taxName = MLBRTaxName.get(getCtx(), tl.getLBR_TaxName_ID());
			String type = taxName != null ? taxName.getWithholdingType() : null;
			if (MLBRTaxName.WITHHOLDING_IR.equals(type) || MLBRTaxName.WITHHOLDING_INSS.equals(type)
					|| MLBRTaxName.WITHHOLDING_CSLL.equals(type)) {
				if (other == null) {
					MLBRDocLineOTHER[] others = MLBRDocLineOTHER.getOfDetails(this);
					other = others.length > 0 ? others[0] : new MLBRDocLineOTHER(getCtx(), 0, get_TrxName());
					other.setAD_Org_ID(getAD_Org_ID());
					other.setLBR_DocLine_Details_ID(get_ID());
				}
				if (MLBRTaxName.WITHHOLDING_IR.equals(type)) {
					other.setLBR_IR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
					other.setLBR_IR_TaxRate(tl.getLBR_TaxRate());
					other.setLBR_IR_TaxAmt(tl.getLBR_TaxAmt());
					other.setLBR_IR_IsTaxIncluded(false);
				} else if (MLBRTaxName.WITHHOLDING_INSS.equals(type)) {
					other.setLBR_INSS_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
					other.setLBR_INSS_TaxRate(tl.getLBR_TaxRate());
					other.setLBR_INSS_TaxAmt(tl.getLBR_TaxAmt());
					other.setLBR_INSS_IsTaxIncluded(false);
				} else {
					other.setLBR_CSLL_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
					other.setLBR_CSLL_TaxRate(tl.getLBR_TaxRate());
					other.setLBR_CSLL_TaxAmt(tl.getLBR_TaxAmt());
					other.setLBR_CSLL_IsTaxIncluded(false);
				}
			} else if (MLBRTaxName.WITHHOLDING_ISS.equals(type)) {
				MLBRDocLineISSQN[] issqns = MLBRDocLineISSQN.getOfDetails(this);
				if (issqns.length > 0) {
					MLBRDocLineISSQN issqn = issqns[0];
					issqn.setLBR_HasWithHold(true);
					issqn.setLBR_ISS_WithholdingAmt(tl.getLBR_TaxAmt().negate());
					issqn.saveEx();
				}
			}
		}
		if (other != null)
			other.saveEx();
	}

	/**
	 * 	Calcula o IBS/CBS da linha com o motor nativo (IBSCBSCalculator), grava o resultado
	 * 	nas linhas de imposto do documento e cria o filho de IBS/CBS.
	 *
	 * 	@param ibscbsLines linhas de imposto de CBS, IBS da UF e IBS do município, com o grupo
	 * 	@param product produto da linha
	 * 	@param dateDoc data do fato gerador
	 */
	private void calculateIBSCBS(Map<MLBRTaxLine, Integer> ibscbsLines, MProduct product, Timestamp dateDoc) {
		// Base com os valores gravados: um evento de outro plugin pode ter alterado frete, outras
		// despesas ou desconto destes detalhes em outra instância enquanto os filhos eram criados
		MLBRDocLineDetails current = get_ID() > 0 ? new MLBRDocLineDetails(getCtx(), get_ID(), get_TrxName()) : this;
		IBSCBSDocLineCalculator calc = new IBSCBSDocLineCalculator(current, product, dateDoc);
		// Extraído do preço, o IBS/CBS/IS sai dos valores da base (passe atual do calculateChildren)
		BigDecimal base = calc.getBase(m_ibscbsExtracted != null ? current.getNetAmounts(m_ibscbsExtracted) : null);
		BigDecimal sign = BigDecimal.valueOf(calc.getSign());
		// Somado ao preço, o IBS/CBS não está incluído nele; antes de 01/03/2027 o destaque é informativo
		boolean included = getIBSCBSTotalMode() != TotalIBSCBS.Modo.POR_FORA;
		// Optante do Simples (CRT 1): sem o IBS/CBS do regime regular, só a CST e a cClassTrib
		boolean simples = isSimplesNacionalIssuer();
		// Linha de uma declaração de importação: o IBS/CBS é o que ela calculou
		MLBRDILine diLine = simples ? null : getDILine();

		for (Map.Entry<MLBRTaxLine, Integer> entry : ibscbsLines.entrySet()) {
			MLBRTaxLine tl = entry.getKey();
			MLBRDILineTax diTax = diLine != null
					? diLine.getTax(MLBRDILineTax.getTaxTypeOfTaxName(tl.getLBR_TaxName().getName())) : null;
			if (diTax != null && diTax.getLBR_CST_IBSCBS_ID() > 0 && diTax.getLBR_ClassTrib_IBSCBS_ID() > 0) {
				tl.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID, diTax.getLBR_CST_IBSCBS_ID());
				tl.set_ValueOfColumn(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID,
						diTax.getLBR_ClassTrib_IBSCBS_ID());
			}
			IBSCBSCalculator.Resultado r = simples ? null
					: calc.calculate(tl, entry.getValue(), diTax != null ? diTax.getLBR_TaxBaseAmt() : base);

			// A linha de imposto guarda a CST e a cClassTrib; alíquota, reduções e valores vêm do motor
			tl.setIsTaxIncluded(included);
			tl.setLBR_TaxRate(r != null ? r.getAliquota() : Env.ZERO);
			tl.set_ValueOfColumn("LBR_TaxRedRate", r != null ? r.getPercentualReducao() : null);
			tl.set_ValueOfColumn("LBR_TaxRedEfetRate", r != null ? r.getAliquotaEfetiva() : null);
			tl.set_ValueOfColumn("LBR_TaxDeferralRate", r != null ? r.getPercentualDiferimento() : null);
			tl.setLBR_TaxBaseAmt(r != null ? r.getBaseCalculo().multiply(sign) : Env.ZERO);
			tl.setLBR_TaxAmt(r != null ? r.getValorDevido().multiply(sign) : Env.ZERO);
			tl.saveEx();

			createIBSCBS(tl, entry.getValue(), r, sign);
			if (diTax != null && r != null)
				applyDIIBSCBS(diTax, tl);
		}

		if (simples)
			calculateSimplesNacional(current, product, dateDoc, sign);

		// Validações que não impedem o cálculo: aviso aqui, erro ao preparar ou completar a Nota Fiscal
		MLBRTaxLine first = ibscbsLines.keySet().iterator().next();
		List<String> warnings = calc.validate(first.get_ValueAsInt(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID),
				first.get_ValueAsInt(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID),
				first.getLBR_CSTReg_IBSCBS_ID(), first.getLBR_ClassTribReg_IBSCBS_ID());
		if (simples) {
			MLBRDocLineIBSCBS[] ibscbs = MLBRDocLineIBSCBS.getOfDetails(this);
			if (ibscbs.length > 0) {
				warnings = new ArrayList<String>(warnings);
				warnings.addAll(IBSCBSDocLineCalculator.validateSimplesNacional(ibscbs[0], product, dateDoc));
			}
		}
		if (!warnings.isEmpty())
			log.saveWarning("Warning", "IBS/CBS: " + String.join(" ", warnings));
	}

	/**
	 * 	Grava no filho de IBS/CBS e na linha de imposto a alíquota e o valor do tributo na declaração
	 * 	de importação. O motor já calculou sobre a base dela: o que sobra aqui é a diferença de
	 * 	arredondamento ou de alíquota. Com redução, a alíquota da declaração é a efetiva.
	 */
	private void applyDIIBSCBS(MLBRDILineTax diTax, MLBRTaxLine tl) {
		MLBRDocLineIBSCBS ibscbs = MLBRDocLineIBSCBS.getOfDetails(this)[0];
		BigDecimal rate = diTax.getLBR_TaxRate();
		BigDecimal amt = diTax.getTaxAmt();

		switch (diTax.getLBR_DI_TaxType()) {
			case MLBRDILineTax.LBR_DI_TAXTYPE_IBSEstadual:
				if (ibscbs.get_Value(MLBRDocLineIBSCBS.COLUMNNAME_LBR_IBS_UF_TaxRedEfetRate) != null)
					ibscbs.setLBR_IBS_UF_TaxRedEfetRate(rate);
				else
					ibscbs.setLBR_IBS_UF_TaxRate(rate);
				ibscbs.setLBR_IBS_UF_TaxAmt(amt);
				break;
			case MLBRDILineTax.LBR_DI_TAXTYPE_IBSMunicipal:
				if (ibscbs.get_Value(MLBRDocLineIBSCBS.COLUMNNAME_LBR_IBS_Mun_TaxRedEfetRate) != null)
					ibscbs.setLBR_IBS_Mun_TaxRedEfetRate(rate);
				else
					ibscbs.setLBR_IBS_Mun_TaxRate(rate);
				ibscbs.setLBR_IBS_Mun_TaxAmt(amt);
				break;
			default:
				if (ibscbs.get_Value(MLBRDocLineIBSCBS.COLUMNNAME_LBR_CBS_TaxRedEfetRate) != null)
					ibscbs.setLBR_CBS_TaxRedEfetRate(rate);
				else
					ibscbs.setLBR_CBS_TaxRate(rate);
				ibscbs.setLBR_CBS_TaxAmt(amt);
				break;
		}
		ibscbs.saveEx();

		tl.setLBR_TaxAmt(amt);
		tl.saveEx();
	}

	/**
	 * 	Grava no filho de IBS/CBS o código de atividade e o IBS/CBS do optante do Simples Nacional
	 * 	(gTribSN, NT 2026.005), com a alíquota efetiva do PGDAS-D da organização vigente na data
	 * 	({@link MLBRSNRate}). Sem código de atividade, sem alíquota ou com cClassTrib que não é
	 * 	receita tributada, os valores ficam vazios e {@link IBSCBSDocLineCalculator#validateSimplesNacional}
	 * 	diz o que falta.
	 *
	 * 	@param current detalhes com os valores gravados (base do cálculo)
	 * 	@param product produto da linha
	 * 	@param dateDoc data do documento
	 * 	@param sign sinal dos valores (negativo no estorno)
	 */
	private void calculateSimplesNacional(MLBRDocLineDetails current, MProduct product, Timestamp dateDoc,
			BigDecimal sign) {
		MLBRDocLineIBSCBS[] ibscbsArray = MLBRDocLineIBSCBS.getOfDetails(this);
		if (ibscbsArray.length == 0)
			return;
		MLBRDocLineIBSCBS ibscbs = ibscbsArray[0];

		String tpRBSN = ibscbs.getLBR_ClassTrib_IBSCBS_ID() > 0 ? ibscbs.getLBR_ClassTrib_IBSCBS().getLBR_tpRBSN() : null;
		String productCAtivSN = product != null ? POWrapper.create(product, I_W_M_Product.class).getLBR_cAtivSN() : null;
		if (productCAtivSN != null && productCAtivSN.isEmpty())
			productCAtivSN = null;
		String cAtivSN = SimplesNacionalIBSCBS.getCAtivSN(productCAtivSN, tpRBSN);
		BigDecimal factor = SimplesNacionalIBSCBS.getFatorDevido(tpRBSN);

		BigDecimal ibsRate = null;
		BigDecimal cbsRate = null;
		if (factor != null && factor.signum() > 0) {
			MLBRSNRate rate = MLBRSNRate.get(getCtx(), getAD_Client_ID(), getAD_Org_ID(),
					SimplesNacionalIBSCBS.getAnexo(cAtivSN), dateDoc, get_TrxName());
			if (rate != null) {
				ibsRate = (BigDecimal) rate.get_Value(MLBRSNRate.COLUMNNAME_LBR_IBSSN_TaxRate);
				cbsRate = rate.getLBR_CBSSN_TaxRate();
			}
		}

		// Receita bruta do item: vProd + vFrete + vSeg + vOutro - vDesc
		BigDecimal revenue = abs(current.getLBR_GrossAmt()).add(abs(current.getFreightAmt()))
				.add(abs(current.getInsuredAmount())).add(abs(current.getSurcharges()))
				.subtract(abs(current.getDiscountAmt()));

		ibscbs.setLBR_cAtivSN(cAtivSN);
		ibscbs.setLBR_IBSSN_TaxRate(ibsRate);
		ibscbs.setLBR_IBSSN_TaxAmt(ibsRate != null
				? SimplesNacionalIBSCBS.calcularValor(revenue, factor, ibsRate).multiply(sign) : null);
		ibscbs.setLBR_CBSSN_TaxRate(cbsRate);
		ibscbs.setLBR_CBSSN_TaxAmt(cbsRate != null
				? SimplesNacionalIBSCBS.calcularValor(revenue, factor, cbsRate).multiply(sign) : null);
		ibscbs.saveEx();
	}

	private static BigDecimal abs(BigDecimal value) {
		return value != null ? value.abs() : Env.ZERO;
	}

	/**
	 * 	Grava no filho de IBS/CBS o resultado do motor para um tributo.
	 * 	Sem resultado (CST sem o grupo de IBS/CBS), só a CST e a cClassTrib vão para o XML.
	 */
	private void createIBSCBS(MLBRTaxLine tl, int LBR_TaxGroup_ID, IBSCBSCalculator.Resultado r, BigDecimal sign) {
		MLBRDocLineIBSCBS[] ibscbsArray = MLBRDocLineIBSCBS.getOfDetails(this);
		MLBRDocLineIBSCBS ibscbs = null;

		if (ibscbsArray.length > 0)
			ibscbs = ibscbsArray[0];
		else {
			ibscbs = new MLBRDocLineIBSCBS(getCtx(), 0, get_TrxName());
			ibscbs.setLBR_DocLine_Details_ID(get_ID());
		}

		ibscbs.setAD_Org_ID(getAD_Org_ID());
		ibscbs.setLBR_CST_IBSCBS_ID(tl.get_ValueAsInt(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_CST_IBSCBS_ID));
		ibscbs.setLBR_ClassTrib_IBSCBS_ID(tl.get_ValueAsInt(I_LBR_DocLine_IBSCBS.COLUMNNAME_LBR_ClassTrib_IBSCBS_ID));
		ibscbs.setLBR_TaxBaseAmt(r != null ? r.getBaseCalculo().multiply(sign) : null);

		// Tributação regular (gTribRegular): a classificação regular acompanha a cClassTrib que a exige,
		// e os valores só existem quando ela foi informada
		boolean regular = IBSCBSDocLineCalculator.requiresRegularTaxation(ibscbs.getLBR_ClassTrib_IBSCBS());
		ibscbs.setLBR_CSTReg_IBSCBS_ID(regular ? tl.getLBR_CSTReg_IBSCBS_ID() : 0);
		ibscbs.setLBR_ClassTribReg_IBSCBS_ID(regular ? tl.getLBR_ClassTribReg_IBSCBS_ID() : 0);
		BigDecimal regRate = r != null && r.hasTributacaoRegular() ? r.getAliquotaEfetivaRegular() : null;
		BigDecimal regAmt = r != null && r.hasTributacaoRegular() ? r.getValorRegular().multiply(sign) : null;

		BigDecimal rate = r != null ? r.getAliquota() : null;
		BigDecimal deferralRate = r != null ? r.getPercentualDiferimento() : null;
		BigDecimal deferralAmt = r != null && r.getValorDiferimento() != null ? r.getValorDiferimento().multiply(sign) : null;
		BigDecimal amt = r != null ? r.getValorDevido().multiply(sign) : null;

		// gRed só nas CSTs que o exigem; pRedAliq e pAliqEfet vão juntos
		BigDecimal redRate = null;
		BigDecimal redEfetRate = null;
		X_LBR_CST_IBSCBS cst = new X_LBR_CST_IBSCBS(getCtx(), ibscbs.getLBR_CST_IBSCBS_ID(), get_TrxName());
		if (r != null && X_LBR_CST_IBSCBS.LBR_INDGIBSCBSRED_1_Required.equals(cst.getLBR_IndgIBSCBSRed())) {
			redRate = r.getPercentualReducao();
			redEfetRate = r.getAliquotaEfetiva();
		}

		if (LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME)) {
			ibscbs.setLBR_IBS_UF_TaxRate(rate);
			ibscbs.setLBR_IBS_UF_TaxDeferralRate(deferralRate);
			ibscbs.setLBR_IBS_UF_TaxDeferralAmt(deferralAmt);
			ibscbs.setLBR_IBS_UF_TaxDevAmt(null);
			ibscbs.setLBR_IBS_UF_TaxRedRate(redRate);
			ibscbs.setLBR_IBS_UF_TaxRedEfetRate(redEfetRate);
			ibscbs.setLBR_IBS_UF_TaxAmt(amt);
			ibscbs.setLBR_IBS_UF_TaxRegEfetRate(regRate);
			ibscbs.setLBR_IBS_UF_TaxRegAmt(regAmt);
			ibscbs.setLBR_IBS_UF_IsTaxIncluded(tl.isTaxIncluded());
		} else if (LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME)) {
			ibscbs.setLBR_IBS_Mun_TaxRate(rate);
			ibscbs.setLBR_IBS_Mun_TaxDeferralRate(deferralRate);
			ibscbs.setLBR_IBS_Mun_TaxDeferralAmt(deferralAmt);
			ibscbs.setLBR_IBS_Mun_TaxDevAmt(null);
			ibscbs.setLBR_IBS_Mun_TaxRedRate(redRate);
			ibscbs.setLBR_IBS_Mun_TaxRedEfetRate(redEfetRate);
			ibscbs.setLBR_IBS_Mun_TaxAmt(amt);
			ibscbs.setLBR_IBS_Mun_TaxRegEfetRate(regRate);
			ibscbs.setLBR_IBS_Mun_TaxRegAmt(regAmt);
			ibscbs.setLBR_IBS_Mun_IsTaxIncluded(tl.isTaxIncluded());
		} else if (LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME)) {
			ibscbs.setLBR_CBS_TaxRate(rate);
			ibscbs.setLBR_CBS_TaxDeferralRate(deferralRate);
			ibscbs.setLBR_CBS_TaxDeferralAmt(deferralAmt);
			ibscbs.setLBR_CBS_TaxDevAmt(null);
			ibscbs.setLBR_CBS_TaxRedRate(redRate);
			ibscbs.setLBR_CBS_TaxRedEfetRate(redEfetRate);
			ibscbs.setLBR_CBS_TaxAmt(amt);
			ibscbs.setLBR_CBS_TaxRegEfetRate(regRate);
			ibscbs.setLBR_CBS_TaxRegAmt(regAmt);
			ibscbs.setLBR_CBS_IsTaxIncluded(tl.isTaxIncluded());
		}

		ibscbs.saveEx();
	}

	private void createIBSCBS(MLBRTaxLine tl) {
		MLBRDocLineIBSCBS[] ibscbsArray = MLBRDocLineIBSCBS.getOfDetails(this);
		MLBRDocLineIBSCBS ibscbs = null;
		
		if (ibscbsArray.length > 0)
			ibscbs = ibscbsArray[0];
		else {
			ibscbs = new MLBRDocLineIBSCBS(getCtx(), 0, get_TrxName());
			ibscbs.setLBR_DocLine_Details_ID(get_ID());
		}

		ibscbs.setAD_Org_ID(getAD_Org_ID());
		ibscbs.setLBR_CST_IBSCBS_ID(tl.get_ValueAsInt("LBR_CST_IBSCBS_ID"));
		ibscbs.setLBR_ClassTrib_IBSCBS_ID(tl.get_ValueAsInt("LBR_ClassTrib_IBSCBS_ID"));
		ibscbs.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
		
		I_LBR_TaxName LBR_TaxName = tl.getLBR_TaxName();
		
		if (LBR_TaxName != null && LBR_TaxName.getName().equals(MLBRTax.TAX_GROUP_IBS_UF_NAME)) {
			ibscbs.setLBR_IBS_UF_TaxRate((BigDecimal)tl.get_Value("LBR_TaxRate"));
			ibscbs.setLBR_IBS_UF_TaxDeferralRate((BigDecimal)tl.get_Value("LBR_TaxDeferralRate"));
			ibscbs.setLBR_IBS_UF_TaxDeferralAmt((BigDecimal)tl.get_Value("LBR_TaxDeferralAmt"));
			ibscbs.setLBR_IBS_UF_TaxDevAmt((BigDecimal)tl.get_Value("LBR_TaxDevAmt"));
			ibscbs.setLBR_IBS_UF_TaxRedRate((BigDecimal)tl.get_Value("LBR_TaxRedRate"));
			ibscbs.setLBR_IBS_UF_TaxRedEfetRate((BigDecimal)tl.get_Value("LBR_TaxRedEfetRate"));
			ibscbs.setLBR_IBS_UF_TaxAmt((BigDecimal)tl.get_Value("LBR_TaxAmt"));
		} else if (LBR_TaxName != null && LBR_TaxName.getName().equals(MLBRTax.TAX_GROUP_IBS_MUN_NAME)) {
			ibscbs.setLBR_IBS_Mun_TaxRate((BigDecimal)tl.get_Value("LBR_TaxRate"));
			ibscbs.setLBR_IBS_Mun_TaxDeferralRate((BigDecimal)tl.get_Value("LBR_TaxDeferralRate"));
			ibscbs.setLBR_IBS_Mun_TaxDeferralAmt((BigDecimal)tl.get_Value("LBR_TaxDeferralAmt"));
			ibscbs.setLBR_IBS_Mun_TaxDevAmt((BigDecimal)tl.get_Value("LBR_TaxDevAmt"));
			ibscbs.setLBR_IBS_Mun_TaxRedRate((BigDecimal)tl.get_Value("LBR_TaxRedRate"));
			ibscbs.setLBR_IBS_Mun_TaxRedEfetRate((BigDecimal)tl.get_Value("LBR_TaxRedEfetRate"));
			ibscbs.setLBR_IBS_Mun_TaxAmt((BigDecimal)tl.get_Value("LBR_TaxAmt"));
		}  else if (LBR_TaxName != null && LBR_TaxName.getName().equals(MLBRTax.TAX_GROUP_CBS_NAME)) {
			ibscbs.setLBR_CBS_TaxRate((BigDecimal)tl.get_Value("LBR_TaxRate"));
			ibscbs.setLBR_CBS_TaxDeferralRate((BigDecimal)tl.get_Value("LBR_TaxDeferralRate"));
			ibscbs.setLBR_CBS_TaxDeferralAmt((BigDecimal)tl.get_Value("LBR_TaxDeferralAmt"));
			ibscbs.setLBR_CBS_TaxDevAmt((BigDecimal)tl.get_Value("LBR_TaxDevAmt"));
			ibscbs.setLBR_CBS_TaxRedRate((BigDecimal)tl.get_Value("LBR_TaxRedRate"));
			ibscbs.setLBR_CBS_TaxRedEfetRate((BigDecimal)tl.get_Value("LBR_TaxRedEfetRate"));
			ibscbs.setLBR_CBS_TaxAmt((BigDecimal)tl.get_Value("LBR_TaxAmt"));
		}
		
		ibscbs.saveEx();
	}

	/**
	 * 	Create IS (child of Doc Line Details)
	 */
	private void createIS(MLBRTaxLine tl) {
		MLBRDocLineIS[] isArray = MLBRDocLineIS.getOfDetails(this);
		MLBRDocLineIS is = null;
		
		if (isArray.length > 0)
			is = isArray[0];
		else {
			is = new MLBRDocLineIS(getCtx(), 0, get_TrxName());
			is.setLBR_DocLine_Details_ID(get_ID());
		}

		is.setAD_Org_ID(getAD_Org_ID());
		// Somado ao preço a partir de 01/03/2027, como o IBS/CBS; antes, a natureza da linha de imposto
		is.setIsTaxIncluded(tl.isTaxIncluded() && getIBSCBSTotalMode() != TotalIBSCBS.Modo.POR_FORA);
		is.setLBR_CST_IS_ID(tl.get_ValueAsInt("LBR_CST_IS_ID"));
		is.setLBR_ClassTrib_IS_ID(tl.get_ValueAsInt("LBR_ClassTrib_IS_ID"));		
		is.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
		is.setLBR_TaxRate(tl.getLBR_TaxRate());
		is.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		
		is.saveEx();
	}
	
	/**
	 * 	Create ICMS (child of Doc Line Details)
	 */
	private void createICMS(String taxStatus, Integer taxBaseTypeCode, MLBRTaxLine tl, MProduct product, 
			I_W_C_Tax taxChildW, int C_BPartner_ID, int C_BPartnerLocationTo_ID, String LBR_TransactionType, Timestamp dateDoc) {
		
		String productSource = product.get_ValueAsString("LBR_ProductSource");
		
		if (productSource != null && productSource.isEmpty())
			productSource = null;	
		
		MLBRDocLineICMS[] icmsArray = MLBRDocLineICMS.getOfDetails(this);
		MLBRDocLineICMS icms = new MLBRDocLineICMS(getCtx(), 0, get_TrxName());
		
		if (icmsArray.length > 0) {
			icms = icmsArray[0];
		} else {
			icms.setAD_Org_ID(getAD_Org_ID());
			icms.setLBR_DocLine_Details_ID(get_ID());
			icms.setLBR_ProductSource(productSource);
		}
		
		I_LBR_TaxName LBR_TaxName = tl.getLBR_TaxName();
		
		if (LBR_TaxName != null && LBR_TaxName.getName().equals("ICMSPROD")) {
			icms.setIsTaxIncluded(tl.isTaxIncluded());
		
			String icmsRegime = MSysConfig.getValue("LBR_ICMS_REGIME", "TN", getAD_Client_ID(), getAD_Org_ID());
			icms.setLBR_ICMSRegime(icmsRegime);
		
			if (icmsRegime.equals("TN"))
				icms.setLBR_ICMS_TaxStatusTN(taxStatus);
			else
				icms.setLBR_ICMS_TaxStatusSN(taxStatus);
		}
		
		// ICMS-ST don't need a Tax Status. We get it from ICMS
		if (taxStatus == null || (taxStatus != null && taxStatus.isEmpty()))
			taxStatus = icms.getLBR_ICMS_TaxStatusTN();
		
		if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME) && TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_00_TributadaIntegralmente,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_10_TributadaEComCobrancaDoICMSPorSubTributaria,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_20_ComReducaoDeBaseDeCalculo,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_51_Diferimento,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_70_ComRedDeBaseDeCalcECobrDoICMSPorSubTrib,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_90_Outras)) {

			icms.setLBR_ICMS_TaxBaseType(new Integer(taxBaseTypeCode - 100).toString());
			icms.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			icms.setLBR_TaxRate(tl.getLBR_TaxRate());
			icms.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		}
		
		if (TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_40_Isenta,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_41_Nao_Tributada,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_50_Suspensao) && tl.getLBR_TaxAmt().signum() > 0) {

			icms.setLBR_TaxAmt(tl.getLBR_TaxAmt());
			
			MBPartner bp = new MBPartner(getCtx(), C_BPartner_ID, get_TrxName());
			I_W_C_BPartner bpW = POWrapper.create(bp, I_W_C_BPartner.class);
			
			// TODO: Criar condições para preencher outros valores
			if (bpW.getLBR_Suframa() != null && !bpW.getLBR_Suframa().isEmpty())
				icms.setLBR_ICMS_TaxReliefType(MLBRDocLineICMS.LBR_ICMS_TAXRELIEFTYPE_SUFRAMA);
			else
				icms.setLBR_ICMS_TaxReliefType(MLBRDocLineICMS.LBR_ICMS_TAXRELIEFTYPE_Other);
		}
		
		// Tax Base
		if (TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_20_ComReducaoDeBaseDeCalculo,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_51_Diferimento,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_70_ComRedDeBaseDeCalcECobrDoICMSPorSubTrib,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_90_Outras,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_900_Outros)) {
				
			if (tl.getLBR_TaxBase() != null && tl.getLBR_TaxBase().signum() == 1) {
				if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME))
					icms.setLBR_TaxBase(tl.getLBR_TaxBase());
				else if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME))
					icms.setLBR_ICMSST_TaxBase(tl.getLBR_TaxBase());
			}
		}
		
		//	ICMS-ST
		if (taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME) && TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_10_TributadaEComCobrancaDoICMSPorSubTributaria,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_30_IsentaOuNao_TribEComCobrDoICMSPorSubTribut,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_70_ComRedDeBaseDeCalcECobrDoICMSPorSubTrib,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_90_Outras,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_201_TributadaComPermissaoDeCredito,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_202_TributadaSemPermissaoDeCredito,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_203_IsencaoDoICMSParaFaixaDeReceitaBruta,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_900_Outros)) {

			icms.setLBR_ICMSST_TaxBaseType(new Integer(taxBaseTypeCode - 100).toString());
			
			if (tl.getLBR_TaxBase().compareTo(Env.ZERO) != 0)
				icms.setLBR_ICMSST_TaxBase(tl.getLBR_TaxBase());
			
			BigDecimal iva = getIVAST(new MLBRTax(getCtx(), tl.getLBR_Tax_ID(), get_TrxName()));
			if (iva.compareTo(Env.ZERO) != 0)
				icms.setLBR_ICMSST_TaxAdded(iva);
			
			icms.setLBR_ICMSST_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			icms.setLBR_ICMSST_TaxRate(tl.getLBR_TaxRate());
			icms.setLBR_ICMSST_TaxAmt(tl.getLBR_TaxAmt());
		}
		
		// IVA
		//if (tl.getLBR_TaxName_ID() == 1000012) {
			// Adjust IVA-ST
		//	if (getIVARateFromTaxTransaction() != null && getIVARateFromTaxTransaction().signum() == 1)
		//		icms.setLBR_ICMSST_TaxAdded(tl.getLBR_TaxRate());
		//}

		if (TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_60_ICMSCobradoAnteriormentePorSubstituicaoTributaria,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_500_ICMSCobradoAnteriormente)) {
			
			icms.setLBR_ICMSST_TaxBAmtWhd(tl.getLBR_TaxBaseAmt());
			icms.setLBR_ICMSST_TaxAmtWhd(tl.getLBR_TaxAmt());
			icms.setLBR_ICMSST_TaxRate(tl.getLBR_TaxRate());
		}
		
		if (TextUtil.match (taxStatus,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_101_TributadaComPermissaoDeCredito,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_201_TributadaComPermissaoDeCredito,
				MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_900_Outros)) {
			
			icms.setLBR_TaxRateCredit(tl.getLBR_TaxRate());
			icms.setLBR_TaxAmtCredit(tl.getLBR_TaxAmt());
		}
		
		/*
		 * Fill CEST
		 */
		MLBRCestNCMProd m_cest = MLBRCestNCMProd.get(getCtx(), product.get_ID(), getLBR_NCM_ID(), get_TrxName());
		if (m_cest != null && m_cest.get_ID() > 0) {
			icms.set_ValueOfColumn("LBR_CEST_ID", m_cest.getLBR_CEST_ID());
		}

		/*
		 * Fill cBenef (Código de Benefício Fiscal)
		 * Reconsulta o código pela regra por UF do emitente, pelo Produto e pela Situação
		 * Tributária (CST). A resolução é centralizada em MLBRDocLineICMS.updateCBenef(), que
		 * também é executada pelo beforeSave quando o CST é alterado manualmente.
		 */
		icms.updateCBenef(this, product, dateDoc);


		/* 
		 * Calculate DIFAL
		 *  
		 * Only when: Não Contribuinte de ICMS 
		 * 				+ Venda Interestadual 
		 * 				+ Consumidor Final 
		 * 				+ Não Possuí ST 
		 * 				+ Possuí ICMS Integral
		*/  
		if (TextUtil
				.match(taxStatus,
						MLBRDocLineICMS.LBR_ICMS_TAXSTATUSTN_00_TributadaIntegralmente,
						MLBRDocLineICMS.LBR_ICMS_TAXSTATUSSN_101_TributadaComPermissaoDeCredito)
				&& MBPartner.get(getCtx(), C_BPartner_ID)
						.get_ValueAsString("LBR_TypeIE")
						.equals(I_W_C_BPartner.LBR_TYPEIE_NãoContribuinte)
				&& LBR_TransactionType != null
				&& LBR_TransactionType.equals("END")
				&& getLBR_CFOP_ID() > 0
				&& getLBR_CFOP().getValue().startsWith("6")
				&& taxChildW.getLBR_TaxGroup_ID() == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME)) {
		
			// do calc 
			calculateDIFAL(icms, C_BPartnerLocationTo_ID, dateDoc, tl);
		}
		
		icms.saveEx();
	}
	
	
	/**
	 * Calculate DIFAL - NT 2015-003
	 * 
	 * @param icms
	 * @param C_BPartnerLocationTo_ID
	 * @param dateDoc
	 */
	private void calculateDIFAL(MLBRDocLineICMS icms, int C_BPartnerLocationTo_ID, Timestamp dateDoc, MLBRTaxLine tl) {

		// local vars 
		BigDecimal taxBaseAmt = Env.ZERO;
		BigDecimal internalTaxRate = Env.ZERO;
		BigDecimal externalTaxRate = Env.ZERO;
		BigDecimal partRate = Env.ZERO;
		BigDecimal taxAmtSenderUF = Env.ZERO;
		BigDecimal taxAmtReceiverUF = Env.ZERO;
		BigDecimal fcpTaxAmt = Env.ZERO;
		BigDecimal fcpTaxRate = Env.ZERO;
		BigDecimal diffTaxRate = Env.ZERO;
		BigDecimal diffTaxAmt = Env.ZERO;
		
		// org info
		MOrgInfo orgInfo = MOrgInfo.get(getCtx(), icms.getAD_Org_ID(),
				get_TrxName());
		if (orgInfo.getC_Location_ID() <= 0
				|| orgInfo.getC_Location().getC_Region_ID() <= 0) {
			log.severe("DIFAL não pode ser calculado. Erro: UF da Organização é inválida!");
			return;
		}

		// bpartner location to
		MBPartnerLocation bpLocationTo = new MBPartnerLocation(getCtx(),
				C_BPartnerLocationTo_ID, get_TrxName());
		if (bpLocationTo.getC_Location_ID() <= 0
				|| bpLocationTo.getC_Location().getC_Region_ID() <= 0) {
			log.severe("DIFAL não pode ser calculado. Erro: UF do Parceiro de Negócios é inválida!");
			return;
		}

		// check is is the same location, if true, return
		if (bpLocationTo.getC_Location().getC_Region_ID() == orgInfo
				.getC_Location().getC_Region_ID())
			return;

		// receiver internal tax, from icmsmatrix
		MLBRICMSMatrix internalTax = MLBRICMSMatrix.get(getCtx(), icms
				.getAD_Org_ID(), bpLocationTo.getC_Location().getC_Region_ID(),
				bpLocationTo.getC_Location().getC_Region_ID(), dateDoc,
				get_TrxName());

		// check receiver internal tax
		if (internalTax == null || internalTax.getLBR_Tax_ID() <= 0) {
			log.severe("DIFAL não pode ser calculado. Erro: Nenhuma Alíquota interna definida para a UF do Destinatário!");
			return;
		}

		// icms from internal tax matrix
		MLBRTax tax = new MLBRTax(getCtx(), internalTax.getLBR_Tax_ID(), get_TrxName());
		for (MLBRTaxLine taxLine : tax.getLines()) {
			if (taxLine.getLBR_TaxName_ID() > 0
					&& taxLine.getLBR_TaxName().getName().equals("ICMSPROD")) {
				internalTaxRate = taxLine.getLBR_TaxRate();
				break;
			}
		}

		// check internal rate
		if (internalTaxRate == null || internalTaxRate.signum() == 0) {
			log.severe("DIFAL não pode ser calculado. Erro: Alíquota Interna definida para a UF do Destinatário é inválida!");
			return;
		}

		// tax base amt of icms record
		taxBaseAmt = icms.getLBR_TaxBaseAmt();
		if (taxBaseAmt == null || taxBaseAmt.signum() == 0) {
			log.severe("DIFAL não pode ser calculado. Erro: Base de cálculo do ICMS é inválida!");
			return;
		}
		// O IBS/CBS somado à base do ICMS próprio (SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS) não vai
		// para a base do DIFAL, que fica como antes
		if (m_icmsBaseIBSCBS != null)
			taxBaseAmt = taxBaseAmt.subtract(signed(taxBaseAmt, m_icmsBaseIBSCBS));

		// get transaction tax rate (external) of icms record
		externalTaxRate = icms.getLBR_TaxRate();
		if (externalTaxRate == null
				|| !(externalTaxRate.compareTo(new BigDecimal(12)) == 0
						|| externalTaxRate.compareTo(new BigDecimal(7)) == 0 || externalTaxRate
						.compareTo(new BigDecimal(4)) == 0)) {
			log.severe("DIFAL não pode ser calculado. Erro: Alíquota Externa utilizada na transação com a UF do Destinatário é inválida!");
			return;
		}
	
		// get icms share part by date
		Calendar cal = new GregorianCalendar ();
		cal.setTimeInMillis(dateDoc.getTime());
		if (cal.before (new GregorianCalendar (2017, 0, 1)))
			partRate = new BigDecimal (40);
		else if (cal.before (new GregorianCalendar (2018, 0, 1)))
			partRate = new BigDecimal (60);
		else if (cal.before (new GregorianCalendar (2019, 0, 1)))
			partRate = new BigDecimal (80);
		else
			partRate = new BigDecimal (100);
		
		// set scale for all calc vars
		fcpTaxRate = getFCP(new MLBRTax(getCtx(), tl.getLBR_Tax_ID(), get_TrxName()));
		internalTaxRate = internalTaxRate.setScale(17, RoundingMode.HALF_UP);
		externalTaxRate = externalTaxRate.setScale(17, RoundingMode.HALF_UP);
		partRate = partRate.setScale(17, RoundingMode.HALF_UP);
		taxBaseAmt = taxBaseAmt.setScale(17, RoundingMode.HALF_UP);
				
		// tax rate diff = (internal - external)/100
		diffTaxRate = (internalTaxRate.subtract(externalTaxRate)).divide(Env.ONEHUNDRED);

		// calc diff tax amt = tax base amt * diff tax rate
		diffTaxAmt = taxBaseAmt.multiply(diffTaxRate);

		// calc receiver part
		taxAmtReceiverUF = diffTaxAmt.multiply(partRate.divide(Env.ONEHUNDRED));

		// calc sender part
		taxAmtSenderUF = diffTaxAmt.subtract(taxAmtReceiverUF);
		
		// calculate FCP
		if (fcpTaxRate.signum() != 0) {
			
			// taxamt = taxamt * taxrate
			fcpTaxAmt = taxBaseAmt.multiply(fcpTaxRate.divide(Env.ONEHUNDRED));
		}
		
		// DIFAL
		icms.setLBR_DIFAL_RateICMSInterPart(partRate.setScale(2, RoundingMode.HALF_UP));
		icms.setLBR_DIFAL_TaxRateICMSUFDest(internalTaxRate.setScale(2, RoundingMode.HALF_UP));
		icms.setLBR_DIFAL_TaxAmtICMSUFDest(taxAmtReceiverUF.setScale(2, RoundingMode.HALF_UP));
		icms.setLBR_DIFAL_TaxAmtICMSUFRemet(taxAmtSenderUF.setScale(2, RoundingMode.HALF_UP));
		
		// FCP
		icms.setLBR_DIFAL_TaxBaseFCPUFDest(taxBaseAmt.setScale(2, RoundingMode.HALF_UP));	
		icms.setLBR_DIFAL_TaxRateFCPUFDest(fcpTaxRate.setScale(2, RoundingMode.HALF_UP));
		icms.setLBR_DIFAL_TaxAmtFCPUFDest(fcpTaxAmt.setScale(2, RoundingMode.HALF_UP));		
	}
	

	/**
	 * 	Create IPI (child of Doc Line Details)
	 */
	private void createIPI(String taxStatus, MLBRTaxLine tl) {
		MLBRDocLineIPI[] ipiArray = MLBRDocLineIPI.getOfDetails(this);
		MLBRDocLineIPI ipi = new MLBRDocLineIPI(getCtx(), 0, get_TrxName());
		
		if (ipiArray.length > 0)
			ipi = ipiArray[0];

		ipi.setAD_Org_ID(getAD_Org_ID());
		ipi.setLBR_DocLine_Details_ID(get_ID());
		ipi.setIsTaxIncluded(tl.isTaxIncluded());
		ipi.setLBR_IPI_TaxStatus(taxStatus);
		
		if (TextUtil.match (taxStatus,
				MLBRDocLineIPI.LBR_IPI_TAXSTATUS_00_EntradaComRecuperacaoDeCredito,
				MLBRDocLineIPI.LBR_IPI_TAXSTATUS_49_OutrasEntradas,
				MLBRDocLineIPI.LBR_IPI_TAXSTATUS_50_SaidaTributada,
				MLBRDocLineIPI.LBR_IPI_TAXSTATUS_99_OutrasSaidas)) {

			ipi.setCalculationType("PER");
			ipi.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			ipi.setLBR_TaxRate(tl.getLBR_TaxRate());
			ipi.setLBR_TaxAmt(tl.getLBR_TaxAmt());
			
			// Item tributado de uma declaração de importação, sem código específico: tributação normal
			if (ipi.getLBR_IPI_RegardingCode() <= 0 && getDILine() != null)
				ipi.setLBR_IPI_RegardingCode(IPI_REGARDINGCODE_NORMAL);
		}
		
		ipi.saveEx();
	}
	
	/**
	 * 	Create PIS (child of Doc Line Details)
	 */
	private void createPIS(String taxStatus, MLBRTaxLine tl) {
		MLBRDocLinePIS[] pisArray = MLBRDocLinePIS.getOfDetails(this);
		MLBRDocLinePIS pis = new MLBRDocLinePIS(getCtx(), 0, get_TrxName());
		
		if (pisArray.length > 0)
			pis = pisArray[0];

		pis.setAD_Org_ID(getAD_Org_ID());
		pis.setLBR_DocLine_Details_ID(get_ID());
		pis.setIsTaxIncluded(tl.isTaxIncluded());
		pis.setLBR_PIS_TaxStatus(taxStatus);
		
		if (TextUtil.match (taxStatus,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_01_OperacaoTributavelCumulativoNaoCumulativo,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_02_OperacaoTributavelAliquotaDiferenciada,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_49_OutrasOperacoesDeSaida,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_50_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_51_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_52_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_53_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_54_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_55_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_56_OperacaoComDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_60_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_61_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_62_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_63_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_64_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_65_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_66_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_67_CreditoPresumido,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_70_OperacaoDeAquisicaoSemDireitoACredito,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_71_OperacaoDeAquisicaoComIsencao,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_72_OperacaoDeAquisicaoComSuspensao,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_73_OperacaoDeAquisicaoAAliquotaZero,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_74_OperacaoDeAquisicaoSemIncidenciaDaContribuicao,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_75_OperacaoDeAquisicaoPorSubstituicaoTributaria,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_98_OutrasOperacoesDeEntrada,
				MLBRDocLinePIS.LBR_PIS_TAXSTATUS_99_OutrasOperacoes)) {
			
			pis.setCalculationType("PER");
			pis.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			pis.setLBR_TaxRate(tl.getLBR_TaxRate());
			pis.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		}
		
		pis.saveEx();
	}
	
	/**
	 * 	Create COFINS (child of Doc Line Details)
	 */
	private void createCOFINS(String taxStatus, MLBRTaxLine tl) {
		MLBRDocLineCOFINS[] cofinsArray = MLBRDocLineCOFINS.getOfDetails(this);
		MLBRDocLineCOFINS cofins = new MLBRDocLineCOFINS(getCtx(), 0, get_TrxName());
		
		if (cofinsArray.length > 0)
			cofins = cofinsArray[0];

		cofins.setAD_Org_ID(getAD_Org_ID());
		cofins.setLBR_DocLine_Details_ID(get_ID());
		cofins.setIsTaxIncluded(tl.isTaxIncluded());
		cofins.setLBR_COF_TaxStatus(taxStatus);
		
		if (TextUtil.match (taxStatus,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_01_OperacaoTributavelCumulativoNaoCumulativo,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_02_OperacaoTributavelAliquotaDiferenciada,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_49_OutrasOperacoesDeSaida,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_50_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_51_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_52_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_53_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_54_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_55_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_56_OperacaoComDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_60_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_61_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_62_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_63_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_64_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_65_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_66_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_67_CreditoPresumido,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_70_OperacaoDeAquisicaoSemDireitoACredito,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_71_OperacaoDeAquisicaoComIsencao,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_72_OperacaoDeAquisicaoComSuspensao,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_73_OperacaoDeAquisicaoAAliquotaZero,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_74_OperacaoDeAquisicaoSemIncidenciaDaContribuicao,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_75_OperacaoDeAquisicaoPorSubstituicaoTributaria,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_98_OutrasOperacoesDeEntrada,
				MLBRDocLineCOFINS.LBR_COF_TAXSTATUS_99_OutrasOperacoes)) {
			
			cofins.setCalculationType("PER");
			cofins.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			cofins.setLBR_TaxRate(tl.getLBR_TaxRate());
			cofins.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		}
		
		cofins.saveEx();
	}
	
	/**
	 * 	Create Import Tax (child of Doc Line Details)
	 */
	private void createImportTax(MLBRTaxLine tl) {
		MLBRDocLineImportTax[] iiArray = MLBRDocLineImportTax.getOfDetails(this);
		MLBRDocLineImportTax ii = new MLBRDocLineImportTax(getCtx(), 0, get_TrxName());
		
		if (iiArray.length > 0)
			ii = iiArray[0];

		ii.setAD_Org_ID(getAD_Org_ID());
		ii.setLBR_DocLine_Details_ID(get_ID());
		ii.setIsTaxIncluded(tl.isTaxIncluded());
		ii.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
		ii.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		
		// Despesas aduaneiras (vDespAdu): a taxa de utilização do Siscomex, como na declaração
		MLBRDILine diLine = getDILine();
		if (diLine != null) {
			ii.setCustomsValue(diLine.getLBR_SiscomexAmt());
			ii.setLBR_IOFAmt(Env.ZERO);
		}
		ii.saveEx();
	}	

	/**
	 * 	Create ISSQN (child of Doc Line Details)
	 */
	private void createISSQN(MLBRTaxLine tl, MProduct m_product) {

		// get existing tax
		MLBRDocLineISSQN[] issqnArray = MLBRDocLineISSQN.getOfDetails(this);
		MLBRDocLineISSQN issqn;

		// if exists, replace, else, create
		if (issqnArray.length > 0)
			issqn = issqnArray[0];
		else
			issqn = new MLBRDocLineISSQN(getCtx(), 0, get_TrxName());

		//
		issqn.setAD_Org_ID(getAD_Org_ID());
		issqn.setLBR_DocLine_Details_ID(get_ID());
		issqn.setIsTaxIncluded(tl.isTaxIncluded());
		issqn.setLBR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
		issqn.setLBR_TaxRate(tl.getLBR_TaxRate());
		issqn.setLBR_TaxAmt(tl.getLBR_TaxAmt());
		issqn.setLBR_ISS_WithholdingAmt(Env.ZERO);

		// normal transaction
		if (issqn.getLBR_TaxAmt().signum() == -1 && issqn.getLBR_TaxBaseAmt().signum() == 1) {
			issqn.setLBR_HasWithHold(true);
			issqn.setLBR_ISS_WithholdingAmt(issqn.getLBR_TaxAmt().multiply(Env.ONE.negate()));

			// reverse transaction
		} else if (issqn.getLBR_TaxAmt().signum() == 1 && issqn.getLBR_TaxBaseAmt().signum() == -1) {
			issqn.setLBR_HasWithHold(true);
			issqn.setLBR_ISS_WithholdingAmt(issqn.getLBR_TaxAmt().multiply(Env.ONE.negate()));
		}

		/*
		 * Default Value TODO: choose a better plate to put this info (into product,
		 * bpartner...)
		 */
		issqn.setLBR_ResponsavelRetencao(MLBRDocLineISSQN.LBR_RESPONSAVELRETENCAO_Tomador);
		issqn.setLBR_ISS_Chargeability(MLBRDocLineISSQN.LBR_ISS_CHARGEABILITY_Exigivel);
		issqn.setLBR_TaxIncentive(MLBRDocLineISSQN.LBR_TAXINCENTIVE_No);

		// default ZERO
		issqn.setLBR_CondDiscountAmt(Env.ZERO);
		issqn.setLBR_UncondDiscountAmt(Env.ZERO);
		issqn.setLBR_OtherWithholdingsAmt(Env.ZERO);
		issqn.setLBR_TaxBaseDeductionAmt(Env.ZERO);

		//
		if (m_product != null) {
			issqn.setLBR_ServiceCode(m_product.get_ValueAsString("LBR_ServiceCode"));
			issqn.setLBR_ServiceCodeOfCity(m_product.get_ValueAsString("LBR_ServiceCodeOfCity"));
		}

		//
		issqn.saveEx();

	}	
	
	/**
	 * Create ISSQN tax
	 * 
	 * @param tl
	 */
	private void createOTHER(MLBRTaxLine tl, int LBR_TaxGroup_ID) {

		// get existing tax
		MLBRDocLineOTHER[] otherTaxesArr = MLBRDocLineOTHER.getOfDetails(this);
		MLBRDocLineOTHER otherTax;

		// if exists, replace, else, create
		if (otherTaxesArr.length > 0)
			otherTax = otherTaxesArr[0];
		else
			otherTax = new MLBRDocLineOTHER(getCtx(), 0, get_TrxName());

		//
		otherTax.setAD_Org_ID(getAD_Org_ID());
		otherTax.setLBR_DocLine_Details_ID(get_ID());

		// IR
		if (LBR_TaxGroup_ID == MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IR_NAME)) {
			otherTax.setLBR_IR_TaxBaseAmt(tl.getLBR_TaxBaseAmt());
			otherTax.setLBR_IR_TaxRate(tl.getLBR_TaxRate());
			otherTax.setLBR_IR_TaxAmt(tl.getLBR_TaxAmt());

		}

		//
		otherTax.saveEx();
	}

	/**
	 * 	Verifica todas as linhas do imposto
	 * 
	 * 	@param taxes
	 * 	@param C_Tax_ID
	 * 	@param tax
	 */
	public void processTax (Map<Integer, Object[]> taxes,
			MLBRTax tax, int C_Tax_ID) {
		
		for (MLBRTaxLine tl : tax.getLines()) {
			BigDecimal taxAmt 		= tl.getLBR_TaxAmt();
			BigDecimal taxBaseAmt	= tl.getLBR_TaxBaseAmt();
			BigDecimal taxTotal 	= Env.ZERO;
			BigDecimal taxBaseTotal = Env.ZERO;
			
			//if (taxAmt == null 
			//		|| taxAmt.compareTo(Env.ZERO) == 0
			//		|| !tl.isLBR_PostTax())
			//	continue;
			
			if (!tl.isLBR_PostTax())
				continue;
			
			Integer key = tl.getChild_Tax_ID(C_Tax_ID);
			
			if (key <= 0)
				continue;
			
			else if (taxes.containsKey(key))
			{
				taxTotal 		= (BigDecimal) taxes.get(key)[0];	//	Amt
				taxBaseTotal 	= (BigDecimal) taxes.get(key)[1];	//	Base
				taxes.remove(key);
			}
			
			taxes.put (key, new Object[]{taxTotal.add(taxAmt), 		//	0-Amt
					taxBaseTotal.add(taxBaseAmt),					//	1-Base
					tl.isTaxIncluded()});							//	2-Tax Included
		}
	}
	
	/**
	 * 	Copy to this details the fields of another details
	 */
	public void copyFrom(MLBRDocLineDetails detailsFrom) {
		if (detailsFrom == null)
			return;
		
		int C_OrderLine_ID = getC_OrderLine_ID();
		int C_InvoiceLine_ID = getC_InvoiceLine_ID();
		int M_RMALine_ID = getM_RMALine_ID();
		int LBR_NotaFiscalLine_ID = getLBR_NotaFiscalLine_ID();
		int LBR_NFS_ID = get_ValueAsInt("LBR_NFS_ID");
		
		// Copy
		MLBRDocLineDetails.copyValues(detailsFrom, this, getAD_Client_ID(), getAD_Org_ID());
		
		// Restore some important fields
		setC_OrderLine_ID(C_OrderLine_ID);
		setC_InvoiceLine_ID(C_InvoiceLine_ID);
		setM_RMALine_ID(M_RMALine_ID);
		setLBR_NotaFiscalLine_ID(LBR_NotaFiscalLine_ID);
		set_ValueOfColumn("LBR_NFS_ID", LBR_NFS_ID < 1 ? null : LBR_NFS_ID);
		
		copyTaxTransactionFrom(detailsFrom);
		m_DetailsFrom = detailsFrom;
	}
	
	/**
	 * 	Copy to this details the Tax Transaction of another details
	 */
	public void copyTaxTransactionFrom(MLBRDocLineDetails detailsFrom) {
		if (detailsFrom == null)
			return;
		
		// Use a copy instead of original
		MLBRTax tax = new MLBRTax(getCtx(), detailsFrom.getLBR_Tax_ID(), get_TrxName());
		setLBR_Tax_ID(tax.copyTo().get_ID());
	}
	
	/**
	 * 	Copy to this details the children of another details
	 */
	public void copyChildren(MLBRDocLineDetails detailsFrom) {
		MLBRDocLineIBSCBS.copy(detailsFrom, this);
		MLBRDocLineIS.copy(detailsFrom, this);
		MLBRDocLineICMS.copy(detailsFrom, this);
		MLBRDocLineIPI.copy(detailsFrom, this);
		MLBRDocLinePIS.copy(detailsFrom, this);
		MLBRDocLineCOFINS.copy(detailsFrom, this);
		MLBRDocLineImportTax.copy(detailsFrom, this);
		MLBRDocLineISSQN.copy(detailsFrom, this);
		MLBRDocLineOTHER.copy(detailsFrom, this);
		
		if (isIBSCBSOfAnotherPeriod(detailsFrom))
			recalculateIBSCBS();
	}
	
	/**
	 * 	O IBS/CBS copiado de outro documento é de outro período e tem de ser recalculado pela
	 * 	data deste. A alíquota tem vigência e a base muda de um ano para o outro na transição: um
	 * 	pedido de um ano faturado no ano seguinte tem o IBS/CBS da data da fatura. O mesmo vale
	 * 	dentro de 2027, entre o destaque informativo e a cobrança ({@link TotalIBSCBS#INICIO}):
	 * 	um pedido de fevereiro faturado em março passa a ter o IBS/CBS no total.
	 * 	<p>
	 * 	Só na venda ou compra que segue de um pedido ou de uma fatura para uma fatura ou uma
	 * 	Nota Fiscal emitida pela organização. A devolução (RMA) segue a operação original, e a
	 * 	Nota Fiscal de terceiro guarda o IBS/CBS do XML.
	 * 	@param detailsFrom detalhes de onde o IBS/CBS foi copiado
	 * 	@return true se o IBS/CBS deve ser recalculado
	 */
	private boolean isIBSCBSOfAnotherPeriod(MLBRDocLineDetails detailsFrom) {
		if (detailsFrom == null || !IBSCBSDocLineCalculator.isApplicable(this))
			return false;
		
		if (detailsFrom.getC_OrderLine_ID() <= 0 && detailsFrom.getC_InvoiceLine_ID() <= 0)
			return false;
		
		if (getLBR_NotaFiscalLine_ID() > 0) {
			if (!new MLBRNotaFiscalLine(getCtx(), getLBR_NotaFiscalLine_ID(), get_TrxName()).getParent()
					.isLBR_IsDocIssuedByOrg())
				return false;
		} else if (getC_InvoiceLine_ID() <= 0)
			return false;
		
		Timestamp dateFrom = detailsFrom.getDocumentDate();
		Timestamp date = getDocumentDate();
		
		if (dateFrom == null || date == null)
			return false;
		
		LocalDate from = dateFrom.toLocalDateTime().toLocalDate();
		LocalDate to = date.toLocalDateTime().toLocalDate();
		return from.getYear() != to.getYear() || TotalIBSCBS.isCobrado(from) != TotalIBSCBS.isCobrado(to);
	}
	
	/**
	 * 	Get total tax amount not included on product price
	 * 	<p>
	 * 	Inclui as retenções (negativas), logo é o que a linha soma ao valor a pagar ou a
	 * 	receber. Para o valor da nota (vNF), desconte {@link #getWithholdingAmt()}.
	 */
	public BigDecimal getNotIncludedTaxAmt() {
		BigDecimal lineTaxAmt = Env.ZERO;
		
		// IBS/CBS
		MLBRDocLineIBSCBS[] ibsCbsLines = MLBRDocLineIBSCBS.getOfDetails(this);
		if (ibsCbsLines.length > 0) {
			MLBRDocLineIBSCBS ibsCbs = ibsCbsLines[0];
			
			// IBS (UF)
			if (ibsCbs.getLBR_IBS_UF_TaxAmt() != null) {
				if (!ibsCbs.isLBR_IBS_UF_IsTaxIncluded()) {
					lineTaxAmt = lineTaxAmt.add(ibsCbs.getLBR_IBS_UF_TaxAmt());
				}
			}
			
			// IBS (Mun.)
			if (ibsCbs.getLBR_IBS_Mun_TaxAmt() != null) {
				if (!ibsCbs.isLBR_IBS_Mun_IsTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(ibsCbs.getLBR_IBS_Mun_TaxAmt());
			}
			
			// CBS
			if (ibsCbs.getLBR_CBS_TaxAmt() != null) {
				if (!ibsCbs.isLBR_CBS_IsTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(ibsCbs.getLBR_CBS_TaxAmt());
			}
		}
		
		// IS
		MLBRDocLineIS[] isLines = MLBRDocLineIS.getOfDetails(this);
		if (isLines.length > 0) {
			MLBRDocLineIS is = isLines[0];
			
			if (is.getLBR_TaxAmt() != null) {
				if (!is.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(is.getLBR_TaxAmt());
			}
		}
		
		// ICMS and ICMS-ST
		MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(this);
		if (icmsLines.length > 0) {
			MLBRDocLineICMS icms = icmsLines[0];
			
			// ICMS
			if (icms.getLBR_TaxAmt() != null) {
				if (!icms.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(icms.getLBR_TaxAmt());
			}
			
			// ICMS-ST
			if (icms.getLBR_ICMSST_TaxAmt() != null) {
				if (!icms.isLBR_ICMSST_IsTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(icms.getLBR_ICMSST_TaxAmt());
			}
		}
		
		// IPI
		MLBRDocLineIPI[] ipiLines = MLBRDocLineIPI.getOfDetails(this);
		if (ipiLines.length > 0) {
			MLBRDocLineIPI ipi = ipiLines[0];
			
			if (ipi.getLBR_TaxAmt() != null) {
				if (!ipi.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(ipi.getLBR_TaxAmt());
			}
		}
		
		// PIS
		MLBRDocLinePIS[] pisLines = MLBRDocLinePIS.getOfDetails(this);
		if (pisLines.length > 0) {
			MLBRDocLinePIS pis = pisLines[0];
			
			if (pis.getLBR_TaxAmt() != null) {
				if (!pis.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(pis.getLBR_TaxAmt());
			}
		}
		
		// COFINS
		MLBRDocLineCOFINS[] cofinsLines = MLBRDocLineCOFINS.getOfDetails(this);
		if (cofinsLines.length > 0) {
			MLBRDocLineCOFINS cofins = cofinsLines[0];
			
			if (cofins.getLBR_TaxAmt() != null) {
				if (!cofins.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(cofins.getLBR_TaxAmt());
			}
		}
		
		// Import Tax
		MLBRDocLineImportTax[] importTaxLines = MLBRDocLineImportTax.getOfDetails(this);
		if (importTaxLines.length > 0) {
			MLBRDocLineImportTax importTax = importTaxLines[0];
			
			if (importTax.getLBR_TaxAmt() != null) {
				if (!importTax.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(importTax.getLBR_TaxAmt());
			}
		}
		
		// ISSQN
		MLBRDocLineISSQN[] issqnTaxLines = MLBRDocLineISSQN.getOfDetails(this);
		if (issqnTaxLines.length > 0) {
			MLBRDocLineISSQN issqnTax = issqnTaxLines[0];

			if (issqnTax.getLBR_TaxAmt() != null) {
				if (!issqnTax.isTaxIncluded())
					lineTaxAmt = lineTaxAmt.add(issqnTax.getLBR_TaxAmt());
			}
		}

		// Retenções (IR, INSS e CSLL do registro de outros tributos, PIS, COFINS e ISS retidos):
		// deduzem do valor a pagar ou a receber
		lineTaxAmt = lineTaxAmt.add(getWithholdingAmt());
		
		return lineTaxAmt;
	}
	
	protected boolean afterSave(boolean newRecord, boolean success) {
		if (newRecord == false && getLBR_Tax_ID() == 0) {
			deleteChildren();
		}
		
		return true;
	}

	/**
	 * 	Get adjusted IVA-ST based on transaction UF's 
	 * 
	 * 	@return adjusted or original iva-st
	 */
	protected BigDecimal getAdjustedIva(BigDecimal originalIVA){
		return originalIVA;
	}
	
	/**
	 * 	Create tax transaction (LBR_Tax_ID). If one exists, it is overwritten by a new one.
	 */
	public void createTaxTransaction(Object[] taxation) {
		//PO linePO = getParent();
		
		//if (linePO != null) {			
			//if (linePO.get_ValueAsInt("M_Product_ID") <= 0) {
			//	set_Value("LBR_Tax_ID", null);
			//	return;
			//}
			
			if (taxation == null) {
				set_Value("LBR_Tax_ID", null);
				return;
			}
			
			/**
			 * Content for taxation array slots:
			 * 	0 = Taxes
			 * 	1 = Legal Message
			 * 	2 = CFOP
			 * 	3 = CST
			 */
			@SuppressWarnings("unchecked")
			Map<Integer, MLBRTaxLine> taxes = (Map<Integer, MLBRTaxLine>) taxation[0];
			
			if (taxes.size() > 0)
			{
				MLBRTax tax = new MLBRTax (getCtx(), 0, get_TrxName());
				tax.setAD_Org_ID(getAD_Org_ID());
				tax.saveEx();

				for (Integer key : taxes.keySet()) {
					MLBRTaxLine tl = taxes.get(key);
					tl.setLBR_Tax_ID(tax.getLBR_Tax_ID());
					
					// Adjust IVA-ST
					//if (tl.getLBR_TaxName_ID() == 1000012)
					//	tl.setLBR_TaxRate(getAdjustedIva(tl.getLBR_TaxRate()));
					tl.saveEx();
				}
				
				// Check if it is necessary to adjust the IVA-ST 
				checkIVAST(tax);

				tax.setDescription();
				tax.saveEx();
				setLBR_Tax_ID(tax.get_ID());
			} else {
				set_Value("LBR_Tax_ID", null);
			}
			
			//if (((Integer) taxation[1]) > 0)
			//	mTab.setValue("LBR_LegalMessage_ID", ((Integer) taxation[1]));
			
			if (((Integer) taxation[2]) > 0) {
				setLBR_CFOP_ID((Integer) taxation[2]);
			} else {
				set_Value("LBR_CFOP_ID", null);
			}
			
			//if (((String) taxation[3]) != null && ((String) taxation[3]).length() > 0)
			//	mTab.setValue("lbr_TaxStatus", p.getlbr_ProductSource() + ((String) taxation[3]));
		//}

		return;
	}
	
	/**
	 * 	Check and adjust (if necessary) the IVA-ST percentage in the transaction
	 * 	@param tax MLBRTax
	 */
	private void checkIVAST(MLBRTax tax) {
		MLBRTaxLine[] lines = tax.getLines();
		
		BigDecimal aliqInterestadual = Env.ZERO;
		BigDecimal aliqInternaDestino = Env.ZERO;
		BigDecimal ivaOriginal = Env.ZERO;
		
		MLBRTaxLine ivaLine = null;
		
		// Get ICMS tax rate
		for (MLBRTaxLine line : lines) {
			if (line.getLBR_TaxName().getName().equals("ICMSPROD") ||
					line.getLBR_TaxName().getName().equals("ICMSSERV"))
				aliqInterestadual = line.getLBR_TaxRate();
			else if (line.getLBR_TaxName().getName().equals("ICMSST"))
				aliqInternaDestino = line.getLBR_TaxRate();
			else if (line.getLBR_TaxName().getName().equals("IVA")) {
				ivaOriginal = line.getLBR_TaxRate();
				ivaLine = line;
			}
		}
		
		if (ivaOriginal.compareTo(Env.ZERO) != 0) {
			ivaLine.setLBR_TaxRate(MLBRDocLineICMS.getAdjustedIva(ivaOriginal, aliqInterestadual, aliqInternaDestino));
			ivaLine.saveEx();
		}
		
		return;		
	}
	
	/**
	 * 	Get the IVA-ST percentage in a MLBRTax.	
	 * 	@param tax MLBRTax
	 *	@return IVA-ST percentage
	 */
	private BigDecimal getIVAST(MLBRTax tax) {
		BigDecimal iva = Env.ZERO;
		MLBRTaxLine[] lines = tax.getLines();
		
		// Get ICMS tax rate
		for (MLBRTaxLine line : lines) {
			if (line.getLBR_TaxName().getName().equals("IVA"))
				iva = line.getLBR_TaxRate();
		}
		
		return iva;
	}	
	
	/**
	 * 	Get FCP (fundo de combate a pobreza) Rate
	 * 	@param tax MLBRTax
	 *	@return IVA-ST percentage
	 */
	private BigDecimal getFCP(MLBRTax tax) {
		BigDecimal rate = Env.ZERO;
		MLBRTaxLine[] lines = tax.getLines();
		
		// Get FCP tax rate
		for (MLBRTaxLine line : lines) {
			if (line.getLBR_TaxName().getName().equals("FCP"))
				rate = line.getLBR_TaxRate();
		}
		
		return rate;
	}	
}