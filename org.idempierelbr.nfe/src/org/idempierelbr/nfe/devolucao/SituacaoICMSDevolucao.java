package org.idempierelbr.nfe.devolucao;

import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_102;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_103;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_300;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_400;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_500;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CSOSN_900;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CST_ICMS_40;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CST_ICMS_41;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CST_ICMS_50;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CST_ICMS_60;
import static org.idempierelbr.base.model.MLBRDocLineICMS.CST_ICMS_90;

import org.idempierelbr.base.model.MLBRDocLineICMS;
import org.idempierelbr.base.util.TextUtil;

/**
 * CST ou CSOSN do ICMS na nota de devolução.
 * <p>
 * A devolução repete a situação da nota de origem. A exceção é quando quem devolve está em outro
 * regime: a nota leva sempre o código do regime de quem a emite (CSOSN no Simples Nacional, CST
 * no regime normal), e a SEFAZ rejeita o contrário (590 e 591).
 */
public final class SituacaoICMSDevolucao {

	private SituacaoICMSDevolucao() {
	}

	/**
	 * @param regimeOrigem   LBR_ICMSRegime do item na nota de origem (TN ou SN)
	 * @param situacao       CST (como em LBR_ICMS_TaxStatusTN) ou CSOSN do item na nota de origem
	 * @param regimeEmitente regime de quem emite a devolução (TN ou SN)
	 * @param comICMS        o item tem ICMS próprio destacado
	 * @param comST          o item tem ICMS-ST cobrado na nota
	 * @return CST ou CSOSN do regime de quem emite, ou null se a origem não informar a situação
	 */
	public static String getSituacao(String regimeOrigem, String situacao, String regimeEmitente, boolean comICMS,
			boolean comST) {
		if (situacao == null || situacao.trim().isEmpty())
			return null;

		boolean emitenteSN = MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(regimeEmitente);
		boolean origemSN = MLBRDocLineICMS.LBR_ICMSREGIME_SimpleTaxation.equals(regimeOrigem);

		if (!emitenteSN)
			return origemSN ? getCST(situacao, comICMS, comST) : situacao;

		return origemSN ? getCSOSN(situacao, comICMS, comST) : getCSOSNdeCST(situacao, comICMS, comST);
	}

	/**
	 * Do Simples para o Simples. O 101 e o 201 transferem crédito ao destinatário, o que não cabe
	 * na devolução. Com imposto destacado, o 900 é o que aceita todos os campos.
	 */
	private static String getCSOSN(String csosn, boolean comICMS, boolean comST) {
		if (comICMS || comST)
			return CSOSN_900;

		if (TextUtil.match(csosn, CSOSN_103, CSOSN_300, CSOSN_400, CSOSN_500, CSOSN_900))
			return csosn;

		return CSOSN_102;
	}

	/**
	 * Do regime normal para o Simples. O optante que devolve a quem destacou o ICMS informa a
	 * base e o imposto nos campos próprios da NF-e (Resolução CGSN 140/2018, art. 59, §§ 7º e 9º).
	 */
	private static String getCSOSNdeCST(String cst, boolean comICMS, boolean comST) {
		if (comICMS || comST)
			return CSOSN_900;

		if (TextUtil.match(cst, CST_ICMS_60))
			return CSOSN_500;

		if (TextUtil.match(cst, CST_ICMS_40, CST_ICMS_41, CST_ICMS_50))
			return CSOSN_400;

		return CSOSN_900;
	}

	/** Do Simples para o regime normal */
	private static String getCST(String csosn, boolean comICMS, boolean comST) {
		if (comICMS || comST)
			return CST_ICMS_90;

		if (TextUtil.match(csosn, CSOSN_500))
			return CST_ICMS_60;

		if (TextUtil.match(csosn, CSOSN_103, CSOSN_300, CSOSN_400))
			return CST_ICMS_41;

		return CST_ICMS_90;
	}
}
