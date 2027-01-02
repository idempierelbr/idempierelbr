package org.idempierelbr.nfe.devolucao;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.NFeDebitCreditType;

/**
 * CFOP da devolução a partir do CFOP da operação original (Ajuste SINIEF s/nº de 1970, Anexo II,
 * tabela de CFOP).
 * <p>
 * O CFOP da devolução depende da operação que está sendo desfeita, e não do cadastro do produto:
 * quem comprou para uso e consumo devolve com 5.556, ainda que o produto seja de revenda. Na
 * compra, quem sabe o destino da mercadoria é o CFOP próprio da entrada (1.102, 1.556, 1.551), e
 * só na falta dele vale o do fornecedor, supondo revenda. Na venda, vale o CFOP da nota emitida.
 * <p>
 * O primeiro dígito também vem da operação original: a venda presencial com 5.102 a um cliente de
 * outro estado é devolvida com 1.202, e não com 2.202.
 * <p>
 * Quando a tabela não tem um CFOP certo para desfazer a operação (bonificação, simples
 * faturamento, outras saídas), a resposta é null: quem define é a empresa.
 */
public final class CFOPDevolucao {

	/**
	 * CFOP de devolução de mercadoria, que a SEFAZ só aceita com finNFe 4 (ou 2, complementar):
	 * rejeições 327 e 328. Bate com os CFOP descritos como devolução na tabela LBR_CFOP.
	 */
	private static final Pattern DEVOLUCAO = Pattern.compile(
			"[1-3](20[1-4]|20[89]|21[1-6]|41[01]|50[3-6]|553|66[0-2]|91[89])"
			+ "|[5-7](20[12]|20[89]|21[0-6]|41[0-3]|503|553|55[56]|66[0-2]|91[89]|921)|7930");

	/** Compra, pelo CFOP próprio da entrada (1, 2 ou 3) */
	private static final Map<String, String> COMPRA_ENTRADA = mapa(
			"101:201 111:201 116:201 120:201 122:201",			// industrialização
			"102:202 113:202 117:202 118:202 121:202",			// comercialização
			"126:210 128:210",									// prestação de serviço
			"127:211",											// drawback
			"151:208 408:208 152:209 409:209",					// transferência recebida
			"401:410 403:411 406:412 407:413",					// com substituição tributária
			"501:503",											// fim específico de exportação
			"551:553 555:555 556:556",							// ativo e uso e consumo
			"651:660 652:661 653:662",							// combustível
			"908:909 912:913 915:916 917:918 920:921",			// remessas recebidas
			"930:930");											// admissão temporária

	/** Compra, pelo CFOP do fornecedor (5, 6 ou 7), supondo compra para revenda */
	private static final Map<String, String> COMPRA_SAIDA = mapa(
			"101:202 102:202 103:202 104:202 105:202 106:202 107:202 108:202 109:202 110:202",
			"111:202 112:202 113:202 114:202 115:202 116:202 117:202 118:202 119:202 120:202 122:202 123:202",
			"401:411 402:411 403:411 404:411 405:411",
			"151:209 152:209 155:209 156:209 408:209 409:209",
			"501:503 502:503",
			"651:660 654:660 652:661 655:661 653:662 656:662",
			"908:909 912:913 915:916 917:918 920:921");

	/** Venda, pelo CFOP da nota emitida (5, 6 ou 7) */
	private static final Map<String, String> VENDA = mapa(
			"101:201 103:201 105:201 107:201 111:201 113:201 116:201 118:201 122:201",	// produção
			"102:202 104:202 106:202 108:202 112:202 114:202 115:202 117:202 119:202 120:202 123:202",	// terceiros
			"109:203 110:204",									// Zona Franca de Manaus e ALC
			"127:211",											// drawback
			"151:208 155:208 408:208 152:209 156:209 409:209",	// transferência
			"401:410 402:410 403:411 404:411 405:411",			// com substituição tributária
			"501:503 502:504",									// fim específico de exportação
			"551:553",											// ativo imobilizado
			"651:660 654:660 652:661 655:661 653:662 656:662",	// combustível
			"908:909 912:913 914:914 915:916 917:918 920:921");	// remessas enviadas

	/** CFOP de devolução que existem para o exterior (3 na entrada e 7 na saída) */
	private static final String EXTERIOR_ENTRADA = "201 202 211 503 553";
	private static final String EXTERIOR_SAIDA = "201 202 210 211 553 556 930";

	private CFOPDevolucao() {
	}

