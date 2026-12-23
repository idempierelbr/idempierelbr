package org.idempierelbr.nfe.pucomex;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.adempiere.exceptions.AdempiereException;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.ForeignOperator;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Item;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Tax;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Leitura das respostas da API da DUIMP. Não acessa o banco nem a rede.
 *
 * <p>Os valores da API têm até 7 casas decimais; os que vão para a Nota Fiscal são arredondados
 * aqui para 2 casas.
 *
 * @author Alan Lescano
 */
public final class DUIMPParser {

	/** Formato do número da DUIMP: ano, BR, 10 posições e dígito verificador */
	private static final String NUMBER_FORMAT = "\\d{2}BR\\d{11}";

	private static final ZoneId BRASILIA = ZoneId.of("America/Sao_Paulo");

	private DUIMPParser() {
	}

	/**
	 * Tira a formatação do número da DUIMP (26BR0000000000-0) e confere o formato.
	 *
	 * @throws AdempiereException se não for um número de DUIMP
	 */
	public static String normalizeNumber(String number) {
		String normalized = number == null ? "" : number.replaceAll("[^0-9A-Za-z]", "").toUpperCase();
		if (!normalized.matches(NUMBER_FORMAT))
			throw new AdempiereException("O número da DUIMP deve ter o ano, as letras BR e mais 11 dígitos, como "
					+ "26BR0000000000-0. Valor informado: " + number);
		return normalized;
	}

	/**
	 * Versão vigente da DUIMP. A resposta traz uma versão ou a lista delas: vale a maior.
	 */
	public static String parseVersion(String json) {
		JsonElement root = PUCOMEXJson.parse(json);
		List<JsonObject> versions = new ArrayList<JsonObject>();
		if (root != null && root.isJsonArray())
			versions.addAll(objects(root.getAsJsonArray()));
		else if (root != null && root.isJsonObject())
			versions.add(root.getAsJsonObject());

		BigDecimal version = null;
		for (JsonObject entry : versions) {
			BigDecimal candidate = PUCOMEXJson.getDecimal(entry, "versao");
			if (candidate != null && (version == null || candidate.compareTo(version) > 0))
				version = candidate;
		}
		if (version == null)
			throw unexpected("a versão da DUIMP");
		return version.toBigInteger().toString();
	}

	/** Dados gerais da DUIMP, sem os itens */
	public static DUIMPDocument parseDocument(String json) {
		JsonObject root = PUCOMEXJson.parseObject(json);
		if (PUCOMEXJson.getString(root, "identificacao", "numero") == null)
			throw unexpected("os dados gerais da DUIMP");

		DUIMPDocument duimp = new DUIMPDocument();
		duimp.number = normalizeNumber(PUCOMEXJson.getString(root, "identificacao", "numero"));
		duimp.version = PUCOMEXJson.getString(root, "identificacao", "versao");
		duimp.importerTaxID = PUCOMEXJson.getString(root, "identificacao", "importador", "ni");
		duimp.registrationDate = parseDate(PUCOMEXJson.getString(root, "identificacao", "dataRegistro"));
		duimp.status = PUCOMEXJson.getString(root, "situacao", "situacaoDuimp");
		duimp.clearanceDate = parseDate(PUCOMEXJson.getString(root, "situacao", "dataDesembaraco"));
		duimp.rfbUnitCode = PUCOMEXJson.getString(root, "carga", "unidadeDeclarada", "codigo");

		for (JsonObject tax : objects(PUCOMEXJson.getArray(root, "tributos", "tributosCalculados")))
			if ("TAXA_UTILIZACAO".equals(PUCOMEXJson.getString(tax, "tipo")))
				duimp.siscomexAmt = amount(tax, "valoresBRL", "devido");

		return duimp;
	}

	/** Número da adição de cada item, pelos dados gerais da DUIMP */
	public static Map<Integer, Integer> parseAdditions(String json) {
		Map<Integer, Integer> additions = new HashMap<Integer, Integer>();
		for (JsonObject addition : objects(PUCOMEXJson.getArray(PUCOMEXJson.parseObject(json), "adicoes"))) {
			BigDecimal number = PUCOMEXJson.getDecimal(addition, "numero");
			if (number == null)
				continue;
			// A documentação descreve um item por registro; aceita também a lista de itens da adição
			BigDecimal single = PUCOMEXJson.getDecimal(addition, "itens");
			if (single != null)
				additions.put(single.intValue(), number.intValue());
			for (JsonElement item : PUCOMEXJson.getArray(addition, "itens"))
				if (item.isJsonPrimitive())
					additions.put(item.getAsBigDecimal().intValue(), number.intValue());
		}
		return additions;
	}

