package org.idempierelbr.base.ibscbs;

import java.math.BigDecimal;

/**
 * 	IBS e CBS do optante do Simples Nacional sem o regime regular do IBS/CBS (CRT 1), a partir
 * 	de 2027 (LC 214/2025, art. 348; NT 2026.005 v1.01, grupo gTribSN).
 * 	<p>
 * 	O optante não destaca o IBS/CBS do regime regular (gIBSCBS): ele informa, por item, o código
 * 	de atividade (cAtivSN) e a composição do IBS e da CBS que paga no DAS, com as alíquotas
 * 	efetivas do PGDAS-D. Os valores não compõem o total da nota.
 * 	<p>
 * 	Mesmas regras da Calculadora do Simples Nacional da Receita (calculadora-rtc-simples-nacional
 * 	1.0.2, SimplesNacionalCalculoService):
 * 	<ul>
 * 	<li>receita bruta do item = vProd + vFrete + vSeg + vOutro - vDesc, sem o IS;</li>
 * 	<li>valor devido = receita bruta × fator do tpRBSN da cClassTrib × alíquota efetiva, com a alíquota
 * 		na precisão em que foi informada e um só arredondamento (2 casas, HALF_EVEN);</li>
 * 	<li>a alíquota vai para o XML com 4 casas.</li>
 * 	</ul>
 */
public final class SimplesNacionalIBSCBS {

	/** Código de atividade das operações não tributáveis (tpRBSN 0) */
	public static final String CATIVSN_NAO_TRIBUTAVEL = "90";

	/** tpRBSN 0 - Não é receita bruta */
	public static final String TPRBSN_NAO_RECEITA = "0";

	private SimplesNacionalIBSCBS() {
	}

	/**
	 * 	Fração da receita bruta do item sobre a qual o IBS/CBS do Simples é devido, pelo tpRBSN da
	 * 	cClassTrib (tabela TIPO_RECEITA_BRUTA_SIMPLES_NACIONAL da Receita, vigente desde 01/01/2027).
	 * 	Na exportação indireta (4) o valor fica pendente/suspenso até a exportação e não é devido no
	 * 	documento, como na calculadora do CRT 1.
	 *
	 * 	@param tpRBSN tipo de receita bruta do Simples Nacional
	 * 	@return fator; null se o tpRBSN for desconhecido
	 */
	public static BigDecimal getFatorDevido(String tpRBSN) {
		if (tpRBSN == null)
			return null;
		switch (tpRBSN) {
			case "1":	// receita bruta - interna
				return BigDecimal.ONE;
			case "5":	// mercado interno e exportação
				return new BigDecimal("0.5");
			case "0":	// não é receita bruta
			case "2":	// interna sem cálculo de IBS e CBS
			case "3":	// exportação direta
			case "4":	// exportação indireta: pendente/suspenso
			case "9":	// fornecimento incompatível com o Simples
				return BigDecimal.ZERO;
			default:
				return null;
		}
	}

	/**
	 * 	Anexo da LC 123/2006 da atividade, de onde vêm as alíquotas efetivas (catálogo oficial de
	 * 	atividades do Simples Nacional da Receita). Na NF-e e na NFC-e só há os anexos I e II.
	 *
	 * 	@param cAtivSN código de atividade do Simples Nacional
	 * 	@return "I" ou "II"; null para as operações não tributáveis ou código desconhecido
	 */
	public static String getAnexo(String cAtivSN) {
		if (cAtivSN == null)
			return null;
		switch (cAtivSN) {
			case "01":
			case "02":
				return "I";
			case "03":
			case "04":
				return "II";
			default:
				return null;
		}
	}

	/**
	 * 	Código de atividade do item: o da operação não tributável quando a cClassTrib não é
	 * 	receita bruta (tpRBSN 0), e o do produto nos demais casos.
	 *
	 * 	@param cAtivSNProduto código de atividade do produto (pode ser null)
	 * 	@param tpRBSN tipo de receita bruta da cClassTrib
	 * 	@return código de atividade; null se o produto não tem e a operação é tributável
	 */
	public static String getCAtivSN(String cAtivSNProduto, String tpRBSN) {
		if (TPRBSN_NAO_RECEITA.equals(tpRBSN))
			return CATIVSN_NAO_TRIBUTAVEL;
		return cAtivSNProduto;
	}

	/**
	 * 	@param receitaBruta vProd + vFrete + vSeg + vOutro - vDesc do item, sem sinal
	 * 	@param fatorReceita fator do tpRBSN ({@link #getFatorDevido})
	 * 	@param aliquota alíquota efetiva em percentual, na precisão do PGDAS-D; null se não houver
	 * 	@return valor com 2 casas (HALF_EVEN); zero sem alíquota ou com fator zero
	 */
	public static BigDecimal calcularValor(BigDecimal receitaBruta, BigDecimal fatorReceita, BigDecimal aliquota) {
		if (receitaBruta == null || fatorReceita == null || aliquota == null || fatorReceita.signum() == 0)
			return BigDecimal.ZERO.setScale(ArredondamentoUtils.ESCALA_VALOR_FISCAL);
		return ArredondamentoUtils.arredondarValorFiscal(ArredondamentoUtils.multiplicar(
				ArredondamentoUtils.multiplicar(receitaBruta, fatorReceita),
				ArredondamentoUtils.percentualParaFracao(aliquota)));
	}

	/**
	 * 	@return alíquota como vai para o XML (pIBSSN, pCBSSN: 4 casas, HALF_EVEN)
	 */
	public static BigDecimal aliquotaPublicada(BigDecimal aliquota) {
		return ArredondamentoUtils.arredondarAliquotaPublicada(aliquota);
	}
}
