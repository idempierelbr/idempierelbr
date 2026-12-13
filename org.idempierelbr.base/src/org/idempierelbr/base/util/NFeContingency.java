/******************************************************************************
 * Product: ADempiereLBR - ADempiere Localization Brazil                      *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.idempierelbr.base.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Regras fixas do leiaute para a emissão em contingência da NF-e (modelo 55)
 * e da NFC-e (modelo 65), sem acesso a banco.
 *
 * <p>Formas de emissão ({@code tpEmis}) tratadas pelo LBR:
 * <ul>
 * <li>4 - EPEC (NF-e)</li>
 * <li>5 - FS-DA, DANFE em formulário de segurança (NF-e)</li>
 * <li>6 - SVC-AN, SEFAZ Virtual de Contingência do Ambiente Nacional (NF-e)</li>
 * <li>7 - SVC-RS, SEFAZ Virtual de Contingência do RS (NF-e)</li>
 * <li>9 - Contingência off-line (NFC-e)</li>
 * </ul>
 * Os códigos 2 (FS-IA) e 3 (SCAN) continuam no leiaute, mas não são mais usados
 * e não são aceitos aqui.
 */
public final class NFeContingency {

	/** Formas de emissão (tag ide/tpEmis) */
	public static final String TPEMIS_NORMAL	= "1";
	public static final String TPEMIS_EPEC		= "4";
	public static final String TPEMIS_FSDA		= "5";
	public static final String TPEMIS_SVCAN		= "6";
	public static final String TPEMIS_SVCRS		= "7";
	public static final String TPEMIS_OFFLINE	= "9";

	/** Autorizadores de contingência (coluna LBR_NFeWebService.LBR_Autorizador) */
	public static final String AUTORIZADOR_SVCAN = "AN";
	public static final String AUTORIZADOR_SVCRS = "RS";

	/** Modelos */
	public static final String MODEL_NFE	= "55";
	public static final String MODEL_NFCE	= "65";

	/** Tamanho da justificativa de entrada em contingência (ide/xJust, leiaute NF-e 4.00) */
	public static final int JUSTIFICATION_MIN_LENGTH = 15;
	public static final int JUSTIFICATION_MAX_LENGTH = 256;

	/**
	 * A entrada em contingência (ide/dhCont) não pode ser mais de 30 dias anterior à
	 * emissão (ide/dhEmi): Rejeição 569
	 */
	public static final int MAX_ENTRY_AGE_DAYS = 30;

	/** Código da UF no código de barras "Dados da NF-e" quando a operação é com o exterior */
	public static final String FSDA_CUF_EXTERIOR = "99";

	/** Código IBGE da UF (cUF) para a sigla */
	private static final Map<String, String> UF_BY_CODE = Map.ofEntries(
			Map.entry("11", "RO"), Map.entry("12", "AC"), Map.entry("13", "AM"),
			Map.entry("14", "RR"), Map.entry("15", "PA"), Map.entry("16", "AP"),
			Map.entry("17", "TO"), Map.entry("21", "MA"), Map.entry("22", "PI"),
			Map.entry("23", "CE"), Map.entry("24", "RN"), Map.entry("25", "PB"),
			Map.entry("26", "PE"), Map.entry("27", "AL"), Map.entry("28", "SE"),
			Map.entry("29", "BA"), Map.entry("31", "MG"), Map.entry("32", "ES"),
			Map.entry("33", "RJ"), Map.entry("35", "SP"), Map.entry("41", "PR"),
			Map.entry("42", "SC"), Map.entry("43", "RS"), Map.entry("50", "MS"),
			Map.entry("51", "MT"), Map.entry("52", "GO"), Map.entry("53", "DF"));

	/**
	 * UFs atendidas pelo SVC-RS. As demais (AC, AL, AP, CE, DF, ES, MG, PA, PB,
	 * PI, RJ, RN, RO, RR, RS, SC, SE, SP e TO) são atendidas pelo SVC-AN.
	 *
	 * <p>O Ato COTEPE 39/2012, transcrito no MOC 7.0 Anexo III, ainda põe CE, ES,
	 * PA, PI e RN no SVC-RS. Essas UFs passaram a ser autorizadas pela própria SVRS
	 * na emissão normal, e o autorizador de contingência não pode ser o mesmo da
	 * emissão normal: a relação acima é a que os emissores usam hoje. Se a SEFAZ
	 * mudar a relação, a SEFAZ de origem rejeita o SVC errado (Rejeição 713).
	 */
	private static final Set<String> SVCRS_UFS = Set.of("AM", "BA", "GO", "MA", "MS", "MT", "PE", "PR");

	private NFeContingency() {
	}

	/**
	 * @param cUF código IBGE da UF (2 dígitos)
	 * @return sigla da UF, ou {@code null} se o código não for de uma UF
	 */
	public static String getUF(String cUF) {
		if (cUF == null)
			return null;

		return UF_BY_CODE.get(cUF.trim());
	}

