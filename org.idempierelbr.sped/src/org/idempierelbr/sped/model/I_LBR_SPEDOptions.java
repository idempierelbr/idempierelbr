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
package org.idempierelbr.sped.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LBR_SPEDOptions
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_SPEDOptions 
{

    /** TableName=LBR_SPEDOptions */
    public static final String Table_Name = "LBR_SPEDOptions";

    /** AD_Table_ID=800028 */
    public static final int Table_ID = 800028;

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsDefault */
    public static final String COLUMNNAME_IsDefault = "IsDefault";

	/** Set Default.
	  * Default value
	  */
	public void setIsDefault (boolean IsDefault);

	/** Get Default.
	  * Default value
	  */
	public boolean isDefault();

    /** Column name LBR_BP_Accountant_ID */
    public static final String COLUMNNAME_LBR_BP_Accountant_ID = "LBR_BP_Accountant_ID";

	/** Set Accountant.
	  * Accountant of the Organization
	  */
	public void setLBR_BP_Accountant_ID (int LBR_BP_Accountant_ID);

	/** Get Accountant.
	  * Accountant of the Organization
	  */
	public int getLBR_BP_Accountant_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_BPartner getLBR_BP_Accountant() throws RuntimeException;

    /** Column name LBR_CRC */
    public static final String COLUMNNAME_LBR_CRC = "LBR_CRC";

	/** Set CRC.
	  * Accountant inscription number on CRC
	  */
	public void setLBR_CRC (String LBR_CRC);

	/** Get CRC.
	  * Accountant inscription number on CRC
	  */
	public String getLBR_CRC();

    /** Column name LBR_SPEDOptions_ID */
    public static final String COLUMNNAME_LBR_SPEDOptions_ID = "LBR_SPEDOptions_ID";

	/** Set SPED Options	  */
	public void setLBR_SPEDOptions_ID (int LBR_SPEDOptions_ID);

	/** Get SPED Options	  */
	public int getLBR_SPEDOptions_ID();

    /** Column name LBR_SPEDOptions_UU */
    public static final String COLUMNNAME_LBR_SPEDOptions_UU = "LBR_SPEDOptions_UU";

	/** Set LBR_SPEDOptions_UU	  */
	public void setLBR_SPEDOptions_UU (String LBR_SPEDOptions_UU);

	/** Get LBR_SPEDOptions_UU	  */
	public String getLBR_SPEDOptions_UU();

    /** Column name LBR_SPED_Activity */
    public static final String COLUMNNAME_LBR_SPED_Activity = "LBR_SPED_Activity";

	/** Set SPED Activity Indicator	  */
	public void setLBR_SPED_Activity (String LBR_SPED_Activity);

	/** Get SPED Activity Indicator	  */
	public String getLBR_SPED_Activity();

    /** Column name LBR_SPED_IndustrialClass */
    public static final String COLUMNNAME_LBR_SPED_IndustrialClass = "LBR_SPED_IndustrialClass";

	/** Set Classificação do Estabelecimento Industrial.
	  * Classificação do estabelecimento industrial ou equiparado a industrial (tabela 4.5.5 da EFD ICMS/IPI)
	  */
	public void setLBR_SPED_IndustrialClass (String LBR_SPED_IndustrialClass);

	/** Get Classificação do Estabelecimento Industrial.
	  * Classificação do estabelecimento industrial ou equiparado a industrial (tabela 4.5.5 da EFD ICMS/IPI)
	  */
	public String getLBR_SPED_IndustrialClass();

    /** Column name LBR_SPED_Profile */
    public static final String COLUMNNAME_LBR_SPED_Profile = "LBR_SPED_Profile";

	/** Set SPED Profile	  */
	public void setLBR_SPED_Profile (String LBR_SPED_Profile);

	/** Get SPED Profile	  */
	public String getLBR_SPED_Profile();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();
}
