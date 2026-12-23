package org.idempierelbr.sped.icmsipi.bean;

import org.idempierelbr.sped.annotation.XMLFieldProperties;
import org.idempierelbr.sped.icmsipi.util.RegSped;

/**
 * REGISTRO B001: ABERTURA DO BLOCO B
 * <p>
 * O bloco B (apuração do ISS) só tem dados no Distrito Federal, mas a abertura e o
 * encerramento são obrigatórios em todas as UFs.
 */
public class RB001 extends RegSped
{
	@XMLFieldProperties(minSize = 1, maxSize = 1, id = "IND_DAD")
	private String IND_DAD;

	public String getIND_DAD()
	{
		return IND_DAD;
	}

	public void setIND_DAD(String iND_DAD)
	{
		IND_DAD = iND_DAD;
	}
}	//	RB001
