/******************************************************************************
 * Copyright (C) 2011 Kenos Assessoria e Consultoria de Sistemas Ltda         *
 * Copyright (C) 2011 Ricardo Santana                                         *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.idempierelbr.sped.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;

import org.compiere.model.MProduct;
import org.compiere.model.MTable;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.util.TextUtil;


/**
 * 	Model for LBR_FactFiscal
 * 
 * 	@author Pablo Boff Pigozzo
 * 
 *  Adapted for iDempiereLBR by
 *  @author Claudemir Todo Bom <claudemir@todobom.com>
 *  @author Arthur Melo <aomelo@live.com>
 */
public class MLBRFactFiscal extends X_LBR_FactFiscal
{
	/**
	 * 
	 */
	private static final long serialVersionUID = -3815825114834183520L;

	/**	
	 * Logger			
	 */
	private static CLogger log = CLogger.getCLogger(MLBRFactFiscal.class);
	
	/**
	 * 	Serial
	 */
	
	
	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *  @param trxName transaction
	 */
	public MLBRFactFiscal (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MLBRADI

	/**
	 * 	Número do documento de importação. A visão só conhece a declaração digitada na aba da nota:
	 * 	na nota gerada da DUIMP, o número vem do item da declaração ligado à linha.
	 */
	@Override
	public String getLBR_DI_No ()
	{
		String number = super.getLBR_DI_No();
		// Sem Nota Fiscal, a visão traz na linha o ID da linha da fatura
		if (number != null || getLBR_NotaFiscal_ID() <= 0)
			return number;

		return DB.getSQLValueStringEx(get_TrxName(), "SELECT di.LBR_DI_No FROM LBR_NotaFiscalLine nfl "
				+ "INNER JOIN LBR_DI_Line dil ON (dil.LBR_DI_Line_ID=nfl.LBR_DI_Line_ID) "
				+ "INNER JOIN LBR_DI di ON (di.LBR_DI_ID=dil.LBR_DI_ID) "
				+ "WHERE nfl.LBR_NotaFiscalLine_ID=?", getLBR_NotaFiscalLine_ID());
	}	//	getLBR_DI_No

	public static MLBRFactFiscal[] get(Properties ctx, int LBR_NotaFiscal_ID, String trxName) throws Exception
	{
		return get (ctx, null, null, null, null, LBR_NotaFiscal_ID, trxName);
	}
	
	/**
	 * Retornar Fatos Fiscais de acorodo com os parâmetros abaixo
	 * 
	 * @param ctx
	 * @param DateFrom
	 * @param DateTo 
	 * @param AD_Org_ID Organização ou NULL para todas
	 * @param IsSOTrx Transação de Venda/Compra ou NULL para amabas
	 * @param TrxName transação do BD 
	 * @return
	 */
	public static MLBRFactFiscal[] get(Properties ctx, Timestamp DateFrom, Timestamp DateTo, Integer AD_Org_ID, Boolean IsSOTrx, String trxName) throws Exception
	{
		return get (ctx, DateFrom, DateTo, new Integer[]{AD_Org_ID}, IsSOTrx, -1, trxName); 
	}	//	MLBRFactFiscal
	
	/**
	 * Retornar Fatos Fiscais de acordo com os parâmetros abaixo
	 * 
	 * @param ctx
	 * @param DateFrom
	 * @param DateTo 
	 * @param AD_Org_IDs Array com um conjunto de organizações ou NULL para todas
	 * @param IsSOTrx Transação de Venda/Compra ou NULL para amabas
	 * @param TrxName transação do BD 
	 * @return
	 */
	public static MLBRFactFiscal[] get (Properties ctx, Timestamp DateFrom, Timestamp DateTo, Integer[] AD_Org_IDs, Boolean IsSOTrx, int LBR_NotaFiscal_ID, String trxName) throws Exception
	{
		log.info("init MLBRFactFiscal[] get");
	    //	Client
		String whereClause = " AD_Client_ID = ? ";
		
 		//	Organizações (2000000, 2000001...) ou (2000000) ou TODAS(null)
		if (AD_Org_IDs != null && AD_Org_IDs.length > 0)
		{
			whereClause += " AND AD_Org_ID IN (";			
			for(int x = 0; x < AD_Org_IDs.length; x++)
			{
				// Ultimo elemento, fecha ()s
				if(x == AD_Org_IDs.length -1)
					whereClause += AD_Org_IDs[x] + ")";
				
				// senao só add novo ID e ,
				else 
					whereClause += AD_Org_IDs[x] + ",";
				
			}
		}
		
		//	Transação de Venda/Compra
		if (IsSOTrx != null)
		{
			whereClause += " AND lbr_nfe_operationtype = " + (IsSOTrx.booleanValue() ? "1" : "0"); 
			
		}
		
		//	Nota Fiscal
		if (LBR_NotaFiscal_ID > 0)
		{
			whereClause += " AND LBR_NotaFiscal_ID=" + LBR_NotaFiscal_ID; 
			
		}
		
		// 	Intervalo de Datas: se for venda, usa a DateDoc(mesma data contábil) 
		// 		senão a lbr_DateInOut(data da entrada efetiva do material no sistema e contabilidade)
		if (DateFrom != null && DateTo != null) {
			Calendar c = Calendar.getInstance(); 
			c.setTime(DateTo);
			c.add(Calendar.DATE, 1);
			Timestamp nextDateTo = new Timestamp ( c.getTime().getTime() );
			
			whereClause += " AND ( ";

			whereClause += " ( lbr_nfe_operationtype='1' AND DateDoc >= " 
					+ DB.TO_DATE (DateFrom) + " AND DateDoc < " + DB.TO_DATE (nextDateTo) + " ) ";
			
			whereClause += " OR " ;

			whereClause += " ( lbr_nfe_operationtype='0' AND DateDelivered >= " 
					+ DB.TO_DATE (DateFrom) + " AND DateDelivered < " + DB.TO_DATE (nextDateTo) + " ) ";
			
			whereClause += " ) ";

		
		}
		
		// 	Transação de venda só trazer nfe transmitida
		whereClause += " AND ((lbr_nfe_operationtype = '1' AND lbr_nfeid IS NOT NULL) OR lbr_nfe_operationtype='0') ";
		
		// 	Order By (Date, LBR_NotaFiscal_ID, C_Invoice_ID, Line): as linhas de um documento ficam juntas,
		// 	inclusive as das faturas sem Nota Fiscal
		String orderBy = " (CASE WHEN lbr_nfe_operationtype='1' THEN DateDoc ELSE DateDelivered END), LBR_NotaFiscal_ID, C_Invoice_ID, Line ";
		
		// 	Query
		MTable table = MTable.get(ctx, MLBRFactFiscal.Table_Name);
		Query q = new Query(ctx, table, whereClause.toString(), trxName);
		q.setOrderBy(orderBy);
		
		// 	Parametros
		q.setParameters(new Object[] { Env.getAD_Client_ID(ctx) });
		log.info(" whereclause = " + whereClause);
		// 	Convert to array
		List<MLBRFactFiscal> list = q.list();
		MLBRFactFiscal[] facts = new MLBRFactFiscal[list.size()];
		return list.toArray(facts);
	}	//	MLBRFactFiscal
	
	
	/**
	 * 		Monta o código do Produto concatenando o NCM,
	 * 	para os casos que o NCM é diferente para alguns fornecedores
	 */
	@Override
	public String getProductValue ()
	{
//		TODO: Verificar se a melhor forma é concatenar o NCM
//				para casos q a compra/venda foi feite com NCM
//				diferente do cadastro do produto.
//		if (getlbr_NCMName() != null && !getlbr_NCMName().isEmpty())
//			return TextUtil.retiraEspecial (super.getProductValue()) + "-" + TextUtil.retiraEspecial (getlbr_NCMName());
		//
		return super.getProductValue();
	}	//	getProductValue
	
	/**
	 * 		IE - Inscrição Estadual
	 * 	Trata a informação nos casos de Isenção de IE
	 */
	public String getLBR_IE ()
	{
		String ie = super.getLBR_IE();
		if ( ie == null
				|| ie.isEmpty()
				|| ie.toUpperCase().indexOf("ISENT") > 0)
			return "";
		//
		return TextUtil.toNumeric (ie.trim());
	}	//	getlbr_BPIE
	
	// Getters para campos não presentes no dicionário

	public boolean isCancelled() {
		// FIXME: verificar também a situação da NFe
		boolean isCancelled = ! ( getDocStatus().equals("CO") || getDocStatus().equals("CL") );

		return isCancelled;
	}

	/**
	 * NF-e sem autorização de uso: o documento pode estar concluído no sistema e a
	 * NF-e ter sido cancelada (101), denegada ou rejeitada na SEFAZ.
	 * <p>
	 * Com a situação preenchida, só 100 (autorizada) e 150 (autorizada fora de
	 * prazo) valem. Sem situação, só a NF-e/NFC-e emitida pela própria organização
	 * é tida como não autorizada (nunca foi transmitida); documento de terceiro
	 * lançado sem protocolo continua valendo.
	 */
	public boolean isNFeNotAuthorized() {
		String status = getLBR_NFeStatus();
		if (status != null && !status.trim().isEmpty())
			return !("100".equals(status.trim()) || "150".equals(status.trim()));

		return isLBR_IsDocIssuedByOrg() && ("55".equals(getLBR_NFeModel()) || "65".equals(getLBR_NFeModel()));
	}

	public boolean isService() {
		
		return this.getProductType().equals( PRODUCTTYPE_Service )  || getC_Charge_ID() > 0;
	}

	public String getLBR_ItemTypeBR() {
		return getLBR_ItemTypeBR( getProductType() , isPurchased() , isSold() );
	}
	
	public static String getLBR_ItemTypeBR( MProduct product ) {
		return getLBR_ItemTypeBR( product.getProductType() , product.isPurchased() , product.isSold() );
	}
	
	public static String getLBR_ItemTypeBR( String productType , boolean purchased , boolean sold ) {

		if ( productType.equals(PRODUCTTYPE_Asset) )
			// imobilizado
			return "08";
		else if ( productType.equals(PRODUCTTYPE_Service) )
			// serviço
			return "09";
		else if ( productType.equals(PRODUCTTYPE_ExpenseType) )
			// uso e consumo
			return "07";
		else if ( productType.equals(PRODUCTTYPE_Item) ) {
			if ( purchased && sold ) 
				// revenda
				return "00";
			else if ( purchased && !sold )
				// matéria prima
				return "01";
			else if ( !purchased && sold )
				// FIXME: detectar "subproduto" (5)
				// acabado
				return "04";
			else {
				// FIXME: decidir entre "em processo" (3) e "intermediario" (6)
				return "06";
			}
		}
		// FIXME: detectar outras situações 

		// Outros
		return "99";

	}

	/** Valores da linha, lidos dos detalhes na primeira consulta */
	private TotalIBSCBS.Liquido lineAmounts = null;

	/**
	 * Valor dos produtos, desconto, frete, seguro e outras despesas da linha, como vão no XML da
	 * NF-e: sem sinal e, a partir de 2027, sem o IBS, a CBS e o IS extraídos do preço, que a EFD
	 * ICMS/IPI não escritura.
	 * <p>
	 * Vêm dos detalhes da linha. O frete da visão é o do cabeçalho da nota.
	 */
	public TotalIBSCBS.Liquido getLineAmounts() {
		if (lineAmounts == null) {
			// Sem Nota Fiscal, a visão traz na linha o ID da linha da fatura
			String column = getLBR_NotaFiscal_ID() > 0 ? "LBR_NotaFiscalLine_ID" : "C_InvoiceLine_ID";
			int LBR_DocLine_Details_ID = DB.getSQLValueEx(get_TrxName(), "SELECT LBR_DocLine_Details_ID"
					+ " FROM LBR_DocLine_Details WHERE " + column + "=?", getLBR_NotaFiscalLine_ID());
			MLBRDocLineDetails details = LBR_DocLine_Details_ID > 0
					? new MLBRDocLineDetails(getCtx(), LBR_DocLine_Details_ID, get_TrxName()) : null;

			if (details != null && details.getLBR_GrossAmt().signum() != 0)
				lineAmounts = details.getNetAmounts();
			else
				// Linha sem o valor bruto: o valor da linha já tem o desconto deduzido
				lineAmounts = TotalIBSCBS.liquido(getLineNetAmt().abs(), null,
						details != null ? details.getFreightAmt().abs() : null, getInsuredAmount().abs(),
						getSurcharges().abs(), null);
		}
		return lineAmounts;
	}

	/**
	 * Valor total da nota (vNF), sem o IBS, a CBS e o IS que compõem o total a partir de 2027
	 */
	public BigDecimal getvNF() {
		if (getLBR_NotaFiscal_ID() > 0)
			return new MLBRNotaFiscal(getCtx(), getLBR_NotaFiscal_ID(), get_TrxName()).getvNF();
		return getGrandTotal();
	}

	/**
	 * Valor da operação na linha: mercadorias, frete, seguro, outras despesas, IPI e ICMS ST,
	 * deduzido o desconto (VL_OPR dos registros analíticos)
	 */
	public BigDecimal getLineTotalAmt() {
		TotalIBSCBS.Liquido amounts = getLineAmounts();
		BigDecimal lineTotalAmt = amounts.getvProd()
				.subtract(amounts.getvDesc())
				.add(amounts.getvFrete())
				.add(amounts.getvSeg())
				.add(amounts.getvOutro())
				.add(getLBR_IPI_TaxAmt())
				.add(getLBR_ICMSST_TaxAmt());
				
		// Para importação, incluir todos os impostos + siscomex
		if ( getLBR_CFOP_Value() != null && getLBR_CFOP_Value().startsWith("3") ) {
			lineTotalAmt = lineTotalAmt.add(getLBR_PIS_TaxAmt())
				.add(getLBR_COFINS_TaxAmt())
				.add(getLBR_ICMS_TaxAmt())
				.add(getLBR_II_TaxAmt())
				.add(this.getLBR_SiscomexAmt());
		}
		
		return (lineTotalAmt);
	}

}	//	MLBRFactFiscal
