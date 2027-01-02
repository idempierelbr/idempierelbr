package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import org.idempierelbr.nfe.devolucao.SituacaoICMSDevolucao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** CST ou CSOSN da devolução, no regime de quem a emite. */
class SituacaoICMSDevolucaoTest {

	@ParameterizedTest(name = "{0} de {1} para {2} (ICMS {3}, ST {4}): {5}")
	@CsvSource({
			// mesmo regime: espelha a nota
			"TN, 00, TN, true, false, 00", "TN, 10_1, TN, true, true, 10_1", "TN, 20, TN, true, false, 20",
			"TN, 60, TN, false, false, 60", "TN, 70, TN, true, true, 70", "TN, 41_1, TN, false, false, 41_1",
			"SN, 102, SN, false, false, 102", "SN, 500, SN, false, false, 500", "SN, 202, SN, false, true, 900",
			// o Simples não transfere crédito na devolução
			"SN, 101, SN, false, false, 102",
			// fornecedor do regime normal, empresa do Simples
			"TN, 00, SN, true, false, 900", "TN, 10_1, SN, true, true, 900", "TN, 60, SN, false, false, 500",
			"TN, 40, SN, false, false, 400",
			// fornecedor do Simples, empresa do regime normal
			"SN, 102, TN, false, false, 90_2", "SN, 101, TN, false, false, 90_2", "SN, 500, TN, false, false, 60",
			"SN, 400, TN, false, false, 41_1", "SN, 201, TN, false, true, 90_2" })
	void statusFollowsTheRegimeOfTheIssuer(String origem, String situacao, String emitente, boolean icms, boolean st,
			String esperado) {
		assertThat(SituacaoICMSDevolucao.getSituacao(origem, situacao, emitente, icms, st)).isEqualTo(esperado);
	}

	@Test
	void unknownStatusIsNotGuessed() {
		assertThat(SituacaoICMSDevolucao.getSituacao("TN", null, "SN", true, false)).isNull();
		assertThat(SituacaoICMSDevolucao.getSituacao("TN", " ", "TN", true, false)).isNull();
	}
}
