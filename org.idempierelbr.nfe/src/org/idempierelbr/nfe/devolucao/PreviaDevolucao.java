package org.idempierelbr.nfe.devolucao;

import java.math.BigDecimal;
import java.util.Map;

import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineDetailsNfe;
import org.idempierelbr.base.model.MLBRDocLineIBSCBS;
import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.model.MLBRDocLineIPI;
import org.idempierelbr.base.model.MLBRDocLineIS;

/**
 * Valores que a Nota Fiscal de devolução vai ter, para conferir antes de gerar os documentos.
 * <p>
 * Faz as contas do {@link EspelhoFiscal} sem gravar nada: a parte devolvida de cada valor da nota
 * de origem. O que não vem da origem (PIS, COFINS e o imposto que ela não informa) fica de fora;
 * em geral, ele já está no preço e não muda o total.
 */
public final class PreviaDevolucao {

	private BigDecimal mercadorias = Env.ZERO;
	private BigDecimal desconto = Env.ZERO;
	private BigDecimal despesas = Env.ZERO;
	private BigDecimal icms = Env.ZERO;
	private BigDecimal icmsST = Env.ZERO;
	private BigDecimal ipi = Env.ZERO;
	private BigDecimal ibsCbs = Env.ZERO;
	private BigDecimal is = Env.ZERO;
	private BigDecimal total = Env.ZERO;

	public PreviaDevolucao(SolicitacaoDevolucao solicitacao) {
		for (Map.Entry<ItemOrigem, BigDecimal> entry : solicitacao.getQuantidades().entrySet())
			soma(entry.getKey(), entry.getValue());
	}

	private void soma(ItemOrigem item, BigDecimal quantidade) {
		MLBRDocLineDetailsNfe detalhes = item.getDetalhes();

		// Acima do saldo, a solicitação mostra o erro: não há o que calcular
		if (detalhes == null || quantidade.compareTo(item.getSaldo()) > 0)
			return;

		RateioDevolucao rateio = new RateioDevolucao(item.getQuantidade(), item.getDevolvida(), quantidade);
		BigDecimal bruto = valor(rateio, detalhes.getLBR_GrossAmt());
		BigDecimal liquido = valor(rateio, item.getLinha().getLineNetAmt());
		BigDecimal abatido = valor(rateio, detalhes.getDiscountAmt());
		BigDecimal acrescido = valor(rateio, detalhes.getFreightAmt()).add(valor(rateio, detalhes.getInsuredAmount()))
				.add(valor(rateio, detalhes.getSurcharges()));

		mercadorias = mercadorias.add(bruto);
		desconto = desconto.add(abatido);
		despesas = despesas.add(acrescido);
		// O desconto que já está no valor da linha não é deduzido de novo
		total = total.add(liquido).add(acrescido).subtract(abatido)
				.add(MLBRDocLineDetails.getDiscountInLineAmt(bruto, liquido, abatido));

		somaICMS(rateio, detalhes);
		somaIPI(rateio, detalhes);
		somaIBSCBS(rateio, detalhes, isEmitenteSN(item));
		somaIS(rateio, detalhes);
	}

	private void somaICMS(RateioDevolucao rateio, MLBRDocLineDetails detalhes) {
		for (MLBRDocLineICMS origem : MLBRDocLineICMS.getOfDetails(detalhes)) {
			BigDecimal proprio = valor(rateio, origem.getLBR_TaxAmt());
			BigDecimal st = valor(rateio, origem.getLBR_ICMSST_TaxAmt());
			icms = icms.add(proprio);
			icmsST = icmsST.add(st);
			somaPorFora(proprio, origem.isTaxIncluded());
			somaPorFora(st, origem.isLBR_ICMSST_IsTaxIncluded());
		}
	}

	private void somaIPI(RateioDevolucao rateio, MLBRDocLineDetails detalhes) {
		for (MLBRDocLineIPI origem : MLBRDocLineIPI.getOfDetails(detalhes)) {
			BigDecimal valor = valor(rateio, origem.getLBR_TaxAmt());
			ipi = ipi.add(valor);
			somaPorFora(valor, origem.isTaxIncluded());
		}
	}

	private void somaIBSCBS(RateioDevolucao rateio, MLBRDocLineDetails detalhes, boolean emitenteSN) {
		// O optante do Simples informa o do regime dele, que só a configuração da devolução diz
		if (emitenteSN)
			return;

		for (MLBRDocLineIBSCBS origem : MLBRDocLineIBSCBS.getOfDetails(detalhes)) {
			BigDecimal uf = valor(rateio, origem.getLBR_IBS_UF_TaxAmt());
			BigDecimal municipio = valor(rateio, origem.getLBR_IBS_Mun_TaxAmt());
			BigDecimal cbs = valor(rateio, origem.getLBR_CBS_TaxAmt());
			ibsCbs = ibsCbs.add(uf).add(municipio).add(cbs);
			somaPorFora(uf, origem.isLBR_IBS_UF_IsTaxIncluded());
			somaPorFora(municipio, origem.isLBR_IBS_Mun_IsTaxIncluded());
			somaPorFora(cbs, origem.isLBR_CBS_IsTaxIncluded());
		}
	}

	private void somaIS(RateioDevolucao rateio, MLBRDocLineDetails detalhes) {
		for (MLBRDocLineIS origem : MLBRDocLineIS.getOfDetails(detalhes)) {
			BigDecimal valor = valor(rateio, origem.getLBR_TaxAmt());
			is = is.add(valor);
			somaPorFora(valor, origem.isTaxIncluded());
		}
	}

	private void somaPorFora(BigDecimal valor, boolean incluidoNoPreco) {
		if (!incluidoNoPreco)
			total = total.add(valor);
	}

	private static boolean isEmitenteSN(ItemOrigem item) {
		return MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(EspelhoFiscal.getRegime(item.getLinha()));
	}

	private static BigDecimal valor(RateioDevolucao rateio, BigDecimal valorNota) {
		return valorNota == null ? Env.ZERO : rateio.valor(valorNota);
	}

	/** @return valor bruto das mercadorias (vProd) */
	public BigDecimal getMercadorias() {
		return mercadorias;
	}

	public BigDecimal getDesconto() {
		return desconto;
	}

	/** @return frete, seguro e outras despesas */
	public BigDecimal getDespesas() {
		return despesas;
	}

	public BigDecimal getICMS() {
		return icms;
	}

	public BigDecimal getICMSST() {
		return icmsST;
	}

	public BigDecimal getIPI() {
		return ipi;
	}

	/** @return IBS da UF e do município e CBS */
	public BigDecimal getIBSCBS() {
		return ibsCbs;
	}

	/** @return Imposto Seletivo */
	public BigDecimal getIS() {
		return is;
	}

	/** @return total da Nota Fiscal de devolução */
	public BigDecimal getTotal() {
		return total;
	}
}
