package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;

/**
 * Alíquotas efetivas do IBS e da CBS do Simples Nacional (pIBSSN e pCBSSN, NT 2026.005) por
 * organização, anexo da LC 123/2006 e período.
 *
 * <p>São dados do contribuinte: saem da Tabela de Alíquotas Efetivas do Simples Nacional do
 * PGDAS-D e mudam todo mês, com a receita bruta dos últimos 12 meses. O registro da organização
 * vale antes do registro da organização * (0).
 */
public class MLBRSNRate extends X_LBR_SNRate {

	private static final long serialVersionUID = 4021668712503399184L;

	public MLBRSNRate(Properties ctx, int LBR_SNRate_ID, String trxName) {
		super(ctx, LBR_SNRate_ID, trxName);
	}

	public MLBRSNRate(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Alíquota efetiva vigente na data.
	 *
	 * @param ctx contexto
	 * @param AD_Client_ID empresa
	 * @param AD_Org_ID organização emitente
	 * @param anexo anexo da LC 123/2006 (LBR_SNAnexo)
	 * @param date data do documento
	 * @param trxName transação
	 * @return alíquota ou null se não houver alíquota vigente
	 */
	public static MLBRSNRate get(Properties ctx, int AD_Client_ID, int AD_Org_ID, String anexo, Timestamp date,
			String trxName) {
		if (anexo == null || date == null)
			return null;

		Timestamp day = TimeUtil.getDay(date);
		String where = COLUMNNAME_AD_Client_ID + "=?"
				+ " AND " + COLUMNNAME_AD_Org_ID + " IN (0,?)"
				+ " AND " + COLUMNNAME_LBR_SNAnexo + "=?"
				+ " AND " + COLUMNNAME_ValidFrom + "<=?"
				+ " AND " + COLUMNNAME_ValidTo + ">=?";

		return new Query(ctx, Table_Name, where, trxName)
				.setParameters(AD_Client_ID, AD_Org_ID, anexo, day, day)
				.setOnlyActiveRecords(true)
				.setOrderBy(COLUMNNAME_AD_Org_ID + " DESC, " + COLUMNNAME_ValidFrom + " DESC")
				.first();
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		if (getValidTo().before(getValidFrom())) {
			log.saveError("Error", Msg.parseTranslation(getCtx(), "@ValidTo@ < @ValidFrom@"));
			return false;
		}

		if (getLBR_CBSSN_TaxRate().signum() < 0
				|| (getLBR_IBSSN_TaxRate() != null && getLBR_IBSSN_TaxRate().signum() < 0)) {
			log.saveError("Error", "Informe as alíquotas efetivas em percentual, sem sinal, como saem no PGDAS-D.");
			return false;
		}

		// Duas alíquotas do mesmo anexo e organização com períodos que se cruzam deixam a busca ambígua
		String sql = "SELECT COUNT(*) FROM " + Table_Name
				+ " WHERE " + COLUMNNAME_AD_Client_ID + "=?"
				+ " AND " + COLUMNNAME_AD_Org_ID + "=?"
				+ " AND " + COLUMNNAME_LBR_SNAnexo + "=?"
				+ " AND " + COLUMNNAME_IsActive + "='Y'"
				+ " AND " + COLUMNNAME_LBR_SNRate_ID + "<>?"
				+ " AND " + COLUMNNAME_ValidTo + ">=?"
				+ " AND " + COLUMNNAME_ValidFrom + "<=?";
		int count = DB.getSQLValueEx(get_TrxName(), sql, getAD_Client_ID(), getAD_Org_ID(), getLBR_SNAnexo(),
				get_ID(), getValidFrom(), getValidTo());

		if (isActive() && count > 0) {
			log.saveError("Error", "Já existe alíquota efetiva do Simples Nacional desta organização e deste anexo "
					+ "com período que se cruza com o deste registro. Corrija o período (Válido De e Válido Até).");
			return false;
		}

		return true;
	}
}
