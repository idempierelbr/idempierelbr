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
package org.idempierelbr.base.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LBR_SNRate
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_SNRate 
{

    /** TableName=LBR_SNRate */
    public static final String Table_Name = "LBR_SNRate";

    /** AD_Table_ID=800135 */
    public static final int Table_ID = 800135;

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

    /** Column name LBR_CBSSN_TaxRate */
    public static final String COLUMNNAME_LBR_CBSSN_TaxRate = "LBR_CBSSN_TaxRate";

	/** Set Alíquota Efetiva da CBS (Simples).
	  * Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.
	  */
	public void setLBR_CBSSN_TaxRate (BigDecimal LBR_CBSSN_TaxRate);

	/** Get Alíquota Efetiva da CBS (Simples).
	  * Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.
	  */
	public BigDecimal getLBR_CBSSN_TaxRate();

    /** Column name LBR_IBSSN_TaxRate */
    public static final String COLUMNNAME_LBR_IBSSN_TaxRate = "LBR_IBSSN_TaxRate";

	/** Set Alíquota Efetiva do IBS (Simples).
	  * Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.
	  */
	public void setLBR_IBSSN_TaxRate (BigDecimal LBR_IBSSN_TaxRate);

	/** Get Alíquota Efetiva do IBS (Simples).
	  * Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.
	  */
	public BigDecimal getLBR_IBSSN_TaxRate();

    /** Column name LBR_SNAnexo */
    public static final String COLUMNNAME_LBR_SNAnexo = "LBR_SNAnexo";

	/** Set Anexo do Simples Nacional.
	  * Anexo da LC 123/2006 a que se refere a alíquota efetiva.
	  */
	public void setLBR_SNAnexo (String LBR_SNAnexo);

	/** Get Anexo do Simples Nacional.
	  * Anexo da LC 123/2006 a que se refere a alíquota efetiva.
	  */
	public String getLBR_SNAnexo();

    /** Column name LBR_SNRate_ID */
    public static final String COLUMNNAME_LBR_SNRate_ID = "LBR_SNRate_ID";

	/** Set Alíquota Efetiva do Simples Nacional.
	  * Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.
	  */
	public void setLBR_SNRate_ID (int LBR_SNRate_ID);

	/** Get Alíquota Efetiva do Simples Nacional.
	  * Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.
	  */
	public int getLBR_SNRate_ID();

    /** Column name LBR_SNRate_UU */
    public static final String COLUMNNAME_LBR_SNRate_UU = "LBR_SNRate_UU";

	/** Set LBR_SNRate_UU	  */
	public void setLBR_SNRate_UU (String LBR_SNRate_UU);

	/** Get LBR_SNRate_UU	  */
	public String getLBR_SNRate_UU();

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

    /** Column name ValidFrom */
    public static final String COLUMNNAME_ValidFrom = "ValidFrom";

	/** Set Valid from.
	  * Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom);

	/** Get Valid from.
	  * Valid from including this date (first day)
	  */
	public Timestamp getValidFrom();

    /** Column name ValidTo */
    public static final String COLUMNNAME_ValidTo = "ValidTo";

	/** Set Valid to.
	  * Valid to including this date (last day)
	  */
	public void setValidTo (Timestamp ValidTo);

	/** Get Valid to.
	  * Valid to including this date (last day)
	  */
	public Timestamp getValidTo();
}
