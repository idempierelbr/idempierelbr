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

/** Generated Interface for LBR_NFeContingency
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_NFeContingency 
{

    /** TableName=LBR_NFeContingency */
    public static final String Table_Name = "LBR_NFeContingency";

    /** AD_Table_ID=800134 */
    public static final int Table_ID = 800134;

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

    /** Column name LBR_ContingencyDate */
    public static final String COLUMNNAME_LBR_ContingencyDate = "LBR_ContingencyDate";

	/** Set Contingency Date	  */
	public void setLBR_ContingencyDate (Timestamp LBR_ContingencyDate);

	/** Get Contingency Date	  */
	public Timestamp getLBR_ContingencyDate();

    /** Column name LBR_ContingencyEndDate */
    public static final String COLUMNNAME_LBR_ContingencyEndDate = "LBR_ContingencyEndDate";

	/** Set Data de Saída da Contingência.
	  * Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.
	  */
	public void setLBR_ContingencyEndDate (Timestamp LBR_ContingencyEndDate);

	/** Get Data de Saída da Contingência.
	  * Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.
	  */
	public Timestamp getLBR_ContingencyEndDate();

    /** Column name LBR_ContingencyReason */
    public static final String COLUMNNAME_LBR_ContingencyReason = "LBR_ContingencyReason";

	/** Set Contingency Reason	  */
	public void setLBR_ContingencyReason (String LBR_ContingencyReason);

	/** Get Contingency Reason	  */
	public String getLBR_ContingencyReason();

    /** Column name LBR_NFeContingency_ID */
    public static final String COLUMNNAME_LBR_NFeContingency_ID = "LBR_NFeContingency_ID";

	/** Set Contingência da NF-e.
	  * Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.
	  */
	public void setLBR_NFeContingency_ID (int LBR_NFeContingency_ID);

	/** Get Contingência da NF-e.
	  * Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.
	  */
	public int getLBR_NFeContingency_ID();

    /** Column name LBR_NFeContingency_UU */
    public static final String COLUMNNAME_LBR_NFeContingency_UU = "LBR_NFeContingency_UU";

	/** Set LBR_NFeContingency_UU	  */
	public void setLBR_NFeContingency_UU (String LBR_NFeContingency_UU);

	/** Get LBR_NFeContingency_UU	  */
	public String getLBR_NFeContingency_UU();

    /** Column name LBR_NFeModel */
    public static final String COLUMNNAME_LBR_NFeModel = "LBR_NFeModel";

	/** Set NF Model	  */
	public void setLBR_NFeModel (String LBR_NFeModel);

	/** Get NF Model	  */
	public String getLBR_NFeModel();

    /** Column name LBR_NFeTpEmis */
    public static final String COLUMNNAME_LBR_NFeTpEmis = "LBR_NFeTpEmis";

	/** Set NFe Issue Type	  */
	public void setLBR_NFeTpEmis (String LBR_NFeTpEmis);

	/** Get NFe Issue Type	  */
	public String getLBR_NFeTpEmis();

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
