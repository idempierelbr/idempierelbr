package org.idempierelbr.nfe.pucomex;

import org.adempiere.exceptions.AdempiereException;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Recusa do Portal Único a uma chamada, com o status HTTP, o código e a mensagem do Portal.
 *
 * @author Alan Lescano
 */
public class PUCOMEXException extends AdempiereException {
	private static final long serialVersionUID = 1L;

	/** Limite de consultas do usuário excedido (bloqueio temporário) */
	private static final String CODE_RATE_LIMIT = "PUCX-ER1001";

	private final int httpStatus;
	private final String code;

	public PUCOMEXException(String message, int httpStatus, String code) {
		super(message);
		this.httpStatus = httpStatus;
		this.code = code;
	}

	/**
	 * @param operation o que se tentava fazer, como o usuário entende: "consulta da DUIMP", por
	 * 		exemplo
	 * @param hint o que fazer, ou null para o texto do status HTTP
	 */
	public static PUCOMEXException of(String operation, PUCOMEXResponse response, String hint) {
		JsonObject json = PUCOMEXJson.parseObject(response.getBody());
		String code = PUCOMEXJson.getString(json, "code");
		if (code == null)
			code = PUCOMEXJson.getString(json, "internal-code");

		StringBuilder message = new StringBuilder("O Portal Único Siscomex recusou a ").append(operation)
			.append(" (HTTP ").append(response.getStatus());
		if (code != null)
			message.append(", ").append(code);
		message.append(")");

		String detail = PUCOMEXJson.getString(json, "message");
		if (detail != null)
			message.append(": ").append(detail);
		appendErrors(message, PUCOMEXJson.getArray(json, "errors"));
		appendErrors(message, PUCOMEXJson.getArray(json, "detail"));
		if (message.charAt(message.length() - 1) != '.')
			message.append('.');

		if (hint == null)
			hint = describe(response.getStatus(), code);
		if (hint != null)
			message.append(' ').append(hint);

		return new PUCOMEXException(message.toString(), response.getStatus(), code);
	}

	private static void appendErrors(StringBuilder message, JsonArray errors) {
		for (JsonElement error : errors) {
			String text = error.isJsonObject() ? PUCOMEXJson.getString(error.getAsJsonObject(), "message")
					: error.isJsonPrimitive() ? error.getAsString() : null;
			if (text != null && !text.trim().isEmpty() && message.indexOf(text.trim()) < 0)
				message.append(' ').append(text.trim());
		}
	}

	private static String describe(int status, String code) {
		if (CODE_RATE_LIMIT.equals(code) || status == 429)
			return "O limite de consultas por hora foi atingido. Tente de novo mais tarde.";
		switch (status) {
			case 401:
				return "Tente de novo. Se persistir, confira a chave de acesso na Configuração do Portal Único.";
			case 403:
				return "Confira se o usuário que gerou a chave representa este importador no Portal Único.";
			case 404:
				return "Confira o número informado e o ambiente da Configuração do Portal Único.";
			default:
				return status >= 500 ? "Tente de novo em alguns minutos." : null;
		}
	}

	public int getHttpStatus() {
		return httpStatus;
	}

	/** @return código do erro no Portal, ou null */
	public String getCode() {
		return code;
	}

	/** O usuário passou do limite de consultas do Portal? */
	public boolean isRateLimited() {
		return httpStatus == 429 || CODE_RATE_LIMIT.equals(code);
	}
}
