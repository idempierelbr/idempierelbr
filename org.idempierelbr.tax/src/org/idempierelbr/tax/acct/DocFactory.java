package org.idempierelbr.tax.acct;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.adempiere.base.DefaultDocumentFactory;
import org.adempiere.base.IDocFactory;
import org.adempiere.exceptions.DBException;
import org.compiere.acct.Doc;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MMatchPO;
import org.compiere.model.MTable;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.tax.cost.AcquisitionCost;

public class DocFactory implements IDocFactory {
	private final static CLogger s_log = CLogger.getCLogger(DefaultDocumentFactory.class);

	@Override
	public Doc getDocument(MAcctSchema as, int AD_Table_ID, int Record_ID,
			String trxName) {
		
		String tableName = MTable.getTableName(Env.getCtx(), AD_Table_ID);
		Doc doc = null;
		StringBuffer sql = new StringBuffer("SELECT * FROM ")
			.append(tableName)
			.append(" WHERE ").append(tableName).append("_ID=? AND Processed='Y'");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql.toString(), trxName);
			pstmt.setInt (1, Record_ID);
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				doc = getDocument(as, AD_Table_ID, rs, trxName);
			}
			else
				s_log.severe("Not Found: " + tableName + "_ID=" + Record_ID);
		}
		catch (Exception e)
		{
			s_log.log (Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return doc;
	}

	@Override
	public Doc getDocument(MAcctSchema as, int AD_Table_ID, ResultSet rs,
			String trxName) {
		
		Doc doc = null;
		String tableName = MTable.getTableName(Env.getCtx(), AD_Table_ID);
		
		if (tableName.equals(MInvoice.Table_Name)) {
			doc = new Doc_Invoice(as, rs, trxName);
		} else if (tableName.equals(MInOut.Table_Name)) {
			// O custo do recebimento vem do C_OrderLine.PriceCost, que o LBR recalcula quando
			// mudam os detalhes ou os impostos da linha do pedido de compra. Linhas ainda sem
			// PriceCost (pedidos anteriores a essa regra) são preenchidas aqui.
			try {
				AcquisitionCost.fillPriceCostOfReceipt(rs.getInt(MInOut.COLUMNNAME_M_InOut_ID), trxName);
			} catch (SQLException e) {
				throw new DBException(e);
			}
			doc = new org.compiere.acct.Doc_InOut(as, rs, trxName);
		} else if (tableName.equals(MMatchPO.Table_Name)) {
			// Idem para o custo do pedido na correspondência pedido x recebimento
			try {
				AcquisitionCost.fillPriceCost(rs.getInt(MMatchPO.COLUMNNAME_C_OrderLine_ID), trxName);
			} catch (SQLException e) {
				throw new DBException(e);
			}
			doc = new org.compiere.acct.Doc_MatchPO(as, rs, trxName);
		}
		
		return doc;
	}

}
