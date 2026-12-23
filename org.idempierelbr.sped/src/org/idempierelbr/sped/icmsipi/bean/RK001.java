package org.idempierelbr.sped.icmsipi.bean;

import org.idempierelbr.sped.annotation.XMLFieldProperties;
import org.idempierelbr.sped.icmsipi.util.RegSped;

/**
 * REGISTRO K001: ABERTURA DO BLOCO K (CONTROLE DA PRODUÇÃO E DO ESTOQUE)
 */
public class RK001 extends RegSped
{
	@XMLFieldProperties(minSize = 1, maxSize = 1, id = "IND_MOV")
	private String IND_MOV;

	public String getIND_MOV()
	{
		return IND_MOV;
	}

	public void setIND_MOV(String iND_MOV)
	{
		IND_MOV = iND_MOV;
	}
}	//	RK001
