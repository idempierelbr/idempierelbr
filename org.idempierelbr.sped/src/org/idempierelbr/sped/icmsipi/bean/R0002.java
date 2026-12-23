package org.idempierelbr.sped.icmsipi.bean;

import org.idempierelbr.sped.annotation.XMLFieldProperties;
import org.idempierelbr.sped.icmsipi.util.RegSped;

/**
 * REGISTRO 0002: CLASSIFICAÇÃO DO ESTABELECIMENTO INDUSTRIAL OU EQUIPARADO A INDUSTRIAL
 * <p>
 * Obrigatório quando o IND_ATIV do registro 0000 é igual a 0.
 */
public class R0002 extends RegSped
{
	@XMLFieldProperties(minSize = 2, maxSize = 2, id = "CLAS_ESTAB_IND")
	private String CLAS_ESTAB_IND;

	public String getCLAS_ESTAB_IND()
	{
		return CLAS_ESTAB_IND;
	}

	public void setCLAS_ESTAB_IND(String cLAS_ESTAB_IND)
	{
		CLAS_ESTAB_IND = cLAS_ESTAB_IND;
	}
}	//	R0002
