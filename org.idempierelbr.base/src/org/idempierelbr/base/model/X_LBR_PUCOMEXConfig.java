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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Model for LBR_PUCOMEXConfig
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="LBR_PUCOMEXConfig")
public class X_LBR_PUCOMEXConfig extends PO implements I_LBR_PUCOMEXConfig, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20261222L;

    /** Standard Constructor */
    public X_LBR_PUCOMEXConfig (Properties ctx, int LBR_PUCOMEXConfig_ID, String trxName)
    {
      super (ctx, LBR_PUCOMEXConfig_ID, trxName);
      /** if (LBR_PUCOMEXConfig_ID == 0)
        {
			setLBR_ClientID (null);
			setLBR_ClientSecret (null);
			setLBR_NFeEnv (null);
// 2
			setLBR_PUCOMEXConfig_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_LBR_PUCOMEXConfig (Properties ctx, int LBR_PUCOMEXConfig_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_PUCOMEXConfig_ID, trxName, virtualColumns);
      /** if (LBR_PUCOMEXConfig_ID == 0)
        {
			setLBR_ClientID (null);
			setLBR_ClientSecret (null);
			setLBR_NFeEnv (null);
// 2
			setLBR_PUCOMEXConfig_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_LBR_PUCOMEXConfig (Properties ctx, String LBR_PUCOMEXConfig_UU, String trxName)
    {
      super (ctx, LBR_PUCOMEXConfig_UU, trxName);
      /** if (LBR_PUCOMEXConfig_UU == null)
        {
			setLBR_ClientID (null);
			setLBR_ClientSecret (null);
			setLBR_NFeEnv (null);
// 2
			setLBR_PUCOMEXConfig_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_LBR_PUCOMEXConfig (Properties ctx, String LBR_PUCOMEXConfig_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_PUCOMEXConfig_UU, trxName, virtualColumns);
      /** if (LBR_PUCOMEXConfig_UU == null)
        {
			setLBR_ClientID (null);
			setLBR_ClientSecret (null);
			setLBR_NFeEnv (null);
// 2
			setLBR_PUCOMEXConfig_ID (0);
        } */
    }

    /** Load Constructor */
    public X_LBR_PUCOMEXConfig (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_LBR_PUCOMEXConfig[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Client ID.
		@param LBR_ClientID Client ID
	*/
	public void setLBR_ClientID (String LBR_ClientID)
	{
		set_Value (COLUMNNAME_LBR_ClientID, LBR_ClientID);
	}

	/** Get Client ID.
		@return Client ID	  */
	public String getLBR_ClientID()
	{
		return (String)get_Value(COLUMNNAME_LBR_ClientID);
	}

	/** Set Client Secret.
		@param LBR_ClientSecret Client Secret
	*/
	public void setLBR_ClientSecret (String LBR_ClientSecret)
	{
		set_Value (COLUMNNAME_LBR_ClientSecret, LBR_ClientSecret);
	}

	/** Get Client Secret.
		@return Client Secret	  */
	public String getLBR_ClientSecret()
	{
		return (String)get_Value(COLUMNNAME_LBR_ClientSecret);
	}

	/** Production = 1 */
	public static final String LBR_NFEENV_Production = "1";
	/** Homologation = 2 */
	public static final String LBR_NFEENV_Homologation = "2";
	/** Set Sefaz NF-e Environment.
		@param LBR_NFeEnv Sefaz NF-e Environment
	*/
	public void setLBR_NFeEnv (String LBR_NFeEnv)
	{

		set_Value (COLUMNNAME_LBR_NFeEnv, LBR_NFeEnv);
	}

	/** Get Sefaz NF-e Environment.
		@return Sefaz NF-e Environment	  */
	public String getLBR_NFeEnv()
	{
		return (String)get_Value(COLUMNNAME_LBR_NFeEnv);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLBR_NFeEnv()));
    }

	/** Set Configuração do Portal Único (PUCOMEX).
		@param LBR_PUCOMEXConfig_ID Credenciais da API do Portal Único Siscomex por organização
	*/
	public void setLBR_PUCOMEXConfig_ID (int LBR_PUCOMEXConfig_ID)
	{
		if (LBR_PUCOMEXConfig_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_PUCOMEXConfig_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_PUCOMEXConfig_ID, Integer.valueOf(LBR_PUCOMEXConfig_ID));
	}

	/** Get Configuração do Portal Único (PUCOMEX).
		@return Credenciais da API do Portal Único Siscomex por organização
	  */
	public int getLBR_PUCOMEXConfig_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_PUCOMEXConfig_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LBR_PUCOMEXConfig_UU.
		@param LBR_PUCOMEXConfig_UU LBR_PUCOMEXConfig_UU
	*/
	public void setLBR_PUCOMEXConfig_UU (String LBR_PUCOMEXConfig_UU)
	{
		set_Value (COLUMNNAME_LBR_PUCOMEXConfig_UU, LBR_PUCOMEXConfig_UU);
	}

	/** Get LBR_PUCOMEXConfig_UU.
		@return LBR_PUCOMEXConfig_UU	  */
	public String getLBR_PUCOMEXConfig_UU()
	{
		return (String)get_Value(COLUMNNAME_LBR_PUCOMEXConfig_UU);
	}
}