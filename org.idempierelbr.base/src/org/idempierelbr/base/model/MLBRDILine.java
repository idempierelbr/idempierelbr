package org.idempierelbr.base.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;

import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * Item da declaração de importação, com os valores e os tributos que a declaração calculou. A
 * linha da Nota Fiscal ligada a ele ({@code LBR_NotaFiscalLine.LBR_DI_Line_ID}) repete esses
 * valores: ver {@link MLBRDocLineDetails#getDILine()}.
 *
 * @author Alan Lescano
 */
public class MLBRDILine extends X_LBR_DI_Line {
	private static final long serialVersionUID = 1L;

	/** Tributos do item, lidos uma vez */
	private List<MLBRDILineTax> m_taxes = null;

	public MLBRDILine(Properties ctx, int LBR_DI_Line_ID, String trxName) {
		super(ctx, LBR_DI_Line_ID, trxName);
	}

	public MLBRDILine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	public MLBRDILine(MLBRDI di) {
		this(di.getCtx(), 0, di.get_TrxName());
		setAD_Org_ID(di.getAD_Org_ID());
		setLBR_DI_ID(di.getLBR_DI_ID());
	}

	public MLBRDI getParent() {
		return new MLBRDI(getCtx(), getLBR_DI_ID(), get_TrxName());
	}

	/** O item já está numa Nota Fiscal que não foi anulada? */
	public boolean hasActiveNotaFiscal() {
		return DB.getSQLValueEx(get_TrxName(), "SELECT COUNT(*) FROM LBR_NotaFiscalLine nfl "
				+ "INNER JOIN LBR_NotaFiscal nf ON (nf.LBR_NotaFiscal_ID=nfl.LBR_NotaFiscal_ID) "
				+ "WHERE nfl.LBR_DI_Line_ID=? AND nf.DocStatus NOT IN ('VO','RE')", getLBR_DI_Line_ID()) > 0;
	}

	/** Tributos do item */
	public List<MLBRDILineTax> getTaxes() {
		if (m_taxes == null)
			m_taxes = new Query(getCtx(), MLBRDILineTax.Table_Name, COLUMNNAME_LBR_DI_Line_ID + "=?", get_TrxName())
				.setParameters(getLBR_DI_Line_ID())
				.setOnlyActiveRecords(true)
				.setOrderBy(MLBRDILineTax.COLUMNNAME_LBR_DI_LineTax_ID)
				.list();
		return m_taxes;
	}

	/**
	 * @param taxType tributo (LBR_DI_TaxType)
	 * @return o tributo, ou null se a declaração não o calculou
	 */
	public MLBRDILineTax getTax(String taxType) {
		for (MLBRDILineTax tax : getTaxes())
			if (tax.getLBR_DI_TaxType().equals(taxType))
				return tax;
		return null;
	}

	/**
	 * Soma do valor aduaneiro, dos tributos federais e das despesas aduaneiras do item, que
	 * compõe a base do ICMS da importação (LC 87/1996, art. 13, V): valor da mercadoria, II, IPI,
	 * e "quaisquer outros impostos, taxas, contribuições e despesas aduaneiras" (PIS e COFINS
	 * importação, CIDE, direitos de defesa comercial, taxa do Siscomex e AFRMM). O ICMS entra
	 * depois, por dentro. O IBS e a CBS ficam de fora: quem os soma é a
	 * SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS.
	 */
	public BigDecimal getICMSBaseSum() {
		BigDecimal sum = zeroIfNull(getLBR_CustomsValue())
				.add(zeroIfNull(getLBR_SiscomexAmt()))
				.add(zeroIfNull(getLBR_AfrmmAmt()));

		for (MLBRDILineTax tax : getTaxes())
			if (!MLBRDILineTax.isIBSCBS(tax.getLBR_DI_TaxType()))
				sum = sum.add(tax.getTaxAmt());

		return sum;
	}

	private static BigDecimal zeroIfNull(BigDecimal value) {
		return value != null ? value : Env.ZERO;
	}
}