	/**
	 * Itens de uma página da consulta.
	 *
	 * @param additions número da adição de cada item, de {@link #parseAdditions}
	 */
	public static List<Item> parseItems(String json, Map<Integer, Integer> additions) {
		JsonElement root = PUCOMEXJson.parse(json);
		if (root == null || !root.isJsonArray())
			throw unexpected("os itens da DUIMP");

		List<Item> items = new ArrayList<Item>();
		for (JsonObject entry : objects(root.getAsJsonArray()))
			items.add(parseItem(entry, additions));
		return items;
	}

	private static Item parseItem(JsonObject json, Map<Integer, Integer> additions) {
		BigDecimal number = PUCOMEXJson.getDecimal(json, "identificacao", "numeroItem");
		if (number == null)
			throw unexpected("o número do item da DUIMP");

		Item item = new Item();
		item.number = number.intValue();
		item.active = !"INATIVO".equals(PUCOMEXJson.getString(json, "status"));
		item.additionNo = additions.getOrDefault(item.number, 0);

		item.productOwnerTaxID = PUCOMEXJson.getString(json, "produto", "niResponsavel");
		item.productCode = PUCOMEXJson.getString(json, "produto", "codigo");
		item.productVersion = PUCOMEXJson.getString(json, "produto", "versao");
		item.NCM = PUCOMEXJson.getString(json, "produto", "ncm");
		item.description = PUCOMEXJson.getString(json, "mercadoria", "descricao");

		item.mediationType = PUCOMEXJson.getString(json, "caracterizacaoImportacao", "indicador");
		item.buyerTaxID = PUCOMEXJson.getString(json, "caracterizacaoImportacao", "ni");

		item.exporter = parseOperator(PUCOMEXJson.getObject(json, "exportador"));
		item.manufacturer = parseOperator(PUCOMEXJson.getObject(json, "fabricante"));
		if (item.manufacturer == null && "EXPORTADOR_IGUAL_FABRICANTE"
				.equals(PUCOMEXJson.getString(json, "indicadorExportadorFabricante", "codigo")))
			item.manufacturer = item.exporter;

		item.uom = PUCOMEXJson.getString(json, "mercadoria", "unidadeComercial");
		item.qty = PUCOMEXJson.getDecimal(json, "mercadoria", "quantidadeComercial");
		item.netWeight = PUCOMEXJson.getDecimal(json, "mercadoria", "pesoLiquido");
		item.currency = PUCOMEXJson.getString(json, "mercadoria", "moedaNegociada", "codigo");
		item.price = PUCOMEXJson.getDecimal(json, "mercadoria", "valorUnitarioMoedaNegociada");

		item.freightAmt = amount(json, "condicaoVenda", "frete", "valorBRL");
		item.insuredAmt = amount(json, "condicaoVenda", "seguro", "valorBRL");
		item.boardingAmt = amount(json, "tributos", "mercadoria", "valorLocalEmbarqueBRL");
		item.customsValue = amount(json, "tributos", "mercadoria", "valorAduaneiroBRL");
		item.siscomexAmt = amount(json, "tributos", "mercadoria", "taxaUtilizacao");
		item.afrmmAmt = amount(json, "tributos", "mercadoria", "afrmm");
		item.tumAmt = amount(json, "tributos", "mercadoria", "tum");

		for (JsonObject tax : objects(PUCOMEXJson.getArray(json, "tributos", "tributosCalculados"))) {
			Tax parsed = parseTax(tax);
			if (parsed.type != null)
				item.taxes.add(parsed);
		}
		return item;
	}

	private static Tax parseTax(JsonObject json) {
		Tax tax = new Tax();
		tax.type = PUCOMEXJson.getString(json, "tipo");
		tax.dueAmt = amount(json, "valoresBRL", "devido");
		tax.suspendedAmt = amount(json, "valoresBRL", "suspenso");
		tax.payableAmt = amount(json, "valoresBRL", "aRecolher");

		JsonObject calculation = PUCOMEXJson.getObject(json, "memoriaCalculo");
		tax.baseAmt = isPositive(PUCOMEXJson.getDecimal(calculation, "percentualReducaoBaseCalculo"))
				? amount(calculation, "baseCalculoReduzidaBRL") : amount(calculation, "baseCalculoBRL");

		BigDecimal reducedRate = PUCOMEXJson.getDecimal(calculation, "valorAliquotaReduzida");
		boolean reduced = isPositive(PUCOMEXJson.getDecimal(calculation, "percentualReducaoAliquotaReduzida"))
				|| isPositive(reducedRate);
		tax.rate = reduced && reducedRate != null ? reducedRate : PUCOMEXJson.getDecimal(calculation, "valorAliquota");

		for (JsonObject basis : objects(PUCOMEXJson.getArray(calculation, "fundamentosAplicados"))) {
			String classTrib = PUCOMEXJson.getString(basis, "cclassTrib");
			String CST = PUCOMEXJson.getString(basis, "cst");
			if (classTrib != null)
				tax.classTrib = leftPad(classTrib, 6);
			if (CST != null)
				tax.CST = leftPad(CST, 3);
		}
		return tax;
	}

