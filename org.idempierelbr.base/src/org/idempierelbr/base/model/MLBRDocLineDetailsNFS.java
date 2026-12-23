package org.idempierelbr.base.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.PO;

/**
 * 	Detalhes da NFS-e. Existia porque a classe do documento ficava em outro plugin; hoje não
 * 	acrescenta nada à {@link MLBRDocLineDetails} e é mantida pelos plugins que a usam.
 *
 * 	@deprecated use {@link MLBRDocLineDetails}, com {@link MLBRDocLineDetails#getOfPO} e
 * 		{@link MLBRDocLineDetails#createFromPO}
 */
@Deprecated
public class MLBRDocLineDetailsNFS extends MLBRDocLineDetailsTax {
	/**
	 * 
	 */
	private static final long serialVersionUID = 5436412104911684345L;

	/**
	 *  Default Constructor
	 *  @param Properties ctx
	 *  @param int ID (0 create new)
	 *  @param String trx
	 */
	public MLBRDocLineDetailsNFS (Properties ctx, int LBR_DocLine_Details_ID, String trxName)
	{
		super (ctx, LBR_DocLine_Details_ID, trxName);
	}

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRDocLineDetailsNFS (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}
	
	/**
	 * 	Create new Doc Line Details record from a given PO.
	 * 	@param po line
	 *	@return existing details of the line or a new one, not saved
	 */
	public static MLBRDocLineDetailsNFS createFromPO (PO po)
	{
		MLBRDocLineDetailsNFS details = getOfPO(po);
		
		if (details == null) {
			details = new MLBRDocLineDetailsNFS(po.getCtx(), 0, po.get_TrxName());
			details.setPO(po);
		}
		
		return details;
	}
	
	/**
	 * 	Get Brazilian Doc Line Details of a given PO.
	 * 	@param po persistent object
	 *	@return details or null
	 */
	public static MLBRDocLineDetailsNFS getOfPO (PO po)
	{
		int LBR_DocLine_Details_ID = getIDOfPO(po);
		return LBR_DocLine_Details_ID > 0 ? new MLBRDocLineDetailsNFS(po.getCtx(), LBR_DocLine_Details_ID, po.get_TrxName()) : null;
	}
}
