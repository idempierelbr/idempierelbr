package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_M_RMAType;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.idempierelbr.base.model.MLBRCFOP;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineDetailsTax;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalDocRef;
import org.idempierelbr.base.model.MLBRNotaFiscalLine;
import org.idempierelbr.base.model.NFeDebitCreditType;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.devolucao.EspelhoFiscal.Parcela;
import org.idempierelbr.nfe.devolucao.ItemOrigem.Recebido;
import org.idempierelbr.nfe.process.CreateNotaFiscal;
import org.idempierelbr.nfe.util.NFeLineUtil;

/**
 * Gera os documentos de uma devolução: a autorização (M_RMA), a remessa ou o recebimento da
 * mercadoria, a fatura de crédito e a NF, com os valores e os tributos da nota de origem.
 * <p>
 * Tudo sai na transação de quem chama: se um documento falhar, nenhum fica. O que outro plugin já
 * tiver gerado a partir da autorização (remessa, fatura ou referência da NF) é aproveitado, e não
 * repetido.
 */
public final class GeradorDevolucao {

	private static final String NAO_ANULADO = " AND DocStatus NOT IN ('VO','RE')";

	private final SolicitacaoDevolucao solicitacao;
	private final NotaOrigem nota;
	private final Properties ctx;
	private final String trxName;
	private final MDocType tipo;
	private final EspelhoFiscal espelho;
	private final ResultadoDevolucao resultado = new ResultadoDevolucao();

	/** Itens de origem de cada linha de recebimento, e depois de cada linha da autorização */
	private final Map<Integer, List<Parcela>> porRecebimento = new LinkedHashMap<Integer, List<Parcela>>();
	private final Map<Integer, List<Parcela>> porAutorizacao = new LinkedHashMap<Integer, List<Parcela>>();

	private GeradorDevolucao(SolicitacaoDevolucao solicitacao) {
		this.solicitacao = solicitacao;
		this.nota = solicitacao.getNota();
		this.ctx = nota.getCtx();
		this.trxName = nota.getNotaFiscal().get_TrxName();
		this.tipo = new MDocType(ctx, solicitacao.getC_DocType_ID(), trxName);
		this.espelho = new EspelhoFiscal(!nota.isCompra());
	}

	/**
	 * Gera a devolução na transação da nota de origem.
	 *
	 * @throws AdempiereException se a solicitação tiver erro ou se um documento não puder ser
	 *                            gerado. A transação tem de ser desfeita por quem chama
	 */
	public static ResultadoDevolucao gera(SolicitacaoDevolucao solicitacao) {
		List<String> erros = solicitacao.getErros();

		if (!erros.isEmpty())
			throw new AdempiereException(String.join("\n", erros));

		if (solicitacao.getNota().getNotaFiscal().get_TrxName() == null)
			throw new AdempiereException("A devolução precisa de uma transação: carregue a nota de origem com ela");

		return new GeradorDevolucao(solicitacao).gera();
	}

	private ResultadoDevolucao gera() {
		resultado.avisos.addAll(solicitacao.getAvisos());

		separaPorRecebimento();
		geraAutorizacao();
		geraMovimento();
		geraCredito();
		geraNotaFiscal();
		confereTotais();
		avisaConferencia();

		return resultado;
	}

	/** A autorização aceita uma linha por linha de recebimento, que pode ter mais de um item da nota */
	private void separaPorRecebimento() {
		for (Map.Entry<ItemOrigem, BigDecimal> entry : solicitacao.getQuantidades().entrySet()) {
			ItemOrigem item = entry.getKey();
			BigDecimal falta = entry.getValue();
			BigDecimal devolvida = item.getDevolvida();

			for (Recebido recebido : item.getRecebidos()) {
				BigDecimal usada = falta.min(recebido.getSaldo());

				if (usada.signum() <= 0)
					continue;

				porRecebimento.computeIfAbsent(recebido.getM_InOutLine_ID(), k -> new ArrayList<Parcela>())
						.add(new Parcela(item, new RateioDevolucao(item.getQuantidade(), devolvida, usada), usada));
				devolvida = devolvida.add(usada);
				falta = falta.subtract(usada);
			}
		}
	}

