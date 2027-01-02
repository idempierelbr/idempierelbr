package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.idempierelbr.nfe.devolucao.CasamentoItens;
import org.idempierelbr.nfe.devolucao.CasamentoItens.Item;
import org.idempierelbr.nfe.devolucao.CasamentoItens.Movimento;
import org.idempierelbr.nfe.devolucao.SituacaoIPIDevolucao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Ligação dos itens das notas de um pedido com os recebimentos dele, e a CST do IPI na devolução */
class CasamentoItensTest {

	private static final int P = 100;
	private static final int OTHER = 200;

	@Test
	void eachNoteGetsTheReceiptOfTheSameQuantity() {
		CasamentoItens match = match(items(item(1, 0, P, 0, "5"), item(2, 0, P, 0, "3")),
				receipts(receipt(11, 1, P, 50, "3"), receipt(12, 2, P, 50, "5")));

		assertThat(parts(match, 1)).containsExactly("12=5");
		assertThat(parts(match, 2)).containsExactly("11=3");
	}

	@Test
	void theReceiptInformedByTheNoteComesFirst() {
		CasamentoItens match = match(items(item(1, 2, P, 0, "5")),
				receipts(receipt(11, 1, P, 50, "5"), receipt(12, 2, P, 50, "8")));

		assertThat(parts(match, 1)).containsExactly("12=5");
	}

	@Test
	void theOrderLineComesBeforeTheProduct() {
		CasamentoItens match = match(items(item(1, 0, P, 50, "5"), item(2, 0, P, 60, "5")),
				receipts(receipt(11, 1, P, 60, "5"), receipt(12, 1, P, 50, "5")));

		assertThat(parts(match, 1)).containsExactly("12=5");
		assertThat(parts(match, 2)).containsExactly("11=5");
	}

	@Test
	void anotherOrderLineOfTheSameProductIsNotUsed() {
		CasamentoItens match = match(items(item(1, 0, P, 50, "5")), receipts(receipt(11, 1, P, 60, "5")));

		assertThat(match.getPartes(1)).isEmpty();
	}

	@Test
	void oneNoteReceivedInTwoDeliveries() {
		CasamentoItens match = match(items(item(1, 0, P, 0, "10")),
				receipts(receipt(11, 1, P, 50, "6"), receipt(12, 2, P, 50, "4")));

		assertThat(parts(match, 1)).containsExactly("11=6", "12=4");
	}

	@Test
	void twoNotesReceivedTogetherDoNotShareTheSameUnits() {
		CasamentoItens match = match(items(item(1, 0, P, 0, "6"), item(2, 0, P, 0, "4")),
				receipts(receipt(11, 1, P, 50, "10")));

		assertThat(parts(match, 1)).containsExactly("11=6");
		assertThat(parts(match, 2)).containsExactly("11=4");
	}

	@Test
	void itemWithoutUnitConversionGetsTheWholeReceipt() {
		CasamentoItens match = match(items(item(1, 0, P, 0, null), item(2, 0, OTHER, 0, "1")),
				receipts(receipt(11, 1, P, 50, "12"), receipt(12, 1, P, 51, "3"), receipt(13, 1, OTHER, 52, "1")));

		assertThat(parts(match, 1)).containsExactly("11=12");
		assertThat(parts(match, 2)).containsExactly("13=1");
	}

	@Test
	void everyItemWithoutUnitConversionGetsItsOwnReceipt() {
		CasamentoItens match = match(
				items(item(1, 0, P, 50, null), item(2, 0, OTHER, 51, null), item(3, 0, P, 52, null)),
				receipts(receipt(11, 1, P, 50, "12"), receipt(12, 1, OTHER, 51, "3"), receipt(13, 1, P, 52, "6")));

		assertThat(parts(match, 1)).containsExactly("11=12");
		assertThat(parts(match, 2)).as("o primeiro recebimento já foi usado").containsExactly("12=3");
		assertThat(parts(match, 3)).containsExactly("13=6");
	}

	@Test
	void whatWasNotReceivedHasNoReceipt() {
		CasamentoItens match = match(items(item(1, 0, P, 0, "10"), item(2, 0, OTHER, 0, "1")),
				receipts(receipt(11, 1, P, 50, "7")));

		assertThat(parts(match, 1)).containsExactly("11=7");
		assertThat(match.getPartes(2)).isEmpty();
	}

	@ParameterizedTest(name = "IPI {0}, entrada {1}: {2}")
	@CsvSource({ "50, true, 00", "53, true, 03", "99, true, 49", "50, false, 50", "00, false, 50", "49, false, 99",
			"55, false, 55", "00, true, 00" })
	void ipiStatusFollowsTheDirectionOfTheReturn(String CST, boolean isEntry, String expected) {
		assertThat(SituacaoIPIDevolucao.getSituacao(CST, isEntry)).isEqualTo(expected);
	}

	private static CasamentoItens match(List<Item> items, List<Movimento> receipts) {
		return new CasamentoItens(items, receipts);
	}

	private static List<Item> items(Item... items) {
		return Arrays.asList(items);
	}

	private static List<Movimento> receipts(Movimento... receipts) {
		return Arrays.asList(receipts);
	}

	private static Item item(int id, int M_InOut_ID, int M_Product_ID, int C_OrderLine_ID, String qty) {
		return new Item(id, M_InOut_ID, M_Product_ID, C_OrderLine_ID, qty == null ? null : new BigDecimal(qty));
	}

	private static Movimento receipt(int id, int M_InOut_ID, int M_Product_ID, int C_OrderLine_ID, String qty) {
		return new Movimento(id, M_InOut_ID, M_Product_ID, C_OrderLine_ID, new BigDecimal(qty));
	}

	private static List<String> parts(CasamentoItens match, int id) {
		return match.getPartes(id).stream()
				.map(p -> p.getMovimento().getM_InOutLine_ID() + "=" + p.getQuantidade().toPlainString())
				.collect(Collectors.toList());
	}
}
