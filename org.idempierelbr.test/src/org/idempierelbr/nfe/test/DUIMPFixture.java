package org.idempierelbr.nfe.test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.idempierelbr.nfe.pucomex.PUCOMEXResponse;
import org.idempierelbr.nfe.pucomex.PUCOMEXTransport;

/**
 * DUIMP fictícia, no formato da documentação da API do Portal Único (OpenAPI 79), e um Portal de
 * mentira que a entrega. Nenhum valor ou identificação é de operação real.
 */
final class DUIMPFixture {

	static final String NUMBER = "26BR00000000015";
	/** CNPJ sintético, com dígitos verificadores válidos */
	static final String IMPORTER = "11222333000181";

	private DUIMPFixture() {
	}

	static String versions() {
		return "{\"numero\":\"" + NUMBER + "\",\"versao\":2,\"dataRegistro\":\"2026-06-10T14:20:00-0300\"}";
	}

	static String header(String status, String clearance) {
		return "{\"identificacao\":{\"numero\":\"" + NUMBER + "\",\"versao\":\"2\",\"dataRegistro\":"
				+ "\"2026-06-10T14:20:00-0300\",\"importador\":{\"tipoImportador\":\"CNPJ\",\"ni\":\"" + IMPORTER + "\"}},"
				+ "\"situacao\":{\"situacaoDuimp\":\"" + status + "\""
				+ (clearance == null ? "" : ",\"dataDesembaraco\":\"" + clearance + "\"") + "},"
				+ "\"carga\":{\"unidadeDeclarada\":{\"codigo\":\"0817800\"}},"
				+ "\"adicoes\":[{\"numero\":1,\"itens\":1},{\"numero\":2,\"itens\":[2,3]}],"
				+ "\"tributos\":{\"tributosCalculados\":[{\"tipo\":\"TAXA_UTILIZACAO\",\"valoresBRL\":{\"devido\":30.2}}]}}";
	}

	static String header() {
		return header("DESEMBARACADA_CARGA_ENTREGUE", "2026-06-12T09:00:00-0300");
	}

	/**
	 * Item de 10 unidades: mercadoria 1.000,00, frete 100,00, seguro 10,00, II 14%, IPI 10%, PIS 2,1%,
	 * COFINS 9,65%, Siscomex 15,10, CBS 0,9% e IBS 0,1%.
	 */
	static String item(int number, String productCode, String exporterCode) {
		return "{\"status\":\"ATIVO\",\"identificacao\":{\"numeroItem\":" + number + "},"
				+ "\"produto\":{\"codigo\":" + productCode + ",\"versao\":\"1\",\"niResponsavel\":\"11222333\","
				+ "\"ncm\":\"01011010\"},"
				+ "\"caracterizacaoImportacao\":{\"indicador\":\"IMPORTACAO_DIRETA\"},"
				+ "\"indicadorExportadorFabricante\":{\"codigo\":\"EXPORTADOR_IGUAL_FABRICANTE\"},"
				+ "\"exportador\":{\"codigo\":\"" + exporterCode + "\",\"versao\":\"1\",\"niOperador\":\"11222333\","
				+ "\"pais\":{\"codigo\":\"FR\"}},"
				+ "\"mercadoria\":{\"unidadeComercial\":\"EACH\",\"quantidadeComercial\":10.00000,\"pesoLiquido\":25.5,"
				+ "\"moedaNegociada\":{\"codigo\":\"EUR\"},\"valorUnitarioMoedaNegociada\":18.1234567,"
				+ "\"descricao\":\"Mercadoria ficticia " + number + "\"},"
				+ "\"condicaoVenda\":{\"frete\":{\"valorBRL\":100.0},\"seguro\":{\"valorBRL\":10.0}},"
				+ "\"tributos\":{\"mercadoria\":{\"valorLocalEmbarqueBRL\":1000.0000004,\"valorAduaneiroBRL\":1110.0,"
				+ "\"taxaUtilizacao\":15.1},\"tributosCalculados\":["
				+ tax("II", "1110.00", "14", "155.4", "0") + ","
				+ tax("IPI", "1265.40", "10", "126.54", "0") + ","
				+ tax("PIS", "1110.00", "2.1", "23.31", "0") + ","
				+ tax("COFINS", "1110.00", "9.65", "107.115", "0") + ","
				+ ibscbs("CBS", "1280.50", "0.9", "11.52") + ","
				+ ibscbs("IBS_ESTADUAL", "1280.50", "0.1", "1.28") + ","
				+ ibscbs("IBS_MUNICIPAL", "1280.50", "0", "0") + "]}}";
	}

	static String tax(String type, String base, String rate, String due, String suspended) {
		return "{\"tipo\":\"" + type + "\",\"valoresBRL\":{\"calculado\":" + due + ",\"devido\":" + due + ",\"suspenso\":"
				+ suspended + ",\"aRecolher\":" + due + "},\"memoriaCalculo\":{\"baseCalculoBRL\":" + base
				+ ",\"valorAliquota\":" + rate + "}}";
	}

	static String ibscbs(String type, String base, String rate, String due) {
		return "{\"tipo\":\"" + type + "\",\"valoresBRL\":{\"devido\":" + due + ",\"suspenso\":0,\"aRecolher\":" + due
				+ "},\"memoriaCalculo\":{\"baseCalculoBRL\":" + base + ",\"valorAliquota\":" + rate
				+ ",\"fundamentosAplicados\":[{\"codigo\":1,\"cst\":0,\"cclassTrib\":\"000001\"}]}}";
	}

	static String items(String... items) {
		return "[" + String.join(",", items) + "]";
	}

	/** Portal de mentira: responde pelo fim do endereço e guarda o que recebeu */
	static final class FakePortal implements PUCOMEXTransport {

		final List<String> requests = new ArrayList<String>();
		final List<Map<String, String>> headers = new ArrayList<Map<String, String>>();
		private final Map<String, String> bodies = new LinkedHashMap<String, String>();
		private final Deque<PUCOMEXResponse> next = new ArrayDeque<PUCOMEXResponse>();
		private int tokens = 0;

		/** Resposta 200 para o endereço que contém o texto */
		FakePortal on(String urlPart, String body) {
			bodies.put(urlPart, body);
			return this;
		}

		/** Resposta que passa na frente das outras, na próxima chamada */
		FakePortal next(int status, String body) {
			next.add(new PUCOMEXResponse(status, body, null));
			return this;
		}

		@Override
		public PUCOMEXResponse send(String method, String url, Map<String, String> requestHeaders) {
			requests.add(method + " " + url);
			headers.add(new HashMap<String, String>(requestHeaders));
			if (!next.isEmpty())
				return next.poll();

			Map<String, String> tokenHeaders = new HashMap<String, String>();
			tokens++;
			tokenHeaders.put("set-token", "jwt-" + tokens);
			tokenHeaders.put("x-csrf-token", "csrf-" + tokens);
			if (method.equals("POST"))
				return new PUCOMEXResponse(200, "", tokenHeaders);
			for (Map.Entry<String, String> body : bodies.entrySet())
				if (url.contains(body.getKey()))
					return new PUCOMEXResponse(200, body.getValue(), tokenHeaders);
			return new PUCOMEXResponse(404, "{\"message\":\"Registro não encontrado\",\"code\":\"TESTE-404\"}", null);
		}

		long logins() {
			return requests.stream().filter(r -> r.startsWith("POST")).count();
		}
	}
}
