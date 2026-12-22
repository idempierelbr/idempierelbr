package org.idempierelbr.nfe.util;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.MBPartner;
import org.compiere.util.CLogger;
import org.idempierelbr.base.model.I_LBR_DI;
import org.idempierelbr.base.model.MLBRDI;
import org.idempierelbr.base.model.MLBRDILine;
import org.idempierelbr.base.model.MLBRNotaFiscalDI;
import org.idempierelbr.base.util.RemoverAcentos;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.beans.AdicoesDI;
import org.idempierelbr.nfe.beans.DeclaracaoDI;

public class NFeDIUtil {
	protected transient CLogger	log = CLogger.getCLogger (getClass());
	private MLBRNotaFiscalDI nfeDI;
	
	public NFeDIUtil(MLBRNotaFiscalDI di) {
		if (di == null)
			throw new AdempiereException("MLBRNotaFiscalDI não pode ser null");
		
		this.nfeDI = di;
	}

	public DeclaracaoDI getDIBean( ) {
		
		I_LBR_DI di = nfeDI.getLBR_DI_Addition().getLBR_DI();

		DeclaracaoDI diBean = new DeclaracaoDI();

		diBean.setnDI( di.getLBR_DI_No() );
		diBean.setdDI((new SimpleDateFormat("yyyy-MM-dd")).format( di.getDateDoc()) );
		diBean.setxLocDesemb( di.getC_City().getName() );
		diBean.setUFDesemb( di.getC_Region().getName() );
		diBean.setdDesemb( (new SimpleDateFormat("yyyy-MM-dd")).format(di.getLBR_ClearanceDate()) );
		diBean.setTpViaTransp( di.getLBR_DI_TranspType() );
		if ( diBean.getTpViaTransp().equals("1") ) {
			BigDecimal afrmmAmt = nfeDI.getLBR_AfrmmAmt();
			if ( afrmmAmt != null ) {
				diBean.setvAFRMM( TextUtil.bigdecimalToString(nfeDI.getLBR_AfrmmAmt() ) );
			} else {
				diBean.setvAFRMM("0.00");
			}
		}
		diBean.setTpIntermedio( di.getLBR_DI_MediationImpType() );
		diBean.setcExportador( nfeDI.getLBR_DI_Addition().getLBR_BP_Exporter().getValue() );
		
		return diBean;
	}
	
	public AdicoesDI getAdditionBean() {
		AdicoesDI adiBean = new AdicoesDI();
		
		adiBean.setnAdicao( Integer.toString( nfeDI.getLBR_DI_Addition().getSeqNo() ) );
		adiBean.setnSeqAdic( Integer.toString( nfeDI.getLBR_DI_AdditionProd().getSeqNo() ) );
		I_C_BPartner manufacturer = nfeDI.getLBR_DI_Addition().getLBR_BP_Manufacturer();
		
		if ( manufacturer.getC_BPartner_ID() != 0 ) {
			adiBean.setcFabricante( manufacturer.getValue() );
		} else {
			adiBean.setcFabricante( nfeDI.getLBR_DI_Addition().getLBR_BP_Exporter().getValue());
		}
		
		return adiBean;
	}

	/**
	 * Declaração de importação de uma linha da nota gerada a partir do item da DUIMP
	 * ({@code LBR_NotaFiscalLine.LBR_DI_Line_ID}).
	 *
	 * @throws AdempiereException se faltar um campo que a NF-e exige
	 */
	public static DeclaracaoDI getDIBean(MLBRDILine diLine) {
		MLBRDI di = diLine.getParent();
		String prefix = "Declaração de Importação " + di.getLBR_DI_No() + ": ";

		if (di.getLBR_ClearanceDate() == null)
			throw new AdempiereException(prefix + "informe a Data de Desembaraço");
		if (diLine.getLBR_BP_Exporter_ID() <= 0)
			throw new AdempiereException(prefix + "informe o Exportador do item " + diLine.getLine());

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

		DeclaracaoDI diBean = new DeclaracaoDI();
		diBean.setnDI(di.getLBR_DI_No());
		diBean.setdDI(dateFormat.format(di.getDateDoc()));
		diBean.setxLocDesemb(RemoverAcentos.remover(di.getC_City().getName()));
		diBean.setUFDesemb(di.getC_Region().getName());
		diBean.setdDesemb(dateFormat.format(di.getLBR_ClearanceDate()));
		diBean.setTpViaTransp(di.getLBR_DI_TranspType());
		if (MLBRDI.LBR_DI_TRANSPTYPE_Maritima.equals(di.getLBR_DI_TranspType()))
			diBean.setvAFRMM(TextUtil.bigdecimalToString(diLine.getLBR_AfrmmAmt()));
		diBean.setTpIntermedio(di.getLBR_DI_MediationImpType());

		// Adquirente (conta e ordem) ou encomendante
		if (!MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorContaPropria.equals(di.getLBR_DI_MediationImpType())) {
			String CNPJ = di.getLBR_BP_Buyer_ID() <= 0 ? "" : TextUtil.removeCNPJMask(
					new MBPartner(di.getCtx(), di.getLBR_BP_Buyer_ID(), di.get_TrxName()).get_ValueAsString("LBR_CNPJ"));
			if (CNPJ.isEmpty() || di.getLBR_BP_BuyerLocation_ID() <= 0)
				throw new AdempiereException(prefix + "informe o adquirente ou encomendante, com CNPJ e endereço");
			diBean.setCNPJ(CNPJ);
			diBean.setUFTerceiro(di.getLBR_BP_BuyerLocation().getC_Location().getC_Region().getName());
		}

		String exporter = diLine.getLBR_BP_Exporter().getValue();
		diBean.setcExportador(exporter);

		AdicoesDI adiBean = new AdicoesDI();
		if (diLine.getLBR_DI_AdditionNo() > 0)
			adiBean.setnAdicao(Integer.toString(diLine.getLBR_DI_AdditionNo()));
		adiBean.setnSeqAdic(Integer.toString(diLine.getLine()));
		adiBean.setcFabricante(diLine.getLBR_BP_Manufacturer_ID() > 0 ? diLine.getLBR_BP_Manufacturer().getValue()
				: exporter);
		diBean.addAdi(adiBean);

		return diBean;
	}

}
