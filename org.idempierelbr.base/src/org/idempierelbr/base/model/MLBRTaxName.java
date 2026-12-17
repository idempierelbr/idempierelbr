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
import org.idempiere.cache.ImmutableIntPOCache;
import org.idempiere.cache.ImmutablePOSupport;

/**
 * 		Cadastro dos Impostos Brasileiros
 * 
 * 	@author Ricardo Santana (Kenos, www.kenos.com.br)
 *	@version $Id: MLBRTaxName.java, v1.0 2011/04/20 7:50:48 PM, ralexsander Exp $
 */
public class MLBRTaxName extends X_LBR_TaxName implements ImmutablePOSupport
{
	/**
	 * 	Serial
	 */
	private static final long serialVersionUID = -3454360861235382468L;

	/**	Cache: o tributo é consultado a cada linha de imposto no cálculo dos totais	*/
	private static ImmutableIntPOCache<Integer, MLBRTaxName> s_cache = new ImmutableIntPOCache<Integer, MLBRTaxName>(Table_Name, 20);

	/**
	 * 	Tributo do cache, imutável: só para leitura
	 * 	@param ctx context
	 * 	@param LBR_TaxName_ID tributo
	 * 	@return tributo, ou null se não existe
	 */
	public static MLBRTaxName get (Properties ctx, int LBR_TaxName_ID)
	{
		if (LBR_TaxName_ID <= 0)
			return null;
		Integer key = Integer.valueOf(LBR_TaxName_ID);
		MLBRTaxName retValue = s_cache.get(ctx, key, e -> new MLBRTaxName(ctx, e));
		if (retValue != null)
			return retValue;
		retValue = new MLBRTaxName(ctx, LBR_TaxName_ID, (String) null);
		if (retValue.get_ID() == LBR_TaxName_ID)
		{
			s_cache.put(key, retValue, e -> new MLBRTaxName(Env.getCtx(), e));
			return retValue;
		}
		return null;
	}	//	get

	/**
	 * 	@param ctx context
	 * 	@param LBR_TaxName_ID tributo
	 * 	@return true se o tributo existe e é uma retenção ({@link #isWithholding()})
	 */
	public static boolean isWithholding (Properties ctx, int LBR_TaxName_ID)
	{
		MLBRTaxName taxName = get(ctx, LBR_TaxName_ID);
		return taxName != null && taxName.isWithholding();
	}	//	isWithholding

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
	 *  Copy Constructor
	 *  @param ctx context
	 *  @param copy tributo copiado
	 */
	public MLBRTaxName (Properties ctx, MLBRTaxName copy)
	{
		this(ctx, copy, (String) null);
	}

	/**
	 *  Copy Constructor
	 *  @param ctx context
	 *  @param copy tributo copiado
	 *  @param trxName transaction
	 */
	public MLBRTaxName (Properties ctx, MLBRTaxName copy, String trxName)
	{
		this(ctx, 0, trxName);
		copyPO(copy);
	}

	@Override
	public MLBRTaxName markImmutable ()
	{
		if (is_Immutable())
			return this;
		makeImmutable();
		return this;
	}
	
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
	
	/**
	 * 	Natureza do tributo definida em lei: se ele integra o preço ("por dentro") ou é
	 * 	cobrado além do preço ("por fora", somado ao total do documento).
	 * 	<p>
	 * 	Não é configuração: vale para qualquer empresa e prevalece sobre o IsTaxIncluded
	 * 	da fórmula (LBR_TaxFormula) e da lista de preços.
	 * 	<ul>
	 * 	<li>ICMS, PIS, COFINS e ISS próprios: por dentro.</li>
	 * 	<li>IPI, ICMS-ST e II: por fora, somados ao total da nota (vNF).</li>
	 * 	<li>IBS, CBS e IS: não somam ao total do documento (vNF). Em 2026 o destaque é
	 * 	informativo. O total com os tributos por fora (vNFTot), a partir de 2027,
	 * 	ainda não é gerado pelo LBR.</li>
	 * 	<li>Retenções ({@link #isWithholding()}): têm valor negativo e não integram o preço,
	 * 	logo deduzem do total do documento, que passa a ser o valor a pagar ou a receber. O
	 * 	valor da nota (vNF) continua sendo o bruto: ver {@link MLBRDocLineDetails#getWithholdingAmt()}.</li>
	 * 	</ul>
	 * 	Ficam com a configuração (retorno null):
	 * 	<ul>
	 * 	<li>ICMS, PIS e COFINS na importação, cuja composição no total da nota varia;</li>
	 * 	<li>tributos que não são da lista acima, inclusive os cadastrados pelo tenant, e
	 * 	os indicadores de cálculo (FCP, IVA).</li>
	 * 	</ul>
	 * 	@param trxType tipo de transação (LBR_TransactionType)
	 * 	@return true se o tributo não soma ao total do documento (por dentro; IBS, CBS e IS
	 * 	até o vNFTot), false se soma (por fora), null se a lei não fixa a natureza para
	 * 	este tributo nesta operação
	 */
	public Boolean getLegalTaxIncluded(String trxType)
	{
		if (isWithholding())
			return Boolean.FALSE;
		if (isLBR_HasWithHold() || getName() == null)
			return null;

		boolean isImport = X_LBR_TaxFormula.LBR_TRANSACTIONTYPE_Import.equals(trxType);
		switch (getName().trim().toUpperCase())
		{
			case "ICMSPROD":
			case "PISPROD":
			case "COFINSPROD":
			case "ICMSSERV":
				return isImport ? null : Boolean.TRUE;
			case "ISS":
			case "IBSUF":
			case "IBSMUN":
			case "CBS":
			case "IS":
				return Boolean.TRUE;
			case "IPI":
			case "ICMSST":
			case "II":
				return Boolean.FALSE;
			default:
				return null;
		}
	}	//	getLegalTaxIncluded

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