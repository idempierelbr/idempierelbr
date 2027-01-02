package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.idempierelbr.nfe.devolucao.MotivoDevolucao.CONSERTO;
import static org.idempierelbr.nfe.devolucao.MotivoDevolucao.CONSIGNACAO;
import static org.idempierelbr.nfe.devolucao.MotivoDevolucao.CONSIGNACAO_SIMBOLICA;
import static org.idempierelbr.nfe.devolucao.MotivoDevolucao.DEVOLUCAO;
import static org.idempierelbr.nfe.devolucao.MotivoDevolucao.RECUSA;

import java.util.List;

import org.idempierelbr.nfe.devolucao.CFOPDevolucao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** CFOP, finalidade e destino da devolução a partir do CFOP da operação original. */
class CFOPDevolucaoTest {

	@ParameterizedTest(name = "fornecedor {0}, entrada {1}: devolve com {2}")
	@CsvSource({
			"5.102, 1.102, 5.202", "5.101, 1.101, 5.201", "6.102, 2.102, 6.202",
			"5.405, 1.403, 5.411", "5.401, 1.401, 5.410", "6.403, 2.403, 6.411",
			// o destino da mercadoria muda o CFOP, mesmo com o mesmo CFOP do fornecedor
			"5.102, 1.556, 5.556", "5.102, 1.551, 5.553", "5.405, 1.407, 5.413", "5.405, 1.406, 5.412",
			"5.102, 1.126, 5.210", "5.152, 1.152, 5.209", "5.917, 1.917, 5.918", "5.912, 1.912, 5.913",
			"5.655, 1.652, 5.661" })
	void purchaseReturnFollowsTheOwnEntryCFOP(String nota, String entrada, String esperado) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, nota, entrada)).isEqualTo(esperado);
	}

	@ParameterizedTest(name = "fornecedor {0}, sem CFOP próprio: devolve com {1}")
	@CsvSource({ "5.101, 5.202", "5.102, 5.202", "6.101, 6.202", "5.117, 5.202", "5.401, 5.411", "5.403, 5.411",
			"5.405, 5.411", "6.404, 6.411", "5.656, 5.662", "5.917, 5.918", "6102, 6.202" })
	void purchaseReturnWithoutOwnCFOPAssumesResale(String nota, String esperado) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, nota, null)).isEqualTo(esperado);
	}

	@ParameterizedTest(name = "nota de entrada própria {0}: devolve com {1}")
	@CsvSource({ "3.102, 7.202", "3.101, 7.201", "3.127, 7.211", "3.556, 7.556", "3.930, 7.930", "1.102, 5.202",
			"3.652, " })
	void returnOfAnEntryNoteIssuedByTheCompany(String nota, String esperado) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, nota, null)).isEqualTo(esperado);
	}

	@ParameterizedTest(name = "venda {0}: recebe com {1}")
	@CsvSource({ "5.101, 1.201", "5.102, 1.202", "6.102, 2.202", "6.107, 2.201", "6.108, 2.202", "6.404, 2.411", "5.401, 1.410", "5.403, 1.411",
			"5.405, 1.411", "6.403, 2.411", "6.110, 2.204", "5.551, 1.553", "7.101, 3.201", "7.501, 3.503",
			"7.654, ", "5.915, 1.916", "5.917, 1.918", "5.152, 1.209", "5.656, 1.662" })
	void saleReturnFollowsTheIssuedNote(String nota, String esperado) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, false, nota, null)).isEqualTo(esperado);
	}

	@ParameterizedTest
	@ValueSource(strings = { "5.910", "5.922", "5.929", "5.949", "5.124", "5.933" })
	void operationsWithoutACertainReturnCFOPAreLeftToTheCompany(String nota) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, false, nota, null)).isNull();
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, nota, null)).isNull();
	}

	@Test
	void ownCFOPWithoutReturnIsNotReplacedByTheSupplierOne() {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, "5.102", "1.910"))
				.as("a entrada foi como bonificação: 5.202 desfaria uma compra que não houve").isNull();
	}

	@Test
	void theReasonDefinesTheCFOPOfRepairAndConsignment() {
		assertThat(CFOPDevolucao.sugere(CONSERTO, true, "6.102", "2.102")).isEqualTo("6.915");
		assertThat(CFOPDevolucao.sugere(CONSERTO, false, "5.405", null)).isEqualTo("1.915");
		assertThat(CFOPDevolucao.sugere(CONSIGNACAO, true, "5.917", "1.917")).isEqualTo("5.918");
		assertThat(CFOPDevolucao.sugere(CONSIGNACAO_SIMBOLICA, true, "5.917", "1.917")).isEqualTo("5.919");
		assertThat(CFOPDevolucao.sugere(CONSIGNACAO, false, "6.917", null)).isEqualTo("2.918");
		assertThat(CFOPDevolucao.sugere(CONSERTO, true, "3.102", null)).as("não há x.915 para o exterior").isNull();
	}

	@Test
	void refusalIsACreditNoteAndOnlyExistsOnSales() {
		assertThat(CFOPDevolucao.sugere(RECUSA, false, "5.102", null)).isEqualTo("1.949");
		assertThat(CFOPDevolucao.sugere(RECUSA, true, "5.102", "1.102"))
				.as("quem recusa a compra não emite nota: devolve o DANFE").isNull();
		assertThat(CFOPDevolucao.getFinalidade(RECUSA, List.of("1.949"))).isEqualTo("5");
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "5", "4.102", "8.102", "51020", "abc" })
	void invalidCFOPHasNoSuggestion(String cfop) {
		assertThat(CFOPDevolucao.sugere(DEVOLUCAO, true, cfop, null)).isNull();
		assertThat(CFOPDevolucao.isDevolucao(cfop)).isFalse();
		assertThat(CFOPDevolucao.getDestino(cfop)).isNull();
	}

	@Test
	void purposeFollowsTheCFOPAndNotTheDocument() {
		assertThat(CFOPDevolucao.getFinalidade(DEVOLUCAO, List.of("5.202", "5.411"))).isEqualTo("4");
		assertThat(CFOPDevolucao.getFinalidade(CONSERTO, List.of("5.915"))).as("rejeição 327 com finNFe 4")
				.isEqualTo("1");
		assertThat(CFOPDevolucao.getFinalidade(DEVOLUCAO, List.of("5.913"))).as("retorno de demonstração")
				.isEqualTo("1");
		assertThat(CFOPDevolucao.getFinalidade(DEVOLUCAO, List.of("5.202", "5.913")))
				.as("misturados, a SEFAZ rejeita com qualquer finalidade").isNull();
	}

	@ParameterizedTest(name = "{0}: idDest {1}")
	@CsvSource({ "1.202, 1", "5.202, 1", "2.202, 2", "6.411, 2", "3.202, 3", "7.202, 3" })
	void destinationAgreesWithTheCFOP(String cfop, String destino) {
		assertThat(CFOPDevolucao.getDestino(cfop)).isEqualTo(destino);
	}
}