	// ------------------------------------------------------------ autorização

	private void geraAutorizacao() {
		MRMA rma = new MRMA(ctx, 0, trxName);
		rma.setAD_Org_ID(nota.getNotaFiscal().getAD_Org_ID());
		rma.setC_DocType_ID(tipo.get_ID());
		rma.setIsSOTrx(!nota.isCompra());
		rma.setName(solicitacao.getMotivo() + " - " + nota);
		rma.setDescription(solicitacao.getDescricao());
		rma.setM_RMAType_ID(getM_RMAType_ID());
		rma.setInOut_ID(getM_InOut_ID());
		rma.setSalesRep_ID(solicitacao.getSalesRep_ID() > 0 ? solicitacao.getSalesRep_ID()
				: rma.getShipment().getSalesRep_ID() > 0 ? rma.getShipment().getSalesRep_ID() : Env.getAD_User_ID(ctx));

		if (solicitacao.getC_BPartner_ID() > 0)
			rma.setC_BPartner_ID(solicitacao.getC_BPartner_ID());

		rma.saveEx();

		for (Map.Entry<Integer, List<Parcela>> entry : porRecebimento.entrySet()) {
			MRMALine linha = new MRMALine(ctx, 0, trxName);
			linha.setAD_Org_ID(rma.getAD_Org_ID());
			linha.setM_RMA_ID(rma.get_ID());
			linha.setM_InOutLine_ID(entry.getKey());

			BigDecimal quantidade = Env.ZERO;
			for (Parcela parcela : entry.getValue())
				quantidade = quantidade.add(parcela.quantidade);

			linha.setQty(quantidade);
			linha.saveEx();

			MLBRDocLineDetailsTax detalhes = MLBRDocLineDetailsTax.getOfPO(linha);

			if (detalhes == null)
				throw new AdempiereException("O imposto da linha do pedido de " + linha.getProduct().getName()
						+ " não é calculado pelo LBR: a devolução não teria os dados fiscais");

			espelho.aplica(detalhes, entry.getValue(), getLBR_CFOP_ID(entry.getValue().get(0).item));
			porAutorizacao.put(linha.get_ID(), entry.getValue());
		}

		// Recarrega: as linhas e os detalhes foram gravados por fora
		rma = new MRMA(ctx, rma.get_ID(), trxName);
		processa(rma, DocAction.ACTION_Complete);
		resultado.autorizacao = rma;
	}

	/** O recebimento com a maior parte da devolução: é dele que saem o pedido e a fatura de origem */
	private int getM_InOut_ID() {
		Map<Integer, BigDecimal> quantidades = new LinkedHashMap<Integer, BigDecimal>();

		for (Map.Entry<Integer, List<Parcela>> entry : porRecebimento.entrySet())
			for (Parcela parcela : entry.getValue())
				for (Recebido recebido : parcela.item.getRecebidos())
					if (recebido.getM_InOutLine_ID() == entry.getKey())
						quantidades.merge(recebido.getM_InOut_ID(), parcela.quantidade, BigDecimal::add);

		return quantidades.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
	}

	private int getM_RMAType_ID() {
		if (solicitacao.getM_RMAType_ID() > 0)
			return solicitacao.getM_RMAType_ID();

		int M_RMAType_ID = new Query(ctx, X_M_RMAType.Table_Name, null, trxName)
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.setOrderBy("Name")
			.firstId();

		if (M_RMAType_ID <= 0)
			throw new AdempiereException("Cadastre um Tipo de RMA");

		return M_RMAType_ID;
	}