	/**
	 * Sugere o CFOP da devolução de um item.
	 *
	 * @param motivo      motivo da devolução
	 * @param compra      true para devolver uma compra ao fornecedor, false para receber a
	 *                    devolução de uma venda
	 * @param cfopNota    CFOP do item na nota de origem, com ou sem o ponto
	 * @param cfopEntrada CFOP próprio da entrada (LBR_OwnCFOP_ID), só na compra; pode ser null
	 * @return o CFOP com o ponto, como em LBR_CFOP.Value, ou null se a operação de origem não
	 *         tiver um CFOP certo de devolução
	 */
	public static String sugere(MotivoDevolucao motivo, boolean compra, String cfopNota, String cfopEntrada) {
		String nota = somenteDigitos(cfopNota);
		String entrada = compra ? somenteDigitos(cfopEntrada) : null;
		String base = nota != null ? nota : entrada;

		if (motivo == null || base == null)
			return null;

		// 1 e 5: no estado; 2 e 6: interestadual; 3 e 7: exterior
		int ambito = (base.charAt(0) - '1') % 4;
		boolean exterior = ambito == 2;
		char digito = (char) ((compra ? '5' : '1') + ambito);
		String sufixo;

		if (ambito > 2)
			return null;

		switch (motivo) {
		case CONSERTO:
			sufixo = exterior ? null : "915";
			break;
		case CONSIGNACAO:
			sufixo = exterior ? null : "918";
			break;
		case CONSIGNACAO_SIMBOLICA:
			sufixo = exterior ? null : "919";
			break;
		case RECUSA:
			// Nota de Crédito: não tem CFOP próprio, e o de devolução seria rejeitado (328)
			sufixo = compra ? null : "949";
			break;
		default:
			sufixo = getSufixoDevolucao(compra, nota, entrada);

			if (exterior && sufixo != null && !(compra ? EXTERIOR_SAIDA : EXTERIOR_ENTRADA).contains(sufixo))
				sufixo = null;
		}

		return sufixo == null ? null : digito + "." + sufixo;
	}

	private static String getSufixoDevolucao(boolean compra, String nota, String entrada) {
		if (!compra)
			return isSaida(nota) ? VENDA.get(nota.substring(1)) : null;

		// O CFOP próprio diz o destino da mercadoria. Se ele existe e não tem devolução certa
		// (ex.: bonificação), o do fornecedor também não resolve
		if (entrada != null && !isSaida(entrada))
			return COMPRA_ENTRADA.get(entrada.substring(1));

		// Nota de entrada emitida pela própria empresa (importação, produtor rural)
		if (!isSaida(nota))
			return COMPRA_ENTRADA.get(nota.substring(1));

		return COMPRA_SAIDA.get(nota.substring(1));
	}

	/**
	 * @param cfop com ou sem o ponto
	 * @return true se é CFOP de devolução de mercadoria, aceito só com finNFe 4 ou 2
	 */
	public static boolean isDevolucao(String cfop) {
		String digitos = somenteDigitos(cfop);
		return digitos != null && DEVOLUCAO.matcher(digitos).matches();
	}

	/**
	 * Finalidade da NF-e pelos CFOP dos itens. O conserto e o retorno de demonstração ou de
	 * comodato também saem por uma autorização de devolução, mas com finalidade normal.
	 *
	 * @param motivo motivo da devolução
	 * @param cfops  CFOP dos itens da nota
	 * @return finNFe, ou null se a nota misturar CFOP de devolução com os demais, o que a SEFAZ
	 *         rejeita com qualquer finalidade (327 ou 328)
	 */
	public static String getFinalidade(MotivoDevolucao motivo, Collection<String> cfops) {
		if (motivo == MotivoDevolucao.RECUSA)
			return NFeDebitCreditType.CREDIT_RETURN.getFinNFe();

		long devolucoes = cfops.stream().filter(CFOPDevolucao::isDevolucao).count();

		if (devolucoes == 0)
			return MLBRNotaFiscal.LBR_FINNFE_NF_ENormal;

		return devolucoes == cfops.size() ? MLBRNotaFiscal.LBR_FINNFE_DevolucaoRetorno : null;
	}

	/**
	 * Destino da operação (idDest) que corresponde ao CFOP. Os dois têm de concordar (rejeições
	 * 731, 732 e 733).
	 *
	 * @return LBR_NFE_DestinationType, ou null se o CFOP não for válido
	 */
	public static String getDestino(String cfop) {
		String digitos = somenteDigitos(cfop);

		if (digitos == null)
			return null;

		switch ((digitos.charAt(0) - '1') % 4) {
		case 0:
			return MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna;
		case 1:
			return MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterestadual;
		case 2:
			return MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoComExterior;
		default:
			return null;
		}
	}

	private static boolean isSaida(String digitos) {
		return digitos.charAt(0) >= '5';
	}

	/** @return os quatro dígitos do CFOP, ou null se não for um CFOP */
	private static String somenteDigitos(String cfop) {
		if (cfop == null)
			return null;

		String digitos = cfop.replaceAll("\\D", "");

		return digitos.matches("[1-35-7]\\d{3}") ? digitos : null;
	}

	private static Map<String, String> mapa(String... pares) {
		Map<String, String> mapa = new HashMap<String, String>();

		for (String linha : pares) {
			for (String par : linha.split(" "))
				mapa.put(par.substring(0, 3), par.substring(4));
		}

		return mapa;
	}
}