	/**
	 * @param cUF código IBGE da UF do emitente
	 * @return {@link #TPEMIS_SVCAN} ou {@link #TPEMIS_SVCRS}, conforme o SVC que
	 *         atende a UF, ou {@code null} se o código não for de uma UF
	 */
	public static String getSVCTpEmis(String cUF) {
		String uf = getUF(cUF);

		if (uf == null)
			return null;

		return SVCRS_UFS.contains(uf) ? TPEMIS_SVCRS : TPEMIS_SVCAN;
	}

	/**
	 * @return {@code true} se a forma de emissão não for a normal
	 */
	public static boolean isContingency(String tpEmis) {
		return tpEmis != null && !tpEmis.trim().isEmpty() && !TPEMIS_NORMAL.equals(tpEmis.trim());
	}

	/**
	 * @return {@code true} se a forma de emissão for de SVC (6 ou 7)
	 */
	public static boolean isSVC(String tpEmis) {
		return TPEMIS_SVCAN.equals(tpEmis) || TPEMIS_SVCRS.equals(tpEmis);
	}

	/**
	 * Autorizador de contingência para onde vão a autorização e o retorno do lote.
	 *
	 * @return {@link #AUTORIZADOR_SVCAN} para tpEmis 6, {@link #AUTORIZADOR_SVCRS}
	 *         para tpEmis 7 e {@code null} para as demais formas, que usam a SEFAZ
	 *         da UF do emitente
	 */
	public static String getAutorizador(String tpEmis) {
		if (TPEMIS_SVCAN.equals(tpEmis))
			return AUTORIZADOR_SVCAN;

		if (TPEMIS_SVCRS.equals(tpEmis))
			return AUTORIZADOR_SVCRS;

		return null;
	}

	/**
	 * Formas em que o DANFE (ou DANFCE) é entregue antes da autorização: EPEC,
	 * FS-DA e NFC-e off-line. A nota fica presa à forma de emissão e à chave de
	 * acesso com que foi impressa, mesmo depois que a contingência termina, e é
	 * transmitida depois à SEFAZ de origem.
	 *
	 * @return {@code true} para tpEmis 4, 5 e 9
	 */
	public static boolean isPrintedBeforeAuthorization(String tpEmis) {
		return TPEMIS_EPEC.equals(tpEmis) || TPEMIS_FSDA.equals(tpEmis) || TPEMIS_OFFLINE.equals(tpEmis);
	}

	/**
	 * @return {@code true} se o LBR emite o modelo na forma de emissão informada:
	 *         EPEC, FS-DA e SVC na NF-e; off-line na NFC-e
	 */
	public static boolean isSupported(String model, String tpEmis) {
		if (MODEL_NFE.equals(model))
			return TPEMIS_EPEC.equals(tpEmis) || TPEMIS_FSDA.equals(tpEmis) || isSVC(tpEmis);

		if (MODEL_NFCE.equals(model))
			return TPEMIS_OFFLINE.equals(tpEmis);

		return false;
	}

	/**
	 * Valida a justificativa de entrada em contingência (ide/xJust).
	 *
	 * @return mensagem de erro em pt-BR, ou {@code null} se a justificativa for válida
	 */
	public static String validateJustification(String xJust) {
		int length = xJust == null ? 0 : xJust.trim().length();

		if (length < JUSTIFICATION_MIN_LENGTH || length > JUSTIFICATION_MAX_LENGTH)
			return "A justificativa da contingência deve ter de " + JUSTIFICATION_MIN_LENGTH
					+ " a " + JUSTIFICATION_MAX_LENGTH + " caracteres (tem " + length + ")";

		return null;
	}

	/**
	 * Valida se a organização, na UF informada, pode emitir o modelo na forma de
	 * emissão informada.
	 *
	 * @param model	modelo (55 ou 65)
	 * @param tpEmis forma de emissão
	 * @param cUF	código IBGE da UF do emitente
	 * @return mensagem de erro em pt-BR, ou {@code null} se a combinação for válida
	 */
	public static String validate(String model, String tpEmis, String cUF) {
		if (!isSupported(model, tpEmis))
			return "Forma de emissão " + tpEmis + " não é aceita em contingência para o modelo " + model
					+ ". Use EPEC (4), FS-DA (5), SVC-AN (6) ou SVC-RS (7) na NF-e, e off-line (9) na NFC-e";

		if (isSVC(tpEmis)) {
			String expected = getSVCTpEmis(cUF);

			if (expected == null)
				return "Não foi possível identificar a UF da organização (código IBGE da cidade) para escolher o SVC";

			if (!expected.equals(tpEmis))
				return "A UF " + getUF(cUF) + " é atendida pelo "
						+ (TPEMIS_SVCAN.equals(expected) ? "SVC-AN (6)" : "SVC-RS (7)");
		}

		return null;
	}

