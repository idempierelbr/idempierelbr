package org.idempierelbr.base.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

/**
 * 		Cadastro dos Impostos Brasileiros
 * 
 * 	@author Ricardo Santana (Kenos, www.kenos.com.br)
 *	@version $Id: MLBRTaxName.java, v1.0 2011/04/20 7:50:48 PM, ralexsander Exp $
 */
public class MLBRTaxName extends X_LBR_TaxName
{
	/**
	 * 	Serial
	 */
	private static final long serialVersionUID = -3454360861235382468L;

	/**************************************************************************
	 *  Default Constructor
	 *  @param Properties ctx
	 *  @param int ID (0 create new)
	 *  @param String trx
	 */
	public MLBRTaxName (Properties ctx, int X_LBR_TaxName_ID, String trxName)
	{
		super (ctx, X_LBR_TaxName_ID, trxName);
	}	//	MLBRTaxLine

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRTaxName (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}	//	MLBRTaxLine
	
	/**
	 * 	Get the current formula for this tax
	 * 	@param trxType transaction type
	 * 	@param validFrom date
	 * 	@return formula
	 */
	public MLBRTaxFormula getFormula (String trxType, Timestamp validFrom)
	{
		MLBRTaxFormula tf = null;
		//
		StringBuffer sql = new StringBuffer("SELECT * FROM LBR_TaxFormula WHERE LBR_TaxName_ID=? AND LBR_TransactionType=?");
		if (validFrom != null)
			sql.append(" AND ValidFrom <= " + DB.TO_DATE(validFrom));
		//
		sql.append(" ORDER BY ValidFrom DESC");
		//
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			pstmt.setInt(1, getLBR_TaxName_ID());
			pstmt.setString(2, trxType);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				tf = new MLBRTaxFormula(getCtx(), rs, get_TrxName());
			}
 		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		return tf;
	}	//	getFormula
	
	/**
	 * 		Get All Tax Names from client
	 * 
	 * 	@return All Tax Names
	 */
	public static MLBRTaxName[] getTaxNames ()
	{
		List<MLBRTaxName> list = new Query (Env.getCtx(), MLBRTaxName.Table_Name, "AD_Client_ID IN (0,?)", null)
				.setParameters (new Object[]{Env.getAD_Client_ID(Env.getCtx())}).list();
		//
		MLBRTaxName[] lines = new MLBRTaxName[list.size()];
		return list.toArray(lines);
	} 	//	getTaxNames
	
	/**************************************************************************
	 * 	Before Save
	 *	@param newRecord new
	 *	@return save
	 */
	protected boolean beforeSave (boolean newRecord)
	{
		if (getName() == null)
		{
			log.saveError("FillMandatory", Msg.getElement(getCtx(), "Name"));
			return false;
		}
		//
		String taxName = getName().trim().replaceAll("[^A-Za-z]*", "");	//	Salva sempre sem espaços
		if (taxName.length() == 0)
		{
			log.saveError("FillMandatory", Msg.getElement(getCtx(), "Name"));
			return false;
		}
		//
		return super.beforeSave(newRecord);
	}	//	beforeSave
	
	/**	Tipos de retenção, conforme o grupo retTrib da NF-e e os grupos de tributos da NFS-e	*/
	public static final String WITHHOLDING_PIS		= "PIS";
	public static final String WITHHOLDING_COFINS	= "COFINS";
	public static final String WITHHOLDING_CSLL		= "CSLL";
	public static final String WITHHOLDING_IR		= "IR";
	public static final String WITHHOLDING_INSS		= "INSS";
	public static final String WITHHOLDING_ISS		= "ISS";

	/**
	 * 	Tributo retido na fonte (LBR_HasWithHold, tipo Serviço). O valor é calculado
	 * 	negativo e deduz do valor a pagar ou a receber do documento.
	 * 	<p>
	 * 	Retenção não é exclusiva de serviço: órgãos públicos retêm IR, CSLL, PIS e COFINS
	 * 	também na compra de mercadorias. O tipo Serviço só marca o tributo como retenção.
	 * 	@return true se o tributo é uma retenção
	 */
	public boolean isWithholding()
	{
		return isLBR_HasWithHold() && LBR_TAXTYPE_Service.equals(getLBR_TaxType());
	}	//	isWithholding

	/**
	 * 	Tipo da retenção, pelo nome do tributo: PISSERV, COFINSSERV, CSLL, IR, INSS e ISSRT
	 * 	do seed, ou nomes do tenant que comecem por PIS, COFINS, CSLL, INSS, ISS ou IR
	 * 	(IRRF, por exemplo).
	 * 	@return um dos WITHHOLDING_*, ou null se não é retenção ou o nome não indica o tipo
	 */
	public String getWithholdingType()
	{
		if (!isWithholding() || getName() == null)
			return null;

		String name = getName().trim().toUpperCase();
		if (name.startsWith("PIS"))
			return WITHHOLDING_PIS;
		if (name.startsWith("COFINS"))
			return WITHHOLDING_COFINS;
		if (name.startsWith("CSLL"))
			return WITHHOLDING_CSLL;
		if (name.startsWith("INSS"))
			return WITHHOLDING_INSS;
		if (name.startsWith("ISS"))
			return WITHHOLDING_ISS;
		if (name.startsWith("IR"))
			return WITHHOLDING_IR;
		return null;
	}	//	getWithholdingType

	/**
	 * 	To String
	 */
	public String toString()
	{
		return "MLBRTaxName[ID=" + getLBR_TaxName_ID() + ", Name=" + ("" + getName()).trim() + ", Type=" + getLBR_TaxType() + "]";
	}	//	toString
}	//	MLBRTaxName