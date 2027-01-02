package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPO;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.nfe.devolucao.BuscaProduto;
import org.idempierelbr.nfe.devolucao.ItemOrigem;
import org.idempierelbr.nfe.devolucao.LoteDevolucao;
import org.idempierelbr.nfe.devolucao.MotivoDevolucao;
import org.idempierelbr.nfe.devolucao.NotaOrigem;
import org.idempierelbr.nfe.devolucao.PreviaDevolucao;
import org.idempierelbr.nfe.devolucao.ResultadoDevolucao;
import org.junit.jupiter.api.Test;

/**
 * O que a tela de devolução faz por baixo: notas e itens escolhidos, prévia dos valores e a
 * sugestão da nota pelo produto.
 * <p>
 * Rode com {@code IDEMPIERE_HOME} apontando para um banco com as migrações em dia:
 * {@code mvn -o clean verify -Ptestes -Dtest=LoteDevolucaoIT -Dsurefire.failIfNoSpecifiedTests=false}.
 */
class LoteDevolucaoIT extends AbstractDevolucaoIT {

	private LoteDevolucao batch(boolean purchase) {
		LoteDevolucao batch = new LoteDevolucao(Env.getCtx(), purchase);
		batch.setC_DocType_ID(purchase ? vendorReturn : customerReturn);
		return batch;
	}

	private static BigDecimal bd(String value) {
		return new BigDecimal(value);
	}

	// ------------------------------------------------------------ prévia

