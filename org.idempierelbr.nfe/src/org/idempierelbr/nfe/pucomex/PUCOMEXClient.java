package org.idempierelbr.nfe.pucomex;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.base.model.MLBRPUCOMEXConfig;

/**
 * Consultas à API do Portal Único Siscomex, autenticadas pela chave de acesso (Client-Id e
 * Client-Secret) do representante do importador, com o perfil IMPEXP.
 *
 * <p>A sessão fica em memória, por configuração, porque o Portal limita os logins: recusa um novo
 * em menos de 60 segundos. O token vale 60 minutos, e cada resposta traz um renovado, que
 * substitui o anterior. A troca da credencial abre outra sessão.
 *
 * @see <a href="https://docs.portalunico.siscomex.gov.br/">Documentação da API</a>
 * @author Alan Lescano
 */
public class PUCOMEXClient {

	static final String PATH_LOGIN = "/portal/api/autenticar/chave-acesso";
	static final String PATH_DUIMP = "/duimp-api/api/ext/duimp/";
	static final String PATH_CATALOG = "/catp/api/ext/";

	/** Itens da DUIMP por chamada: o máximo aceito pela API */
	static final int ITEMS_PER_PAGE = 100;

	private static final String ROLE_TYPE = "IMPEXP";
	private static final Duration MIN_LOGIN_INTERVAL = Duration.ofSeconds(60);
	/** Validade do token (60 min) com 5 min de folga */
	private static final Duration TOKEN_VALIDITY = Duration.ofMinutes(55);

	private static final Map<String, Session> sessions = new ConcurrentHashMap<String, Session>();

	private final String baseURL;
	private final String clientID;
	private final String clientSecret;
	private final PUCOMEXTransport transport;
	private final Clock clock;
	private final Session session;

	/**
	 * @throws AdempiereException se a chave de acesso não estiver preenchida
	 */
	public PUCOMEXClient(MLBRPUCOMEXConfig config) {
		this(config.getLBR_PUCOMEXConfig_ID() + "/" + config.getUpdated(), config.getBaseURL(),
				config.getLBR_ClientID(), config.getLBR_ClientSecret(), new PUCOMEXHttpTransport(), Clock.systemUTC());
	}

	/**
	 * @param sessionKey identifica a sessão em memória
	 */
	public PUCOMEXClient(String sessionKey, String baseURL, String clientID, String clientSecret,
			PUCOMEXTransport transport, Clock clock) {
		if (clientID == null || clientID.isEmpty() || clientSecret == null || clientSecret.isEmpty())
			throw new AdempiereException("Preencha o Client-Id e o Client-Secret na Configuração do Portal Único "
					+ "(PUCOMEX). O par é gerado no Portal Único, em Perfil do usuário > Chaves de acesso.");

		this.baseURL = baseURL;
		this.clientID = clientID;
		this.clientSecret = clientSecret;
		this.transport = transport;
		this.clock = clock;
		this.session = sessions.computeIfAbsent(sessionKey, key -> new Session());
	}

	/** Versão vigente da DUIMP (JSON) */
	public String getDUIMPVersions(String number) {
		return get(PATH_DUIMP + number + "/versoes", "consulta da DUIMP " + number);
	}

	/** Dados gerais da versão da DUIMP (JSON) */
	public String getDUIMP(String number, String version) {
		return get(PATH_DUIMP + number + "/" + version, "consulta da DUIMP " + number);
	}

	/**
	 * Até {@link #ITEMS_PER_PAGE} itens da DUIMP (JSON).
	 *
	 * @param first número do primeiro item
	 */
	public String getDUIMPItems(String number, String version, int first) {
		return get(PATH_DUIMP + number + "/" + version + "/itens?inicial=" + first + "&tamanho=" + ITEMS_PER_PAGE,
				"consulta dos itens da DUIMP " + number);
	}

	/**
	 * Produto do Catálogo de Produtos (JSON).
	 *
	 * @param taxID raiz do CNPJ ou CPF do responsável pelo produto
	 */
	public String getCatalogProduct(String taxID, String code, String version) {
		return get(PATH_CATALOG + "produto/" + encode(taxID) + "/" + encode(code) + "/" + encode(version),
				"consulta do produto " + code + " no Catálogo de Produtos");
	}

