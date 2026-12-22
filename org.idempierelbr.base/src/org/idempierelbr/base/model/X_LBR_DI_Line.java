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

/** Generated Model for LBR_DI_Line
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="LBR_DI_Line")
public class X_LBR_DI_Line extends PO implements I_LBR_DI_Line, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20261222L;

    /** Standard Constructor */
    public X_LBR_DI_Line (Properties ctx, int LBR_DI_Line_ID, String trxName)
    {
      super (ctx, LBR_DI_Line_ID, trxName);
      /** if (LBR_DI_Line_ID == 0)
        {
			setLBR_DI_ID (0);
			setLBR_DI_Line_ID (0);
			setLine (0);
// @SQL=SELECT COALESCE(MAX(Line),0)+1 AS DefaultValue FROM LBR_DI_Line WHERE LBR_DI_ID=@LBR_DI_ID@
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_Line (Properties ctx, int LBR_DI_Line_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_DI_Line_ID, trxName, virtualColumns);
      /** if (LBR_DI_Line_ID == 0)
        {
			setLBR_DI_ID (0);
			setLBR_DI_Line_ID (0);
			setLine (0);
// @SQL=SELECT COALESCE(MAX(Line),0)+1 AS DefaultValue FROM LBR_DI_Line WHERE LBR_DI_ID=@LBR_DI_ID@
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_Line (Properties ctx, String LBR_DI_Line_UU, String trxName)
    {
      super (ctx, LBR_DI_Line_UU, trxName);
      /** if (LBR_DI_Line_UU == null)
        {
			setLBR_DI_ID (0);
			setLBR_DI_Line_ID (0);
			setLine (0);
// @SQL=SELECT COALESCE(MAX(Line),0)+1 AS DefaultValue FROM LBR_DI_Line WHERE LBR_DI_ID=@LBR_DI_ID@
        } */
    }

    /** Standard Constructor */
    public X_LBR_DI_Line (Properties ctx, String LBR_DI_Line_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, LBR_DI_Line_UU, trxName, virtualColumns);
      /** if (LBR_DI_Line_UU == null)
        {
			setLBR_DI_ID (0);
			setLBR_DI_Line_ID (0);
			setLine (0);
// @SQL=SELECT COALESCE(MAX(Line),0)+1 AS DefaultValue FROM LBR_DI_Line WHERE LBR_DI_ID=@LBR_DI_ID@
        } */
    }

    /** Load Constructor */
    public X_LBR_DI_Line (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_LBR_DI_Line[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException
	{
		return (org.compiere.model.I_C_Currency)MTable.get(getCtx(), org.compiere.model.I_C_Currency.Table_ID)
			.getPO(getC_Currency_ID(), get_TrxName());
	}

	/** Set Currency.
		@param C_Currency_ID The Currency for this record
	*/
	public void setC_Currency_ID (int C_Currency_ID)
	{
		if (C_Currency_ID < 1)
			set_Value (COLUMNNAME_C_Currency_ID, null);
		else
			set_Value (COLUMNNAME_C_Currency_ID, Integer.valueOf(C_Currency_ID));
	}

	/** Get Currency.
		@return The Currency for this record
	  */
	public int getC_Currency_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Currency_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
	{
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_ID)
			.getPO(getC_UOM_ID(), get_TrxName());
	}

	/** Set UOM.
		@param C_UOM_ID Unit of Measure
	*/
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1)
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Freight Amount.
		@param FreightAmt Freight Amount 
	*/
	public void setFreightAmt (BigDecimal FreightAmt)
	{
		set_Value (COLUMNNAME_FreightAmt, FreightAmt);
	}

	/** Get Freight Amount.
		@return Freight Amount 
	  */
	public BigDecimal getFreightAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FreightAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Insured Amount.
		@param InsuredAmount Insured Amount
	*/
	public void setInsuredAmount (BigDecimal InsuredAmount)
	{
		set_Value (COLUMNNAME_InsuredAmount, InsuredAmount);
	}

	/** Get Insured Amount.
		@return Insured Amount	  */
	public BigDecimal getInsuredAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InsuredAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set AFRMM Amount.
		@param LBR_AfrmmAmt AFRMM Amount
	*/
	public void setLBR_AfrmmAmt (BigDecimal LBR_AfrmmAmt)
	{
		set_Value (COLUMNNAME_LBR_AfrmmAmt, LBR_AfrmmAmt);
	}

	/** Get AFRMM Amount.
		@return AFRMM Amount	  */
	public BigDecimal getLBR_AfrmmAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_AfrmmAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_BPartner getLBR_BP_Exporter() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getLBR_BP_Exporter_ID(), get_TrxName());
	}

	/** Set Business Partner (Exporter).
		@param LBR_BP_Exporter_ID Identifies a Business Partner
	*/
	public void setLBR_BP_Exporter_ID (int LBR_BP_Exporter_ID)
	{
		if (LBR_BP_Exporter_ID < 1)
			set_Value (COLUMNNAME_LBR_BP_Exporter_ID, null);
		else
			set_Value (COLUMNNAME_LBR_BP_Exporter_ID, Integer.valueOf(LBR_BP_Exporter_ID));
	}

	/** Get Business Partner (Exporter).
		@return Identifies a Business Partner
	  */
	public int getLBR_BP_Exporter_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_BP_Exporter_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_C_BPartner getLBR_BP_Manufacturer() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getLBR_BP_Manufacturer_ID(), get_TrxName());
	}

	/** Set Business Partner (Manufacturer).
		@param LBR_BP_Manufacturer_ID Identifies a Business Partner
	*/
	public void setLBR_BP_Manufacturer_ID (int LBR_BP_Manufacturer_ID)
	{
		if (LBR_BP_Manufacturer_ID < 1)
			set_Value (COLUMNNAME_LBR_BP_Manufacturer_ID, null);
		else
			set_Value (COLUMNNAME_LBR_BP_Manufacturer_ID, Integer.valueOf(LBR_BP_Manufacturer_ID));
	}

	/** Get Business Partner (Manufacturer).
		@return Identifies a Business Partner
	  */
	public int getLBR_BP_Manufacturer_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_BP_Manufacturer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Valor no Local de Embarque.
		@param LBR_BoardingAmt Valor da mercadoria no local de embarque (VMLE), em reais
	*/
	public void setLBR_BoardingAmt (BigDecimal LBR_BoardingAmt)
	{
		set_Value (COLUMNNAME_LBR_BoardingAmt, LBR_BoardingAmt);
	}

	/** Get Valor no Local de Embarque.
		@return Valor da mercadoria no local de embarque (VMLE), em reais
	  */
	public BigDecimal getLBR_BoardingAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_BoardingAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Código no Catálogo de Produtos.
		@param LBR_CatalogProductCode Código do produto no Catálogo de Produtos do Portal Único
	*/
	public void setLBR_CatalogProductCode (String LBR_CatalogProductCode)
	{
		set_Value (COLUMNNAME_LBR_CatalogProductCode, LBR_CatalogProductCode);
	}

	/** Get Código no Catálogo de Produtos.
		@return Código do produto no Catálogo de Produtos do Portal Único
	  */
	public String getLBR_CatalogProductCode()
	{
		return (String)get_Value(COLUMNNAME_LBR_CatalogProductCode);
	}

	/** Set Versão no Catálogo de Produtos.
		@param LBR_CatalogProductVersion Versão do produto no Catálogo de Produtos do Portal Único
	*/
	public void setLBR_CatalogProductVersion (String LBR_CatalogProductVersion)
	{
		set_Value (COLUMNNAME_LBR_CatalogProductVersion, LBR_CatalogProductVersion);
	}

	/** Get Versão no Catálogo de Produtos.
		@return Versão do produto no Catálogo de Produtos do Portal Único
	  */
	public String getLBR_CatalogProductVersion()
	{
		return (String)get_Value(COLUMNNAME_LBR_CatalogProductVersion);
	}

	/** Set Valor Aduaneiro.
		@param LBR_CustomsValue Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação
	*/
	public void setLBR_CustomsValue (BigDecimal LBR_CustomsValue)
	{
		set_Value (COLUMNNAME_LBR_CustomsValue, LBR_CustomsValue);
	}

	/** Get Valor Aduaneiro.
		@return Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação
	  */
	public BigDecimal getLBR_CustomsValue()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_CustomsValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Número da Adição.
		@param LBR_DI_AdditionNo Número da adição a que o item pertence na declaração de importação
	*/
	public void setLBR_DI_AdditionNo (int LBR_DI_AdditionNo)
	{
		set_Value (COLUMNNAME_LBR_DI_AdditionNo, Integer.valueOf(LBR_DI_AdditionNo));
	}

	/** Get Número da Adição.
		@return Número da adição a que o item pertence na declaração de importação
	  */
	public int getLBR_DI_AdditionNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_DI_AdditionNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_DI getLBR_DI() throws RuntimeException
	{
		return (I_LBR_DI)MTable.get(getCtx(), I_LBR_DI.Table_ID)
			.getPO(getLBR_DI_ID(), get_TrxName());
	}

	/** Set Import Declaration (DI).
		@param LBR_DI_ID Identifies an Import Declaration (DI)
	*/
	public void setLBR_DI_ID (int LBR_DI_ID)
	{
		if (LBR_DI_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LBR_DI_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LBR_DI_ID, Integer.valueOf(LBR_DI_ID));
	}

	/** Get Import Declaration (DI).
		@return Identifies an Import Declaration (DI)
	  */
	public int getLBR_DI_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_DI_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLBR_DI_ID()));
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

	/** Set LBR_DI_Line_UU.
		@param LBR_DI_Line_UU LBR_DI_Line_UU
	*/
	public void setLBR_DI_Line_UU (String LBR_DI_Line_UU)
	{
		set_Value (COLUMNNAME_LBR_DI_Line_UU, LBR_DI_Line_UU);
	}

	/** Get LBR_DI_Line_UU.
		@return LBR_DI_Line_UU	  */
	public String getLBR_DI_Line_UU()
	{
		return (String)get_Value(COLUMNNAME_LBR_DI_Line_UU);
	}

	@Deprecated(since="13") // use better methods with cache
	public I_LBR_NCM getLBR_NCM() throws RuntimeException
	{
		return (I_LBR_NCM)MTable.get(getCtx(), I_LBR_NCM.Table_ID)
			.getPO(getLBR_NCM_ID(), get_TrxName());
	}

	/** Set NCM.
		@param LBR_NCM_ID NCM stands for Nomenclatura Comum do MERCOSUL
	*/
	public void setLBR_NCM_ID (int LBR_NCM_ID)
	{
		if (LBR_NCM_ID < 1)
			set_Value (COLUMNNAME_LBR_NCM_ID, null);
		else
			set_Value (COLUMNNAME_LBR_NCM_ID, Integer.valueOf(LBR_NCM_ID));
	}

	/** Get NCM.
		@return NCM stands for Nomenclatura Comum do MERCOSUL
	  */
	public int getLBR_NCM_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LBR_NCM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Net Weight.
		@param LBR_NetWeight Net Weight of a product
	*/
	public void setLBR_NetWeight (BigDecimal LBR_NetWeight)
	{
		set_Value (COLUMNNAME_LBR_NetWeight, LBR_NetWeight);
	}

	/** Get Net Weight.
		@return Net Weight of a product
	  */
	public BigDecimal getLBR_NetWeight()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_NetWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Siscomex Amount.
		@param LBR_SiscomexAmt Siscomex Amount
	*/
	public void setLBR_SiscomexAmt (BigDecimal LBR_SiscomexAmt)
	{
		set_Value (COLUMNNAME_LBR_SiscomexAmt, LBR_SiscomexAmt);
	}

	/** Get Siscomex Amount.
		@return Siscomex Amount	  */
	public BigDecimal getLBR_SiscomexAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LBR_SiscomexAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Line No.
		@param Line Unique line for this document
	*/
	public void setLine (int Line)
	{
		set_Value (COLUMNNAME_Line, Integer.valueOf(Line));
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public int getLine()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Line);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
	{
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_ID)
			.getPO(getM_Product_ID(), get_TrxName());
	}

	/** Set Product.
		@param M_Product_ID Product, Service, Item
	*/
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1)
			set_Value (COLUMNNAME_M_Product_ID, null);
		else
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Unit Price.
		@param PriceActual Actual Price 
	*/
	public void setPriceActual (BigDecimal PriceActual)
	{
		set_Value (COLUMNNAME_PriceActual, PriceActual);
	}

	/** Get Unit Price.
		@return Actual Price 
	  */
	public BigDecimal getPriceActual()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PriceActual);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Quantity.
		@param Qty Quantity
	*/
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}