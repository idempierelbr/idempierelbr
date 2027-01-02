package org.idempierelbr.nfe.devolucao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.compiere.model.MDocType;
import org.compiere.model.Query;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.X_LBR_CFOPLine;

/**
 * Tipos de documento de autorização de devolução que servem para um motivo.
 * <p>
 * Não há cadastro que ligue o tipo ao motivo. Quem diz para que o tipo serve são os CFOP que a
 * empresa configurou nele (LBR_CFOPLine): o de conserto tem 5.915, o de consignação 5.918.
 */
public final class TipoDocumentoDevolucao {

	private static final Map<String, MotivoDevolucao> MOTIVO_DO_CFOP = Map.of("915", MotivoDevolucao.CONSERTO, "918",
			MotivoDevolucao.CONSIGNACAO, "919", MotivoDevolucao.CONSIGNACAO_SIMBOLICA, "949", MotivoDevolucao.RECUSA);

	private TipoDocumentoDevolucao() {
	}

	/**
	 * @param compra true para a devolução ao fornecedor, false para a do cliente
	 * @return os tipos configurados para o motivo; se não houver nenhum, os que não são de outro
	 *         motivo. Em ordem de nome
	 */
	public static List<MDocType> getTipos(Properties ctx, int AD_Org_ID, boolean compra, MotivoDevolucao motivo,
			String trxName) {
		List<MDocType> tipos = new Query(ctx, MDocType.Table_Name,
				"DocBaseType=? AND DocSubTypeSO=? AND AD_Org_ID IN (0,?)", trxName)
			.setParameters(compra ? MDocType.DOCBASETYPE_PurchaseOrder : MDocType.DOCBASETYPE_SalesOrder,
					MDocType.DOCSUBTYPESO_ReturnMaterial, AD_Org_ID)
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.setOrderBy("Name")
			.list();

		List<MDocType> doMotivo = new ArrayList<MDocType>();
		List<MDocType> semMotivo = new ArrayList<MDocType>();

		for (MDocType tipo : tipos) {
			Map<MotivoDevolucao, Integer> motivos = getMotivos(tipo);

			if (motivos.containsKey(motivo))
				doMotivo.add(tipo);
			else if (motivos.isEmpty())
				semMotivo.add(tipo);
		}

		return doMotivo.isEmpty() ? semMotivo : doMotivo;
	}

	private static Map<MotivoDevolucao, Integer> getMotivos(MDocType tipo) {
		Map<MotivoDevolucao, Integer> motivos = new HashMap<MotivoDevolucao, Integer>();
		List<X_LBR_CFOPLine> linhas = new Query(tipo.getCtx(), X_LBR_CFOPLine.Table_Name, "C_DocType_ID=?",
				tipo.get_TrxName())
			.setParameters(tipo.get_ID())
			.setOnlyActiveRecords(true)
			.list();

		for (X_LBR_CFOPLine linha : linhas) {
			String cfop = new MLBRCFOP(tipo.getCtx(), linha.getLBR_CFOP_ID(), tipo.get_TrxName()).getValue();

			if (cfop == null || cfop.length() < 3)
				continue;

			MotivoDevolucao motivo = MOTIVO_DO_CFOP.get(cfop.substring(cfop.length() - 3));

			if (motivo == null && CFOPDevolucao.isDevolucao(cfop))
				motivo = MotivoDevolucao.DEVOLUCAO;

			if (motivo != null)
				motivos.merge(motivo, 1, Integer::sum);
		}

		return motivos;
	}
}