	/**
	 * Operador estrangeiro (exportador ou fabricante) do Catálogo de Produtos (JSON).
	 *
	 * @param taxID raiz do CNPJ ou CPF do responsável pelo cadastro
	 */
	public String getForeignOperator(String taxID, String countryCode, String code, String version) {
		return get(PATH_CATALOG + "operador-estrangeiro/" + encode(taxID) + "/" + encode(countryCode) + "/"
				+ encode(code) + "/" + encode(version),
				"consulta do operador estrangeiro " + code + " no Catálogo de Produtos");
	}

	/**
	 * O código do operador é texto livre, e vai num segmento do endereço, em que o espaço é %20 e
	 * não +.
	 */
	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}

	private String get(String path, String operation) {
		synchronized (session) {
			boolean freshLogin = login();
			PUCOMEXResponse response = send(path);

			// Token recusado antes do prazo (sessão encerrada no Portal): vale um login novo
			if (response.getStatus() == 401 && !freshLogin) {
				session.close();
				login();
				response = send(path);
			}

			if (response.getStatus() == 401)
				session.close();
			if (!response.isSuccess())
				throw PUCOMEXException.of(operation, response, null);

			return response.getBody();
		}
	}

	private PUCOMEXResponse send(String path) {
		Map<String, String> headers = new LinkedHashMap<String, String>();
		headers.put("Authorization", session.token);
		headers.put("X-CSRF-Token", session.csrfToken);

		PUCOMEXResponse response = transport.send("GET", baseURL + path, headers);
		session.renew(response, clock.instant());
		return response;
	}

	/**
	 * Abre a sessão, se não houver uma válida.
	 *
	 * @return true se fez o login agora
	 */
	private boolean login() {
		Instant now = clock.instant();
		if (session.isValid(now))
			return false;

		if (session.lastLogin != null) {
			long wait = MIN_LOGIN_INTERVAL.minus(Duration.between(session.lastLogin, now)).getSeconds();
			if (wait > 0)
				throw new AdempiereException("O Portal Único Siscomex só aceita um login por minuto. Tente de novo em "
						+ wait + " segundos.");
		}
		session.lastLogin = now;

		Map<String, String> headers = new LinkedHashMap<String, String>();
		headers.put("Client-Id", clientID);
		headers.put("Client-Secret", clientSecret);
		headers.put("Role-Type", ROLE_TYPE);

		PUCOMEXResponse response = transport.send("POST", baseURL + PATH_LOGIN, headers);
		if (!response.isSuccess())
			throw PUCOMEXException.of("chave de acesso", response, response.getStatus() >= 500 ? null
					: "Confira o Client-Id, o Client-Secret e o ambiente na Configuração do Portal Único (PUCOMEX). "
							+ "A chave tem prazo de validade: se venceu, gere outra no Portal Único.");

		session.renew(response, now);
		if (!session.isValid(now))
			throw new AdempiereException("O Portal Único Siscomex aceitou a chave de acesso, mas não devolveu o token "
					+ "da sessão. Tente de novo em alguns minutos.");
		return true;
	}

	/** Token em uso e hora do último login; acesso sincronizado no próprio objeto */
	private static final class Session {
		String token = null;
		String csrfToken = null;
		Instant expiresAt = null;
		Instant lastLogin = null;

		boolean isValid(Instant now) {
			return token != null && csrfToken != null && now.isBefore(expiresAt);
		}

		/** Guarda o token renovado que veio na resposta */
		void renew(PUCOMEXResponse response, Instant now) {
			String newToken = response.getHeader("Set-Token");
			if (newToken != null) {
				token = newToken;
				expiresAt = now.plus(TOKEN_VALIDITY);
			}
			String newCSRFToken = response.getHeader("X-CSRF-Token");
			if (newCSRFToken != null)
				csrfToken = newCSRFToken;
		}

		void close() {
			token = null;
			csrfToken = null;
			expiresAt = null;
		}
	}
}