	@Test
	void previewIsTheTotalOfTheGeneratedNote() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "7", "33.33")), "5.102", "1.102");
		MLBRDocLineDetailsNfe details = MLBRDocLineDetailsNfe.getOfPO(source.getLines()[0]);
		details.setFreightAmt(bd("10.00"));
		details.setSurcharges(bd("3.00"));
		details.setDiscountAmt(bd("5.00"));
		details.saveEx();
		MLBRDocLineICMS icms = addTaxes(source, 0, "10_1", "233.31", "18", "42.00", "23.33");
		icms.setLBR_ICMSST_TaxBaseAmt(bd("300.00"));
		icms.setLBR_ICMSST_TaxRate(bd("18"));
		icms.setLBR_ICMSST_TaxAmt(bd("12.00"));
		icms.setLBR_ICMSST_IsTaxIncluded(false);
		icms.saveEx();

		LoteDevolucao batch = batch(true);
		NotaOrigem note = batch.adiciona(new NotaOrigem(source));
		batch.setQuantidade(note.getItens().get(0), bd("3"));
		PreviaDevolucao preview = new PreviaDevolucao(batch.getSolicitacao(note));

		assertThat(preview.getMercadorias()).isEqualByComparingTo("99.99");
		assertThat(preview.getICMS()).isEqualByComparingTo("18.00");
		assertThat(preview.getICMSST()).as("12,00 x 3/7").isEqualByComparingTo("5.14");
		assertThat(preview.getIPI()).as("23,33 x 3/7").isEqualByComparingTo("10.00");
		assertThat(preview.getDespesas()).as("4,29 + 1,29").isEqualByComparingTo("5.58");
		assertThat(preview.getDesconto()).isEqualByComparingTo("2.14");

		MLBRNotaFiscal nf = batch.gera(note, getTrxName()).getNotaFiscal();
		assertThat(preview.getTotal()).as("o total mostrado é o da nota").isEqualByComparingTo(nf.getGrandTotal());
		assertThat(nf.getGrandTotal()).as("99,99 + 5,14 + 10,00 + 5,58 - 2,14").isEqualByComparingTo("118.57");
	}

	@Test
	void quantityOverTheBalanceIsAnErrorAndNotAValue() {
		LoteDevolucao batch = batch(true);
		NotaOrigem note = batch.adiciona(
				new NotaOrigem(supplierNote(trade(false, TREE_FARM, line(OAK, "2", "10")), "5.102", "1.102")));
		ItemOrigem item = note.getItens().get(0);
		batch.setQuantidade(item, bd("3"));

		assertThat(batch.getSolicitacao(note).getErros()).singleElement().asString().contains("maior que o saldo");
		assertThat(batch.getSolicitacao(note).getValor(item)).isZero();
		assertThat(new PreviaDevolucao(batch.getSolicitacao(note)).getTotal()).isZero();
	}

	// ------------------------------------------------------------ pelo produto

	@Test
	void productsComeFromTheLastNoteAndThenFromThePrevious() {
		MLBRNotaFiscal older = supplierNote(trade(false, TREE_FARM, line(OAK, "5", "10")), "5.102", "1.102");
		older.setDateDoc(TimeUtil.addDays(TODAY, -10));
		older.saveEx();
		MLBRNotaFiscal newer = supplierNote(trade(false, TREE_FARM, line(OAK, "2", "12")), "5.102", "1.102");
		LoteDevolucao batch = batch(true);

		assertThat(batch.adicionaProduto(OAK, bd("1"), search())).isZero();
		assertThat(quantities(batch)).containsExactly(newer.getDocumentNo() + "=1");

		assertThat(batch.adicionaProduto(OAK, bd("3"), search())).as("conta o que já está no lote").isZero();
		assertThat(quantities(batch)).containsExactly(newer.getDocumentNo() + "=2", older.getDocumentNo() + "=2");

		assertThat(batch.adicionaProduto(OAK, bd("10"), search())).as("só há mais 3").isEqualByComparingTo("7");
		assertThat(quantities(batch)).containsExactly(newer.getDocumentNo() + "=2", older.getDocumentNo() + "=5");
	}

	@Test
	void theNoteOfAnItemCanBeChanged() {
		MLBRNotaFiscal older = supplierNote(trade(false, TREE_FARM, line(OAK, "1", "10")), "5.102", "1.102");
		MLBRNotaFiscal newer = supplierNote(trade(false, TREE_FARM, line(OAK, "3", "12")), "5.102", "1.102");
		LoteDevolucao batch = batch(true);
		batch.adicionaProduto(OAK, bd("2"), search());
		ItemOrigem current = batch.getNotas().get(0).getItens().get(0);
		ItemOrigem other = new NotaOrigem(older).getItens().get(0);

		assertThat(batch.troca(current, other)).as("só cabe 1 na outra").isEqualByComparingTo("1");
		assertThat(quantities(batch)).containsExactly(newer.getDocumentNo() + "=1", older.getDocumentNo() + "=1");

		batch.setQuantidade(batch.getNotas().get(1).getItens().get(0), null);
		assertThat(batch.troca(current, other)).isZero();
		assertThat(quantities(batch)).as("a nota que ficou sem item sai do lote")
				.containsExactly(older.getDocumentNo() + "=1");
	}

	@Test
	void productIsFoundByAnyCodeOrByName() {
		// O GardenWorld já tem o fornecedor do produto, sem o código dele
		MProductPO vendor = new Query(Env.getCtx(), MProductPO.Table_Name, "M_Product_ID=? AND C_BPartner_ID=?",
				getTrxName()).setParameters(OAK, TREE_FARM).firstOnly();
		vendor.setVendorProductNo("forn-123");
		vendor.saveEx();
		MProduct oak = MProduct.get(Env.getCtx(), OAK);

		assertThat(products("FORN-123", TREE_FARM)).containsExactly(OAK);
		assertThat(products("FORN-123", 0)).containsExactly(OAK);
		assertThat(products("FORN-123", DictionaryIDs.C_BPartner.SEED_FARM.id)).as("código de outro fornecedor").isEmpty();
		assertThat(products(" " + oak.getValue().toLowerCase() + " ", 0)).containsExactly(OAK);
		assertThat(products("tree oak", 0)).as("palavras em qualquer ordem").contains(OAK);
		assertThat(products("  ", 0)).isEmpty();
	}

	// ------------------------------------------------------------ motivo e parceiro

	@Test
	void refusalTakesTheWholeNote() {
		LoteDevolucao batch = batch(false);
		NotaOrigem note = batch.adiciona(new NotaOrigem(ownNote(
				trade(true, JOE_BLOCK, line(OAK, "2", "60"), line(ELM, "1", "20")), MLBRNotaFiscal.MODEL_NFE, "5.102")));
		batch.setQuantidade(note.getItens().get(0), BigDecimal.ONE);
		batch.setCFOP(note.getItens().get(0), "1.411");

		batch.setMotivo(MotivoDevolucao.RECUSA);

		assertThat(quantities(batch)).containsExactly(note.getNotaFiscal().getDocumentNo() + "=2",
				note.getNotaFiscal().getDocumentNo() + "=1");
		assertThat(batch.getSolicitacao(note).getCFOP(note.getItens().get(0)))
				.as("o CFOP escolhido era do outro motivo").isEqualTo("1.949");
		assertThat(batch.getSolicitacao(note).getErros()).isEmpty();
	}

	@Test
	void theCustomerIsAskedOnlyForTheConsumerNote() {
		LoteDevolucao batch = batch(false);
		NotaOrigem nfe = batch.adiciona(new NotaOrigem(
				ownNote(trade(true, JOE_BLOCK, line(OAK, "1", "60")), MLBRNotaFiscal.MODEL_NFE, "5.102")));
		assertThat(batch.isParceiroNecessario()).isFalse();
		NotaOrigem nfce = batch.adiciona(new NotaOrigem(
				ownNote(trade(true, JOE_BLOCK, line(OAK, "1", "60")), MLBRNotaFiscal.MODEL_NFCE, "5.102")));
		assertThat(batch.isParceiroNecessario()).isTrue();

		batch.setTudo(nfe);
		batch.setTudo(nfce);
		assertThat(batch.getSolicitacao(nfe).getErros()).isEmpty();
		assertThat(batch.getSolicitacao(nfce).getErros()).singleElement().asString().contains("Informe o cliente");

		batch.setParceiro(TREE_FARM, 0);
		assertThat(batch.getSolicitacao(nfce).getErros()).isEmpty();
		assertThat(batch.getSolicitacao(nfe).getC_BPartner_ID()).as("a NF-e já tem o cliente dela").isZero();
	}

	// ------------------------------------------------------------ geração

	@Test
	void balanceIsReadAgainWhenGenerating() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "5", "10")), "5.102", "1.102");
		LoteDevolucao mine = batch(true);
		NotaOrigem note = mine.adiciona(new NotaOrigem(source));
		mine.setQuantidade(note.getItens().get(0), bd("4"));

		LoteDevolucao other = batch(true);
		NotaOrigem sameNote = other.adiciona(new NotaOrigem(source));
		other.setQuantidade(sameNote.getItens().get(0), bd("2"));
		other.gera(sameNote, getTrxName());

		assertThatThrownBy(() -> mine.gera(note, getTrxName())).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("maior que o saldo").hasMessageContaining("3");
	}

	@Test
	void noteRejectedAfterEnteringIsNotReturned() {
		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "5", "10")), "5.102", "1.102");
		LoteDevolucao batch = batch(true);
		NotaOrigem note = batch.adiciona(new NotaOrigem(source));
		batch.setTudo(note);
		source.setDocStatus(MLBRNotaFiscal.DOCSTATUS_Reversed);
		source.saveEx();

		assertThatThrownBy(() -> batch.gera(note, getTrxName())).hasMessageContaining("não está completada");
	}

	@Test
	void movementThatNeedsConfirmationIsReported() {
		// No GardenWorld, só o recebimento da devolução do cliente exige a conferência
		LoteDevolucao sale = batch(false);
		NotaOrigem sold = sale.adiciona(new NotaOrigem(
				ownNote(trade(true, JOE_BLOCK, line(OAK, "1", "60")), MLBRNotaFiscal.MODEL_NFE, "5.102")));
		sale.setTudo(sold);
		ResultadoDevolucao pending = sale.gera(sold, getTrxName());
		assertThat(pending.getMovimento().isProcessed()).isFalse();
		assertThat(pending.getAvisos()).anyMatch(a -> a.contains("aguarda a conferência"));

		LoteDevolucao purchase = batch(true);
		NotaOrigem bought = purchase.adiciona(
				new NotaOrigem(supplierNote(trade(false, TREE_FARM, line(OAK, "1", "10")), "5.102", "1.102")));
		purchase.setTudo(bought);
		ResultadoDevolucao done = purchase.gera(bought, getTrxName());
		assertThat(done.getMovimento().isProcessed()).isTrue();
		assertThat(done.getAvisos()).noneMatch(a -> a.contains("conferência"));
	}

	@Test
	void onlyReturnableNotesOfTheOperationEnter() {
		NotaOrigem sale = new NotaOrigem(
				ownNote(trade(true, JOE_BLOCK, line(OAK, "1", "60")), MLBRNotaFiscal.MODEL_NFE, "5.102"));
		assertThatThrownBy(() -> batch(true).adiciona(sale)).hasMessageContaining("é de venda");

		MLBRNotaFiscal source = supplierNote(trade(false, TREE_FARM, line(OAK, "1", "10")), "5.102", "1.102");
		LoteDevolucao batch = batch(true);
		NotaOrigem note = batch.adiciona(new NotaOrigem(source));
		assertThat(batch.adiciona(new NotaOrigem(source))).as("a mesma nota entra uma vez").isSameAs(note);
		batch.setTudo(note);
		batch.gera(note, getTrxName());

		assertThatThrownBy(() -> batch(true).adiciona(new NotaOrigem(source))).hasMessageContaining("toda devolvida");
	}

	private static List<String> quantities(LoteDevolucao batch) {
		return batch.getNotas().stream()
				.flatMap(n -> batch.getItensEscolhidos(n).stream())
				.map(i -> i.getNota().getNotaFiscal().getDocumentNo() + "="
						+ batch.getQuantidade(i).stripTrailingZeros().toPlainString())
				.collect(Collectors.toList());
	}

	private List<Integer> products(String text, int C_BPartner_ID) {
		return BuscaProduto.busca(Env.getCtx(), text, C_BPartner_ID, 20, getTrxName()).stream()
				.map(MProduct::get_ID).collect(Collectors.toList());
	}
}
