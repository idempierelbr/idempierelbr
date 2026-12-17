package org.idempierelbr.tax.provider;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.adempiere.model.ITaxProvider;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MInvoiceTax;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrderTax;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MRMATax;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDocLineCOFINS;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineIS;
import org.idempierelbr.base.model.MLBRDocLineISSQN;
import org.idempierelbr.base.model.MLBRDocLineImportTax;
import org.idempierelbr.base.model.MLBRDocLinePIS;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRTaxName;

public class DefaultTaxProvider implements ITaxProvider {
	/**	Logger			*/
	private static CLogger s_log = CLogger.getCLogger(DefaultTaxProvider.class);

	@Override
	public boolean calculateOrderTaxTotal(MTaxProvider provider, MOrder order) {
		//	Lines
		BigDecimal totalLines = Env.ZERO;
		ArrayList<Integer> taxList = new ArrayList<Integer>();
		MOrderLine[] lines = order.getLines(true, null);
		for (int i = 0; i < lines.length; i++)
		{
			MOrderLine line = lines[i];
			totalLines = totalLines.add(line.getLineNetAmt());
			Integer taxID = new Integer(line.getC_Tax_ID());
			if (taxID > 0 && !taxList.contains(taxID))
			{
				MTax tax = new MTax(order.getCtx(), taxID, order.get_TrxName());
				if (tax.getC_TaxProvider_ID() == 0 ||
						!tax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
					continue;
				MOrderTax oTax = MOrderTax.get (line, order.getPrecision(), false, order.get_TrxName());	//	current Tax
				oTax.setIsTaxIncluded(order.isTaxIncluded());
				oTax.setC_TaxProvider_ID(tax.getC_TaxProvider_ID());
				if (!oTax.calculateTaxFromLines())
					return false;
				if (!oTax.save(order.get_TrxName()))
					return false;
				taxList.add(taxID);
			}
		}
		
		// Taxes
		Map<Integer, MOrderTax> oTaxList = new HashMap<Integer, MOrderTax>();
		// Retenções, pelo imposto filho: o tributo retido não ocupa o grupo do tributo próprio
		Map<Integer, MOrderTax> whOTaxList = new HashMap<Integer, MOrderTax>();
		BigDecimal grandTotal = totalLines;

		MOrderTax[] taxes = order.getTaxes(true);
		for (int i = 0; i < taxes.length; i++)
		{
			MOrderTax oTax = taxes[i];
			if (oTax.getC_TaxProvider_ID() == 0 ||
					!oTax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER)) {
				if (!order.isTaxIncluded())
					grandTotal = grandTotal.add(oTax.getTaxAmt());
				continue;
			}
			
			MTax tax = new MTax(order.getCtx(), oTax.getC_Tax_ID(), order.get_TrxName());
			if (tax.isSummary())
			{
				MTax[] cTaxes = tax.getChildTaxes(false);
				for (int j = 0; j < cTaxes.length; j++)
				{
					MTax cTax = cTaxes[j];
					MOrderTax newOTax = new MOrderTax(order.getCtx(), 0, order.get_TrxName());
					newOTax.setAD_Org_ID(order.getAD_Org_ID());
					newOTax.setC_Order_ID(order.getC_Order_ID());
					newOTax.setC_TaxProvider_ID(provider.get_ID());
					newOTax.setC_Tax_ID(cTax.getC_Tax_ID());
					newOTax.setIsTaxIncluded(order.isTaxIncluded());
					newOTax.setTaxBaseAmt(Env.ZERO);
					newOTax.setTaxAmt(Env.ZERO);
					if (!newOTax.save(order.get_TrxName()))
						return false;
					
					if (isWithholding(cTax))
						whOTaxList.put(cTax.getC_Tax_ID(), newOTax);
					else
						oTaxList.put(new Integer(cTax.get_ValueAsInt("LBR_TaxGroup_ID")), newOTax);
				}
				if (!oTax.delete(true, order.get_TrxName()))
					return false;
			}
		}
		
		// LBR Taxes
		for (int i = 0; i < lines.length; i++)
		{
			MOrderLine line = lines[i];
			
			MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
			
			if (details != null) {
				// IBS/CBS
				MLBRDocLineIBSCBS[] ibscbsLines = MLBRDocLineIBSCBS.getOfDetails(details);
				if (ibscbsLines.length > 0) {
					MLBRDocLineIBSCBS ibsCbs = ibscbsLines[0];
					
					// IBS (UF)
					if (ibsCbs.getLBR_IBS_UF_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_UF_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_UF_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_UF_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_UF_TaxAmt());
					}
					
					// IBS (Mun)
					if (ibsCbs.getLBR_IBS_Mun_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_Mun_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_Mun_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_Mun_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_Mun_TaxAmt());
					}
					
					// CBS
					if (ibsCbs.getLBR_CBS_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_CBS_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_CBS_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_CBS_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_CBS_TaxAmt());
					}
				}
				
				// IS
				MLBRDocLineIS[] isLines = MLBRDocLineIS.getOfDetails(details);
				if (isLines.length > 0) {
					MLBRDocLineIS is = isLines[0];
					
					if (is.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME));
							newOTax.setIsTaxIncluded(is.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(is.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(is.getLBR_TaxAmt()));
						}
						
