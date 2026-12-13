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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Model for LBR_NFeContingency
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="LBR_NFeContingency")
public class X_LBR_NFeContingency extends PO implements I_LBR_NFeContingency, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20261211L;

    /** Standard Constructor */
    public X_LBR_NFeContingency (Properties ctx, int LBR_NFeContingency_ID, String trxName)
    {
      super (ctx, LBR_NFeContingency_ID, trxName);
      /** if (LBR_NFeContingency_ID == 0)
        {
			setLBR_ContingencyDate (new Timestamp( System.currentTimeMillis() ));
// @SQL=SELECT SYSDATE AS DefaultValue FROM DUAL
			setLBR_ContingencyReason (null);
			setLBR_NFeContingency_ID (0);
			setLBR_NFeModel (null);
// 55
			setLBR_NFeTpEmis (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_NFeContingency (Properties ctx, int LBR_NFeContingency_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_NFeContingency_ID, trxName, virtualColumns);
      /** if (LBR_NFeContingency_ID == 0)
        {
			setLBR_ContingencyDate (new Timestamp( System.currentTimeMillis() ));
// @SQL=SELECT SYSDATE AS DefaultValue FROM DUAL
			setLBR_ContingencyReason (null);
			setLBR_NFeContingency_ID (0);
			setLBR_NFeModel (null);
// 55
			setLBR_NFeTpEmis (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_NFeContingency (Properties ctx, String LBR_NFeContingency_UU, String trxName)
    {
      super (ctx, LBR_NFeContingency_UU, trxName);
      /** if (LBR_NFeContingency_UU == null)
        {
			setLBR_ContingencyDate (new Timestamp( System.currentTimeMillis() ));
// @SQL=SELECT SYSDATE AS DefaultValue FROM DUAL
			setLBR_ContingencyReason (null);
			setLBR_NFeContingency_ID (0);
			setLBR_NFeModel (null);
// 55
			setLBR_NFeTpEmis (null);
        } */
    }

    /** Standard Constructor */
    public X_LBR_NFeContingency (Properties ctx, String LBR_NFeContingency_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_NFeContingency_UU, trxName, virtualColumns);
      /** if (LBR_NFeContingency_UU == null)
        {
			setLBR_ContingencyDate (new Timestamp( System.currentTimeMillis() ));
// @SQL=SELECT SYSDATE AS DefaultValue FROM DUAL
			setLBR_ContingencyReason (null);
			setLBR_NFeContingency_ID (0);
			setLBR_NFeModel (null);
// 55
			setLBR_NFeTpEmis (null);
        } */
    }

    /** Load Constructor */
    public X_LBR_NFeContingency (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_LBR_NFeContingency[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Contingency Date.
		@param LBR_ContingencyDate Contingency Date
	*/
	public void setLBR_ContingencyDate (Timestamp LBR_ContingencyDate)
	{
		set_Value (COLUMNNAME_LBR_ContingencyDate, LBR_ContingencyDate);
	}

	/** Get Contingency Date.
		@return Contingency Date	  */
	public Timestamp getLBR_ContingencyDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_LBR_ContingencyDate);
	}

	/** Set Data de Saída da Contingência.
		@param LBR_ContingencyEndDate Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.
	*/
	public void setLBR_ContingencyEndDate (Timestamp LBR_ContingencyEndDate)
	{
		set_Value (COLUMNNAME_LBR_ContingencyEndDate, LBR_ContingencyEndDate);
	}

	/** Get Data de Saída da Contingência.
		@return Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.
	  */
	public Timestamp getLBR_ContingencyEndDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_LBR_ContingencyEndDate);
	}

	/** Set Contingency Reason.
		@param LBR_ContingencyReason Contingency Reason
	*/
	public void setLBR_ContingencyReason (String LBR_ContingencyReason)
	{
		set_Value (COLUMNNAME_LBR_ContingencyReason, LBR_ContingencyReason);
	}

	/** Get Contingency Reason.
		@return Contingency Reason	  */
	public String getLBR_ContingencyReason()
	{
		return (String)get_Value(COLUMNNAME_LBR_ContingencyReason);
	}

	/** Set Contingência da NF-e.
		@param LBR_NFeContingency_ID Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.
	*/
	public void setLBR_NFeContingency_ID (int LBR_NFeContingency_ID)
	{
		if (LBR_NFeContingency_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_NFeContingency_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_NFeContingency_ID, Integer.valueOf(LBR_NFeContingency_ID));
	}

	/** Get Contingência da NF-e.
		@return Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.
	  */
	public int getLBR_NFeContingency_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_NFeContingency_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LBR_NFeContingency_UU.
		@param LBR_NFeContingency_UU LBR_NFeContingency_UU
	*/
	public void setLBR_NFeContingency_UU (String LBR_NFeContingency_UU)
	{
		set_Value (COLUMNNAME_LBR_NFeContingency_UU, LBR_NFeContingency_UU);
	}

	/** Get LBR_NFeContingency_UU.
		@return LBR_NFeContingency_UU	  */
	public String getLBR_NFeContingency_UU()
	{
		return (String)get_Value(COLUMNNAME_LBR_NFeContingency_UU);
	}

	/** 55 - NF-e = 55 */
	public static final String LBR_NFEMODEL_55_NF_E = "55";
	/** 65 - NFC-e = 65 */
	public static final String LBR_NFEMODEL_65_NFC_E = "65";
	/** Set NF Model.
		@param LBR_NFeModel NF Model
	*/
	public void setLBR_NFeModel (String LBR_NFeModel)
	{

		set_Value (COLUMNNAME_LBR_NFeModel, LBR_NFeModel);
	}

	/** Get NF Model.
		@return NF Model	  */
	public String getLBR_NFeModel()
	{
		return (String)get_Value(COLUMNNAME_LBR_NFeModel);
	}

	/** Normal = 1 */
	public static final String LBR_NFETPEMIS_Normal = "1";
	/** FS-IA = 2 */
	public static final String LBR_NFETPEMIS_FS_IA = "2";
	/** SCAN = 3 */
	public static final String LBR_NFETPEMIS_SCAN = "3";
	/** DPEC = 4 */
	public static final String LBR_NFETPEMIS_DPEC = "4";
	/** FS-DA = 5 */
	public static final String LBR_NFETPEMIS_FS_DA = "5";
	/** SVC-AN = 6 */
	public static final String LBR_NFETPEMIS_SVC_AN = "6";
	/** SVC-RS = 7 */
	public static final String LBR_NFETPEMIS_SVC_RS = "7";
	/** Off-line = 9 */
	public static final String LBR_NFETPEMIS_Off_Line = "9";
	/** Set NFe Issue Type.
		@param LBR_NFeTpEmis NFe Issue Type
	*/
	public void setLBR_NFeTpEmis (String LBR_NFeTpEmis)
	{

		set_Value (COLUMNNAME_LBR_NFeTpEmis, LBR_NFeTpEmis);
	}

	/** Get NFe Issue Type.
		@return NFe Issue Type	  */
	public String getLBR_NFeTpEmis()
	{
		return (String)get_Value(COLUMNNAME_LBR_NFeTpEmis);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLBR_NFeTpEmis()));
    }
}