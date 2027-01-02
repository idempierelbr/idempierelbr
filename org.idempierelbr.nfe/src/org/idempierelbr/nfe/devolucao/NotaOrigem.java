package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPartner;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MUOMConversion;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.nfe.devolucao.CasamentoItens.Movimento;
import org.idempierelbr.nfe.devolucao.CasamentoItens.Parte;
import org.idempierelbr.nfe.devolucao.ItemOrigem.Recebido;

/**
 * NF-e ou NFC-e, de compra ou de venda, da qual se quer devolver mercadoria, com o saldo de cada
 * item.
 * <p>
 * A devolução sai por uma autorização (M_RMA), que precisa da linha do recebimento ou da remessa.
 * Como a nota do fornecedor só se liga ao pedido ou à fatura pelo cabeçalho, as linhas são casadas
 * por {@link CasamentoItens}.
 */
public final class NotaOrigem {

	/**
	 * Simples faturamento (venda para entrega futura): a mercadoria circula com outra nota (x.116 e
	 * x.117), e é ela que se devolve
	 */
	private static final String CFOP_SIMPLES_FATURAMENTO = ".922";

	/** Coluna que alguns clientes acrescentam à NF, com o recebimento ou a remessa dela */
	private static final String COLUMNNAME_M_InOut_ID = "M_InOut_ID";

	private final MLBRNotaFiscal nf;
	private final boolean compra;
	private final List<ItemOrigem> itens;
	private final String impedimento;

	/** Quantidade das autorizações de devolução que falta abater, por linha de recebimento */
	private final Map<Integer, BigDecimal> autorizadas = new HashMap<Integer, BigDecimal>();

	public NotaOrigem(MLBRNotaFiscal nf) {
		this.nf = nf;
		this.compra = !nf.isSOTrx();

		String motivo = getImpedimento(nf);
		itens = motivo == null ? carregaItens() : new ArrayList<ItemOrigem>();

		if (motivo == null && itens.isEmpty())
			motivo = "A nota não tem item de mercadoria para devolver";
		else if (motivo == null && itens.stream().allMatch(i -> i.getRecebidos().isEmpty()))
			motivo = compra ? "A nota não está ligada a um recebimento da mercadoria"
					: "A nota não está ligada a uma remessa da mercadoria";
		else if (motivo == null && itens.stream().allMatch(i -> i.getSaldo().signum() <= 0))
			motivo = "A nota já foi toda devolvida";

		impedimento = motivo;
	}

	private static String getImpedimento(MLBRNotaFiscal nf) {
		String status = nf.getDocStatus();

		if (!MLBRNotaFiscal.DOCSTATUS_Completed.equals(status) && !MLBRNotaFiscal.DOCSTATUS_Closed.equals(status))
			return "A nota não está completada";

		if (nf.isStatusCancelado() || nf.isStatusDenegado())
			return "A nota está cancelada ou denegada na SEFAZ";

		if (nf.isLBR_IsDocIssuedByOrg() && !nf.isStatusAutorizado())
			return "A nota não está autorizada na SEFAZ";

		if (!MLBRNotaFiscal.LBR_FINNFE_NF_ENormal.equals(nf.getLBR_FinNFe()))
			return "Só se devolve nota de finalidade normal";

		if (nf.getLBR_NFeID() == null || nf.getLBR_NFeID().trim().length() != 44)
			return "A nota não tem chave de acesso, que a devolução precisa referenciar";

		return null;
	}

	// ------------------------------------------------------------ itens