	private int getLBR_CFOP_ID(ItemOrigem item) {
		String value = solicitacao.getCFOP(item);

		if (value == null)
			return 0;

		MLBRCFOP cfop = MLBRCFOP.getCFOP(ctx, value, trxName);

		if (cfop == null)
			throw new AdempiereException("O CFOP " + value + " não está cadastrado");

		return cfop.get_ID();
	}

	// ------------------------------------------------------------ estoque

	private void geraMovimento() {
		resultado.movimento = getGerado(MInOut.Table_Name);

		if (resultado.movimento != null || tipo.getC_DocTypeShipment_ID() <= 0)
			return;

		MRMA rma = resultado.autorizacao;
		MInOut origem = rma.getShipment();
		MInOut movimento = new MInOut(ctx, 0, trxName);
		movimento.setM_RMA_ID(rma.get_ID());
		movimento.setAD_Org_ID(rma.getAD_Org_ID());
		movimento.setAD_OrgTrx_ID(origem.getAD_OrgTrx_ID());
		movimento.setDescription(rma.getDescription());
		movimento.setC_BPartner_ID(rma.getC_BPartner_ID());
		movimento.setC_BPartner_Location_ID(getC_BPartner_Location_ID(origem.getC_BPartner_ID(),
				origem.getC_BPartner_Location_ID()));
		movimento.setIsSOTrx(rma.isSOTrx());
		movimento.setC_DocType_ID(tipo.getC_DocTypeShipment_ID());
		movimento.setMovementType(nota.isCompra() ? MInOut.MOVEMENTTYPE_VendorReturns
				: MInOut.MOVEMENTTYPE_CustomerReturns);
		movimento.setM_Warehouse_ID(origem.getM_Warehouse_ID());
		movimento.setC_Project_ID(origem.getC_Project_ID());
		movimento.setC_Campaign_ID(origem.getC_Campaign_ID());
		movimento.setC_Activity_ID(origem.getC_Activity_ID());
		movimento.setUser1_ID(origem.getUser1_ID());
		movimento.setUser2_ID(origem.getUser2_ID());
		movimento.setC_CostCenter_ID(origem.getC_CostCenter_ID());
		movimento.setC_Department_ID(origem.getC_Department_ID());
		movimento.setMovementDate(solicitacao.getData());
		movimento.setDateAcct(solicitacao.getData());
		movimento.saveEx();

		for (MRMALine linhaRMA : rma.getLines(true)) {
			MInOutLine linha = new MInOutLine(movimento);
			linha.setM_RMALine_ID(linhaRMA.get_ID());
			linha.setLine(linhaRMA.getLine());
			linha.setDescription(linhaRMA.getDescription());
			linha.setM_Product_ID(linhaRMA.getM_Product_ID());
			linha.setM_AttributeSetInstance_ID(linhaRMA.getM_AttributeSetInstance_ID());
			linha.setM_Locator_ID(linhaRMA.getM_Locator_ID());
			// A quantidade da autorização é a da unidade de estoque
			linha.setC_UOM_ID(linhaRMA.getProduct().getC_UOM_ID());
			linha.setQty(linhaRMA.getQty());
			linha.setC_Project_ID(linhaRMA.getC_Project_ID());
			linha.setC_Campaign_ID(linhaRMA.getC_Campaign_ID());
			linha.setC_Activity_ID(linhaRMA.getC_Activity_ID());
			linha.setC_CostCenter_ID(linhaRMA.getC_CostCenter_ID());
			linha.setC_Department_ID(linhaRMA.getC_Department_ID());
			linha.saveEx();
		}

		processa(movimento, DocAction.ACTION_Complete);
		resultado.movimento = movimento;
	}

	/**
	 * O tipo de documento, ou o plugin que gerou a movimentação, pode exigir a conferência, e só ela
	 * conclui a movimentação
	 */
	private boolean isConferenciaPendente() {
		return resultado.movimento != null && !resultado.movimento.isProcessed();
	}

