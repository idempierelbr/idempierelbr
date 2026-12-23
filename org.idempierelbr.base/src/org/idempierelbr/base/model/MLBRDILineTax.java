package org.idempierelbr.base.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

/**
 * Tributo do item da declaração de importação, como a declaração o calculou.
 *
 * @author Alan Lescano
 */
public class MLBRDILineTax extends X_LBR_DI_LineTax {
	private static final long serialVersionUID = 1L;

	public MLBRDILineTax(Properties ctx, int LBR_DI_LineTax_ID, String trxName) {
		super(ctx, LBR_DI_LineTax_ID, trxName);
	}

	public MLBRDILineTax(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Valor do tributo que vai para a Nota Fiscal: o devido menos o suspenso. O valor a recolher
	 * não serve, porque numa retificação ele é só a diferença ainda não paga.
	 */
	public BigDecimal getTaxAmt() {
		return getLBR_DueAmt().subtract(getLBR_SuspendedAmt());
	}

	/** O tributo (LBR_DI_TaxType) é a CBS ou uma das parcelas do IBS? */
	public static boolean isIBSCBS(String taxType) {
		return LBR_DI_TAXTYPE_CBS.equals(taxType) || LBR_DI_TAXTYPE_IBSEstadual.equals(taxType)
				|| LBR_DI_TAXTYPE_IBSMunicipal.equals(taxType);
	}

	/**
	 * Tributo da declaração que corresponde a um imposto do LBR (LBR_TaxName).
	 *
	 * @return o tributo, ou null se a declaração não calcula esse imposto (ICMS, por exemplo)
	 */
	public static String getTaxTypeOfTaxName(String taxName) {
		if (taxName == null)
			return null;

		switch (taxName.trim().toUpperCase()) {
			case "II":			return LBR_DI_TAXTYPE_ImpostoDeImportaçãoII;
			case "IPI":			return LBR_DI_TAXTYPE_IPI;
			case "PISPROD":		return LBR_DI_TAXTYPE_PIS_Importação;
			case "COFINSPROD":	return LBR_DI_TAXTYPE_COFINS_Importação;
			case "CBS":			return LBR_DI_TAXTYPE_CBS;
			case "IBSUF":		return LBR_DI_TAXTYPE_IBSEstadual;
			case "IBSMUN":		return LBR_DI_TAXTYPE_IBSMunicipal;
			default:			return null;
		}
	}
}
