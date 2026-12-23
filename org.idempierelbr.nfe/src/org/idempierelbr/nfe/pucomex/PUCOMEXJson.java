package org.idempierelbr.nfe.pucomex;

import java.math.BigDecimal;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Leitura tolerante das respostas do Portal Único: campo ausente, nulo ou vazio vira null, e
 * texto que não é JSON não derruba quem chama.
 *
 * @author Alan Lescano
 */
final class PUCOMEXJson {

	private PUCOMEXJson() {
	}

	/** @return o elemento, ou null se o texto for vazio ou inválido */
	static JsonElement parse(String text) {
		if (text == null || text.trim().isEmpty())
			return null;
		try {
			return JsonParser.parseString(text);
		} catch (RuntimeException e) {
			return null;
		}
	}

	/** @return o objeto, ou null se o texto não for um objeto JSON */
	static JsonObject parseObject(String text) {
		JsonElement element = parse(text);
		return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
	}

	/** Elemento no caminho informado, ou null se algum nível faltar */
	private static JsonElement get(JsonObject json, String... path) {
		JsonElement element = json;
		for (String name : path) {
			if (element == null || !element.isJsonObject())
				return null;
			element = element.getAsJsonObject().get(name);
		}
		return element == null || element.isJsonNull() ? null : element;
	}

	static JsonObject getObject(JsonObject json, String... path) {
		JsonElement element = get(json, path);
		return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
	}

	/** @return a lista no caminho informado; vazia se ausente */
	static JsonArray getArray(JsonObject json, String... path) {
		JsonElement element = get(json, path);
		return element != null && element.isJsonArray() ? element.getAsJsonArray() : new JsonArray();
	}

	/** @return o texto no caminho informado, sem espaços nas pontas, ou null */
	static String getString(JsonObject json, String... path) {
		JsonElement element = get(json, path);
		if (element == null || !element.isJsonPrimitive())
			return null;
		String value = element.getAsString().trim();
		return value.isEmpty() ? null : value;
	}

	/** @return o número no caminho informado, ou null se ausente ou se não for um número */
	static BigDecimal getDecimal(JsonObject json, String... path) {
		String value = getString(json, path);
		if (value == null)
			return null;
		try {
			return new BigDecimal(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
