package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MLocation;
import org.compiere.model.MOrgInfo;
import org.compiere.model.Query;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.idempierelbr.base.util.BPartnerUtil;
import org.idempierelbr.base.util.NFeContingency;

/**
 * Período de emissão de NF-e ou NFC-e em contingência de uma organização.
 *
 * <p>Enquanto o período estiver em vigor (Data de Entrada até a Data de Saída, ou
 * sem Data de Saída), a nota preparada na organização sai com a forma de emissão
 * ({@code ide/tpEmis}), a data de entrada ({@code ide/dhCont}) e a justificativa
 * ({@code ide/xJust}) do período. Ver {@link #applyTo(MLBRNotaFiscal)}.
 *
 * <p>Regras: MOC 7.0, Anexo III (Contingência NF-e) e Anexo IV (Contingência NFC-e).
 *
 * @author Alan Lescano
 */
public class MLBRNFeContingency extends X_LBR_NFeContingency {

	private static final long serialVersionUID = -3407921556483526361L;

	public MLBRNFeContingency(Properties ctx, int LBR_NFeContingency_ID, String trxName) {
		super(ctx, LBR_NFeContingency_ID, trxName);
	}

	public MLBRNFeContingency(Properties ctx, String LBR_NFeContingency_UU, String trxName) {
		super(ctx, LBR_NFeContingency_UU, trxName);
	}

