package org.idempierelbr.nfe.pucomex;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import javax.net.ssl.SSLException;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.util.CLogger;

/**
 * Transporte HTTP do Portal Único, sobre o {@code java.net.http} do Java. O certificado do Portal
 * é de uma autoridade pública, então não precisa do truststore da SEFAZ.
 *
 * <p>A consulta (GET) é repetida uma vez em instabilidade do Portal (502, 503 e 504). O login
 * (POST) não: o Portal recusa outro em menos de 60 segundos.
 *
 * <p>Cabeçalhos e corpo não vão para o log, porque levam a credencial e o token.
 *
 * @author Alan Lescano
 */
public class PUCOMEXHttpTransport implements PUCOMEXTransport {

	private static final CLogger log = CLogger.getCLogger(PUCOMEXHttpTransport.class);

	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(20);
	private static final Duration TIMEOUT = Duration.ofSeconds(60);
	private static final long RETRY_DELAY_MILLIS = 3000;

	private final HttpClient client = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();

	@Override
	public PUCOMEXResponse send(String method, String url, Map<String, String> headers) {
		PUCOMEXResponse response = sendOnce(method, url, headers);

		if ("GET".equals(method) && response.getStatus() >= 502 && response.getStatus() <= 504) {
			if (log.isLoggable(Level.INFO))
				log.info("Portal Único respondeu HTTP " + response.getStatus() + "; nova tentativa em "
						+ RETRY_DELAY_MILLIS + " ms");
			try {
				Thread.sleep(RETRY_DELAY_MILLIS);
			} catch (InterruptedException e) {
				throw interrupted();
			}
			response = sendOnce(method, url, headers);
		}

		return response;
	}

	private PUCOMEXResponse sendOnce(String method, String url, Map<String, String> headers) {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
			.timeout(TIMEOUT)
			.method(method, HttpRequest.BodyPublishers.noBody())
			.header("Accept", "application/json");
		for (Map.Entry<String, String> header : headers.entrySet())
			request.header(header.getKey(), header.getValue());

		try {
			HttpResponse<String> response = client.send(request.build(),
					HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

			Map<String, String> responseHeaders = new HashMap<String, String>();
			for (Map.Entry<String, List<String>> header : response.headers().map().entrySet())
				responseHeaders.put(header.getKey(), header.getValue().get(0));

			return new PUCOMEXResponse(response.statusCode(), response.body(), responseHeaders);
		} catch (InterruptedException e) {
			throw interrupted();
		} catch (IOException e) {
			String host = URI.create(url).getHost();
			log.log(Level.WARNING, "Falha de comunicação com " + host + ": " + e.getClass().getSimpleName());
			throw new AdempiereException("Não foi possível falar com o Portal Único Siscomex: " + describe(host, e), e);
		}
	}

	private static AdempiereException interrupted() {
		Thread.currentThread().interrupt();
		return new AdempiereException("A comunicação com o Portal Único Siscomex foi interrompida.");
	}

	/** Falha de transporte como quem opera entende, com o que verificar */
	private static String describe(String host, IOException e) {
		if (e instanceof UnknownHostException)
			return "o endereço " + host + " não foi encontrado. Verifique a internet e o DNS do servidor.";
		if (e instanceof HttpTimeoutException)
			return host + " não respondeu no tempo limite. Tente de novo em alguns minutos.";
		if (e instanceof ConnectException)
			return "a conexão com " + host + " não abriu. Verifique a internet e o firewall do servidor.";
		if (e instanceof SSLException)
			return "a conexão segura com " + host + " foi recusada. Verifique a data e a hora do servidor e se algum "
					+ "proxy está interceptando o HTTPS.";
		return "a comunicação falhou (" + e.getClass().getSimpleName() + "). Tente de novo em alguns minutos.";
	}
}
