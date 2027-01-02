package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMessage;
import org.compiere.model.MNote;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.Trx;
import org.compiere.util.Util;

/**
 * Crédito da devolução que espera a conferência da mercadoria.
 * <p>
 * Com a remessa ou o recebimento pendente, o {@link GeradorDevolucao} deixa a fatura de crédito em
 * rascunho, ligada às linhas dele. Quando a conferência conclui a movimentação, o crédito é
 * completado junto, desde que a quantidade conferida seja a creditada. Se não for, ou se a fatura não
 * puder ser completada, ela fica em rascunho, e quem gerou a devolução recebe um aviso. A
 * movimentação da mercadoria nunca é desfeita por causa do crédito.
 */
public final class CreditoDevolucao {

	private static final CLogger log = CLogger.getCLogger(CreditoDevolucao.class);

	private CreditoDevolucao() {
	}

	/**
	 * Completa o crédito que esperava a movimentação.
	 *
	 * @param movimento remessa ou recebimento já gravado como completo: só assim o iDempiere casa a
	 *                  fatura com a remessa ao fornecedor
	 */
	public static void conclui(MInOut movimento) {
		// Só o rascunho ligado às linhas da movimentação, que é o do gerador: o que alguém digitou
		// para a mesma autorização não é completado
		List<MInvoice> creditos = new Query(movimento.getCtx(), MInvoice.Table_Name,
				"M_RMA_ID=? AND Processed='N' AND DocStatus NOT IN ('VO','RE') AND EXISTS (SELECT 1 FROM C_InvoiceLine il"
						+ " INNER JOIN M_InOutLine iol ON (iol.M_InOutLine_ID=il.M_InOutLine_ID)"
						+ " WHERE il.C_Invoice_ID=C_Invoice.C_Invoice_ID AND iol.M_InOut_ID=?)",
				movimento.get_TrxName())
			.setParameters(movimento.getM_RMA_ID(), movimento.get_ID())
			.setOrderBy("C_Invoice_ID")
			.list();

		for (MInvoice credito : creditos) {
			String diferenca = getDiferenca(credito, movimento);

			if (diferenca != null)
				avisa(credito, "A quantidade conferida na devolução não é a da fatura de crédito " + credito.getDocumentNo()
						+ ", que continua em rascunho. " + diferenca
						+ ". Corrija a fatura e a Nota Fiscal antes de completá-las");
			else
				completa(credito);
		}
	}

	/** @return o que foi creditado e não foi conferido, ou o contrário; null se as quantidades são as mesmas */
	private static String getDiferenca(MInvoice credito, MInOut movimento) {
		Map<Integer, BigDecimal> creditadas = new HashMap<Integer, BigDecimal>();

		for (MInvoiceLine linha : credito.getLines(true))
			creditadas.merge(linha.getM_InOutLine_ID(), linha.getQtyInvoiced(), BigDecimal::add);

		List<String> diferencas = new ArrayList<String>();

		for (MInOutLine linha : movimento.getLines(true)) {
			BigDecimal creditada = creditadas.getOrDefault(linha.get_ID(), BigDecimal.ZERO);

			if (linha.getM_Product_ID() > 0 && creditada.compareTo(linha.getMovementQty()) != 0)
				diferencas.add(linha.getProduct().getName() + ": " + quantidade(linha.getMovementQty())
						+ " conferido(s), " + quantidade(creditada) + " na fatura");
		}

		return diferencas.isEmpty() ? null : String.join("; ", diferencas);
	}

	private static String quantidade(BigDecimal quantidade) {
		return quantidade.stripTrailingZeros().toPlainString().replace('.', ',');
	}

	private static void completa(MInvoice credito) {
		Trx trx = Trx.get(credito.get_TrxName(), false);
		Savepoint savepoint = null;

		try {
			savepoint = trx.setSavepoint(null);
			GeradorDevolucao.processa(credito, DocAction.ACTION_Complete);
			trx.releaseSavepoint(savepoint);
		} catch (AdempiereException | SQLException e) {
			log.log(Level.WARNING, credito.toString(), e);

			// Desfaz só o que a fatura gravou; a conferência continua valendo
			try {
				if (savepoint == null)
					throw e;

				trx.rollback(savepoint);
			} catch (SQLException erro) {
				throw new AdempiereException(erro);
			}

			avisa(credito, "A mercadoria da devolução foi conferida, mas a fatura de crédito " + credito.getDocumentNo()
					+ " não pôde ser completada e continua em rascunho: " + e.getLocalizedMessage());
		}
	}

	/** Quem confere a mercadoria nem sempre cuida do crédito: o aviso vai para quem gerou a devolução */
	private static void avisa(MInvoice credito, String texto) {
		MNote aviso = new MNote(credito.getCtx(), MMessage.getAD_Message_ID(credito.getCtx(), "Warning"),
				credito.getCreatedBy(), MInvoice.Table_ID, credito.get_ID(), credito.getDocumentInfo(),
				Util.trimSize(texto, 2000), credito.get_TrxName());
		aviso.setAD_Org_ID(credito.getAD_Org_ID());
		aviso.saveEx();
	}
}