	private void avisaConferencia() {
		if (!isConferenciaPendente())
			return;

		resultado.avisos.add((resultado.movimento.isSOTrx() ? "O recebimento do cliente" : "A remessa ao fornecedor")
				+ " aguarda a conferência. O estoque só muda quando ela for concluída");

		if (resultado.credito != null && !resultado.credito.isProcessed())
			resultado.avisos.add("A fatura de crédito fica em rascunho até a conferência, e é completada com ela"
					+ " se a quantidade for a mesma");

		resultado.avisos.add("Transmita a Nota Fiscal depois da conferência: se a quantidade for outra,"
				+ " ainda dá para corrigir a nota");
	}

	// ------------------------------------------------------------ crédito

	private void geraCredito() {
		if (!solicitacao.getMotivo().isCreditoAdmitido())
			return;

		resultado.credito = getGerado(MInvoice.Table_Name);

		if (resultado.credito != null || tipo.getC_DocTypeInvoice_ID() <= 0)
			return;

		MRMA rma = resultado.autorizacao;
		MInvoice origem = rma.getOriginalInvoice();

		if (origem == null || !isFaturada()) {
			resultado.avisos.add("A nota de origem ainda não foi faturada: a devolução não gerou fatura de crédito");
			return;
		}

		MInvoice credito = new MInvoice(ctx, 0, trxName);
		credito.setRMA(rma);
		credito.setC_BPartner_Location_ID(getC_BPartner_Location_ID(origem.getC_BPartner_ID(),
				origem.getC_BPartner_Location_ID()));

		if (rma.getC_BPartner_ID() != origem.getC_BPartner_ID())
			credito.setAD_User_ID(0);

		credito.setC_DocTypeTarget_ID(tipo.getC_DocTypeInvoice_ID());
		credito.setDateInvoiced(solicitacao.getData());
		credito.setDateAcct(solicitacao.getData());
		copiaPagamento(origem, credito);
		credito.saveEx();

		for (MRMALine linhaRMA : rma.getLines(true)) {
			MInvoiceLine linha = new MInvoiceLine(credito);
			linha.setRMALine(linhaRMA);
			linha.setC_UOM_ID(linhaRMA.getProduct().getC_UOM_ID());

			// Liga à remessa da devolução, de onde o LBR copia os tributos da autorização
			int M_InOutLine_ID = new Query(ctx, MInOutLine.Table_Name, "M_RMALine_ID=? AND M_InOut_ID=?", trxName)
				.setParameters(linhaRMA.get_ID(), resultado.movimento != null ? resultado.movimento.get_ID() : 0)
				.firstId();

			if (M_InOutLine_ID > 0)
				linha.setM_InOutLine_ID(M_InOutLine_ID);

			linha.saveEx();

			MLBRDocLineDetailsTax detalhes = MLBRDocLineDetailsTax.getOfPO(linha);
			List<Parcela> parcelas = porAutorizacao.get(linhaRMA.get_ID());

			if (detalhes != null && parcelas != null)
				espelho.aplica(detalhes, parcelas, getLBR_CFOP_ID(parcelas.get(0).item));
		}

		credito = new MInvoice(ctx, credito.get_ID(), trxName);

		// Sem a mercadoria conferida, o crédito não pode ser usado: CreditoDevolucao o completa depois
		if (isConferenciaPendente())
			totaliza(credito);
		else
			processa(credito, DocAction.ACTION_Complete);

		resultado.credito = credito;
	}

	/**
	 * O core deixa no crédito a condição do cadastro do parceiro, e não a da fatura devolvida. A forma
	 * "dinheiro" fica de fora: com ela, completar a fatura lança o pagamento sozinho
	 */
	private static void copiaPagamento(MInvoice origem, MInvoice credito) {
		credito.setC_PaymentTerm_ID(origem.getC_PaymentTerm_ID());

		if (!MInvoice.PAYMENTRULE_Cash.equals(origem.getPaymentRule()))
			credito.setPaymentRule(origem.getPaymentRule());
	}

