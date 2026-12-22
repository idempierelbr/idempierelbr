package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.Query;

/**
 * Credencial do Portal Único Siscomex, por organização. O par Client-Id/Client-Secret é gerado
 * por um representante do importador no próprio Portal, com o perfil IMPEXP.
 *
 * @author Alan Lescano
 */
public class MLBRPUCOMEXConfig extends X_LBR_PUCOMEXConfig {
	private static final long serialVersionUID = 1L;

	/** Portal Único em produção */
	public static final String URL_PRODUCTION = "https://portalunico.siscomex.gov.br";

	/** Ambiente de treinamento (validação das empresas) do Portal Único */
	public static final String URL_TRAINING = "https://val.portalunico.siscomex.gov.br";

	public MLBRPUCOMEXConfig(Properties ctx, int LBR_PUCOMEXConfig_ID, String trxName) {
		super(ctx, LBR_PUCOMEXConfig_ID, trxName);
	}

	public MLBRPUCOMEXConfig(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Configuração da organização ou, sem ela, a do tenant (organização *).
	 *
	 * @return a configuração, ou null se não houver nenhuma ativa
	 */
	public static MLBRPUCOMEXConfig get(Properties ctx, int AD_Org_ID, String trxName) {
		return new Query(ctx, Table_Name, "AD_Org_ID IN (0,?)", trxName)
			.setParameters(AD_Org_ID)
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.setOrderBy("AD_Org_ID DESC, " + COLUMNNAME_LBR_PUCOMEXConfig_ID)
			.first();
	}

	public boolean isProduction() {
		return LBR_NFEENV_Production.equals(getLBR_NFeEnv());
	}

	/** Endereço do Portal no ambiente da configuração, sem barra no fim */
	public String getBaseURL() {
		return isProduction() ? URL_PRODUCTION : URL_TRAINING;
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		// Copiados da tela do Portal, costumam vir com espaço nas pontas
		if (getLBR_ClientID() != null)
			setLBR_ClientID(getLBR_ClientID().trim());
		if (getLBR_ClientSecret() != null)
			setLBR_ClientSecret(getLBR_ClientSecret().trim());

		return true;
	}
}