	private List<ItemOrigem> carregaItens() {
		Map<Integer, ItemOrigem> porLinha = new LinkedHashMap<Integer, ItemOrigem>();
		List<CasamentoItens.Item> paraCasar = new ArrayList<CasamentoItens.Item>();

		for (MLBRNotaFiscal nota : getNotasDoPedido()) {
			for (MLBRNotaFiscalLine linha : nota.getLines()) {
				if (linha.getM_Product_ID() <= 0 || linha.getQty().signum() <= 0)
					continue;

				BigDecimal quantidade = getQuantidadeEstoque(linha);
				ItemOrigem item = new ItemOrigem(nota.get_ID() == nf.get_ID() ? this : null, linha, quantidade);
				String cfop = item.getCFOPNota();

				if (cfop != null && cfop.endsWith(CFOP_SIMPLES_FATURAMENTO))
					continue;

				porLinha.put(linha.get_ID(), item);
				paraCasar.add(getItemParaCasar(nota, linha, quantidade));
			}
		}

		CasamentoItens casamento = new CasamentoItens(paraCasar, getMovimentos());

		for (Map.Entry<Integer, ItemOrigem> entry : porLinha.entrySet()) {
			for (Parte parte : casamento.getPartes(entry.getKey()))
				entry.getValue().addRecebido(new Recebido(parte.getMovimento().getM_InOut_ID(),
						parte.getMovimento().getM_InOutLine_ID(), parte.getQuantidade()));

			entry.getValue().fechaQuantidade();
		}

		abateDevolucoes(new ArrayList<ItemOrigem>(porLinha.values()));

		List<ItemOrigem> daNota = new ArrayList<ItemOrigem>();
		for (ItemOrigem item : porLinha.values())
			if (item.getNota() == this)
				daNota.add(item);

		return daNota;
	}

	private static BigDecimal getQuantidadeEstoque(MLBRNotaFiscalLine linha) {
		int C_UOM_ID = linha.getProduct().getC_UOM_ID();

		if (linha.getC_UOM_ID() <= 0 || linha.getC_UOM_ID() == C_UOM_ID)
			return linha.getQty();

		return MUOMConversion.convertProductFrom(linha.getCtx(), linha.getM_Product_ID(), linha.getC_UOM_ID(),
				linha.getQty());
	}

	private static CasamentoItens.Item getItemParaCasar(MLBRNotaFiscal nota, MLBRNotaFiscalLine linha,
			BigDecimal quantidade) {
		int C_OrderLine_ID = linha.getC_OrderLine_ID();
		int M_InOut_ID = getM_InOut_ID(nota);

		if (linha.getC_InvoiceLine_ID() > 0) {
			MInvoiceLine fatura = new MInvoiceLine(linha.getCtx(), linha.getC_InvoiceLine_ID(), linha.get_TrxName());

			if (C_OrderLine_ID <= 0)
				C_OrderLine_ID = fatura.getC_OrderLine_ID();

			if (M_InOut_ID <= 0 && fatura.getM_InOutLine_ID() > 0)
				M_InOut_ID = new MInOutLine(linha.getCtx(), fatura.getM_InOutLine_ID(), linha.get_TrxName())
						.getM_InOut_ID();
		}

		return new CasamentoItens.Item(linha.get_ID(), M_InOut_ID, linha.getM_Product_ID(), C_OrderLine_ID, quantidade);
	}

	private static int getM_InOut_ID(MLBRNotaFiscal nota) {
		return nota.get_ColumnIndex(COLUMNNAME_M_InOut_ID) >= 0 ? nota.get_ValueAsInt(COLUMNNAME_M_InOut_ID) : 0;
	}

	/** Esta nota e as outras do mesmo pedido ou fatura, que dividem os mesmos recebimentos */
	private List<MLBRNotaFiscal> getNotasDoPedido() {
		List<Object> params = new ArrayList<Object>();
		StringBuilder documentos = new StringBuilder();

		if (nf.getC_Order_ID() > 0) {
			documentos.append("C_Order_ID=?");
			params.add(nf.getC_Order_ID());
		}

		if (nf.getC_Invoice_ID() > 0) {
			documentos.append(documentos.length() > 0 ? " OR " : "").append("C_Invoice_ID=?");
			params.add(nf.getC_Invoice_ID());
		}

		if (params.isEmpty())
			return Collections.singletonList(nf);

		params.add(MLBRNotaFiscal.LBR_FINNFE_NF_ENormal);
		params.add(nf.isLBR_IsDocIssuedByOrg());
		params.add(nf.getLBR_NFE_OperationType());
		params.add(nf.get_ID());

		List<MLBRNotaFiscal> notas = new Query(nf.getCtx(), MLBRNotaFiscal.Table_Name, "(" + documentos
				+ ") AND LBR_FinNFe=? AND LBR_IsDocIssuedByOrg=? AND LBR_NFE_OperationType=?"
				+ " AND (DocStatus IN ('CO','CL') OR LBR_NotaFiscal_ID=?)", nf.get_TrxName())
			.setParameters(params)
			.setOrderBy("DateDoc, LBR_NotaFiscal_ID")
			.list();

		notas.removeIf(nota -> nota.isStatusCancelado() || nota.isStatusDenegado());
		return notas;
	}