	/** O core só soma os tributos da fatura ao prepará-la, e o rascunho já mostra o valor a creditar */
	private static void totaliza(MInvoice credito) {
		if (!credito.calculateTaxTotal())
			throw new AdempiereException("Os tributos da fatura de crédito não puderam ser calculados");

		credito.saveEx();
	}

	private boolean isFaturada() {
		for (Integer M_InOutLine_ID : porRecebimento.keySet()) {
			int C_OrderLine_ID = new MInOutLine(ctx, M_InOutLine_ID, trxName).getC_OrderLine_ID();

			if (DB.getSQLValueEx(trxName, "SELECT COUNT(*) FROM C_InvoiceLine il"
					+ " INNER JOIN C_Invoice i ON (i.C_Invoice_ID=il.C_Invoice_ID)"
					+ " WHERE i.DocStatus IN ('CO','CL') AND il.M_RMALine_ID IS NULL"
					+ " AND (il.M_InOutLine_ID=? OR il.C_OrderLine_ID=?)", M_InOutLine_ID, C_OrderLine_ID) > 0)
				return true;
		}

		return false;
	}

	// ------------------------------------------------------------ Nota Fiscal

	private void geraNotaFiscal() {
		MLBRNotaFiscal nf = getGerado(MLBRNotaFiscal.Table_Name);

		if (nf == null) {
			ProcessInfo pi = new ProcessInfo("Devolução", 0, MRMA.Table_ID, resultado.autorizacao.get_ID());
			pi.setAD_Client_ID(resultado.autorizacao.getAD_Client_ID());
			pi.setAD_User_ID(Env.getAD_User_ID(ctx));
			pi.setParameter(new ProcessInfoParameter[] {
					new ProcessInfoParameter("DocAction", DocAction.ACTION_None, null, null, null) });
			new CreateNotaFiscal().startProcess(ctx, pi, Trx.get(trxName, false));

			if (pi.isError())
				throw new AdempiereException("Nota Fiscal: " + Msg.parseTranslation(ctx, pi.getSummary()));

			nf = getGerado(MLBRNotaFiscal.Table_Name);
		}

		for (MLBRNotaFiscalLine linha : nf.getLines()) {
			List<Parcela> parcelas = porAutorizacao.get(linha.getM_RMALine_ID());

			if (parcelas == null)
				continue;

			// Uma linha para cada item da nota de origem, ainda que recebidos juntos
			for (int i = 1; i < parcelas.size(); i++)
				ajusta(duplica(nf, linha), parcelas.get(i));

			ajusta(linha, parcelas.get(0));
		}

		nf = new MLBRNotaFiscal(ctx, nf.get_ID(), trxName);
		ajustaCabecalho(nf);
		nf.saveEx();

		for (MLBRNotaFiscalLine linha : nf.getLines())
			new NFeLineUtil(linha).updateHeaderTax();

		nf = new MLBRNotaFiscal(ctx, nf.get_ID(), trxName);

		if (!DocAction.ACTION_None.equals(solicitacao.getAcaoNF()))
			processa(nf, solicitacao.getAcaoNF());

		resultado.notaFiscal = nf;
	}

	private MLBRNotaFiscalLine duplica(MLBRNotaFiscal nf, MLBRNotaFiscalLine linha) {
		MLBRNotaFiscalLine nova = new MLBRNotaFiscalLine(ctx, 0, trxName);
		nova.setAD_Org_ID(nf.getAD_Org_ID());
		nova.setLBR_NotaFiscal_ID(nf.get_ID());
		nova.setM_Product_ID(linha.getM_Product_ID());
		nova.setC_UOM_ID(linha.getC_UOM_ID());
		nova.setC_Tax_ID(linha.getC_Tax_ID());
		nova.setM_RMALine_ID(linha.getM_RMALine_ID());
		nova.setDescription(linha.getDescription());
		// Provisórios: o ajuste da linha põe os do item
		nova.setQty(linha.getQty());
		nova.setPriceActual(linha.getPriceActual());
		nova.setLineNetAmt(linha.getLineNetAmt());
		nova.setLine(DB.getSQLValueEx(trxName,
				"SELECT MAX(Line)+10 FROM LBR_NotaFiscalLine WHERE LBR_NotaFiscal_ID=?", nf.get_ID()));
		nova.saveEx();
		return nova;
	}

