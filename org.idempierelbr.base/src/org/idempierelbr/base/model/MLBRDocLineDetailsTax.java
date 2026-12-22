package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.PO;

/**
 * 	Detalhes que recalculam os impostos do pedido, da fatura e da RMA ao gravar. O restante está em
 * 	{@link MLBRDocLineDetails}.
 */
public class MLBRDocLineDetailsTax extends MLBRDocLineDetails {
	/**
	 * 
	 */
	private static final long serialVersionUID = 5436412104911684345L;

	/**
	 *  Default Constructor
	 *  @param Properties ctx
	 *  @param int ID (0 create new)
	 *  @param String trx
	 */
	public MLBRDocLineDetailsTax (Properties ctx, int LBR_DocLine_Details_ID, String trxName)
	{
		super (ctx, LBR_DocLine_Details_ID, trxName);
	}

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRDocLineDetailsTax (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}
	
	/**
	 * 	Create new Doc Line Details record from a given PO.
	 * 	@param po line
	 *	@return existing details of the line or a new one, not saved
	 */
	public static MLBRDocLineDetailsTax createFromPO (PO po)
	{
		MLBRDocLineDetailsTax details = getOfPO(po);
		
		if (details == null) {
			details = new MLBRDocLineDetailsTax(po.getCtx(), 0, po.get_TrxName());
			details.setPO(po);
		}
		
		return details;
	}
	
	/**
	 * 	Get Brazilian Doc Line Details of a given PO.
	 * 	@param po persistent object
	 *	@return details or null
	 */
	public static MLBRDocLineDetailsTax getOfPO (PO po)
	{
		int LBR_DocLine_Details_ID = getIDOfPO(po);
		return LBR_DocLine_Details_ID > 0 ? new MLBRDocLineDetailsTax(po.getCtx(), LBR_DocLine_Details_ID, po.get_TrxName()) : null;
	}
	
	protected boolean afterSave(boolean newRecord, boolean success) {
		success = super.afterSave(newRecord, success);
		
		if (!success)
			return success;
		
		if (getC_OrderLine_ID() > 0 || getC_InvoiceLine_ID() > 0 || getM_RMALine_ID() > 0) {		
			// Copiado de outro documento: copia os filhos, salvo quando o IBS/CBS é de outro ano e o
			// cálculo da linha se repete (extração do preço ou IBS/CBS na base do ICMS)
			boolean recalculateOnCopy = false;
			if (m_DetailsFrom != null) {
				MLBRDocLineDetails detailsFrom = m_DetailsFrom;
				m_DetailsFrom = null;
				recalculateOnCopy = isRecalculatedOnCopy(detailsFrom);
				if (!recalculateOnCopy) {
					copyChildren(detailsFrom);
					return true;
				}
			}
			
			// Frete, seguro e outras despesas compõem a base unificada do IBS/CBS, mas não disparam o
			// recálculo da linha. Quando chegam depois do cálculo (Ratear Valor para os Detalhes, frete
			// do PDV, outras despesas de uma customização), recalcula só o IBS/CBS. Se o cálculo da
			// linha se repete (extração do preço ou IBS/CBS na base do ICMS), recalcula a linha inteira.
			boolean chargesChanged = !newRecord && (is_ValueChanged(COLUMNNAME_FreightAmt)
					|| is_ValueChanged(COLUMNNAME_InsuredAmount) || is_ValueChanged(COLUMNNAME_Surcharges));
			
			// Calculate (or recalculate) taxes
			if (getLBR_Tax_ID() > 0 &&
					((!newRecord && (is_ValueChanged("LBR_Tax_ID") || is_ValueChanged("LBR_GrossAmt") || is_ValueChanged("DiscountAmt"))) ||
					(newRecord) || recalculateOnCopy || (chargesChanged && isIBSCBSIterative()))
				) {
	
				if (getC_OrderLine_ID() > 0) {
					MOrderLine orderLine = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName());
					MOrder order = orderLine.getParent();
					calculateChildren(() -> calculateTaxes(order, orderLine), orderLine.getC_Tax_ID(),
							(MProduct) orderLine.getM_Product(),
							order.getC_BPartner_ID(),
							order.getC_BPartner_Location_ID(),
							order.get_ValueAsString("LBR_TransactionType"),
							order.getDateOrdered());
					orderLine.updateHeaderTax();
					
				} else if (getC_InvoiceLine_ID() > 0) {
					MInvoiceLine invoiceLine = new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName());
					MInvoice invoice = invoiceLine.getParent();
					calculateChildren(() -> calculateTaxes(invoice, invoiceLine), invoiceLine.getC_Tax_ID(),
							(MProduct) invoiceLine.getM_Product(),
							invoice.getC_BPartner_ID(),
							invoice.getC_BPartner_Location_ID(),
							invoice.get_ValueAsString("LBR_TransactionType"),
							invoice.getDateInvoiced());
					invoiceLine.updateHeaderTax();
					
				} else if (getM_RMALine_ID() > 0) {
					MRMALine rmaLine = new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName());
					MRMA rma = rmaLine.getParent();
					
					// get trxTypeBR from original order
					MOrder originalOrder = rma.getOriginalOrder();

					// 
					calculateChildren(() -> calculateTaxes(rma, rmaLine), rmaLine.getC_Tax_ID(),
							(MProduct) rmaLine.getM_Product(),
							rma.getC_BPartner_ID(),
							originalOrder.getC_BPartner_Location_ID(),
							originalOrder
									.get_ValueAsString("LBR_TransactionType"),
							rma.getInOut().getMovementDate());
					rmaLine.updateHeaderAmt();
				}
			}
			else if (chargesChanged && recalculateIBSCBS()) {
				if (getC_OrderLine_ID() > 0)
					new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName()).updateHeaderTax();
				else if (getC_InvoiceLine_ID() > 0)
					new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName()).updateHeaderTax();
				else if (getM_RMALine_ID() > 0)
					new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName()).updateHeaderAmt();
			}
		}

		return true;
	}
}