	/** Recebimentos ou remessas do pedido, da fatura ou da própria nota */
	private List<Movimento> getMovimentos() {
		List<Object> params = new ArrayList<Object>();
		params.add(nf.isSOTrx() ? "Y" : "N");

		StringBuilder linhas = new StringBuilder();

		if (nf.getC_Order_ID() > 0) {
			linhas.append("SELECT M_InOutLine_ID FROM M_InOutLine WHERE C_OrderLine_ID IN "
					+ "(SELECT C_OrderLine_ID FROM C_OrderLine WHERE C_Order_ID=?)");
			params.add(nf.getC_Order_ID());
		}

		if (nf.getC_Invoice_ID() > 0) {
			linhas.append(linhas.length() > 0 ? " UNION " : "")
				.append("SELECT M_InOutLine_ID FROM C_InvoiceLine WHERE C_Invoice_ID=? AND M_InOutLine_ID IS NOT NULL"
						+ " UNION SELECT iol2.M_InOutLine_ID FROM M_InOutLine iol2"
						+ " INNER JOIN C_InvoiceLine il ON (il.C_OrderLine_ID=iol2.C_OrderLine_ID)"
						+ " WHERE il.C_Invoice_ID=?");
			params.add(nf.getC_Invoice_ID());
			params.add(nf.getC_Invoice_ID());
		}

		if (getM_InOut_ID(nf) > 0) {
			// A autorização de devolução precisa do preço do pedido ou da fatura
			linhas.append(linhas.length() > 0 ? " UNION " : "")
				.append("SELECT M_InOutLine_ID FROM M_InOutLine WHERE M_InOut_ID=? AND C_OrderLine_ID IS NOT NULL");
			params.add(getM_InOut_ID(nf));
		}

		List<Movimento> movimentos = new ArrayList<Movimento>();

		if (linhas.length() == 0)
			return movimentos;

		String sql = "SELECT iol.M_InOutLine_ID, iol.M_InOut_ID, iol.M_Product_ID, iol.C_OrderLine_ID, iol.MovementQty"
				+ " FROM M_InOutLine iol INNER JOIN M_InOut io ON (io.M_InOut_ID=iol.M_InOut_ID)"
				+ " WHERE io.DocStatus IN ('CO','CL') AND io.IsSOTrx=? AND io.M_RMA_ID IS NULL"
				+ " AND iol.M_Product_ID IS NOT NULL AND iol.MovementQty>0 AND iol.M_InOutLine_ID IN (" + linhas + ")"
				+ " ORDER BY io.MovementDate, iol.M_InOut_ID, iol.Line";

		consulta(sql, params, rs -> movimentos
				.add(new Movimento(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getBigDecimal(5))));
		return movimentos;
	}

	// ------------------------------------------------------------ devoluções anteriores

	private void abateDevolucoes(List<ItemOrigem> todos) {
		// Autorizações de devolução, pela linha do recebimento
		for (ItemOrigem item : todos) {
			for (Recebido recebido : item.getRecebidos()) {
				int M_InOutLine_ID = recebido.getM_InOutLine_ID();
				BigDecimal devolvida = autorizadas.computeIfAbsent(M_InOutLine_ID, this::getQuantidadeAutorizada);
				autorizadas.put(M_InOutLine_ID, recebido.abate(devolvida));
			}
		}

		// Devoluções feitas sem autorização (NF avulsa), pela chave referenciada
		Map<Integer, BigDecimal> avulsas = getQuantidadeAvulsa();

		for (ItemOrigem item : todos) {
			if (item.getNota() != this)
				continue;

			for (Recebido recebido : item.getRecebidos())
				avulsas.computeIfPresent(item.getLinha().getM_Product_ID(), (id, qtd) -> recebido.abate(qtd));
		}
	}