	public MLBRNFeContingency(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Período em vigor na data para a organização e o modelo.
	 *
	 * @param ctx contexto
	 * @param AD_Org_ID organização emitente
	 * @param model modelo (55 ou 65)
	 * @param when data e hora de referência
	 * @param trxName transação
	 * @return período ou null se a emissão é normal
	 */
	public static MLBRNFeContingency getActive(Properties ctx, int AD_Org_ID, String model, Timestamp when,
			String trxName) {
		if (AD_Org_ID <= 0 || Util.isEmpty(model, true) || when == null)
			return null;

		String where = COLUMNNAME_AD_Org_ID + "=? AND " + COLUMNNAME_LBR_NFeModel + "=?"
				+ " AND " + COLUMNNAME_LBR_ContingencyDate + "<=?"
				+ " AND (" + COLUMNNAME_LBR_ContingencyEndDate + " IS NULL OR " + COLUMNNAME_LBR_ContingencyEndDate + ">?)";

		return new Query(ctx, Table_Name, where, trxName)
				.setParameters(AD_Org_ID, model, when, when)
				.setClient_ID()
				.setOnlyActiveRecords(true)
				.setOrderBy(COLUMNNAME_LBR_ContingencyDate + " DESC")
				.first();
	}

	/**
	 * Define a forma de emissão com que a nota vai ser gerada agora. Chamado no
	 * preparar, antes de gerar o XML.
	 *
	 * <p>A nota já gerada em EPEC (com o evento registrado), FS-DA ou NFC-e off-line
	 * continua nessa forma e com a mesma entrada em contingência: o DANFE pode ter
	 * sido entregue, e ela é transmitida depois à SEFAZ de origem com a mesma chave.
	 * As demais seguem o período em vigor na organização, ou voltam à emissão normal.
	 *
	 * @param nf nota emitida pela própria organização
	 */
	public static void applyTo(MLBRNotaFiscal nf) {
		String model = nf.getLBR_NFeModel();
		if (!MLBRNotaFiscal.MODEL_NFE.equals(model) && !MLBRNotaFiscal.MODEL_NFCE.equals(model))
			return;

		String current = nf.getLBR_NFeTpEmis();
		if (NFeContingency.isPrintedBeforeAuthorization(current) && nf.getLBR_ContingencyDate() != null
				&& !Util.isEmpty(nf.getLBR_NFeID(), true)
				&& (!NFeContingency.TPEMIS_EPEC.equals(current) || hasRegisteredEPEC(nf)))
			return;

		MLBRNFeContingency contingency = getActive(nf.getCtx(), nf.getAD_Org_ID(), model,
				new Timestamp(System.currentTimeMillis()), nf.get_TrxName());

		if (contingency == null) {
			nf.setLBR_NFeTpEmis(NFeContingency.TPEMIS_NORMAL);
			nf.setLBR_ContingencyDate(null);
			nf.setLBR_ContingencyReason(null);
		} else {
			nf.setLBR_NFeTpEmis(contingency.getLBR_NFeTpEmis());
			nf.setLBR_ContingencyDate(contingency.getLBR_ContingencyDate());
			nf.setLBR_ContingencyReason(contingency.getLBR_ContingencyReason());
		}
	}

	/**
	 * @return true se o EPEC da chave atual da nota já foi registrado no Ambiente Nacional
	 */
	public static boolean hasRegisteredEPEC(MLBRNotaFiscal nf) {
		if (Util.isEmpty(nf.getLBR_NFeID(), true))
			return false;

		return getRegisteredEPEC(nf) != null;
	}

	/**
	 * @return a linha do evento EPEC registrado para a chave atual da nota, ou null
	 */
	public static MLBRNotaFiscalEventLine getRegisteredEPEC(MLBRNotaFiscal nf) {
		String where = MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NotaFiscal_ID + "=?"
				+ " AND " + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeID + "=?"
				+ " AND " + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeEventType + "=?"
				+ " AND " + MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NFeStatus + " IN ('135','136')";

		return new Query(nf.getCtx(), MLBRNotaFiscalEventLine.Table_Name, where, nf.get_TrxName())
				.setParameters(nf.get_ID(), nf.getLBR_NFeID(), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_EPEC)
				.setOrderBy(MLBRNotaFiscalEventLine.COLUMNNAME_LBR_NotaFiscalEventLine_ID + " DESC")
				.first();
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		if (getAD_Org_ID() <= 0) {
			log.saveError("Error", "A contingência vale para um estabelecimento: escolha a organização emitente.");
			return false;
		}

		String reason = getLBR_ContingencyReason() == null ? "" : getLBR_ContingencyReason().trim();
		String error = NFeContingency.validateJustification(reason);
		if (error != null) {
			log.saveError("Error", error);
			return false;
		}
		setLBR_ContingencyReason(reason);

		error = NFeContingency.validate(getLBR_NFeModel(), getLBR_NFeTpEmis(), getOrgRegionCode());
		if (error != null) {
			log.saveError("Error", error);
			return false;
		}

		if (getLBR_ContingencyEndDate() != null && !getLBR_ContingencyEndDate().after(getLBR_ContingencyDate())) {
			log.saveError("Error", Msg.getElement(getCtx(), COLUMNNAME_LBR_ContingencyEndDate)
					+ " precisa ser posterior à " + Msg.getElement(getCtx(), COLUMNNAME_LBR_ContingencyDate) + ".");
			return false;
		}

		if (isActive()) {
			MLBRNFeContingency other = getOverlapping();
			if (other != null) {
				String start = DisplayType.getDateFormat(DisplayType.DateTime, Env.getLanguage(getCtx()))
						.format(other.getLBR_ContingencyDate());
				log.saveError("Error", "Já existe uma contingência para esta organização e este modelo, com entrada em "
						+ start + ", em um período que se sobrepõe a este. Preencha a Data de Saída daquela antes.");
				return false;
			}
		}

		return true;
	}

	/**
	 * @return código IBGE da UF da organização, ou vazio se ela não tiver endereço com cidade
	 */
	private String getOrgRegionCode() {
		MOrgInfo orgInfo = MOrgInfo.get(getCtx(), getAD_Org_ID(), get_TrxName());
		if (orgInfo == null || orgInfo.getC_Location_ID() <= 0)
			return "";

		return BPartnerUtil.getRegionCode(new MLocation(getCtx(), orgInfo.getC_Location_ID(), get_TrxName()));
	}

	/**
	 * Outro período ativo da mesma organização e modelo que se cruza com este. Sem
	 * esta checagem, o preparar não teria como escolher entre os dois.
	 *
	 * @return período conflitante ou null
	 */
	private MLBRNFeContingency getOverlapping() {
		StringBuilder where = new StringBuilder(COLUMNNAME_AD_Org_ID + "=? AND " + COLUMNNAME_LBR_NFeModel + "=?"
				+ " AND " + COLUMNNAME_LBR_NFeContingency_ID + "<>?"
				+ " AND (" + COLUMNNAME_LBR_ContingencyEndDate + " IS NULL OR " + COLUMNNAME_LBR_ContingencyEndDate + ">?)");

		Object[] params;
		if (getLBR_ContingencyEndDate() == null) {
			params = new Object[] { getAD_Org_ID(), getLBR_NFeModel(), get_ID(), getLBR_ContingencyDate() };
		} else {
			where.append(" AND " + COLUMNNAME_LBR_ContingencyDate + "<?");
			params = new Object[] { getAD_Org_ID(), getLBR_NFeModel(), get_ID(), getLBR_ContingencyDate(),
					getLBR_ContingencyEndDate() };
		}

		return new Query(getCtx(), Table_Name, where.toString(), get_TrxName())
				.setParameters(params)
				.setClient_ID()
				.setOnlyActiveRecords(true)
				.first();
	}
}
