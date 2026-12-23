package org.idempierelbr.nfe.pucomex;

import java.util.Map;

/**
 * Envio de uma requisição HTTP ao Portal Único. Separado do {@link PUCOMEXClient} para que as
 * regras de sessão sejam testadas sem rede.
 *
 * @author Alan Lescano
 */
public interface PUCOMEXTransport {

	/**
	 * @param method GET ou POST (sem corpo)
	 * @throws org.adempiere.exceptions.AdempiereException se não houver resposta
	 */
	PUCOMEXResponse send(String method, String url, Map<String, String> headers);
}
