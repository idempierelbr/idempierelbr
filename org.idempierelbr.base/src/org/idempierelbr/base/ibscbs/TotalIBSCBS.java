package org.idempierelbr.base.ibscbs;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * 	IBS, CBS e IS no total do documento, a partir de 01/03/2027.
 * 	<p>
 * 	Até 28/02/2027 o destaque do IBS e da CBS é informativo: eles não compõem o total da nota
 * 	(vNF) nem o valor cobrado do cliente, mesmo com as alíquotas de 2027 no documento (NT
 * 	2025.002-RTC v1.62, observação 2 do cronograma; comunicado conjunto RFB/CGIBS de
 * 	23/12/2026). A partir de 01/03/2027, no regime regular, eles são tributos por fora e
 * 	compõem o total com os tributos por fora (vNFTot), junto com o IS. O vNF continua sem eles.
 * 	Referência: NT 2025.002-RTC, regras W16-10 e W60-10; NT 2026.008.
 * 	<p>
 * 	O preço da linha pode vir sem eles (lista de preços sem imposto: somados ao total) ou já
 * 	com eles (lista de preços com imposto: extraídos do preço, para que o total cobrado do
 * 	cliente continue o mesmo). Na extração, o valor dos produtos, o desconto, o frete, o seguro
 * 	e as outras despesas da linha saem sem o IBS/CBS/IS, na mesma proporção.
 * 	<p>
 * 	No Simples Nacional o total fica como antes (NT 2026.005).
 */
public final class TotalIBSCBS {

	/**
	 * 	Início da cobrança da CBS, das novas alíquotas do IBS e do IS, e dos campos do Simples
	 * 	Nacional: 01/03/2027. A LC 214/2025 previa 01/01/2027; o acordo homologado no STF (ADIs
	 * 	8.053 e 8.071) adiou a data.
	 */
	public static final LocalDate INICIO = LocalDate.of(2027, 3, 1);

	/** Como o IBS/CBS/IS da linha entra no total do documento */
	public enum Modo {
		/** Destaque informativo, fora do total (até 28/02/2027 e no Simples Nacional) */
		INFORMATIVO,
		/** Somado ao preço da linha (lista de preços sem imposto) */
		POR_FORA,
		/** Extraído do preço da linha, que já o inclui (lista de preços com imposto) */
		EXTRAIDO
	}

	private TotalIBSCBS() {
	}

	/**
	 * 	@param data data do fato gerador
	 * 	@return true se o IBS, a CBS e o IS já são cobrados nessa data
	 */
	public static boolean isCobrado(LocalDate data) {
		return data != null && !data.isBefore(INICIO);
	}

	/**
	 * 	@param data data do fato gerador
	 * 	@param emitenteRegimeRegular o emitente do documento fiscal está no regime regular do
	 * 		IBS/CBS (no LBR, regime normal do ICMS: LBR_ICMS_REGIME = TN)
	 * 	@param precoComImposto o preço da linha já inclui os tributos (lista de preços com imposto)
	 * 	@return como o IBS/CBS/IS da linha entra no total
	 */
	public static Modo getModo(LocalDate data, boolean emitenteRegimeRegular, boolean precoComImposto) {
		if (!isCobrado(data) || !emitenteRegimeRegular)
			return Modo.INFORMATIVO;
		return precoComImposto ? Modo.EXTRAIDO : Modo.POR_FORA;
	}

	/**
	 * 	Primeira estimativa do IBS/CBS/IS extraído, a partir do valor calculado sobre o preço
	 * 	cheio. Se a base fosse proporcional ao preço, o tributo extraído X satisfaria
	 * 	X = t · (T − X), com t · T = calculado, logo X = calculado / (1 + calculado / T).
	 *
	 * 	@param total valor total da linha, com o IBS/CBS/IS (T)
	 * 	@param calculado IBS/CBS/IS calculado sobre o total
	 * 	@return estimativa do valor extraído, com 2 casas
	 */
	public static BigDecimal estimarExtraido(BigDecimal total, BigDecimal calculado) {
		if (total == null || calculado == null || total.signum() == 0)
			return calculado;
		return calculado.divide(BigDecimal.ONE.add(calculado.divide(total, 17, RoundingMode.HALF_UP)), 2,
				RoundingMode.HALF_UP);
	}