						if (!is.isTaxIncluded())
							grandTotal = grandTotal.add(is.getLBR_TaxAmt());
					}
				}
				
				// ICMS and ICMS-ST
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(details);
				if (icmsLines.length > 0) {
					MLBRDocLineICMS icms = icmsLines[0];
					
					// ICMS
					if (icms.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME));
							newOTax.setIsTaxIncluded(icms.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(icms.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(icms.getLBR_TaxAmt()));
						}
						
						if (!icms.isTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_TaxAmt());
					}
					
					// ICMS-ST
					if (icms.getLBR_ICMSST_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME));
							newOTax.setIsTaxIncluded(icms.isLBR_ICMSST_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(icms.getLBR_ICMSST_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(icms.getLBR_ICMSST_TaxAmt()));
						}
						
						if (!icms.isLBR_ICMSST_IsTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_ICMSST_TaxAmt());
					}
				}
				
				// IPI
				MLBRDocLineIPI[] ipiLines = MLBRDocLineIPI.getOfDetails(details);
				if (ipiLines.length > 0) {
					MLBRDocLineIPI ipi = ipiLines[0];
					
					if (ipi.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME));
							newOTax.setIsTaxIncluded(ipi.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ipi.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ipi.getLBR_TaxAmt()));
						}
					
						if (!ipi.isTaxIncluded())
							grandTotal = grandTotal.add(ipi.getLBR_TaxAmt());
					}
				}
				
				// PIS
				MLBRDocLinePIS[] pisLines = MLBRDocLinePIS.getOfDetails(details);
				if (pisLines.length > 0) {
					MLBRDocLinePIS pis = pisLines[0];
					
					if (pis.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME));
							newOTax.setIsTaxIncluded(pis.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(pis.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(pis.getLBR_TaxAmt()));
						}
						
						if (!pis.isTaxIncluded())
							grandTotal = grandTotal.add(pis.getLBR_TaxAmt());
					}
				}
				
				// COFINS
				MLBRDocLineCOFINS[] cofinsLines = MLBRDocLineCOFINS.getOfDetails(details);
				if (cofinsLines.length > 0) {
					MLBRDocLineCOFINS cofins = cofinsLines[0];
					
					if (cofins.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME));
							newOTax.setIsTaxIncluded(cofins.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(cofins.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(cofins.getLBR_TaxAmt()));
						}
						
						if (!cofins.isTaxIncluded())
							grandTotal = grandTotal.add(cofins.getLBR_TaxAmt());
					}
				}
				
				// Import Tax
				MLBRDocLineImportTax[] importTaxLines = MLBRDocLineImportTax.getOfDetails(details);
				if (importTaxLines.length > 0) {
					MLBRDocLineImportTax importTax = importTaxLines[0];
					
					if (importTax.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME));
							newOTax.setIsTaxIncluded(importTax.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(importTax.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(importTax.getLBR_TaxAmt()));
						}
						
						if (!importTax.isTaxIncluded())
							grandTotal = grandTotal.add(importTax.getLBR_TaxAmt());
					}
				}
				
				// ISSQN
				MLBRDocLineISSQN[] issqnLines = MLBRDocLineISSQN.getOfDetails(details);
				if (issqnLines.length > 0) {
					MLBRDocLineISSQN issqn = issqnLines[0];
					
					if (issqn.getLBR_TaxAmt() != null) {
						if (oTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME))) {
							MOrderTax newOTax = oTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME));
							newOTax.setIsTaxIncluded(issqn.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(issqn.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(issqn.getLBR_TaxAmt()));
						}
						
						if (!issqn.isTaxIncluded())
							grandTotal = grandTotal.add(issqn.getLBR_TaxAmt());
					}
				}
				
				// Retenções: deduzem do total, que é o valor a pagar ou a receber, e vão para o
				// imposto filho do tributo retido
				for (MLBRTaxLine tl : details.getWithholdings()) {
					MOrderTax whTax = whOTaxList.get(tl.getChild_Tax_ID(line.getC_Tax_ID()));
					if (whTax == null)
						continue;
					whTax.setIsTaxIncluded(false);
					whTax.setTaxBaseAmt(whTax.getTaxBaseAmt().add(tl.getLBR_TaxBaseAmt()));
					whTax.setTaxAmt(whTax.getTaxAmt().add(tl.getLBR_TaxAmt()));
					grandTotal = grandTotal.add(tl.getLBR_TaxAmt());
				}
			}
		}
		
		// Save changed taxes and delete zero amount ones
		List<MOrderTax> changedTaxes = new ArrayList<MOrderTax>(oTaxList.values());
		changedTaxes.addAll(whOTaxList.values());
		Iterator<MOrderTax> entries = changedTaxes.iterator();
		while (entries.hasNext()) {
		  MOrderTax newOTax = entries.next();
		  
		  if (newOTax.getTaxAmt().signum() == 0)
			  newOTax.delete(true, order.get_TrxName());
		  else if (!newOTax.save(order.get_TrxName()))
				return false;
		}
		
		// add surcharges (vOutro)
		grandTotal = grandTotal.add(getTotalSurcharges(order));
		
		// add freight (vFrete)
		grandTotal = grandTotal.add(getTotalFreight(order));
		
		// add insurance (vSeg)
		grandTotal = grandTotal.add(getTotalInsurance(order));
		
		// subtract discount (vDesc)
		grandTotal = grandTotal.subtract(getTotalDiscount(order));
		
		order.setTotalLines(totalLines);
		order.setGrandTotal(grandTotal);

		// keep pay schedule in sync with the recalculated grand total
		LBRPayScheduleSync.sync(order);

		return true;
	}

	@Override
	public boolean updateOrderTax(MTaxProvider provider, MOrderLine line) {
    	if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
    		return line.updateOrderTax(false);
    	return true;
	}

	@Override
	public boolean recalculateTax(MTaxProvider provider, MOrderLine line,
			boolean newRecord) {
		
		if (!newRecord && line.is_ValueChanged(MOrderLine.COLUMNNAME_C_Tax_ID) && !line.getParent().isProcessed())
		{
	    	if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
	    	{
				//	Recalculate Tax for old Tax
				if (!line.updateOrderTax(true))
					return false;
	    	}
		}
		return line.updateHeaderTax();
	}

	@Override
	public boolean updateHeaderTax(MTaxProvider provider, MOrderLine line) {
		// Update Order Header
		String sql = "UPDATE C_Order i"
			+ " SET TotalLines="
				+ "(SELECT COALESCE(SUM(LineNetAmt),0) FROM C_OrderLine il WHERE i.C_Order_ID=il.C_Order_ID) "
			+ "WHERE C_Order_ID=" + line.getC_Order_ID();
		int no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(1) #" + no);

		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);

		if (details == null) {
			if (line.isTaxIncluded())
				sql = "UPDATE C_Order i "
					+ " SET GrandTotal=TotalLines "
					+ "WHERE C_Order_ID=" + line.getC_Order_ID();
			else
				sql = "UPDATE C_Order i "
					+ " SET GrandTotal=TotalLines+"
						+ "(SELECT COALESCE(SUM(TaxAmt),0) FROM C_OrderTax it WHERE i.C_Order_ID=it.C_Order_ID) "
						+ "WHERE C_Order_ID=" + line.getC_Order_ID();
		} else {
			// Reload the order so the totals below are built from the lines
			// currently in the database (the caller may have just deleted one)
			MOrder order = new MOrder(line.getCtx(), line.getC_Order_ID(), line.get_TrxName());

			sql = "UPDATE C_Order i "
					+ " SET GrandTotal=TotalLines+"
						+ getHeaderAmtOverLines(order)
						+ " WHERE C_Order_ID=" + line.getC_Order_ID();
		}
		
		no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(2) #" + no);

		line.clearParent();
		return no == 1;
	}

	@Override
	public boolean calculateInvoiceTaxTotal(MTaxProvider provider,
			MInvoice invoice) {

		//	Lines
		BigDecimal totalLines = Env.ZERO;
		ArrayList<Integer> taxList = new ArrayList<Integer>();
		MInvoiceLine[] lines = invoice.getLines(true);
		for (int i = 0; i < lines.length; i++)
		{
			MInvoiceLine line = lines[i];
			totalLines = totalLines.add(line.getLineNetAmt());
			Integer taxID = new Integer(line.getC_Tax_ID());
			if (taxID > 0 && !taxList.contains(taxID))
			{
				MTax tax = new MTax(invoice.getCtx(), taxID, invoice.get_TrxName());
				
				if (!tax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
					continue;
				
				MInvoiceTax iTax = MInvoiceTax.get (line, invoice.getPrecision(), false, invoice.get_TrxName());	//	current Tax
				iTax.setIsTaxIncluded(invoice.isTaxIncluded());
				iTax.setC_TaxProvider_ID(tax.getC_TaxProvider_ID());
				if (!iTax.calculateTaxFromLines())
					return false;
				if (!iTax.save(invoice.get_TrxName()))
					return false;
				taxList.add(taxID);
			}
		}
		
		// Taxes
		Map<Integer, MInvoiceTax> iTaxList = new HashMap<Integer, MInvoiceTax>();
		// Retenções, pelo imposto filho: o tributo retido não ocupa o grupo do tributo próprio
		Map<Integer, MInvoiceTax> whITaxList = new HashMap<Integer, MInvoiceTax>();
		BigDecimal grandTotal = totalLines;

		MInvoiceTax[] taxes = invoice.getTaxes(true);
		for (int i = 0; i < taxes.length; i++)
		{
			MInvoiceTax iTax = taxes[i];
			String iTaxProviderCfg = iTax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass();
			if (iTaxProviderCfg == null || !iTax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER)) {
				if (!invoice.isTaxIncluded())
					grandTotal = grandTotal.add(iTax.getTaxAmt());
				continue;
			}
			
			MTax tax = new MTax(invoice.getCtx(), iTax.getC_Tax_ID(), invoice.get_TrxName());
			if (tax.isSummary())
			{
				MTax[] cTaxes = tax.getChildTaxes(false);
				for (int j = 0; j < cTaxes.length; j++)
				{
					MTax cTax = cTaxes[j];
					MInvoiceTax newITax = new MInvoiceTax(invoice.getCtx(), 0, invoice.get_TrxName());
					newITax.setAD_Org_ID(invoice.getAD_Org_ID());
					newITax.setC_Invoice_ID(invoice.getC_Invoice_ID());
					newITax.setC_TaxProvider_ID(provider.get_ID());
					newITax.setC_Tax_ID(cTax.getC_Tax_ID());
					newITax.setIsTaxIncluded(invoice.isTaxIncluded());
					newITax.setTaxBaseAmt(Env.ZERO);
					newITax.setTaxAmt(Env.ZERO);
					if (!newITax.save(invoice.get_TrxName()))
						return false;
					
					if (isWithholding(cTax))
						whITaxList.put(cTax.getC_Tax_ID(), newITax);
					else
						iTaxList.put(new Integer(cTax.get_ValueAsInt("LBR_TaxGroup_ID")), newITax);
				}
				if (!iTax.delete(true, invoice.get_TrxName()))
					return false;
				if (!iTax.save(invoice.get_TrxName()))
					return false;
			}
		}
		
		// LBR Taxes
		for (int i = 0; i < lines.length; i++)
		{
			MInvoiceLine line = lines[i];
			
			MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
			
			if (details != null) {
				// IBS/CBS
				MLBRDocLineIBSCBS[] ibscbsLines = MLBRDocLineIBSCBS.getOfDetails(details);
				if (ibscbsLines.length > 0) {
					MLBRDocLineIBSCBS ibsCbs = ibscbsLines[0];
					
					// IBS (UF)
					if (ibsCbs.getLBR_IBS_UF_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME));
							newITax.setIsTaxIncluded(ibsCbs.isLBR_IBS_UF_IsTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(ibsCbs.getLBR_IBS_UF_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_UF_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_UF_TaxAmt());
					}
					
					// IBS (Mun)
					if (ibsCbs.getLBR_IBS_Mun_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME));
							newITax.setIsTaxIncluded(ibsCbs.isLBR_IBS_Mun_IsTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(ibsCbs.getLBR_IBS_Mun_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_Mun_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_Mun_TaxAmt());
					}
					
					// CBS
					if (ibsCbs.getLBR_CBS_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME));
							newITax.setIsTaxIncluded(ibsCbs.isLBR_CBS_IsTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(ibsCbs.getLBR_CBS_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_CBS_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_CBS_TaxAmt());
					}
				}
				
				// IS
				MLBRDocLineIS[] isLines = MLBRDocLineIS.getOfDetails(details);
				if (isLines.length > 0) {
					MLBRDocLineIS is = isLines[0];
					
					if (is.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME));
							newITax.setIsTaxIncluded(is.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(is.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(is.getLBR_TaxAmt()));
						}
						
						if (!is.isTaxIncluded())
							grandTotal = grandTotal.add(is.getLBR_TaxAmt());
					}
				}
				
				// ICMS and ICMS-ST
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(details);
				if (icmsLines.length > 0) {
					MLBRDocLineICMS icms = icmsLines[0];
					
					// ICMS
					if (icms.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME));
							newITax.setIsTaxIncluded(icms.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(icms.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(icms.getLBR_TaxAmt()));
						}
						
						if (!icms.isTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_TaxAmt());
					}
					
					// ICMS-ST
					if (icms.getLBR_ICMSST_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME));
							newITax.setIsTaxIncluded(icms.isLBR_ICMSST_IsTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(icms.getLBR_ICMSST_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(icms.getLBR_ICMSST_TaxAmt()));
						}
						
						if (!icms.isLBR_ICMSST_IsTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_ICMSST_TaxAmt());
					}
				}
				
				// IPI
				MLBRDocLineIPI[] ipiLines = MLBRDocLineIPI.getOfDetails(details);
				if (ipiLines.length > 0) {
					MLBRDocLineIPI ipi = ipiLines[0];
					
					if (ipi.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME));
							newITax.setIsTaxIncluded(ipi.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(ipi.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(ipi.getLBR_TaxAmt()));
						}
					
						if (!ipi.isTaxIncluded())
							grandTotal = grandTotal.add(ipi.getLBR_TaxAmt());
					}
				}
				
				// PIS
				MLBRDocLinePIS[] pisLines = MLBRDocLinePIS.getOfDetails(details);
				if (pisLines.length > 0) {
					MLBRDocLinePIS pis = pisLines[0];
					
					if (pis.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME));
							newITax.setIsTaxIncluded(pis.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(pis.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(pis.getLBR_TaxAmt()));
						}
						
						if (!pis.isTaxIncluded())
							grandTotal = grandTotal.add(pis.getLBR_TaxAmt());
					}
				}
				
				// COFINS
				MLBRDocLineCOFINS[] cofinsLines = MLBRDocLineCOFINS.getOfDetails(details);
				if (cofinsLines.length > 0) {
					MLBRDocLineCOFINS cofins = cofinsLines[0];
					
					if (cofins.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME));
							newITax.setIsTaxIncluded(cofins.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(cofins.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(cofins.getLBR_TaxAmt()));
						}
						
						if (!cofins.isTaxIncluded())
							grandTotal = grandTotal.add(cofins.getLBR_TaxAmt());
					}
				}
				
				// Import Tax
				MLBRDocLineImportTax[] importTaxLines = MLBRDocLineImportTax.getOfDetails(details);
				if (importTaxLines.length > 0) {
					MLBRDocLineImportTax importTax = importTaxLines[0];
					
					if (importTax.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME));
							newITax.setIsTaxIncluded(importTax.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(importTax.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(importTax.getLBR_TaxAmt()));
						}
						
						if (!importTax.isTaxIncluded())
							grandTotal = grandTotal.add(importTax.getLBR_TaxAmt());
					}
				}
				
				// ISSQN
				MLBRDocLineISSQN[] issqnLines = MLBRDocLineISSQN.getOfDetails(details);
				if (issqnLines.length > 0) {
					MLBRDocLineISSQN issqn = issqnLines[0];
					
					if (issqn.getLBR_TaxAmt() != null) {
						if (iTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME))) {
							MInvoiceTax newITax = iTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME));
							newITax.setIsTaxIncluded(issqn.isTaxIncluded());
							newITax.setTaxBaseAmt(newITax.getTaxBaseAmt().add(issqn.getLBR_TaxBaseAmt()));
							newITax.setTaxAmt(newITax.getTaxAmt().add(issqn.getLBR_TaxAmt()));
						}
						
						if (!issqn.isTaxIncluded())
							grandTotal = grandTotal.add(issqn.getLBR_TaxAmt());
					}
				}
				
				// Retenções: deduzem do total, que é o valor a pagar ou a receber, e vão para o
				// imposto filho do tributo retido
				for (MLBRTaxLine tl : details.getWithholdings()) {
					MInvoiceTax whTax = whITaxList.get(tl.getChild_Tax_ID(line.getC_Tax_ID()));
					if (whTax == null)
						continue;
					whTax.setIsTaxIncluded(false);
					whTax.setTaxBaseAmt(whTax.getTaxBaseAmt().add(tl.getLBR_TaxBaseAmt()));
					whTax.setTaxAmt(whTax.getTaxAmt().add(tl.getLBR_TaxAmt()));
					grandTotal = grandTotal.add(tl.getLBR_TaxAmt());
				}
			}
		}
		
		// Save changed taxes and delete zero amount ones
		List<MInvoiceTax> changedTaxes = new ArrayList<MInvoiceTax>(iTaxList.values());
		changedTaxes.addAll(whITaxList.values());
		Iterator<MInvoiceTax> entries = changedTaxes.iterator();
		while (entries.hasNext()) {
		  MInvoiceTax newITax = entries.next();

		  if (newITax.getTaxAmt().signum() == 0)
			  newITax.delete(true, invoice.get_TrxName());
		  else if (!newITax.save(invoice.get_TrxName()))
				return false;
		}
		
		// add surcharges (vOutro)
		grandTotal = grandTotal.add(getTotalSurcharges(invoice));
		
		// add freight (vFrete)
		grandTotal = grandTotal.add(getTotalFreight(invoice));
		
		// add insurance (vSeg)
		grandTotal = grandTotal.add(getTotalInsurance(invoice));
		
		// subtract discount (vDesc)
		grandTotal = grandTotal.subtract(getTotalDiscount(invoice));
		
		invoice.setTotalLines(totalLines);
		invoice.setGrandTotal(grandTotal);

		// keep pay schedule in sync with the recalculated grand total
		LBRPayScheduleSync.sync(invoice);

		return true;
	}

	@Override
	public boolean updateInvoiceTax(MTaxProvider provider, MInvoiceLine line) {
		if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
    		return updateInvoiceTax(false, line, line.getPrecision(), line.get_TrxName());
    	return true;
	}

	@Override
	public boolean recalculateTax(MTaxProvider provider, MInvoiceLine line,
			boolean newRecord) {

		if (!newRecord && line.is_ValueChanged(MInvoiceLine.COLUMNNAME_C_Tax_ID) && !line.getParent().isProcessed())
		{
	    	if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
	    	{
				//	Recalculate Tax for old Tax
				if (!updateInvoiceTax(true, line, line.getPrecision(), line.get_TrxName()))
					return false;
	    	}
		}
		return line.updateHeaderTax();
	}

	@Override
	public boolean updateHeaderTax(MTaxProvider provider, MInvoiceLine line) {
		// Update Invoice Header
		String sql = "UPDATE C_Invoice i"
			+ " SET TotalLines="
				+ "(SELECT COALESCE(SUM(LineNetAmt),0) FROM C_InvoiceLine il WHERE i.C_Invoice_ID=il.C_Invoice_ID) "
			+ "WHERE C_Invoice_ID=" + line.getC_Invoice_ID();
		int no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(1) #" + no);

		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);

		if (details == null) {
			if (line.isTaxIncluded())
				sql = "UPDATE C_Invoice i "
					+ " SET GrandTotal=TotalLines "
					+ "WHERE C_Invoice_ID=" + line.getC_Invoice_ID();
			else
				sql = "UPDATE C_Invoice i "
					+ " SET GrandTotal=TotalLines+"
						+ "(SELECT COALESCE(SUM(TaxAmt),0) FROM C_InvoiceTax it WHERE i.C_Invoice_ID=it.C_Invoice_ID) "
						+ "WHERE C_Invoice_ID=" + line.getC_Invoice_ID();
		} else {
			// Reload the invoice so the totals below are built from the lines
			// currently in the database (the caller may have just deleted one)
			MInvoice invoice = new MInvoice(line.getCtx(), line.getC_Invoice_ID(), line.get_TrxName());

			sql = "UPDATE C_Invoice i "
					+ " SET GrandTotal=TotalLines+"
						+ getHeaderAmtOverLines(invoice)
						+ " WHERE C_Invoice_ID=" + line.getC_Invoice_ID();
		}
		
		no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(2) #" + no);

		line.clearParent();
		return no == 1;	
	}

	@Override
	public boolean calculateRMATaxTotal(MTaxProvider provider, MRMA rma) {
		//	Lines
		BigDecimal totalLines = Env.ZERO;
		ArrayList<Integer> taxList = new ArrayList<Integer>();
		MRMALine[] lines = rma.getLines(false);
		for (int i = 0; i < lines.length; i++)
		{
			MRMALine line = lines[i];
			totalLines = totalLines.add(line.getLineNetAmt());
			Integer taxID = new Integer(line.getC_Tax_ID());
			if (taxID > 0 && !taxList.contains(taxID))
			{
				MTax tax = new MTax(rma.getCtx(), taxID, rma.get_TrxName());
				if (tax.getC_TaxProvider_ID() == 0 ||
						!tax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
					continue;
				MRMATax oTax = MRMATax.get (line, rma.getPrecision(), false, rma.get_TrxName());	//	current Tax
				oTax.setIsTaxIncluded(rma.isTaxIncluded());
				oTax.setC_TaxProvider_ID(tax.getC_TaxProvider_ID());
				if (!oTax.calculateTaxFromLines())
					return false;
				if (!oTax.save(rma.get_TrxName()))
					return false;
				taxList.add(taxID);
			}
		}
		
		//	Taxes
		Map<Integer, MRMATax> rmaTaxList = new HashMap<Integer, MRMATax>();
		// Retenções, pelo imposto filho: o tributo retido não ocupa o grupo do tributo próprio
		Map<Integer, MRMATax> whRmaTaxList = new HashMap<Integer, MRMATax>();
		BigDecimal grandTotal = totalLines;
		MRMATax[] taxes = rma.getTaxes(true);
		for (int i = 0; i < taxes.length; i++)
		{
			MRMATax oTax = taxes[i];
			if (oTax.getC_TaxProvider_ID() == 0 ||
					!oTax.getC_TaxProvider().getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER)) {
				if (!rma.isTaxIncluded())
					grandTotal = grandTotal.add(oTax.getTaxAmt());
				continue;
			}
			MTax tax = new MTax(rma.getCtx(), oTax.getC_Tax_ID(), rma.get_TrxName());
			if (tax.isSummary())
			{
				MTax[] cTaxes = tax.getChildTaxes(false);
				for (int j = 0; j < cTaxes.length; j++)
				{
					MTax cTax = cTaxes[j];
					MRMATax newOTax = new MRMATax(rma.getCtx(), 0, rma.get_TrxName());
					newOTax.setAD_Org_ID(rma.getAD_Org_ID());
					newOTax.setM_RMA_ID(rma.getM_RMA_ID());
					newOTax.setC_TaxProvider_ID(provider.get_ID());
					newOTax.setC_Tax_ID(cTax.getC_Tax_ID());
					newOTax.setIsTaxIncluded(rma.isTaxIncluded());
					newOTax.setTaxBaseAmt(Env.ZERO);
					newOTax.setTaxAmt(Env.ZERO);
					if (!newOTax.save(rma.get_TrxName()))
						return false;

					if (isWithholding(cTax))
						whRmaTaxList.put(cTax.getC_Tax_ID(), newOTax);
					else
						rmaTaxList.put(new Integer(cTax.get_ValueAsInt("LBR_TaxGroup_ID")), newOTax);
				}
				if (!oTax.delete(true, rma.get_TrxName()))
					return false;
			}
		}		
		
		// LBR Taxes
		for (int i = 0; i < lines.length; i++)
		{
			MRMALine line = lines[i];
			
			MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);
			
			if (details != null) {
				// IBS/CBS
				MLBRDocLineIBSCBS[] ibscbsLines = MLBRDocLineIBSCBS.getOfDetails(details);
				if (ibscbsLines.length > 0) {
					MLBRDocLineIBSCBS ibsCbs = ibscbsLines[0];
					
					// IBS (UF)
					if (ibsCbs.getLBR_IBS_UF_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_UF_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_UF_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_UF_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_UF_TaxAmt());
					}
					
					// IBS (Mun)
					if (ibsCbs.getLBR_IBS_Mun_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_Mun_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_Mun_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_IBS_Mun_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_Mun_TaxAmt());
					}
					
					// CBS
					if (ibsCbs.getLBR_CBS_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_CBS_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_CBS_TaxAmt()));
						}
						
						if (!ibsCbs.isLBR_CBS_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_CBS_TaxAmt());
					}
				}
				
				// IS
				MLBRDocLineIS[] isLines = MLBRDocLineIS.getOfDetails(details);
				if (isLines.length > 0) {
					MLBRDocLineIS is = isLines[0];
					
					if (is.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME));
							newOTax.setIsTaxIncluded(is.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(is.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(is.getLBR_TaxAmt()));
						}
						
						if (!is.isTaxIncluded())
							grandTotal = grandTotal.add(is.getLBR_TaxAmt());
					}
				}
				
				// ICMS and ICMS-ST
				MLBRDocLineICMS[] icmsLines = MLBRDocLineICMS.getOfDetails(details);
				if (icmsLines.length > 0) {
					MLBRDocLineICMS icms = icmsLines[0];
					
					// ICMS
					if (icms.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME));
							newOTax.setIsTaxIncluded(icms.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(icms.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(icms.getLBR_TaxAmt()));
						}
						
						if (!icms.isTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_TaxAmt());
					}
					
					// ICMS-ST
					if (icms.getLBR_ICMSST_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME));
							newOTax.setIsTaxIncluded(icms.isLBR_ICMSST_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(icms.getLBR_ICMSST_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(icms.getLBR_ICMSST_TaxAmt()));
						}
						
						if (!icms.isLBR_ICMSST_IsTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_ICMSST_TaxAmt());
					}
				}
				
				// IPI
				MLBRDocLineIPI[] ipiLines = MLBRDocLineIPI.getOfDetails(details);
				if (ipiLines.length > 0) {
					MLBRDocLineIPI ipi = ipiLines[0];
					
					if (ipi.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME));
							newOTax.setIsTaxIncluded(ipi.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ipi.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ipi.getLBR_TaxAmt()));
						}
					
						if (!ipi.isTaxIncluded())
							grandTotal = grandTotal.add(ipi.getLBR_TaxAmt());
					}
				}
				
				// PIS
				MLBRDocLinePIS[] pisLines = MLBRDocLinePIS.getOfDetails(details);
				if (pisLines.length > 0) {
					MLBRDocLinePIS pis = pisLines[0];
					
					if (pis.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME));
							newOTax.setIsTaxIncluded(pis.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(pis.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(pis.getLBR_TaxAmt()));
						}
						
						if (!pis.isTaxIncluded())
							grandTotal = grandTotal.add(pis.getLBR_TaxAmt());
					}
				}
				
				// COFINS
				MLBRDocLineCOFINS[] cofinsLines = MLBRDocLineCOFINS.getOfDetails(details);
				if (cofinsLines.length > 0) {
					MLBRDocLineCOFINS cofins = cofinsLines[0];
					
					if (cofins.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME));
							newOTax.setIsTaxIncluded(cofins.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(cofins.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(cofins.getLBR_TaxAmt()));
						}
						
						if (!cofins.isTaxIncluded())
							grandTotal = grandTotal.add(cofins.getLBR_TaxAmt());
					}
				}
				
				// Import Tax
				MLBRDocLineImportTax[] importTaxLines = MLBRDocLineImportTax.getOfDetails(details);
				if (importTaxLines.length > 0) {
					MLBRDocLineImportTax importTax = importTaxLines[0];
					
					if (importTax.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME));
							newOTax.setIsTaxIncluded(importTax.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(importTax.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(importTax.getLBR_TaxAmt()));
						}
						
						if (!importTax.isTaxIncluded())
							grandTotal = grandTotal.add(importTax.getLBR_TaxAmt());
					}
				}
				
				// ISSQN
				MLBRDocLineISSQN[] issqnLines = MLBRDocLineISSQN.getOfDetails(details);
				if (issqnLines.length > 0) {
					MLBRDocLineISSQN issqn = issqnLines[0];
					
					if (issqn.getLBR_TaxAmt() != null) {
						if (rmaTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME))) {
							MRMATax newOTax = rmaTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME));
							newOTax.setIsTaxIncluded(issqn.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(issqn.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(issqn.getLBR_TaxAmt()));
						}
						
						if (!issqn.isTaxIncluded())
							grandTotal = grandTotal.add(issqn.getLBR_TaxAmt());
					}
				}
				
				// Retenções: deduzem do total, que é o valor a pagar ou a receber, e vão para o
				// imposto filho do tributo retido
				for (MLBRTaxLine tl : details.getWithholdings()) {
					MRMATax whTax = whRmaTaxList.get(tl.getChild_Tax_ID(line.getC_Tax_ID()));
					if (whTax == null)
						continue;
					whTax.setIsTaxIncluded(false);
					whTax.setTaxBaseAmt(whTax.getTaxBaseAmt().add(tl.getLBR_TaxBaseAmt()));
					whTax.setTaxAmt(whTax.getTaxAmt().add(tl.getLBR_TaxAmt()));
					grandTotal = grandTotal.add(tl.getLBR_TaxAmt());
				}
			}
		}
		
		// Save changed taxes and delete zero amount ones
		List<MRMATax> changedTaxes = new ArrayList<MRMATax>(rmaTaxList.values());
		changedTaxes.addAll(whRmaTaxList.values());
		Iterator<MRMATax> entries = changedTaxes.iterator();
		while (entries.hasNext()) {
		  MRMATax newOTax = entries.next();
		  
		  if (newOTax.getTaxAmt().signum() == 0)
			  newOTax.delete(true, rma.get_TrxName());
		  else if (!newOTax.save(rma.get_TrxName()))
				return false;
		}	
		
		// add surcharges (vOutro)
		grandTotal = grandTotal.add(getTotalSurcharges(rma));
		
		// add freight (vFrete)
		grandTotal = grandTotal.add(getTotalFreight(rma));
		
		// add insurance (vSeg)
		grandTotal = grandTotal.add(getTotalInsurance(rma));
		
		// subtract discount (vDesc)
		grandTotal = grandTotal.subtract(getTotalDiscount(rma));
		
		rma.setAmt(grandTotal);
		return true;	
	}

	@Override
	public boolean updateRMATax(MTaxProvider provider, MRMALine line) {
		if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
    		return updateRMATax(false, line, line.getPrecision(), line.get_TrxName());
    	return true;
	}

	@Override
	public boolean recalculateTax(MTaxProvider provider, MRMALine line,
			boolean newRecord) {

			if (!newRecord && line.is_ValueChanged(MRMALine.COLUMNNAME_C_Tax_ID) && !line.getParent().isProcessed())
			{
		    	if (provider.getC_TaxProviderCfg().getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
		    	{
					//	Recalculate Tax for old Tax
					if (!updateRMATax(true, line, line.getPrecision(), line.get_TrxName()))
						return false;
		    	}
			}
			return line.updateHeaderAmt();
	}

	@Override
	public boolean updateHeaderTax(MTaxProvider provider, MRMALine line) {
		// Update RMA Header
		String sql = "UPDATE M_RMA "
			+ " SET Amt="
			+ "(SELECT COALESCE(SUM(LineNetAmt),0) FROM M_RMALine WHERE M_RMA.M_RMA_ID=M_RMALine.M_RMA_ID) "
			+ "WHERE M_RMA_ID=?";
		int no = DB.executeUpdateEx(sql, new Object[]{line.getM_RMA_ID()}, line.get_TrxName());
		if (no != 1)
			s_log.warning("(1) #" + no);
		
		MLBRDocLineDetailsTax details = MLBRDocLineDetailsTax.getOfPO(line);

		if (details != null) {
			// Reload the RMA so the totals below are built from the lines
			// currently in the database (the caller may have just deleted one)
			MRMA rma = new MRMA(line.getCtx(), line.getM_RMA_ID(), line.get_TrxName());

			sql = "UPDATE M_RMA "
				+ " SET Amt="
				+ "(SELECT COALESCE(SUM(LineNetAmt),0) FROM M_RMALine WHERE M_RMA.M_RMA_ID=M_RMALine.M_RMA_ID)+"
				+ getHeaderAmtOverLines(rma)
				+ " WHERE M_RMA_ID=" + line.getM_RMA_ID();

			no = DB.executeUpdate(sql, line.get_TrxName());
			if (no != 1)
				s_log.warning("(2) #" + no);
		}

		line.clearParent();
		return no == 1;
	}

	@Override
	public String validateConnection(MTaxProvider provider, ProcessInfo pi)
			throws Exception {
		// TODO Auto-generated method stub
		s_log.log(Level.SEVERE, "DefaultTaxProvider: validateConnection(MTaxProvider provider, ProcessInfo pi)");
		return null;
	}

	/**
	 * LBR delegates the whole tax calculation and computes tax-included summary taxes from its own
	 * detail tables, so it handles this case correctly (see IDEMPIERE-6749 / IDEMPIERE-7069).
	 */
	@Override
	public boolean isTaxIncludedSummarySupported()
	{
		return true;
	}
	
	/**
	 * Recalculate invoice tax
	 * @param oldTax true if the old C_Tax_ID should be used
	 * @return true if success, false otherwise
	 */
	private boolean updateInvoiceTax(boolean oldTax, MInvoiceLine line, int precision, String trxName) {
		MInvoiceTax tax = MInvoiceTax.get (line, precision, oldTax, trxName);
		if (tax != null) {
			if (!tax.calculateTaxFromLines())
				return false;
		
			// red1 - solving BUGS #[ 1701331 ] , #[ 1786103 ]
			if (tax.getTaxAmt().signum() != 0) {
				if (!tax.save(trxName))
					return false;
			}
			else {
				if (!tax.is_new() && !tax.delete(false, trxName))
					return false;
			}
		}
		return true;
	}
	
	/**
	 * Recalculate RMA tax
	 * @param oldTax true if the old C_Tax_ID should be used
	 * @return true if success, false otherwise
	 */
	private boolean updateRMATax(boolean oldTax, MRMALine line, int precision, String trxName) 
    {
		MRMATax tax = MRMATax.get (line, precision, oldTax, trxName);
		if (tax != null) 
		{
			if (!tax.calculateTaxFromLines())
				return false;
			if (tax.getTaxAmt().signum() != 0) 
			{
				if (!tax.save(trxName))
					return false;
			}
			else 
			{
				if (!tax.is_new() && !tax.delete(false, trxName))
					return false;
			}
		}
		return true;
	}
	
	private PO[] getLines(PO po) {
		if (po == null)
			return null;
		
		if (po instanceof MOrder)
			return ((MOrder)po).getLines();
		else if (po instanceof MInvoice)
			return ((MInvoice)po).getLines();
		else if (po instanceof MRMA)
			return ((MRMA)po).getLines(false);
		
		return null;
	}
	
	/**
	 * 	Amount the header carries on top of TotalLines: taxes not included in the
	 * 	price plus freight, insurance and surcharges, minus discount. Mirrors what
	 * 	calculate*TaxTotal() adds to the grand total, so that saving or deleting a
	 * 	single line does not drop those amounts from the header.
	 * 	@param po document (order, invoice or RMA)
	 *	@return amount to add to TotalLines
	 */
	private BigDecimal getHeaderAmtOverLines(PO po) {
		return getTotalNotIncludedTaxAmt(po)
				.add(getTotalSurcharges(po))
				.add(getTotalFreight(po))
				.add(getTotalInsurance(po))
				.subtract(getTotalDiscount(po));
	}

	private BigDecimal getTotalNotIncludedTaxAmt(PO po) {
		BigDecimal totalTaxAmt = new BigDecimal( 0 );
		PO lines[] = getLines(po);

		if (lines == null)
			return totalTaxAmt;

		for (PO poLine : lines) {
			MLBRDocLineDetailsTax detail = MLBRDocLineDetailsTax.getOfPO(poLine);

			if (detail != null) {
				BigDecimal taxAmt = detail.getNotIncludedTaxAmt();
				totalTaxAmt = totalTaxAmt.add( taxAmt != null ? taxAmt : Env.ZERO );
			}
		}

		return totalTaxAmt;
	}

	/**
	 * 	Imposto filho de um tributo retido ({@link MLBRTaxName#isWithholding()})
	 */
	private static boolean isWithholding(MTax tax) {
		return MLBRTaxName.isWithholding(tax.getCtx(), tax.get_ValueAsInt("LBR_TaxName_ID"));
	}

	private BigDecimal getTotalSurcharges(PO po) {
		BigDecimal totalSurcharges = new BigDecimal( 0 );
		PO lines[] = getLines(po);
		
		for (PO poLine : lines) {
			MLBRDocLineDetailsTax detail = MLBRDocLineDetailsTax.getOfPO(poLine);
			
			if (detail != null) {
				BigDecimal surcharges = detail.getSurcharges();
				totalSurcharges = totalSurcharges.add( surcharges != null ? surcharges : Env.ZERO );
			}
		}
		
		return totalSurcharges;
	}
	
	private BigDecimal getTotalFreight(PO po) {
		BigDecimal totalFreight = new BigDecimal( 0 );
		PO lines[] = getLines(po);
		
		for (PO poLine : lines) {
			MLBRDocLineDetailsTax detail = MLBRDocLineDetailsTax.getOfPO(poLine);
			
			if (detail != null) {
				BigDecimal freight = detail.getFreightAmt();
				totalFreight = totalFreight.add( freight != null ? freight : Env.ZERO );
			}
		}
		
		return totalFreight;
	}
	
	private BigDecimal getTotalInsurance(PO po) {		
		BigDecimal totalInsurance = new BigDecimal( 0 );
		PO lines[] = getLines(po);
		
		for (PO poLine : lines) {
			MLBRDocLineDetailsTax detail = MLBRDocLineDetailsTax.getOfPO(poLine);
			
			if (detail != null) {
				BigDecimal insurance = detail.getInsuredAmount();
				totalInsurance = totalInsurance.add( insurance != null ? insurance : Env.ZERO );
			}
		}
		
		return totalInsurance;
	}
	
	/**
	 * 	Desconto dos detalhes que ainda não está no valor das linhas. O desconto impresso
	 * 	já está no preço da linha e não é deduzido de novo
	 */
	private BigDecimal getTotalDiscount(PO po) {
		BigDecimal totalDiscount = new BigDecimal( 0 );
		PO lines[] = getLines(po);
		
		for (PO poLine : lines) {
			MLBRDocLineDetailsTax detail = MLBRDocLineDetailsTax.getOfPO(poLine);
			
			if (detail != null)
				totalDiscount = totalDiscount.add(detail.getDiscountNotInLineAmt((BigDecimal) poLine.get_Value("LineNetAmt")));
		}
		
		return totalDiscount;
	}
}