	private void ajusta(MLBRNotaFiscalLine linha, Parcela parcela) {
		MLBRNotaFiscalLine origem = parcela.item.getLinha();
		BigDecimal valor = parcela.rateio.valor(origem.getLineNetAmt());
		BigDecimal quantidade = parcela.rateio.quantidade(origem.getQty());

		linha.setC_UOM_ID(origem.getC_UOM_ID());
		linha.setQty(quantidade);
		linha.setPriceActual(RateioDevolucao.preco(valor, quantidade, origem.getPriceActual()));
		linha.setLineNetAmt(valor);
		linha.saveEx();

		MLBRDocLineDetailsNfe detalhes = MLBRDocLineDetailsNfe.getOfPO(linha);

		if (detalhes == null)
			throw new AdempiereException("A linha " + linha.getLine() + " da Nota Fiscal ficou sem os dados fiscais");

		List<Parcela> parcelas = new ArrayList<Parcela>();
		parcelas.add(parcela);
		espelho.aplica(detalhes, parcelas, getLBR_CFOP_ID(parcela.item));
	}

	private void ajustaCabecalho(MLBRNotaFiscal nf) {
		List<String> cfops = new ArrayList<String>();

		for (MLBRNotaFiscalLine linha : nf.getLines()) {
			MLBRDocLineDetailsNfe detalhes = MLBRDocLineDetailsNfe.getOfPO(linha);
			int LBR_CFOP_ID = detalhes != null ? detalhes.getLBR_CFOP_ID() : 0;

			if (LBR_CFOP_ID <= 0)
				throw new AdempiereException("Linha " + linha.getLine() + ": informe o CFOP da devolução, que não"
						+ " está na configuração do tipo de documento " + tipo.getName());

			cfops.add(new MLBRCFOP(ctx, LBR_CFOP_ID, trxName).getValue());
		}

		String finalidade = CFOPDevolucao.getFinalidade(solicitacao.getMotivo(), cfops);

		if (finalidade == null)
			throw new AdempiereException("A nota ficou com CFOP de devolução e de outras operações: "
					+ String.join(", ", cfops));

		nf.setLBR_FinNFe(finalidade);
		nf.setLBR_tpNFCredito(solicitacao.getMotivo() == MotivoDevolucao.RECUSA
				? NFeDebitCreditType.CREDIT_RETURN.getCode() : null);

		if (CFOPDevolucao.getDestino(cfops.get(0)) != null)
			nf.setLBR_NFE_DestinationType(CFOPDevolucao.getDestino(cfops.get(0)));

		// A devolução do consumidor final é dele: o DIFAL da venda só volta com o mesmo indicador
		if (!nota.isCompra())
			nf.setLBR_NFeIndFinal(nota.getNotaFiscal().getLBR_NFeIndFinal());

		String texto = getTexto();
		String informacoes = nf.getLBR_TaxPayerInfo();

		if (informacoes == null || !informacoes.contains(nota.getChave()))
			nf.setLBR_TaxPayerInfo(informacoes == null || informacoes.trim().isEmpty() ? texto
					: informacoes.trim() + " " + texto);

		referencia(nf);
	}

