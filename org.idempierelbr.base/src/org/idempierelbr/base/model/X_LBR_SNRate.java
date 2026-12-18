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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for LBR_SNRate
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="LBR_SNRate")
public class X_LBR_SNRate extends PO implements I_LBR_SNRate, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20261218L;

    /** Standard Constructor */
    public X_LBR_SNRate (Properties ctx, int LBR_SNRate_ID, String trxName)
    {
      super (ctx, LBR_SNRate_ID, trxName);
      /** if (LBR_SNRate_ID == 0)
        {
			setLBR_CBSSN_TaxRate (Env.ZERO);
			setLBR_SNAnexo (null);
// I
			setLBR_SNRate_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
			setValidTo (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_LBR_SNRate (Properties ctx, int LBR_SNRate_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_SNRate_ID, trxName, virtualColumns);
      /** if (LBR_SNRate_ID == 0)
        {
			setLBR_CBSSN_TaxRate (Env.ZERO);
			setLBR_SNAnexo (null);
// I
			setLBR_SNRate_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
			setValidTo (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_LBR_SNRate (Properties ctx, String LBR_SNRate_UU, String trxName)
    {
      super (ctx, LBR_SNRate_UU, trxName);
      /** if (LBR_SNRate_UU == null)
        {
			setLBR_CBSSN_TaxRate (Env.ZERO);
			setLBR_SNAnexo (null);
// I
			setLBR_SNRate_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
			setValidTo (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_LBR_SNRate (Properties ctx, String LBR_SNRate_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_SNRate_UU, trxName, virtualColumns);
      /** if (LBR_SNRate_UU == null)
        {
			setLBR_CBSSN_TaxRate (Env.ZERO);
			setLBR_SNAnexo (null);
// I
			setLBR_SNRate_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
			setValidTo (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Load Constructor */
    public X_LBR_SNRate (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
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
      StringBuilder sb = new StringBuilder ("X_LBR_SNRate[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Alíquota Efetiva da CBS (Simples).
		@param LBR_CBSSN_TaxRate Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.
	*/
	public void setLBR_CBSSN_TaxRate (BigDecimal LBR_CBSSN_TaxRate)
	{
		set_Value (COLUMNNAME_LBR_CBSSN_TaxRate, LBR_CBSSN_TaxRate);
	}

	/** Get Alíquota Efetiva da CBS (Simples).
		@return Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.
	  */
	public BigDecimal getLBR_CBSSN_TaxRate()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_CBSSN_TaxRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Alíquota Efetiva do IBS (Simples).
		@param LBR_IBSSN_TaxRate Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.
	*/
	public void setLBR_IBSSN_TaxRate (BigDecimal LBR_IBSSN_TaxRate)
	{
		set_Value (COLUMNNAME_LBR_IBSSN_TaxRate, LBR_IBSSN_TaxRate);
	}

	/** Get Alíquota Efetiva do IBS (Simples).
		@return Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.
	  */
	public BigDecimal getLBR_IBSSN_TaxRate()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_IBSSN_TaxRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** LBR_SNAnexo AD_Reference_ID=800139 */
	public static final int LBR_SNANEXO_AD_Reference_ID=800139;
	/** Anexo I = I */
	public static final String LBR_SNANEXO_AnexoI = "I";
	/** Anexo II = II */
	public static final String LBR_SNANEXO_AnexoII = "II";
	/** Anexo III = III */
	public static final String LBR_SNANEXO_AnexoIII = "III";
	/** Anexo IV = IV */
	public static final String LBR_SNANEXO_AnexoIV = "IV";
	/** Anexo V = V */
	public static final String LBR_SNANEXO_AnexoV = "V";
	/** Set Anexo do Simples Nacional.
		@param LBR_SNAnexo Anexo da LC 123/2006 a que se refere a alíquota efetiva.
	*/
	public void setLBR_SNAnexo (String LBR_SNAnexo)
	{

		set_Value (COLUMNNAME_LBR_SNAnexo, LBR_SNAnexo);
	}

	/** Get Anexo do Simples Nacional.
		@return Anexo da LC 123/2006 a que se refere a alíquota efetiva.
	  */
	public String getLBR_SNAnexo()
	{
		return (String)get_Value(COLUMNNAME_LBR_SNAnexo);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLBR_SNAnexo()));
    }

	/** Set Alíquota Efetiva do Simples Nacional.
		@param LBR_SNRate_ID Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.
	*/
	public void setLBR_SNRate_ID (int LBR_SNRate_ID)
	{
		if (LBR_SNRate_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_SNRate_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_SNRate_ID, Integer.valueOf(LBR_SNRate_ID));
	}

	/** Get Alíquota Efetiva do Simples Nacional.
		@return Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.
	  */
	public int getLBR_SNRate_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_SNRate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LBR_SNRate_UU.
		@param LBR_SNRate_UU LBR_SNRate_UU
	*/
	public void setLBR_SNRate_UU (String LBR_SNRate_UU)
	{
		set_Value (COLUMNNAME_LBR_SNRate_UU, LBR_SNRate_UU);
	}

	/** Get LBR_SNRate_UU.
		@return LBR_SNRate_UU	  */
	public String getLBR_SNRate_UU()
	{
		return (String)get_Value(COLUMNNAME_LBR_SNRate_UU);
	}

	/** Set Valid from.
		@param ValidFrom Valid from including this date (first day)
	*/
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom()
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
	}

	/** Set Valid to.
		@param ValidTo Valid to including this date (last day)
	*/
	public void setValidTo (Timestamp ValidTo)
	{
		set_Value (COLUMNNAME_ValidTo, ValidTo);
	}

	/** Get Valid to.
		@return Valid to including this date (last day)
	  */
	public Timestamp getValidTo()
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidTo);
	}
}