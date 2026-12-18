package org.idempierelbr.nfe.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.compiere.model.I_C_TaxProvider;
import org.compiere.model.I_C_TaxProviderCfg;
import org.compiere.model.MTax;
import org.compiere.model.MTaxProvider;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDocLineCOFINS;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineIS;
import org.idempierelbr.base.model.MLBRDocLineISSQN;
import org.idempierelbr.base.model.MLBRDocLineImportTax;
import org.idempierelbr.base.model.MLBRDocLinePIS;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.MLBRNotaFiscalTax;
import org.idempierelbr.base.model.MLBRTax;
import org.idempierelbr.base.model.MLBRTaxLine;
import org.idempierelbr.base.model.MLBRTaxName;
import org.idempierelbr.nfe.util.NFeLineUtil;
import org.idempierelbr.tax.provider.TaxProviderFactory;

public class NFTaxProvider implements ITaxProviderNfe {
	/**	Logger			*/
	private static CLogger s_log = CLogger.getCLogger(NFTaxProvider.class);

	@Override
	public boolean calculateNFTaxTotal(MTaxProvider provider, MLBRNotaFiscal nf) {
		//	Lines
		BigDecimal totalLines = Env.ZERO;
		ArrayList<Integer> taxList = new ArrayList<Integer>();
		MLBRNotaFiscalLine[] lines = nf.getLines();
		for (int i = 0; i < lines.length; i++)
		{
			MLBRNotaFiscalLine line = lines[i];
			totalLines = totalLines.add(line.getLineNetAmt());
			Integer taxID = new Integer(line.getC_Tax_ID());
			if (taxID > 0 && !taxList.contains(taxID))
			{
				MTax tax = new MTax(nf.getCtx(), taxID, nf.get_TrxName());
				if (tax.getC_TaxProvider_ID() == 0 || !isLBRTaxProvider(tax.getC_TaxProvider()))
					continue;
				MLBRNotaFiscalTax nfTax = MLBRNotaFiscalTax.get (line, nf.getPrecision(), false, nf.get_TrxName());	//	current Tax
				nfTax.setIsTaxIncluded(nf.isTaxIncluded());
				nfTax.setC_TaxProvider_ID(tax.getC_TaxProvider_ID());
				if (!nfTax.calculateTaxFromLines())
					return false;
				if (!nfTax.save(nf.get_TrxName()))
					return false;
				taxList.add(taxID);
			}
		}
		
		// Taxes
		Map<Integer, MLBRNotaFiscalTax> nfTaxList = new HashMap<Integer, MLBRNotaFiscalTax>();
		// Retenções, pelo imposto filho: o tributo retido não ocupa o grupo do tributo próprio
		Map<Integer, MLBRNotaFiscalTax> whNfTaxList = new HashMap<Integer, MLBRNotaFiscalTax>();
		BigDecimal grandTotal = totalLines;

		MLBRNotaFiscalTax[] taxes = nf.getTaxes(true);
		for (int i = 0; i < taxes.length; i++)
		{
			MLBRNotaFiscalTax nfTax = taxes[i];
			if (nfTax.getC_TaxProvider_ID() == 0 || !isLBRTaxProvider(nfTax.getC_TaxProvider())) {
				if (!nf.isTaxIncluded())
					grandTotal = grandTotal.add(nfTax.getTaxAmt());
				continue;
			}
			
			MTax tax = new MTax(nf.getCtx(), nfTax.getC_Tax_ID(), nf.get_TrxName());
			if (tax.isSummary())
			{
				MTax[] cTaxes = tax.getChildTaxes(false);
				for (int j = 0; j < cTaxes.length; j++)
				{
					MTax cTax = cTaxes[j];
					MLBRNotaFiscalTax newNFTax = new MLBRNotaFiscalTax(nf.getCtx(), 0, nf.get_TrxName());
					newNFTax.setAD_Org_ID(nf.getAD_Org_ID());
					newNFTax.setLBR_NotaFiscal_ID(nf.getLBR_NotaFiscal_ID());
					newNFTax.setC_TaxProvider_ID(provider.get_ID());
					newNFTax.setC_Tax_ID(cTax.getC_Tax_ID());
					newNFTax.setIsTaxIncluded(nf.isTaxIncluded());
					newNFTax.setTaxBaseAmt(Env.ZERO);
					newNFTax.setTaxAmt(Env.ZERO);
					if (!newNFTax.save(nf.get_TrxName()))
						return false;
					
					int LBR_TaxName_ID = cTax.get_ValueAsInt("LBR_TaxName_ID");
					if (MLBRTaxName.isWithholding(nf.getCtx(), LBR_TaxName_ID))
						whNfTaxList.put(cTax.getC_Tax_ID(), newNFTax);
					else
						nfTaxList.put(new Integer(cTax.get_ValueAsInt("LBR_TaxGroup_ID")), newNFTax);
				}
				if (!nfTax.delete(true, nf.get_TrxName()))
					return false;
				if (!nfTax.save(nf.get_TrxName()))
					return false;
			}
		}
		
		// IBS/CBS/IS que compõem o total a partir de 2027 (vNFTot), somados ao preço ou extraídos
		// dele: o valor da nota (vNF) é o total sem eles
		BigDecimal ibscbsInTotal = Env.ZERO;
		
		// LBR Taxes
		for (int i = 0; i < lines.length; i++)
		{
			MLBRNotaFiscalLine line = lines[i];
			
			MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);
			
			if (details != null) {
				ibscbsInTotal = ibscbsInTotal.add(details.getIBSCBSInTotalAmt());
				
				// IBS/CBS
				MLBRDocLineIBSCBS[] ibsCbsLines = MLBRDocLineIBSCBS.getOfDetails(details);
				if (ibsCbsLines.length > 0) {
					MLBRDocLineIBSCBS ibsCbs = ibsCbsLines[0];
					
					// IBS UF
					if (ibsCbs.getLBR_IBS_UF_TaxAmt() != null) {
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_UF_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_UF_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_UF_TaxAmt()));
						}
					
						if (!ibsCbs.isLBR_IBS_UF_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_UF_TaxAmt());
					}
					