	private String getTexto() {
		MLBRNotaFiscal origem = nota.getNotaFiscal();
		StringBuilder texto = new StringBuilder(solicitacao.getMotivo().getDescricao()).append(" referente à ")
				.append(nota);

		if (origem.getLBR_NFeSerie() != null && !origem.getLBR_NFeSerie().trim().isEmpty())
			texto.append(", série ").append(origem.getLBR_NFeSerie().trim());

		return texto.append(", de ").append(new SimpleDateFormat("dd/MM/yyyy").format(origem.getDateDoc()))
				.append(", chave ").append(nota.getChave()).append(".").toString();
	}

	/** A devolução referencia só a nota de origem (rejeições 255 e 321) */
	private void referencia(MLBRNotaFiscal nf) {
		boolean referenciada = false;

		for (MLBRNotaFiscalDocRef ref : nf.getDocRefs()) {
			if (!MLBRNotaFiscalDocRef.LBR_NFEDOCREFTYPE_NF_E.equals(ref.getLBR_NFeDocRefType()))
				continue;

			if (!referenciada && nota.getChave().equals(ref.getLBR_NFeID()))
				referenciada = true;
			else
				ref.deleteEx(true);
		}

		if (referenciada)
			return;

		MLBRNotaFiscalDocRef ref = new MLBRNotaFiscalDocRef(ctx, 0, trxName);
		ref.setAD_Org_ID(nf.getAD_Org_ID());
		ref.setLBR_NotaFiscal_ID(nf.get_ID());
		ref.setLBR_NFeDocRefType(MLBRNotaFiscalDocRef.LBR_NFEDOCREFTYPE_NF_E);
		ref.setLBR_NFeID(nota.getChave());
		ref.saveEx();
	}

	// ------------------------------------------------------------ apoio

	private void confereTotais() {
		BigDecimal total = resultado.notaFiscal.getGrandTotal();

		if (resultado.credito != null && resultado.credito.getGrandTotal().abs().compareTo(total) != 0)
			resultado.avisos.add("A fatura de crédito é de " + valor(resultado.credito.getGrandTotal())
					+ ", e a Nota Fiscal, de " + valor(total) + ". Confira o valor a creditar");
	}

	private static String valor(BigDecimal valor) {
		return "R$ " + TextUtil.bigdecimalToString(valor).replace('.', ',');
	}

	/** @return documento já gerado para a autorização, por este motor ou por outro plugin, ou null */
	private <T extends PO> T getGerado(String tabela) {
		return new Query(ctx, tabela, "M_RMA_ID=?" + NAO_ANULADO, trxName)
			.setParameters(resultado.autorizacao.get_ID())
			.setOrderBy(tabela + "_ID")
			.first();
	}

	/** Endereço do parceiro da devolução: o da origem ou, se o parceiro for outro, o principal dele */
	private int getC_BPartner_Location_ID(int C_BPartner_ID, int C_BPartner_Location_ID) {
		if (resultado.autorizacao.getC_BPartner_ID() == C_BPartner_ID)
			return C_BPartner_Location_ID;

		if (solicitacao.getC_BPartner_Location_ID() > 0)
			return solicitacao.getC_BPartner_Location_ID();

		MBPartnerLocation[] enderecos = MBPartnerLocation.getForBPartner(ctx,
				resultado.autorizacao.getC_BPartner_ID(), trxName);

		if (enderecos.length == 0)
			throw new AdempiereException("O cliente da devolução não tem endereço cadastrado");

		for (MBPartnerLocation endereco : enderecos)
			if (endereco.isBillTo())
				return endereco.get_ID();

		return enderecos[0].get_ID();
	}

	static void processa(PO documento, String acao) {
		DocAction doc = (DocAction) documento;
		documento.set_ValueOfColumn("DocAction", acao);

		try {
			if (!doc.processIt(acao))
				throw new AdempiereException(Msg.parseTranslation(documento.getCtx(), doc.getDocumentInfo() + ": "
						+ (doc.getProcessMsg() != null ? doc.getProcessMsg() : "@Error@")));
		} catch (AdempiereException e) {
			throw e;
		} catch (Exception e) {
			throw new AdempiereException(e);
		}

		documento.saveEx();
	}
}