	/**
	 * 	Valores da linha sem o IBS/CBS/IS extraído. O valor de cada componente é reduzido na
	 * 	proporção (T − X) / T, em que T = vProd − vDesc + vFrete + vSeg + vOutro, e o
	 * 	arredondamento fica no valor dos produtos, para que o total sem os tributos feche
	 * 	exatamente em T − X.
	 * 	<p>
	 * 	Os valores são informados sem sinal (o desconto também é positivo), e o extraído tem de
	 * 	ser menor que o total.
	 *
	 * 	@param vProd valor dos produtos, com o desconto impresso
	 * 	@param vDesc desconto
	 * 	@param vFrete frete
	 * 	@param vSeg seguro
	 * 	@param vOutro outras despesas
	 * 	@param extraido IBS + CBS + IS extraídos do preço (X)
	 * 	@return os valores sem o IBS/CBS/IS
	 */
	public static Liquido liquido(BigDecimal vProd, BigDecimal vDesc, BigDecimal vFrete, BigDecimal vSeg,
			BigDecimal vOutro, BigDecimal extraido) {
		vProd = nz(vProd);
		vDesc = nz(vDesc);
		vFrete = nz(vFrete);
		vSeg = nz(vSeg);
		vOutro = nz(vOutro);
		extraido = nz(extraido);

		BigDecimal total = vProd.subtract(vDesc).add(vFrete).add(vSeg).add(vOutro);
		if (extraido.signum() == 0 || total.signum() <= 0 || extraido.compareTo(total) >= 0)
			return new Liquido(vProd, vDesc, vFrete, vSeg, vOutro);

		BigDecimal liquido = total.subtract(extraido);
		BigDecimal desc = proporcional(vDesc, liquido, total);
		BigDecimal frete = proporcional(vFrete, liquido, total);
		BigDecimal seg = proporcional(vSeg, liquido, total);
		BigDecimal outro = proporcional(vOutro, liquido, total);
		BigDecimal prod = liquido.add(desc).subtract(frete).subtract(seg).subtract(outro);
		return new Liquido(prod, desc, frete, seg, outro);
	}

	private static BigDecimal proporcional(BigDecimal valor, BigDecimal liquido, BigDecimal total) {
		if (valor.signum() == 0)
			return valor.setScale(2, RoundingMode.HALF_UP);
		return valor.multiply(liquido).divide(total, 2, RoundingMode.HALF_UP);
	}

	private static BigDecimal nz(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	/** Valores da linha sem o IBS/CBS/IS extraído, sem sinal */
	public static final class Liquido {
		private final BigDecimal vProd;
		private final BigDecimal vDesc;
		private final BigDecimal vFrete;
		private final BigDecimal vSeg;
		private final BigDecimal vOutro;

		Liquido(BigDecimal vProd, BigDecimal vDesc, BigDecimal vFrete, BigDecimal vSeg, BigDecimal vOutro) {
			this.vProd = vProd;
			this.vDesc = vDesc;
			this.vFrete = vFrete;
			this.vSeg = vSeg;
			this.vOutro = vOutro;
		}

		public BigDecimal getvProd() {
			return vProd;
		}

		public BigDecimal getvDesc() {
			return vDesc;
		}

		public BigDecimal getvFrete() {
			return vFrete;
		}

		public BigDecimal getvSeg() {
			return vSeg;
		}

		public BigDecimal getvOutro() {
			return vOutro;
		}

		/** vProd − vDesc + vFrete + vSeg + vOutro */
		public BigDecimal getTotal() {
			return vProd.subtract(vDesc).add(vFrete).add(vSeg).add(vOutro);
		}
	}
}