	/**
	 * Valida a data de entrada em contingência contra a data de emissão: a SEFAZ
	 * rejeita a entrada mais de {@value #MAX_ENTRY_AGE_DAYS} dias anterior à emissão
	 * (Rejeição 569).
	 *
	 * @param dhCont entrada em contingência
	 * @param dhEmi emissão da nota
	 * @return mensagem de erro em pt-BR, ou {@code null} se a data for aceita
	 */
	public static String validateEntryDate(Timestamp dhCont, Timestamp dhEmi) {
		if (dhCont == null || dhEmi == null)
			return null;

		if (dhEmi.getTime() - dhCont.getTime() > TimeUnit.DAYS.toMillis(MAX_ENTRY_AGE_DAYS))
			return "A entrada em contingência é de mais de " + MAX_ENTRY_AGE_DAYS + " dias antes da emissão "
					+ "da nota, e a SEFAZ rejeita (Rejeição 569). Encerre o período e registre um novo na janela "
					+ "Contingência da NF-e";

		return null;
	}

	/**
	 * Código numérico (cNF) a reaproveitar ao gerar de novo o XML de uma nota já
	 * impressa em contingência: a chave de acesso do DANFE precisa continuar a mesma.
	 *
	 * @param previousKey chave de acesso anterior da nota (44 dígitos)
	 * @param keyPrefix início da chave nova, da UF até o tpEmis (35 dígitos)
	 * @return cNF da chave anterior, ou {@code null} se ela não for da mesma UF,
	 *         mês, emitente, modelo, série, número e forma de emissão
	 */
	public static String getReusableCNF(String previousKey, String keyPrefix) {
		if (previousKey == null || keyPrefix == null || keyPrefix.length() != 35)
			return null;

		String key = previousKey.trim();
		if (key.length() != 44 || !key.chars().allMatch(Character::isDigit))
			return null;

		if (!key.startsWith(keyPrefix))
			return null;

		return key.substring(35, 43);
	}

	/**
	 * Monta o código de barras adicional "Dados da NF-e" do DANFE em formulário de
	 * segurança (MOC 7.0, Anexo II, item 3.9.2): 36 dígitos, impressos em
	 * CODE-128C.
	 *
	 * @param cUF código IBGE da UF do destinatário ou remetente; {@code null} ou
	 *        {@value #FSDA_CUF_EXTERIOR} para operação com o exterior
	 * @param tpEmis forma de emissão (2 ou 5)
	 * @param cnpjCpf CNPJ ou CPF do destinatário ou remetente; {@code null} para
	 *        operação com o exterior
	 * @param vNF valor total da nota
	 * @param hasICMS se a nota tem destaque de ICMS próprio
	 * @param hasICMSST se a nota tem destaque de ICMS por substituição tributária
	 * @param day dia da emissão (1 a 31)
	 * @return os 36 dígitos
	 */
	public static String getFSDABarcode(String cUF, String tpEmis, String cnpjCpf, BigDecimal vNF,
			boolean hasICMS, boolean hasICMSST, int day) {
		boolean exterior = cUF == null || cUF.isBlank() || FSDA_CUF_EXTERIOR.equals(cUF.trim());
		String doc = exterior || cnpjCpf == null ? "" : cnpjCpf.replaceAll("\\D", "");
		BigDecimal amt = vNF == null ? BigDecimal.ZERO : vNF.setScale(2, RoundingMode.HALF_UP);

		String data = (exterior ? FSDA_CUF_EXTERIOR : leftPad(cUF.trim(), 2))
				+ tpEmis
				+ leftPad(doc, 14)
				+ leftPad(amt.movePointRight(2).toBigInteger().toString(), 14)
				+ (hasICMS ? "1" : "2")
				+ (hasICMSST ? "1" : "2")
				+ leftPad(String.valueOf(day), 2);

		if (data.length() != 35 || !data.chars().allMatch(Character::isDigit))
			throw new IllegalArgumentException("Dados da NF-e inválidos para o código de barras do FS-DA: " + data);

		return data + mod11(data);
	}

	/**
	 * Dígito verificador em módulo 11, pesos de 2 a 9 da direita para a esquerda,
	 * igual ao da chave de acesso: resto 0 ou 1 dá dígito 0.
	 */
	public static int mod11(String digits) {
		int sum = 0;
		int weight = 2;

		for (int i = digits.length() - 1; i >= 0; i--) {
			sum += Character.digit(digits.charAt(i), 10) * weight;
			weight = weight == 9 ? 2 : weight + 1;
		}

		int dv = 11 - (sum % 11);
		return dv > 9 ? 0 : dv;
	}

	/**
	 * Separa os dígitos em blocos de quatro, como o DANFE imprime a chave de acesso
	 * e os dados da NF-e.
	 */
	public static String formatBlocks(String digits) {
		if (digits == null)
			return "";

		return digits.replaceAll("(\\d{4})(?=\\d)", "$1 ");
	}

	private static String leftPad(String value, int length) {
		StringBuilder sb = new StringBuilder();
		for (int i = value.length(); i < length; i++)
			sb.append('0');

		return sb.append(value).toString();
	}
}
