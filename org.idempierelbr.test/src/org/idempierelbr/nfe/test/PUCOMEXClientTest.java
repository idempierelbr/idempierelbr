package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.nfe.pucomex.PUCOMEXClient;
import org.idempierelbr.nfe.pucomex.PUCOMEXException;
import org.idempierelbr.nfe.test.DUIMPFixture.FakePortal;
import org.junit.jupiter.api.Test;

/** Sessão com o Portal Único: login, renovação do token e recusas, sem rede. */
class PUCOMEXClientTest {

	private static final String SECRET = "segredo-de-teste";

	private final FakePortal portal = new FakePortal().on("/versoes", DUIMPFixture.versions());
	private final TestClock clock = new TestClock();
	private final String session = UUID.randomUUID().toString();

	@Test
	void loginSendsTheKeyAndTheQueriesSendTheRenewedToken() {
		PUCOMEXClient client = client();
		client.getDUIMPVersions(DUIMPFixture.NUMBER);
		client.getDUIMPVersions(DUIMPFixture.NUMBER);

		assertThat(portal.requests).containsExactly("POST https://portal/portal/api/autenticar/chave-acesso",
				"GET https://portal/duimp-api/api/ext/duimp/" + DUIMPFixture.NUMBER + "/versoes",
				"GET https://portal/duimp-api/api/ext/duimp/" + DUIMPFixture.NUMBER + "/versoes");
		assertThat(portal.headers.get(0)).containsEntry("Client-Id", "id").containsEntry("Client-Secret", SECRET)
				.containsEntry("Role-Type", "IMPEXP");
		assertThat(portal.headers.get(1)).containsEntry("Authorization", "jwt-1").containsEntry("X-CSRF-Token", "csrf-1")
				.as("a chave só vai no login").doesNotContainKey("Client-Secret");
		assertThat(portal.headers.get(2)).as("token renovado pela resposta anterior")
				.containsEntry("Authorization", "jwt-2").containsEntry("X-CSRF-Token", "csrf-2");
	}

	@Test
	void sessionIsSharedByTheClientsOfTheSameConfiguration() {
		client().getDUIMPVersions(DUIMPFixture.NUMBER);
		client().getDUIMPVersions(DUIMPFixture.NUMBER);

		assertThat(portal.logins()).isEqualTo(1);
	}

	@Test
	void expiredTokenOpensAnotherSession() {
		PUCOMEXClient client = client();
		client.getDUIMPVersions(DUIMPFixture.NUMBER);
		clock.advance(Duration.ofMinutes(61));
		client.getDUIMPVersions(DUIMPFixture.NUMBER);

		assertThat(portal.logins()).isEqualTo(2);
	}

	@Test
	void refusedTokenIsWorthOneNewLogin() {
		PUCOMEXClient client = client();
		client.getDUIMPVersions(DUIMPFixture.NUMBER);
		clock.advance(Duration.ofMinutes(5));
		portal.next(401, "{\"message\":\"Token inválido\"}");

		assertThat(client.getDUIMPVersions(DUIMPFixture.NUMBER)).isEqualTo(DUIMPFixture.versions());
		assertThat(portal.logins()).isEqualTo(2);
	}

	@Test
	void aSecondLoginInLessThanAMinuteIsNotSent() {
		PUCOMEXClient client = client();
		portal.next(422, "{\"message\":\"Chave de acesso inválida\",\"code\":\"PLAT-1\"}");
		assertThatThrownBy(() -> client.getDUIMPVersions(DUIMPFixture.NUMBER)).isInstanceOf(PUCOMEXException.class)
				.hasMessageContaining("Chave de acesso inválida").hasMessageContaining("PLAT-1")
				.hasMessageContaining("Client-Id").hasMessageNotContaining(SECRET);

		clock.advance(Duration.ofSeconds(20));
		assertThatThrownBy(() -> client.getDUIMPVersions(DUIMPFixture.NUMBER)).isInstanceOf(AdempiereException.class)
				.hasMessageContaining("40 segundos");
		assertThat(portal.logins()).isEqualTo(1);

		clock.advance(Duration.ofSeconds(41));
		assertThat(client.getDUIMPVersions(DUIMPFixture.NUMBER)).isEqualTo(DUIMPFixture.versions());
	}

	@Test
	void refusalsSayWhatToDo() {
		PUCOMEXClient client = client();
		client.getDUIMPVersions(DUIMPFixture.NUMBER);

		portal.next(403, "{\"message\":\"Acesso negado\",\"internal-code\":\"DIMP-9\"}");
		assertThatThrownBy(() -> client.getDUIMPVersions(DUIMPFixture.NUMBER)).hasMessageContaining("HTTP 403, DIMP-9")
				.hasMessageContaining("representa este importador");

		portal.next(422, "{\"message\":\"Limite excedido\",\"code\":\"PUCX-ER1001\"}");
		assertThatThrownBy(() -> client.getDUIMPVersions(DUIMPFixture.NUMBER))
				.isInstanceOfSatisfying(PUCOMEXException.class, e -> assertThat(e.isRateLimited()).isTrue())
				.hasMessageContaining("limite de consultas");

		portal.next(500, "<html>erro</html>");
		assertThatThrownBy(() -> client.getDUIMPVersions(DUIMPFixture.NUMBER)).hasMessageContaining("HTTP 500")
				.hasMessageNotContaining("<html>");
	}

	@Test
	void pathSegmentsAreEncoded() {
		PUCOMEXClient client = client();
		portal.on("/operador-estrangeiro/", "{}");
		client.getForeignOperator("11222333", "FR", "OE 1/A", "1");

		assertThat(portal.requests).last().isEqualTo(
				"GET https://portal/catp/api/ext/operador-estrangeiro/11222333/FR/OE%201%2FA/1");
	}

	@Test
	void theKeyIsMandatory() {
		assertThatThrownBy(() -> new PUCOMEXClient(session, "https://portal", "id", null, portal, clock))
				.isInstanceOf(AdempiereException.class).hasMessageContaining("Client-Secret");
	}

	private PUCOMEXClient client() {
		return new PUCOMEXClient(session, "https://portal", "id", SECRET, portal, clock);
	}

	private static final class TestClock extends Clock {
		private Instant now = Instant.parse("2026-06-15T12:00:00Z");

		void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public Instant instant() {
			return now;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}
	}
}
