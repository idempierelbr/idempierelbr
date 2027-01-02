package org.idempierelbr.base.util;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

/**
 * Trava do cancelamento de NF-e (modelo 55) e NFC-e (modelo 65), sem acesso a banco.
 *
 * <p>Cancelar documento fiscal depois do fato gerador tem multa de 66% do tributo
 * de referência e, depois do prazo de cancelamento, de 33% (LC 214/2025, art.
 * 341-G, XVII, incluído pela LC 227/2026). O sistema não sabe com segurança se a
 * mercadoria já saiu: por isso o padrão é bloquear.
 */
public final class NFeCancellation {

	/** SysConfig com a regra de cada organização */
	public static final String SYSCONFIG = "LBR_NFE_CANCEL";

	/** Cancelamento bloqueado (padrão) */
	public static final String BLOCKED	= "N";
	/** Só dentro do prazo de cada modelo */
	public static final String DEADLINE	= "P";
	/** Sempre permitido */
	public static final String ALLOWED	= "Y";

	/** Prazo da NF-e, da autorização de uso (Ajuste SINIEF 07/2005, cláusula décima segunda) */
	public static final int NFE_MAX_MINUTES = 24 * 60;
	/** Prazo da NFC-e, da autorização de uso (Ajuste SINIEF 19/2016, cláusula décima quinta) */
	public static final int NFCE_MAX_MINUTES = 30;

	private static final String ALTERNATIVE = "Se a mercadoria já saiu, emita NF-e de devolução ou,"
			+ " em caso de recusa na entrega, NF-e de crédito.";

	private NFeCancellation() {
	}

	/**
	 * @param model modelo da nota (55 ou 65)
	 * @return aviso ao salvar um cancelamento permitido
	 */
	public static String getWarning(String model) {
		return "Cancelamento de " + getName(model) + ": confirme que a mercadoria NÃO saiu antes de enviar."
				+ " Cancelar depois da saída gera multa de 66% do tributo de referência e, fora do prazo de "
				+ getDeadlineText(model) + ", de 33% (LC 214/2025, art. 341-G, XVII). " + ALTERNATIVE
				+ " Nesse caso, exclua este evento.";
	}

	/**
	 * @param policy valor da SysConfig; vazio ou desconhecido bloqueia
	 * @param model modelo da nota (55 ou 65)
	 * @param authorizedOn hora da autorização de uso, ou null se não for conhecida
	 * @param now hora do cancelamento
	 * @return a mensagem de recusa, ou null se o cancelamento é permitido
	 */
	public static String getError(String policy, String model, Timestamp authorizedOn, Timestamp now) {
		String value = policy == null ? "" : policy.trim();

		if (ALLOWED.equalsIgnoreCase(value))
			return null;

		if (!DEADLINE.equalsIgnoreCase(value))
			return "O cancelamento de NF-e e NFC-e está bloqueado nesta organização, pelo risco de multa de até 66%"
					+ " do tributo de referência (LC 214/2025, art. 341-G, XVII). " + ALTERNATIVE
					+ " Se a mercadoria não saiu, fale com o administrador do sistema (SysConfig " + SYSCONFIG + ").";

		if (authorizedOn == null)
			return "Não foi possível conferir o prazo de cancelamento: a hora de autorização da nota não foi"
					+ " encontrada. " + ALTERNATIVE;

		Timestamp deadline = new Timestamp(authorizedOn.getTime() + TimeUnit.MINUTES.toMillis(getMaxMinutes(model)));

		if (!now.after(deadline))
			return null;

		return "O prazo para cancelar esta " + getName(model) + " terminou em "
				+ new SimpleDateFormat("dd/MM/yyyy HH:mm").format(deadline) + " (" + getDeadlineText(model)
				+ " da autorização). Fora do prazo, a multa é de 33% do tributo de referência e, se a mercadoria"
				+ " já saiu, de 66% (LC 214/2025, art. 341-G, XVII). " + ALTERNATIVE;
	}

	private static boolean isNFCe(String model) {
		return NFeContingency.MODEL_NFCE.equals(model);
	}

	private static String getName(String model) {
		return isNFCe(model) ? "NFC-e" : "NF-e";
	}

	private static int getMaxMinutes(String model) {
		return isNFCe(model) ? NFCE_MAX_MINUTES : NFE_MAX_MINUTES;
	}

	private static String getDeadlineText(String model) {
		int minutes = getMaxMinutes(model);
		return minutes < 60 ? minutes + " minutos" : minutes / 60 + " horas";
	}
}