					// IBS Mun
					if (ibsCbs.getLBR_IBS_Mun_TaxAmt() != null) {
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IBS_MUN_NAME));
							newOTax.setIsTaxIncluded(ibsCbs.isLBR_IBS_Mun_IsTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(ibsCbs.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(ibsCbs.getLBR_IBS_Mun_TaxAmt()));
						}
					
						if (!ibsCbs.isLBR_IBS_Mun_IsTaxIncluded())
							grandTotal = grandTotal.add(ibsCbs.getLBR_IBS_Mun_TaxAmt());
					}
					
					// CBS
					if (ibsCbs.getLBR_CBS_TaxAmt() != null) {
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_CBS_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IS_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMS_NAME));
							newOTax.setIsTaxIncluded(icms.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(icms.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(icms.getLBR_TaxAmt()));
						}
						
						if (!icms.isTaxIncluded())
							grandTotal = grandTotal.add(icms.getLBR_TaxAmt());
					}
					
					// ICMS-ST
					if (icms.getLBR_ICMSST_TaxAmt() != null) {
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ICMSST_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_IPI_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_PIS_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_COFINS_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_II_NAME));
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
						if (nfTaxList.containsKey(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME))) {
							MLBRNotaFiscalTax newOTax = nfTaxList.get(MLBRTax.getTaxGroupID(MLBRTax.TAX_GROUP_ISSQN_NAME));
							newOTax.setIsTaxIncluded(issqn.isTaxIncluded());
							newOTax.setTaxBaseAmt(newOTax.getTaxBaseAmt().add(issqn.getLBR_TaxBaseAmt()));
							newOTax.setTaxAmt(newOTax.getTaxAmt().add(issqn.getLBR_TaxAmt()));
						}
						
						if (!issqn.isTaxIncluded())
							grandTotal = grandTotal.add(issqn.getLBR_TaxAmt());
					}
				}
				
				// Retenções: informadas nos impostos da NF (grupo retTrib), sem deduzir do
				// valor da nota (vNF), que é o bruto
				for (MLBRTaxLine tl : details.getWithholdings()) {
					MLBRNotaFiscalTax whTax = whNfTaxList.get(tl.getChild_Tax_ID(line.getC_Tax_ID()));
					if (whTax == null)
						continue;
					whTax.setIsTaxIncluded(false);
					whTax.setTaxBaseAmt(whTax.getTaxBaseAmt().add(tl.getLBR_TaxBaseAmt()));
					whTax.setTaxAmt(whTax.getTaxAmt().add(tl.getLBR_TaxAmt()));
				}
			}
		}
		
		// Save changed taxes and delete zero amount ones
		List<MLBRNotaFiscalTax> changedTaxes = new ArrayList<MLBRNotaFiscalTax>(nfTaxList.values());
		changedTaxes.addAll(whNfTaxList.values());
		Iterator<MLBRNotaFiscalTax> entries = changedTaxes.iterator();
		while (entries.hasNext()) {
		  MLBRNotaFiscalTax newNFTax = entries.next();
		  
		  if (newNFTax.getTaxAmt().signum() == 0)
			  newNFTax.delete(true, nf.get_TrxName());
		  else if (!newNFTax.save(nf.get_TrxName()))
				return false;
		}
		
		// add surcharges (vOutro)
		grandTotal = grandTotal.add(nf.getTotalSurcharges());
		
		// add freight (vFrete)
		grandTotal = grandTotal.add(nf.getTotalFreight());
		
		// add insurance (vSeg)
		grandTotal = grandTotal.add(nf.getTotalInsurance());
		
		// subtract discount (vDesc)
		// O desconto impresso já está no valor das linhas
		grandTotal = grandTotal.subtract(nf.getDiscountNotInLines());
		
		nf.setTotalLines(totalLines);
		nf.setGrandTotal(grandTotal);
		// Valor da nota (vNF): sem o IBS/CBS/IS, que a partir de 2027 vai no vNFTot (NT 2025.002-RTC,
		// regras W16-10 e W60-10). Até 2026, igual ao total
		nf.setLBR_vNF(grandTotal.subtract(ibscbsInTotal));
		return true;	
	}

	@Override
	public boolean updateNFTax(MTaxProvider provider, MLBRNotaFiscalLine line) {
		if (isLBRTaxProvider(provider))
			return line.updateNFTax(false);
    	return true;
	}

	@Override
	public boolean recalculateTax(MTaxProvider provider, MLBRNotaFiscalLine line,
			boolean newRecord) {
		
		if (!newRecord && line.is_ValueChanged(MLBRNotaFiscalLine.COLUMNNAME_C_Tax_ID) && !line.getParent().isProcessed())
		{
	    	if (isLBRTaxProvider(provider))
	    	{
				//	Recalculate Tax for old Tax
				if (!line.updateNFTax(true))
					return false;
	    	}
		}
		
		NFeLineUtil lineUtil = new NFeLineUtil(line);
		return lineUtil.updateHeaderTax();
	}

	@Override
	public boolean updateHeaderTax(MTaxProvider provider, MLBRNotaFiscalLine line) {
		// Update NF Header
		String sql = "UPDATE LBR_NotaFiscal i"
			+ " SET TotalLines="
				+ "(SELECT COALESCE(SUM(LineNetAmt),0) FROM LBR_NotaFiscalLine il WHERE i.LBR_NotaFiscal_ID=il.LBR_NotaFiscal_ID) "
			+ "WHERE LBR_NotaFiscal_ID=" + line.getLBR_NotaFiscal_ID();
		int no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(1) #" + no);

		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(line);		

		if (details == null) {
			if (line.isTaxIncluded())
				sql = "UPDATE LBR_NotaFiscal i "
					+ " SET GrandTotal=TotalLines, LBR_vNF=TotalLines "
					+ "WHERE LBR_NotaFiscal_ID=" + line.getLBR_NotaFiscal_ID();
			else
				sql = "UPDATE LBR_NotaFiscal i "
					+ " SET GrandTotal=TotalLines+"
						+ "(SELECT COALESCE(SUM(TaxAmt),0) FROM LBR_NotaFiscalTax it WHERE i.LBR_NotaFiscal_ID=it.LBR_NotaFiscal_ID), "
					+ "LBR_vNF=TotalLines+"
						+ "(SELECT COALESCE(SUM(TaxAmt),0) FROM LBR_NotaFiscalTax it WHERE i.LBR_NotaFiscal_ID=it.LBR_NotaFiscal_ID) "
						+ "WHERE LBR_NotaFiscal_ID=" + line.getLBR_NotaFiscal_ID();
		} else {
			// Soma todas as linhas gravadas, como o calculateNFTaxTotal: gravar ou excluir uma linha
			// não pode tirar do total os impostos, o frete, o seguro e as despesas das outras (quem
			// chamou pode ter acabado de excluir uma). O mesmo que o getHeaderAmtOverLines do pedido
			BigDecimal overLines = Env.ZERO;
			BigDecimal ibscbsInTotal = Env.ZERO;
			for (MLBRNotaFiscalLine nfLine : new MLBRNotaFiscal(line.getCtx(), line.getLBR_NotaFiscal_ID(), line.get_TrxName()).getLines()) {
				MLBRDocLineDetailsNfe lineDetails = MLBRDocLineDetailsNfe.getOfPO(nfLine);
				if (lineDetails == null)
					continue;

				// Valor da nota: bruto, sem deduzir as retenções
				overLines = overLines.add(lineDetails.getNotIncludedTaxAmt())
						.subtract(lineDetails.getWithholdingAmt())
						.add(zeroIfNull(lineDetails.getSurcharges()))
						.add(zeroIfNull(lineDetails.getFreightAmt()))
						.add(zeroIfNull(lineDetails.getInsuredAmount()))
						.subtract(lineDetails.getDiscountNotInLineAmt(nfLine.getLineNetAmt()));
				ibscbsInTotal = ibscbsInTotal.add(lineDetails.getIBSCBSInTotalAmt());
			}

			// O vNF fica sem o IBS/CBS/IS que, a partir de 2027, compõe o total (vNFTot)
			sql = "UPDATE LBR_NotaFiscal i "
					+ " SET GrandTotal=TotalLines+" + overLines
					+ ", LBR_vNF=TotalLines+" + overLines.subtract(ibscbsInTotal)
						+ " WHERE LBR_NotaFiscal_ID=" + line.getLBR_NotaFiscal_ID();
		}
		
		no = DB.executeUpdate(sql, line.get_TrxName());
		if (no != 1)
			s_log.warning("(2) #" + no);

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
	
	private static BigDecimal zeroIfNull(BigDecimal amt) {
		return amt != null ? amt : Env.ZERO;
	}

	private boolean isLBRTaxProvider(I_C_TaxProvider i_C_TaxProvider) {
		if (i_C_TaxProvider == null)
			return false;
		
		I_C_TaxProviderCfg cfg = i_C_TaxProvider.getC_TaxProviderCfg();
		
		if (cfg == null)
			return false;
		
		String cfgClass = cfg.getTaxProviderClass();
		
		if (cfgClass == null)
			return false;
		
		if (cfgClass.equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
			return true;
		
		return false;
	}
}