	private static ForeignOperator parseOperator(JsonObject json) {
		String code = PUCOMEXJson.getString(json, "codigo");
		if (code == null)
			return null;

		ForeignOperator operator = new ForeignOperator();
		operator.code = code;
		operator.version = PUCOMEXJson.getString(json, "versao");
		operator.ownerTaxID = PUCOMEXJson.getString(json, "niOperador");
		operator.countryCode = PUCOMEXJson.getString(json, "pais", "codigo");
		return operator;
	}

	/**
	 * Rateia um valor da DUIMP toda pelo valor aduaneiro dos itens. O centavo que sobra vai para o
	 * item de maior valor.
	 *
	 * @param total valor a ratear
	 * @param weights valor aduaneiro de cada item
	 * @return parcela de cada item, com 2 casas, na mesma ordem
	 */
	public static List<BigDecimal> prorate(BigDecimal total, List<BigDecimal> weights) {
		BigDecimal sum = BigDecimal.ZERO;
		int biggest = 0;
		for (int i = 0; i < weights.size(); i++) {
			sum = sum.add(weights.get(i));
			if (weights.get(i).compareTo(weights.get(biggest)) > 0)
				biggest = i;
		}

		List<BigDecimal> shares = new ArrayList<BigDecimal>();
		BigDecimal distributed = BigDecimal.ZERO;
		for (BigDecimal weight : weights) {
			BigDecimal share = sum.signum() == 0 ? BigDecimal.ZERO
					: total.multiply(weight).divide(sum, 2, RoundingMode.HALF_UP);
			shares.add(share);
			distributed = distributed.add(share);
		}
		if (!shares.isEmpty())
			shares.set(biggest, shares.get(biggest).add(total.subtract(distributed)));
		return shares;
	}

	/**
	 * Data e hora como a aduana a registrou, no horário de Brasília. A API usa o formato
	 * yyyy-MM-dd'T'HH:mm:ssZ, em que Z é o deslocamento (-0300).
	 *
	 * @return a data, ou null se ausente ou em outro formato
	 */
	static Timestamp parseDate(String value) {
		if (value == null)
			return null;
		try {
			if (value.length() == 10)
				return Timestamp.valueOf(LocalDateTime.parse(value + "T00:00:00"));

			String text = value.replaceFirst("([+-]\\d{2})(\\d{2})$", "$1:$2");
			LocalDateTime date;
			if (text.matches(".*(Z|[+-]\\d{2}:\\d{2})$"))
				date = OffsetDateTime.parse(text).atZoneSameInstant(BRASILIA).toLocalDateTime();
			else
				date = LocalDateTime.parse(text);
			return Timestamp.valueOf(date);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private static List<JsonObject> objects(JsonArray array) {
		List<JsonObject> objects = new ArrayList<JsonObject>();
		for (JsonElement element : array)
			if (element.isJsonObject())
				objects.add(element.getAsJsonObject());
		return objects;
	}

	/** Valor em reais com 2 casas, ou null */
	private static BigDecimal amount(JsonObject json, String... path) {
		BigDecimal value = PUCOMEXJson.getDecimal(json, path);
		return value == null ? null : value.setScale(2, RoundingMode.HALF_UP);
	}

	private static boolean isPositive(BigDecimal value) {
		return value != null && value.signum() > 0;
	}

	private static String leftPad(String value, int length) {
		StringBuilder padded = new StringBuilder(value);
		while (padded.length() < length)
			padded.insert(0, '0');
		return padded.toString();
	}

	private static AdempiereException unexpected(String what) {
		return new AdempiereException("A resposta do Portal Único Siscomex não trouxe " + what
				+ ". A API pode ter mudado: consulte https://docs.portalunico.siscomex.gov.br.");
	}
}
