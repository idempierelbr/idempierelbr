package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.idempierelbr.base.model.MLBRNotaFiscal;

/**
 * Acha a nota a devolver, pelos dois caminhos de quem devolve: pela nota (chave, número, pedido ou
 * parceiro) ou pelo produto, quando não se sabe de qual nota ele veio.
 */
public final class BuscaOrigem {

	/** Notas examinadas ao procurar o saldo de um produto */
	private static final int MAX_NOTAS = 50;

	private final Properties ctx;
	private final boolean compra;
	private final String trxName;

	private int AD_Org_ID;
	private int C_BPartner_ID;
	private int C_Order_ID;
	private String chave;
	private String numero;
	private Timestamp dataDe;
	private Timestamp dataAte;

	/** @param compra true para notas de compra, false para notas de venda */
	public BuscaOrigem(Properties ctx, boolean compra, String trxName) {
		this.ctx = ctx;
		this.compra = compra;
		this.trxName = trxName;
	}

	public BuscaOrigem setAD_Org_ID(int AD_Org_ID) {
		this.AD_Org_ID = AD_Org_ID;
		return this;
	}

	public BuscaOrigem setC_BPartner_ID(int C_BPartner_ID) {
		this.C_BPartner_ID = C_BPartner_ID;
		return this;
	}

	public BuscaOrigem setC_Order_ID(int C_Order_ID) {
		this.C_Order_ID = C_Order_ID;
		return this;
	}

	/** @param chave chave de acesso, digitada ou lida do código de barras do DANFE */
	public BuscaOrigem setChave(String chave) {
		this.chave = Util.isEmpty(chave, true) ? null : chave.replaceAll("\\D", "");
		return this;
	}

	/** @param numero número da nota, com ou sem a série (123-1) e os zeros à esquerda */
	public BuscaOrigem setNumero(String numero) {
		this.numero = Util.isEmpty(numero, true) ? null : numero.trim();
		return this;
	}

	public BuscaOrigem setPeriodo(Timestamp dataDe, Timestamp dataAte) {
		this.dataDe = dataDe;
		this.dataAte = dataAte;
		return this;
	}

	/**
	 * Notas que atendem à busca, da mais recente para a mais antiga. As que não podem ser
	 * devolvidas também vêm: {@link NotaOrigem#getImpedimento()} diz o motivo.
	 *
	 * @param maximo número máximo de notas
	 */
	public List<NotaOrigem> getNotas(int maximo) {
		List<NotaOrigem> notas = new ArrayList<NotaOrigem>();

		for (MLBRNotaFiscal nf : pesquisa(0, maximo))
			notas.add(new NotaOrigem(nf));

		return notas;
	}

	/**
	 * Itens com saldo de um produto, da nota mais recente para a mais antiga, até completar a
	 * quantidade a devolver.
	 *
	 * @param quantidade quantidade a devolver, na unidade de estoque; null para trazer todos
	 */
	public List<ItemOrigem> getItens(int M_Product_ID, BigDecimal quantidade) {
		List<ItemOrigem> itens = new ArrayList<ItemOrigem>();
		BigDecimal saldo = Env.ZERO;

		for (MLBRNotaFiscal nf : pesquisa(M_Product_ID, MAX_NOTAS)) {
			NotaOrigem nota = new NotaOrigem(nf);

			if (nota.getImpedimento() != null)
				continue;

			for (ItemOrigem item : nota.getItens()) {
				if (item.getLinha().getM_Product_ID() != M_Product_ID || item.getSaldo().signum() <= 0)
					continue;

				itens.add(item);
				saldo = saldo.add(item.getSaldo());
			}

			if (quantidade != null && saldo.compareTo(quantidade) >= 0)
				break;
		}

		return itens;
	}

	/**
	 * Sugere de quais notas devolver um produto: a última com saldo, completando com a anterior.
	 *
	 * @param quantidade quantidade a devolver, na unidade de estoque
	 */
	public DistribuicaoDevolucao<ItemOrigem> sugere(int M_Product_ID, BigDecimal quantidade) {
		return new DistribuicaoDevolucao<ItemOrigem>(quantidade, getItens(M_Product_ID, quantidade),
				ItemOrigem::getSaldo);
	}

	private List<MLBRNotaFiscal> pesquisa(int M_Product_ID, int maximo) {
		List<Object> params = new ArrayList<Object>();
		// Na nota do fornecedor, a saída dele é a compra; na emitida pela empresa, a compra é uma
		// entrada (importação, produtor rural). Ver MLBRNotaFiscal.isSOTrx()
		StringBuilder where = new StringBuilder("((LBR_IsDocIssuedByOrg='Y' AND LBR_NFE_OperationType=?)"
				+ " OR (LBR_IsDocIssuedByOrg='N' AND LBR_NFE_OperationType=?))");
		params.add(compra ? MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_In : MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_Out);
		params.add(compra ? MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_Out : MLBRNotaFiscal.LBR_NFE_OPERATIONTYPE_In);

		if (chave != null) {
			where.append(" AND LBR_NFeID=?");
			params.add(chave);
		} else {
			where.append(" AND LBR_FinNFe=? AND DocStatus IN ('CO','CL')");
			params.add(MLBRNotaFiscal.LBR_FINNFE_NF_ENormal);
		}

		if (numero != null) {
			String semSerie = numero.replaceAll("[-/].*$", "").replaceFirst("^0+(?=.)", "");
			where.append(" AND (DocumentNo=? OR DocumentNo=? OR DocumentNo LIKE ?)");
			params.add(numero);
			params.add(semSerie);
			params.add(semSerie + "-%");
		}

		if (AD_Org_ID > 0) {
			where.append(" AND AD_Org_ID=?");
			params.add(AD_Org_ID);
		}

		if (C_BPartner_ID > 0) {
			where.append(" AND C_BPartner_ID=?");
			params.add(C_BPartner_ID);
		}

		if (C_Order_ID > 0) {
			where.append(" AND (C_Order_ID=? OR C_Invoice_ID IN (SELECT C_Invoice_ID FROM C_Invoice WHERE C_Order_ID=?))");
			params.add(C_Order_ID);
			params.add(C_Order_ID);
		}

		if (dataDe != null) {
			where.append(" AND DateDoc>=?");
			params.add(dataDe);
		}

		if (dataAte != null) {
			where.append(" AND DateDoc<=?");
			params.add(dataAte);
		}

		if (M_Product_ID > 0) {
			where.append(" AND LBR_NotaFiscal_ID IN (SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscalLine WHERE M_Product_ID=?)");
			params.add(M_Product_ID);
		}

		return new Query(ctx, MLBRNotaFiscal.Table_Name, where.toString(), trxName)
			.setParameters(params)
			.setClient_ID()
			.setApplyAccessFilter(true)
			.setOnlyActiveRecords(true)
			.setOrderBy("DateDoc DESC, LBR_NotaFiscal_ID DESC")
			.setPage(maximo, 0)
			.list();
	}
}
