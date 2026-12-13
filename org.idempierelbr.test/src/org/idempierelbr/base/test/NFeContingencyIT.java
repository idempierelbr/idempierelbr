package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempierelbr.base.model.MLBRNFeContingency;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.util.NFeContingency;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.Test;

/**
 * Janela Contingência da NF-e contra o banco: validações do período, busca do
 * período em vigor e aplicação na nota. Tudo fica na transação do teste, desfeita
 * no fim.
 * <p>
 * Precisa de um banco com a migração da tabela LBR_NFeContingency; aponte
 * {@code IDEMPIERE_HOME} para o idempiere.properties dele e rode
 * {@code mvn -o verify -Dtest=NFeContingencyIT -DfailIfNoTests=false}.
 */
class NFeContingencyIT extends AbstractLBRTestCase {

	private static final String REASON = "SEFAZ autorizadora fora do ar sem previsão de retorno";

	private static final Timestamp DAY_1 = TimeUtil.getDay(2026, 3, 1);
	private static final Timestamp DAY_2 = TimeUtil.getDay(2026, 3, 2);
	private static final Timestamp DAY_3 = TimeUtil.getDay(2026, 3, 3);
	private static final Timestamp DAY_5 = TimeUtil.getDay(2026, 3, 5);

	@Test
	void openPeriodIsActiveFromItsStart() {
		period("55", NFeContingency.TPEMIS_FSDA, DAY_2, null).saveEx();

		assertThat(active("55", DAY_1)).as("antes da entrada").isNull();
		assertThat(active("55", DAY_2)).isNotNull();
		assertThat(active("55", DAY_5).getLBR_NFeTpEmis()).isEqualTo(NFeContingency.TPEMIS_FSDA);
		assertThat(active("65", DAY_5)).as("outro modelo").isNull();
	}

	@Test
	void closedPeriodEndsAtTheExitDate() {
		period("55", NFeContingency.TPEMIS_EPEC, DAY_1, DAY_3).saveEx();

		assertThat(active("55", DAY_2)).isNotNull();
		assertThat(active("55", DAY_3)).as("a saída já é emissão normal").isNull();
	}

	@Test
	void overlappingPeriodsAreRejected() {
		period("55", NFeContingency.TPEMIS_FSDA, DAY_1, DAY_3).saveEx();

		assertThat(period("55", NFeContingency.TPEMIS_EPEC, DAY_3, null).save())
				.as("começa na saída do anterior").isTrue();
		assertThat(period("55", NFeContingency.TPEMIS_FSDA, DAY_2, DAY_5).save()).as("cruza os dois").isFalse();
		assertThat(period("65", NFeContingency.TPEMIS_OFFLINE, DAY_2, null).save())
				.as("NFC-e tem período próprio").isTrue();
	}

	@Test
	void inactivePeriodNeitherAppliesNorBlocks() {
		MLBRNFeContingency inactive = period("55", NFeContingency.TPEMIS_FSDA, DAY_1, null);
		inactive.setIsActive(false);
		inactive.saveEx();

		assertThat(active("55", DAY_2)).isNull();
		assertThat(period("55", NFeContingency.TPEMIS_EPEC, DAY_2, null).save()).isTrue();
	}

	@Test
	void invalidPeriodsAreRejected() {
		assertThat(period("55", NFeContingency.TPEMIS_FSDA, DAY_2, DAY_2).save()).as("saída igual à entrada")
				.isFalse();

		MLBRNFeContingency shortReason = period("55", NFeContingency.TPEMIS_FSDA, DAY_2, null);
		shortReason.setLBR_ContingencyReason("SEFAZ fora");
		assertThat(shortReason.save()).as("justificativa curta").isFalse();

		assertThat(period("65", NFeContingency.TPEMIS_FSDA, DAY_2, null).save()).as("FS-DA na NFC-e").isFalse();

		// A organização HQ do GardenWorld fica nos EUA: não há SVC que a atenda
		assertThatThrownBy(() -> period("55", NFeContingency.TPEMIS_SVCAN, DAY_2, null).saveEx())
				.isInstanceOf(AdempiereException.class).hasMessageContaining("UF");
	}

	@Test
	void applyToFollowsThePeriodInForce() {
		Timestamp anHourAgo = new Timestamp(System.currentTimeMillis() - 3_600_000L);
		MLBRNFeContingency period = period("55", NFeContingency.TPEMIS_EPEC, anHourAgo, null);
		period.saveEx();

		MLBRNotaFiscal nf = nf(NFeContingency.TPEMIS_NORMAL);
		MLBRNFeContingency.applyTo(nf);
		assertThat(nf.getLBR_NFeTpEmis()).isEqualTo(NFeContingency.TPEMIS_EPEC);
		assertThat(nf.getLBR_ContingencyDate()).isEqualTo(period.getLBR_ContingencyDate());
		assertThat(nf.getLBR_ContingencyReason()).isEqualTo(REASON);

		period.setLBR_ContingencyEndDate(new Timestamp(System.currentTimeMillis() - 60_000L));
		period.saveEx();

		MLBRNFeContingency.applyTo(nf);
		assertThat(nf.getLBR_NFeTpEmis()).as("sem chave gerada, segue o período: nenhum").isEqualTo(NFeContingency.TPEMIS_NORMAL);
		assertThat(nf.getLBR_ContingencyDate()).isNull();
		assertThat(nf.getLBR_ContingencyReason()).isNull();
	}

	@Test
	void applyToKeepsANoteAlreadyIssuedInFSDA() {
		MLBRNotaFiscal nf = nf(NFeContingency.TPEMIS_FSDA);
		nf.setLBR_ContingencyDate(DAY_1);
		nf.setLBR_ContingencyReason(REASON);
		nf.setLBR_NFeID("35261211222333000181550010000001235123456783");

		// Sem período em vigor: a nota já pode ter DANFE impresso
		MLBRNFeContingency.applyTo(nf);
		assertThat(nf.getLBR_NFeTpEmis()).isEqualTo(NFeContingency.TPEMIS_FSDA);
		assertThat(nf.getLBR_ContingencyDate()).isEqualTo(DAY_1);
	}

	private MLBRNFeContingency period(String model, String tpEmis, Timestamp start, Timestamp end) {
		MLBRNFeContingency period = new MLBRNFeContingency(Env.getCtx(), 0, getTrxName());
		period.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		period.setLBR_NFeModel(model);
		period.setLBR_NFeTpEmis(tpEmis);
		period.setLBR_ContingencyDate(start);
		period.setLBR_ContingencyEndDate(end);
		period.setLBR_ContingencyReason(REASON);
		return period;
	}

	private MLBRNFeContingency active(String model, Timestamp when) {
		return MLBRNFeContingency.getActive(Env.getCtx(), GARDEN_WORLD_HQ_ORG, model, when, getTrxName());
	}

	private MLBRNotaFiscal nf(String tpEmis) {
		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nf.setLBR_NFeModel(MLBRNotaFiscal.MODEL_NFE);
		nf.setLBR_NFeTpEmis(tpEmis);
		return nf;
	}
}
