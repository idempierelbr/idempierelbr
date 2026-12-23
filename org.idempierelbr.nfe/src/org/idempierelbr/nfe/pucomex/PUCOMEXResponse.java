package org.idempierelbr.nfe.pucomex;

import java.util.Map;
import java.util.TreeMap;

/**
 * Resposta HTTP do Portal Único, já lida por inteiro.
 *
 * @author Alan Lescano
 */
public final class PUCOMEXResponse {

	private final int status;
	private final String body;
	private final Map<String, String> headers = new TreeMap<String, String>(String.CASE_INSENSITIVE_ORDER);

	/**
	 * @param headers cabeçalhos da resposta, ou null
	 */
	public PUCOMEXResponse(int status, String body, Map<String, String> headers) {
		this.status = status;
		this.body = body == null ? "" : body;
		if (headers != null)
			this.headers.putAll(headers);
	}

	public int getStatus() {
		return status;
	}

	public String getBody() {
		return body;
	}

	/** @return o cabeçalho, sem distinção de maiúsculas, ou null se ausente ou vazio */
	public String getHeader(String name) {
		String value = headers.get(name);
		return value == null || value.trim().isEmpty() ? null : value.trim();
	}

	public boolean isSuccess() {
		return status >= 200 && status < 300;
	}
}
