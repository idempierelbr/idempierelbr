package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;

import org.compiere.model.Query;
import org.compiere.util.DB;

/**
 * Declaração de importação: a DUIMP, trazida da API do Portal Único Siscomex, ou uma DI digitada.
 *
 * @author Alan Lescano
 */
public class MLBRDI extends X_LBR_DI {
	private static final long serialVersionUID = 1L;

	public MLBRDI(Properties ctx, int LBR_DI_ID, String trxName) {
		super(ctx, LBR_DI_ID, trxName);
	}

	public MLBRDI(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Declaração do tenant pelo número, sem formatação.
	 *
	 * @return a declaração, ou null se ainda não foi importada nem digitada
	 */
	public static MLBRDI getByDocumentNo(Properties ctx, String number, String trxName) {
		return new Query(ctx, Table_Name, COLUMNNAME_LBR_DI_No + "=?", trxName)
			.setParameters(number)
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.setOrderBy(COLUMNNAME_LBR_DI_ID)
			.first();
	}

	/** Itens ativos da declaração, na ordem do número do item */
	public List<MLBRDILine> getLines() {
		return new Query(getCtx(), MLBRDILine.Table_Name, COLUMNNAME_LBR_DI_ID + "=?", get_TrxName())
			.setParameters(getLBR_DI_ID())
			.setOnlyActiveRecords(true)
			.setOrderBy(MLBRDILine.COLUMNNAME_Line)
			.list();
	}

	/**
	 * Nota Fiscal já gerada desta declaração, fora as anuladas.
	 *
	 * @return número da nota, ou null se não houver nenhuma
	 */
	public String getActiveNotaFiscalNo() {
		return DB.getSQLValueStringEx(get_TrxName(), "SELECT MAX(nf.DocumentNo) FROM LBR_NotaFiscal nf "
				+ "INNER JOIN LBR_NotaFiscalLine nfl ON (nfl.LBR_NotaFiscal_ID=nf.LBR_NotaFiscal_ID) "
				+ "INNER JOIN LBR_DI_Line dil ON (dil.LBR_DI_Line_ID=nfl.LBR_DI_Line_ID) "
				+ "WHERE dil.LBR_DI_ID=? AND nf.DocStatus NOT IN ('VO','RE')", getLBR_DI_ID());
	}

	public boolean isDUIMP() {
		return LBR_DI_DOCTYPE_DUIMP.equals(getLBR_DI_DocType());
	}
}
