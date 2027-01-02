package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;

import org.idempierelbr.base.util.NFeCancellation;
import org.junit.jupiter.api.Test;

/**
 * Trava do cancelamento de NF-e e NFC-e ({@link NFeCancellation}). Sem banco, sem rede.
 */
class NFeCancellationTest {

	private static final String NFE = "55";
	private static final String NFCE = "65";

	private static final Timestamp AUTHORIZED = Timestamp.valueOf("2027-03-10 14:30:00");
	private static final Timestamp ONE_HOUR_LATER = Timestamp.valueOf("2027-03-10 15:30:00");
	private static final Timestamp DEADLINE = Timestamp.valueOf("2027-03-11 14:30:00");
	private static final Timestamp AFTER_DEADLINE = Timestamp.valueOf("2027-03-11 14:30:01");

	@Test
	void blockedEvenWithinTheDeadline() {
		assertThat(NFeCancellation.getError("N", NFE, AUTHORIZED, ONE_HOUR_LATER))
				.contains("bloqueado", NFeCancellation.SYSCONFIG, "NF-e de devolução");
	}

	@Test
	void missingOrUnknownValueBlocks() {
		for (String policy : new String[] { null, "", " ", "S", "24", "true" })
			assertThat(NFeCancellation.getError(policy, NFE, AUTHORIZED, ONE_HOUR_LATER)).as("valor '%s'", policy)
					.contains("bloqueado");
	}

	@Test
	void deadlineCountsFromTheAuthorization() {
		assertThat(NFeCancellation.getError("P", NFE, AUTHORIZED, ONE_HOUR_LATER)).isNull();
		assertThat(NFeCancellation.getError("P", NFE, AUTHORIZED, DEADLINE)).as("o limite exato ainda vale").isNull();
		assertThat(NFeCancellation.getError("P", NFE, AUTHORIZED, AFTER_DEADLINE))
				.contains("NF-e", "11/03/2027 14:30", "24 horas", "33%", "NF-e de devolução");
	}

	@Test
	void nfceHasThirtyMinutes() {
		assertThat(NFeCancellation.getError("P", NFCE, AUTHORIZED, Timestamp.valueOf("2027-03-10 15:00:00")))
				.as("o limite exato ainda vale").isNull();
		assertThat(NFeCancellation.getError("P", NFCE, AUTHORIZED, Timestamp.valueOf("2027-03-10 15:00:01")))
				.contains("NFC-e", "10/03/2027 15:00", "30 minutos");
		assertThat(NFeCancellation.getError("N", NFCE, AUTHORIZED, AUTHORIZED)).contains("bloqueado");
		assertThat(NFeCancellation.getError("Y", NFCE, AUTHORIZED, AFTER_DEADLINE)).isNull();
	}

	@Test
	void warningShowsTheDeadlineOfEachModel() {
		assertThat(NFeCancellation.getWarning(NFE)).contains("Cancelamento de NF-e", "24 horas", "66%", "33%");
		assertThat(NFeCancellation.getWarning(NFCE)).contains("Cancelamento de NFC-e", "30 minutos", "66%", "33%");
	}

	@Test
	void deadlineWithoutAuthorizationTimeBlocks() {
		assertThat(NFeCancellation.getError("P", NFE, null, ONE_HOUR_LATER)).contains("hora de autorização");
	}

	@Test
	void allowedAtAnyTime() {
		assertThat(NFeCancellation.getError("Y", NFE, AUTHORIZED, AFTER_DEADLINE)).isNull();
		assertThat(NFeCancellation.getError("Y", NFE, null, AFTER_DEADLINE)).isNull();
		assertThat(NFeCancellation.getError(" y ", NFE, AUTHORIZED, AFTER_DEADLINE)).isNull();
	}
}
