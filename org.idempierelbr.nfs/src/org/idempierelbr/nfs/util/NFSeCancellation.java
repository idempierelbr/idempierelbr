package org.idempierelbr.nfs.util;

/**
 * Trava do cancelamento de NFS-e, sem acesso a banco.
 *
 * <p>Vale a mesma multa da NF-e: 66% do tributo de referência para quem cancela o
 * documento fiscal depois do fato gerador e 33% fora do prazo (LC 214/2025, art.
 * 341-G, XVII, incluído pela LC 227/2026). O prazo de cancelamento é de cada
 * município, então não há opção "só dentro do prazo" como na NF-e.
 */
public final class NFSeCancellation {

	/** SysConfig com a regra de cada organização */
	public static final String SYSCONFIG = "LBR_NFSE_CANCEL";

	/** Cancelamento bloqueado (padrão) */
	public static final String BLOCKED	= "N";
	/** Cancelamento permitido */
	public static final String ALLOWED	= "Y";

	/** Pergunta feita na tela antes de enviar um cancelamento permitido */
	public static final String CONFIRMATION = "O serviço desta NFS-e NÃO foi prestado? Cancelar depois da prestação"
			+ " gera multa de 66% do tributo de referência e, fora do prazo do município, de 33%"
			+ " (LC 214/2025, art. 341-G, XVII). Confirma o cancelamento?";

	private NFSeCancellation() {
	}

	/**
	 * @param policy valor da SysConfig; vazio ou desconhecido bloqueia
	 * @return a mensagem de recusa, ou null se o cancelamento é permitido
	 */
	public static String getError(String policy) {
		if (policy != null && ALLOWED.equalsIgnoreCase(policy.trim()))
			return null;

		return "O cancelamento de NFS-e está bloqueado nesta organização, pelo risco de multa de até 66% do tributo"
				+ " de referência (LC 214/2025, art. 341-G, XVII). Se o serviço foi prestado e a nota tem erro, use a"
				+ " substituição da NFS-e, quando o município permitir. Se o serviço não foi prestado, fale com o"
				+ " administrador do sistema (SysConfig " + SYSCONFIG + ").";
	}
}