	private BigDecimal getQuantidadeAutorizada(int M_InOutLine_ID) {
		BigDecimal quantidade = DB.getSQLValueBDEx(nf.get_TrxName(),
				"SELECT COALESCE(SUM(rl.Qty),0) FROM M_RMALine rl INNER JOIN M_RMA r ON (r.M_RMA_ID=rl.M_RMA_ID)"
						+ " WHERE rl.M_InOutLine_ID=? AND r.DocStatus IN ('CO','CL','IP')", M_InOutLine_ID);
		return quantidade != null ? quantidade : Env.ZERO;
	}

	private Map<Integer, BigDecimal> getQuantidadeAvulsa() {
		Map<Integer, BigDecimal> quantidades = new HashMap<Integer, BigDecimal>();

		List<MLBRNotaFiscal> notas = new Query(nf.getCtx(), MLBRNotaFiscal.Table_Name,
				"LBR_FinNFe=? AND M_RMA_ID IS NULL AND DocStatus IN ('CO','CL') AND LBR_NotaFiscal_ID IN "
						+ "(SELECT LBR_NotaFiscal_ID FROM LBR_NotaFiscalDocRef WHERE LBR_NFeID=?)", nf.get_TrxName())
			.setParameters(MLBRNotaFiscal.LBR_FINNFE_DevolucaoRetorno, nf.getLBR_NFeID())
			.setClient_ID()
			.list();

		for (MLBRNotaFiscal nota : notas) {
			if (nota.isStatusCancelado() || nota.isStatusDenegado())
				continue;

			for (MLBRNotaFiscalLine linha : nota.getLines()) {
				if (linha.getM_Product_ID() <= 0)
					continue;

				BigDecimal quantidade = getQuantidadeEstoque(linha);
				quantidades.merge(linha.getM_Product_ID(), quantidade != null ? quantidade : linha.getQty(),
						BigDecimal::add);
			}
		}

		return quantidades;
	}

	// ------------------------------------------------------------ apoio

	private interface Leitor {
		void le(ResultSet rs) throws SQLException;
	}

	private void consulta(String sql, List<Object> params, Leitor leitor) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql, nf.get_TrxName());
			DB.setParameters(pstmt, params);
			rs = pstmt.executeQuery();

			while (rs.next())
				leitor.le(rs);
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
		}
	}

	public MLBRNotaFiscal getNotaFiscal() {
		return nf;
	}

	public Properties getCtx() {
		return nf.getCtx();
	}

	public String getChave() {
		return nf.getLBR_NFeID();
	}

	/** @return true se é uma compra (devolução ao fornecedor), false se é uma venda */
	public boolean isCompra() {
		return compra;
	}

	/** @return itens de mercadoria da nota, inclusive os que não têm saldo */
	public List<ItemOrigem> getItens() {
		return Collections.unmodifiableList(itens);
	}

	/** @return item da linha informada, ou null */
	ItemOrigem getItem(int LBR_NotaFiscalLine_ID) {
		for (ItemOrigem item : itens)
			if (item.getLinha().get_ID() == LBR_NotaFiscalLine_ID)
				return item;

		return null;
	}

	/** @return false para a NFC-e sem o CPF ou CNPJ do consumidor, que a NF de devolução exige */
	public boolean isParceiroIdentificado() {
		if (!MLBRNotaFiscal.MODEL_NFCE.equals(nf.getLBR_NFeModel()))
			return true;

		MBPartner parceiro = new MBPartner(nf.getCtx(), nf.getC_BPartner_ID(), nf.get_TrxName());
		return !Util.isEmpty(parceiro.get_ValueAsString("LBR_CPF"), true)
				|| !Util.isEmpty(parceiro.get_ValueAsString("LBR_CNPJ"), true);
	}

	/** @return motivo de a nota não poder ser devolvida, para mostrar a quem usa, ou null se pode */
	public String getImpedimento() {
		return impedimento;
	}

	@Override
	public String toString() {
		return (MLBRNotaFiscal.MODEL_NFCE.equals(nf.getLBR_NFeModel()) ? "NFC-e " : "NF-e ") + nf.getDocumentNo();
	}
}
