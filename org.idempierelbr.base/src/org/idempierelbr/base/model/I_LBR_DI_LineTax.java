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

/** Generated Interface for LBR_DI_LineTax
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_DI_LineTax 
{

    /** TableName=LBR_DI_LineTax */
    public static final String Table_Name = "LBR_DI_LineTax";

    /** AD_Table_ID=800137 */
    public static final int Table_ID = 800137;

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 1 - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(1);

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

    /** Column name LBR_CST_IBSCBS_ID */
    public static final String COLUMNNAME_LBR_CST_IBSCBS_ID = "LBR_CST_IBSCBS_ID";

	/** Set CST IBS / CBS	  */
	public void setLBR_CST_IBSCBS_ID (int LBR_CST_IBSCBS_ID);

	/** Get CST IBS / CBS	  */
	public int getLBR_CST_IBSCBS_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_CST_IBSCBS getLBR_CST_IBSCBS() throws RuntimeException;

    /** Column name LBR_ClassTrib_IBSCBS_ID */
    public static final String COLUMNNAME_LBR_ClassTrib_IBSCBS_ID = "LBR_ClassTrib_IBSCBS_ID";

	/** Set ClassTrib IBS / CBS	  */
	public void setLBR_ClassTrib_IBSCBS_ID (int LBR_ClassTrib_IBSCBS_ID);

	/** Get ClassTrib IBS / CBS	  */
	public int getLBR_ClassTrib_IBSCBS_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_ClassTrib_IBSCBS getLBR_ClassTrib_IBSCBS() throws RuntimeException;

    /** Column name LBR_DI_LineTax_ID */
    public static final String COLUMNNAME_LBR_DI_LineTax_ID = "LBR_DI_LineTax_ID";

	/** Set Tributo do Item da Declaração de Importação.
	  * Tributo calculado na declaração para o item
	  */
	public void setLBR_DI_LineTax_ID (int LBR_DI_LineTax_ID);

	/** Get Tributo do Item da Declaração de Importação.
	  * Tributo calculado na declaração para o item
	  */
	public int getLBR_DI_LineTax_ID();

    /** Column name LBR_DI_LineTax_UU */
    public static final String COLUMNNAME_LBR_DI_LineTax_UU = "LBR_DI_LineTax_UU";

	/** Set LBR_DI_LineTax_UU	  */
	public void setLBR_DI_LineTax_UU (String LBR_DI_LineTax_UU);

	/** Get LBR_DI_LineTax_UU	  */
	public String getLBR_DI_LineTax_UU();

    /** Column name LBR_DI_Line_ID */
    public static final String COLUMNNAME_LBR_DI_Line_ID = "LBR_DI_Line_ID";

	/** Set Item da Declaração de Importação.
	  * Item da DUIMP ou da DI
	  */
	public void setLBR_DI_Line_ID (int LBR_DI_Line_ID);

	/** Get Item da Declaração de Importação.
	  * Item da DUIMP ou da DI
	  */
	public int getLBR_DI_Line_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_DI_Line getLBR_DI_Line() throws RuntimeException;

    /** Column name LBR_DI_TaxType */
    public static final String COLUMNNAME_LBR_DI_TaxType = "LBR_DI_TaxType";

	/** Set Tributo da Importação.
	  * Tributo calculado na declaração de importação
	  */
	public void setLBR_DI_TaxType (String LBR_DI_TaxType);

	/** Get Tributo da Importação.
	  * Tributo calculado na declaração de importação
	  */
	public String getLBR_DI_TaxType();

    /** Column name LBR_DueAmt */
    public static final String COLUMNNAME_LBR_DueAmt = "LBR_DueAmt";

	/** Set Valor Devido.
	  * Valor devido do tributo, em reais
	  */
	public void setLBR_DueAmt (BigDecimal LBR_DueAmt);

	/** Get Valor Devido.
	  * Valor devido do tributo, em reais
	  */
	public BigDecimal getLBR_DueAmt();

    /** Column name LBR_PayableAmt */
    public static final String COLUMNNAME_LBR_PayableAmt = "LBR_PayableAmt";

	/** Set Valor a Recolher.
	  * Valor a recolher do tributo, em reais
	  */
	public void setLBR_PayableAmt (BigDecimal LBR_PayableAmt);

	/** Get Valor a Recolher.
	  * Valor a recolher do tributo, em reais
	  */
	public BigDecimal getLBR_PayableAmt();

    /** Column name LBR_SuspendedAmt */
    public static final String COLUMNNAME_LBR_SuspendedAmt = "LBR_SuspendedAmt";

	/** Set Suspenso	  */
	public void setLBR_SuspendedAmt (BigDecimal LBR_SuspendedAmt);

	/** Get Suspenso	  */
	public BigDecimal getLBR_SuspendedAmt();

    /** Column name LBR_TaxBaseAmt */
    public static final String COLUMNNAME_LBR_TaxBaseAmt = "LBR_TaxBaseAmt";

	/** Set Tax Base Amount.
	  * Defines the Tax Base Amount
	  */
	public void setLBR_TaxBaseAmt (BigDecimal LBR_TaxBaseAmt);

	/** Get Tax Base Amount.
	  * Defines the Tax Base Amount
	  */
	public BigDecimal getLBR_TaxBaseAmt();

    /** Column name LBR_TaxRate */
    public static final String COLUMNNAME_LBR_TaxRate = "LBR_TaxRate";

	/** Set Tax Rate.
	  * Indicates the Tax Rate
	  */
	public void setLBR_TaxRate (BigDecimal LBR_TaxRate);

	/** Get Tax Rate.
	  * Indicates the Tax Rate
	  */
	public BigDecimal getLBR_TaxRate();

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
