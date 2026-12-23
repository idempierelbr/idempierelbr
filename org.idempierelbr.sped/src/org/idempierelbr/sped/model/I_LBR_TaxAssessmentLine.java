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

/** Generated Interface for LBR_TaxAssessmentLine
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_TaxAssessmentLine 
{

    /** TableName=LBR_TaxAssessmentLine */
    public static final String Table_Name = "LBR_TaxAssessmentLine";

    /** AD_Table_ID=800027 */
    public static final int Table_ID = 800027;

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

    /** Column name Amt */
    public static final String COLUMNNAME_Amt = "Amt";

	/** Set Amount.
	  * Amount
	  */
	public void setAmt (BigDecimal Amt);

	/** Get Amount.
	  * Amount
	  */
	public BigDecimal getAmt();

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

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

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

    /** Column name LBR_Cod_Aj_Apur */
    public static final String COLUMNNAME_LBR_Cod_Aj_Apur = "LBR_Cod_Aj_Apur";

	/** Set Código do Ajuste	  */
	public void setLBR_Cod_Aj_Apur (String LBR_Cod_Aj_Apur);

	/** Get Código do Ajuste	  */
	public String getLBR_Cod_Aj_Apur();

    /** Column name LBR_SPED_BenefitIndicator */
    public static final String COLUMNNAME_LBR_SPED_BenefitIndicator = "LBR_SPED_BenefitIndicator";

	/** Set Indicador do Benefício Oneroso.
	  * Indica se o ajuste compõe o cálculo da repercussão econômica dos benefícios onerosos de ICMS (LC 214/2025, arts. 384 a 405)
	  */
	public void setLBR_SPED_BenefitIndicator (String LBR_SPED_BenefitIndicator);

	/** Get Indicador do Benefício Oneroso.
	  * Indica se o ajuste compõe o cálculo da repercussão econômica dos benefícios onerosos de ICMS (LC 214/2025, arts. 384 a 405)
	  */
	public String getLBR_SPED_BenefitIndicator();

    /** Column name LBR_TaxAssessmentLine_ID */
    public static final String COLUMNNAME_LBR_TaxAssessmentLine_ID = "LBR_TaxAssessmentLine_ID";

	/** Set Tax Assessment Line	  */
	public void setLBR_TaxAssessmentLine_ID (int LBR_TaxAssessmentLine_ID);

	/** Get Tax Assessment Line	  */
	public int getLBR_TaxAssessmentLine_ID();

    /** Column name LBR_TaxAssessment_ID */
    public static final String COLUMNNAME_LBR_TaxAssessment_ID = "LBR_TaxAssessment_ID";

	/** Set Tax Assessment	  */
	public void setLBR_TaxAssessment_ID (int LBR_TaxAssessment_ID);

	/** Get Tax Assessment	  */
	public int getLBR_TaxAssessment_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_TaxAssessment getLBR_TaxAssessment() throws RuntimeException;

    /** Column name Type */
    public static final String COLUMNNAME_Type = "Type";

	/** Set Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type);

	/** Get Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType();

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
