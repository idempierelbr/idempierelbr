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

/** Generated Interface for LBR_DI_Line
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_LBR_DI_Line 
{

    /** TableName=LBR_DI_Line */
    public static final String Table_Name = "LBR_DI_Line";

    /** AD_Table_ID=800136 */
    public static final int Table_ID = 800136;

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

    /** Column name C_Currency_ID */
    public static final String COLUMNNAME_C_Currency_ID = "C_Currency_ID";

	/** Set Currency.
	  * The Currency for this record
	  */
	public void setC_Currency_ID (int C_Currency_ID);

	/** Get Currency.
	  * The Currency for this record
	  */
	public int getC_Currency_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException;

    /** Column name C_UOM_ID */
    public static final String COLUMNNAME_C_UOM_ID = "C_UOM_ID";

	/** Set UOM.
	  * Unit of Measure
	  */
	public void setC_UOM_ID (int C_UOM_ID);

	/** Get UOM.
	  * Unit of Measure
	  */
	public int getC_UOM_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException;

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

    /** Column name FreightAmt */
    public static final String COLUMNNAME_FreightAmt = "FreightAmt";

	/** Set Freight Amount.
	  * Freight Amount 
	  */
	public void setFreightAmt (BigDecimal FreightAmt);

	/** Get Freight Amount.
	  * Freight Amount 
	  */
	public BigDecimal getFreightAmt();

    /** Column name InsuredAmount */
    public static final String COLUMNNAME_InsuredAmount = "InsuredAmount";

	/** Set Insured Amount	  */
	public void setInsuredAmount (BigDecimal InsuredAmount);

	/** Get Insured Amount	  */
	public BigDecimal getInsuredAmount();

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

    /** Column name LBR_AfrmmAmt */
    public static final String COLUMNNAME_LBR_AfrmmAmt = "LBR_AfrmmAmt";

	/** Set AFRMM Amount	  */
	public void setLBR_AfrmmAmt (BigDecimal LBR_AfrmmAmt);

	/** Get AFRMM Amount	  */
	public BigDecimal getLBR_AfrmmAmt();

    /** Column name LBR_BP_Exporter_ID */
    public static final String COLUMNNAME_LBR_BP_Exporter_ID = "LBR_BP_Exporter_ID";

	/** Set Business Partner (Exporter).
	  * Identifies a Business Partner
	  */
	public void setLBR_BP_Exporter_ID (int LBR_BP_Exporter_ID);

	/** Get Business Partner (Exporter).
	  * Identifies a Business Partner
	  */
	public int getLBR_BP_Exporter_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_BPartner getLBR_BP_Exporter() throws RuntimeException;

    /** Column name LBR_BP_Manufacturer_ID */
    public static final String COLUMNNAME_LBR_BP_Manufacturer_ID = "LBR_BP_Manufacturer_ID";

	/** Set Business Partner (Manufacturer).
	  * Identifies a Business Partner
	  */
	public void setLBR_BP_Manufacturer_ID (int LBR_BP_Manufacturer_ID);

	/** Get Business Partner (Manufacturer).
	  * Identifies a Business Partner
	  */
	public int getLBR_BP_Manufacturer_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_BPartner getLBR_BP_Manufacturer() throws RuntimeException;

    /** Column name LBR_BoardingAmt */
    public static final String COLUMNNAME_LBR_BoardingAmt = "LBR_BoardingAmt";

	/** Set Valor no Local de Embarque.
	  * Valor da mercadoria no local de embarque (VMLE), em reais
	  */
	public void setLBR_BoardingAmt (BigDecimal LBR_BoardingAmt);

	/** Get Valor no Local de Embarque.
	  * Valor da mercadoria no local de embarque (VMLE), em reais
	  */
	public BigDecimal getLBR_BoardingAmt();

    /** Column name LBR_CatalogProductCode */
    public static final String COLUMNNAME_LBR_CatalogProductCode = "LBR_CatalogProductCode";

	/** Set Código no Catálogo de Produtos.
	  * Código do produto no Catálogo de Produtos do Portal Único
	  */
	public void setLBR_CatalogProductCode (String LBR_CatalogProductCode);

	/** Get Código no Catálogo de Produtos.
	  * Código do produto no Catálogo de Produtos do Portal Único
	  */
	public String getLBR_CatalogProductCode();

    /** Column name LBR_CatalogProductVersion */
    public static final String COLUMNNAME_LBR_CatalogProductVersion = "LBR_CatalogProductVersion";

	/** Set Versão no Catálogo de Produtos.
	  * Versão do produto no Catálogo de Produtos do Portal Único
	  */
	public void setLBR_CatalogProductVersion (String LBR_CatalogProductVersion);

	/** Get Versão no Catálogo de Produtos.
	  * Versão do produto no Catálogo de Produtos do Portal Único
	  */
	public String getLBR_CatalogProductVersion();

    /** Column name LBR_CustomsValue */
    public static final String COLUMNNAME_LBR_CustomsValue = "LBR_CustomsValue";

	/** Set Valor Aduaneiro.
	  * Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação
	  */
	public void setLBR_CustomsValue (BigDecimal LBR_CustomsValue);

	/** Get Valor Aduaneiro.
	  * Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação
	  */
	public BigDecimal getLBR_CustomsValue();

    /** Column name LBR_DI_AdditionNo */
    public static final String COLUMNNAME_LBR_DI_AdditionNo = "LBR_DI_AdditionNo";

	/** Set Número da Adição.
	  * Número da adição a que o item pertence na declaração de importação
	  */
	public void setLBR_DI_AdditionNo (int LBR_DI_AdditionNo);

	/** Get Número da Adição.
	  * Número da adição a que o item pertence na declaração de importação
	  */
	public int getLBR_DI_AdditionNo();

    /** Column name LBR_DI_ID */
    public static final String COLUMNNAME_LBR_DI_ID = "LBR_DI_ID";

	/** Set Import Declaration (DI).
	  * Identifies an Import Declaration (DI)
	  */
	public void setLBR_DI_ID (int LBR_DI_ID);

	/** Get Import Declaration (DI).
	  * Identifies an Import Declaration (DI)
	  */
	public int getLBR_DI_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_DI getLBR_DI() throws RuntimeException;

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

    /** Column name LBR_DI_Line_UU */
    public static final String COLUMNNAME_LBR_DI_Line_UU = "LBR_DI_Line_UU";

	/** Set LBR_DI_Line_UU	  */
	public void setLBR_DI_Line_UU (String LBR_DI_Line_UU);

	/** Get LBR_DI_Line_UU	  */
	public String getLBR_DI_Line_UU();

    /** Column name LBR_NCM_ID */
    public static final String COLUMNNAME_LBR_NCM_ID = "LBR_NCM_ID";

	/** Set NCM.
	  * NCM stands for Nomenclatura Comum do MERCOSUL
	  */
	public void setLBR_NCM_ID (int LBR_NCM_ID);

	/** Get NCM.
	  * NCM stands for Nomenclatura Comum do MERCOSUL
	  */
	public int getLBR_NCM_ID();

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_NCM getLBR_NCM() throws RuntimeException;

    /** Column name LBR_NetWeight */
    public static final String COLUMNNAME_LBR_NetWeight = "LBR_NetWeight";

	/** Set Net Weight.
	  * Net Weight of a product
	  */
	public void setLBR_NetWeight (BigDecimal LBR_NetWeight);

	/** Get Net Weight.
	  * Net Weight of a product
	  */
	public BigDecimal getLBR_NetWeight();

    /** Column name LBR_SiscomexAmt */
    public static final String COLUMNNAME_LBR_SiscomexAmt = "LBR_SiscomexAmt";

	/** Set Siscomex Amount	  */
	public void setLBR_SiscomexAmt (BigDecimal LBR_SiscomexAmt);

	/** Get Siscomex Amount	  */
	public BigDecimal getLBR_SiscomexAmt();

    /** Column name Line */
    public static final String COLUMNNAME_Line = "Line";

	/** Set Line No.
	  * Unique line for this document
	  */
	public void setLine (int Line);

	/** Get Line No.
	  * Unique line for this document
	  */
	public int getLine();

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException;

    /** Column name PriceActual */
    public static final String COLUMNNAME_PriceActual = "PriceActual";

	/** Set Unit Price.
	  * Actual Price 
	  */
	public void setPriceActual (BigDecimal PriceActual);

	/** Get Unit Price.
	  * Actual Price 
	  */
	public BigDecimal getPriceActual();

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();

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
