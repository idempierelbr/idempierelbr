/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.idempierelbr.base.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for LBR_DI_LineTax
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="LBR_DI_LineTax")
public class X_LBR_DI_LineTax extends PO implements I_LBR_DI_LineTax, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20261222L;

    /** Standard Constructor */
    public X_LBR_DI_LineTax (Properties ctx, int LBR_DI_LineTax_ID, String trxName)
    {
      super (ctx, LBR_DI_LineTax_ID, trxName);
      /** if (LBR_DI_LineTax_ID == 0)
        {
			setLBR_DI_LineTax_ID (0);
			setLBR_DI_Line_ID (0);
			setLBR_DI_TaxType (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_LineTax (Properties ctx, int LBR_DI_LineTax_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_DI_LineTax_ID, trxName, virtualColumns);
      /** if (LBR_DI_LineTax_ID == 0)
        {
			setLBR_DI_LineTax_ID (0);
			setLBR_DI_Line_ID (0);
			setLBR_DI_TaxType (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_LineTax (Properties ctx, String LBR_DI_LineTax_UU, String trxName)
    {
      super (ctx, LBR_DI_LineTax_UU, trxName);
      /** if (LBR_DI_LineTax_UU == null)
        {
			setLBR_DI_LineTax_ID (0);
			setLBR_DI_Line_ID (0);
			setLBR_DI_TaxType (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_LineTax (Properties ctx, String LBR_DI_LineTax_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_DI_LineTax_UU, trxName, virtualColumns);
      /** if (LBR_DI_LineTax_UU == null)
        {
			setLBR_DI_LineTax_ID (0);
			setLBR_DI_Line_ID (0);
			setLBR_DI_TaxType (null);
        } */
    }

    /** Load Constructor */
    public X_LBR_DI_LineTax (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 1 - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_LBR_DI_LineTax[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_CST_IBSCBS getLBR_CST_IBSCBS() throws RuntimeException
	{
		return (I_LBR_CST_IBSCBS)MTable.get(getCtx(), I_LBR_CST_IBSCBS.Table_ID)
			.getPO(getLBR_CST_IBSCBS_ID(), get_TrxName());
	}

	/** Set CST IBS / CBS.
		@param LBR_CST_IBSCBS_ID CST IBS / CBS
	*/
	public void setLBR_CST_IBSCBS_ID (int LBR_CST_IBSCBS_ID)
	{
		if (LBR_CST_IBSCBS_ID < 1)
			set_Value (COLUMNNAME_LBR_CST_IBSCBS_ID, null);
		else
			set_Value (COLUMNNAME_LBR_CST_IBSCBS_ID, Integer.valueOf(LBR_CST_IBSCBS_ID));
	}

	/** Get CST IBS / CBS.
		@return CST IBS / CBS	  */
	public int getLBR_CST_IBSCBS_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_CST_IBSCBS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_ClassTrib_IBSCBS getLBR_ClassTrib_IBSCBS() throws RuntimeException
	{
		return (I_LBR_ClassTrib_IBSCBS)MTable.get(getCtx(), I_LBR_ClassTrib_IBSCBS.Table_ID)
			.getPO(getLBR_ClassTrib_IBSCBS_ID(), get_TrxName());
	}

	/** Set ClassTrib IBS / CBS.
		@param LBR_ClassTrib_IBSCBS_ID ClassTrib IBS / CBS
	*/
	public void setLBR_ClassTrib_IBSCBS_ID (int LBR_ClassTrib_IBSCBS_ID)
	{
		if (LBR_ClassTrib_IBSCBS_ID < 1)
			set_Value (COLUMNNAME_LBR_ClassTrib_IBSCBS_ID, null);
		else
			set_Value (COLUMNNAME_LBR_ClassTrib_IBSCBS_ID, Integer.valueOf(LBR_ClassTrib_IBSCBS_ID));
	}

	/** Get ClassTrib IBS / CBS.
		@return ClassTrib IBS / CBS	  */
	public int getLBR_ClassTrib_IBSCBS_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_ClassTrib_IBSCBS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Tributo do Item da Declaração de Importação.
		@param LBR_DI_LineTax_ID Tributo calculado na declaração para o item
	*/
	public void setLBR_DI_LineTax_ID (int LBR_DI_LineTax_ID)
	{
		if (LBR_DI_LineTax_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_DI_LineTax_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_DI_LineTax_ID, Integer.valueOf(LBR_DI_LineTax_ID));
	}

	/** Get Tributo do Item da Declaração de Importação.
		@return Tributo calculado na declaração para o item
	  */
	public int getLBR_DI_LineTax_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_DI_LineTax_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LBR_DI_LineTax_UU.
		@param LBR_DI_LineTax_UU LBR_DI_LineTax_UU
	*/
	public void setLBR_DI_LineTax_UU (String LBR_DI_LineTax_UU)
	{
		set_Value (COLUMNNAME_LBR_DI_LineTax_UU, LBR_DI_LineTax_UU);
	}

	/** Get LBR_DI_LineTax_UU.
		@return LBR_DI_LineTax_UU	  */
	public String getLBR_DI_LineTax_UU()
	{
		return (String)get_Value(COLUMNNAME_LBR_DI_LineTax_UU);
	}

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_DI_Line getLBR_DI_Line() throws RuntimeException
	{
		return (I_LBR_DI_Line)MTable.get(getCtx(), I_LBR_DI_Line.Table_ID)
			.getPO(getLBR_DI_Line_ID(), get_TrxName());
	}

	/** Set Item da Declaração de Importação.
		@param LBR_DI_Line_ID Item da DUIMP ou da DI
	*/
	public void setLBR_DI_Line_ID (int LBR_DI_Line_ID)
	{
		if (LBR_DI_Line_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_DI_Line_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_DI_Line_ID, Integer.valueOf(LBR_DI_Line_ID));
	}

	/** Get Item da Declaração de Importação.
		@return Item da DUIMP ou da DI
	  */
	public int getLBR_DI_Line_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_DI_Line_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** LBR_DI_TaxType AD_Reference_ID=800141 */
	public static final int LBR_DI_TAXTYPE_AD_Reference_ID=800141;
	/** Antidumping = ANTIDUMPING */
	public static final String LBR_DI_TAXTYPE_Antidumping = "ANTIDUMPING";
	/** CBS = CBS */
	public static final String LBR_DI_TAXTYPE_CBS = "CBS";
	/** CIDE = CIDE */
	public static final String LBR_DI_TAXTYPE_CIDE = "CIDE";
	/** COFINS-Importação = COFINS */
	public static final String LBR_DI_TAXTYPE_COFINS_Importação = "COFINS";
	/** IBS Estadual = IBS_ESTADUAL */
	public static final String LBR_DI_TAXTYPE_IBSEstadual = "IBS_ESTADUAL";
	/** IBS Municipal = IBS_MUNICIPAL */
	public static final String LBR_DI_TAXTYPE_IBSMunicipal = "IBS_MUNICIPAL";
	/** Imposto de Importação (II) = II */
	public static final String LBR_DI_TAXTYPE_ImpostoDeImportaçãoII = "II";
	/** IPI = IPI */
	public static final String LBR_DI_TAXTYPE_IPI = "IPI";
	/** Medidas Compensatórias = MEDIDAS_COMPENSATORIAS */
	public static final String LBR_DI_TAXTYPE_MedidasCompensatórias = "MEDIDAS_COMPENSATORIAS";
	/** PIS-Importação = PIS */
	public static final String LBR_DI_TAXTYPE_PIS_Importação = "PIS";
	/** Salvaguarda = SALVAGUARDA */
	public static final String LBR_DI_TAXTYPE_Salvaguarda = "SALVAGUARDA";
	/** Set Tributo da Importação.
		@param LBR_DI_TaxType Tributo calculado na declaração de importação
	*/
	public void setLBR_DI_TaxType (String LBR_DI_TaxType)
	{

		set_Value (COLUMNNAME_LBR_DI_TaxType, LBR_DI_TaxType);
	}

	/** Get Tributo da Importação.
		@return Tributo calculado na declaração de importação
	  */
	public String getLBR_DI_TaxType()
	{
		return (String)get_Value(COLUMNNAME_LBR_DI_TaxType);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLBR_DI_TaxType()));
    }

	/** Set Valor Devido.
		@param LBR_DueAmt Valor devido do tributo, em reais
	*/
	public void setLBR_DueAmt (BigDecimal LBR_DueAmt)
	{
		set_Value (COLUMNNAME_LBR_DueAmt, LBR_DueAmt);
	}

	/** Get Valor Devido.
		@return Valor devido do tributo, em reais
	  */
	public BigDecimal getLBR_DueAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_DueAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Valor a Recolher.
		@param LBR_PayableAmt Valor a recolher do tributo, em reais
	*/
	public void setLBR_PayableAmt (BigDecimal LBR_PayableAmt)
	{
		set_Value (COLUMNNAME_LBR_PayableAmt, LBR_PayableAmt);
	}

	/** Get Valor a Recolher.
		@return Valor a recolher do tributo, em reais
	  */
	public BigDecimal getLBR_PayableAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_PayableAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Suspenso.
		@param LBR_SuspendedAmt Suspenso
	*/
	public void setLBR_SuspendedAmt (BigDecimal LBR_SuspendedAmt)
	{
		set_Value (COLUMNNAME_LBR_SuspendedAmt, LBR_SuspendedAmt);
	}

	/** Get Suspenso.
		@return Suspenso	  */
	public BigDecimal getLBR_SuspendedAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_SuspendedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Tax Base Amount.
		@param LBR_TaxBaseAmt Defines the Tax Base Amount
	*/
	public void setLBR_TaxBaseAmt (BigDecimal LBR_TaxBaseAmt)
	{
		set_Value (COLUMNNAME_LBR_TaxBaseAmt, LBR_TaxBaseAmt);
	}

	/** Get Tax Base Amount.
		@return Defines the Tax Base Amount
	  */
	public BigDecimal getLBR_TaxBaseAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_TaxBaseAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Tax Rate.
		@param LBR_TaxRate Indicates the Tax Rate
	*/
	public void setLBR_TaxRate (BigDecimal LBR_TaxRate)
	{
		set_Value (COLUMNNAME_LBR_TaxRate, LBR_TaxRate);
	}

	/** Get Tax Rate.
		@return Indicates the Tax Rate
	  */
	public BigDecimal getLBR_TaxRate()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_TaxRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}