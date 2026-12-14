package org.idempierelbr.nfs.nacional.factory;

import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.factory.INFSeFactory;
import org.idempierelbr.nfs.nacional.NFSeNacional;

/**
 * Fabrica responsavel por devolver a implementacao de {@link INFSe} para o
 * padrao nacional de NFS-e (Sistema Nacional NFS-e / ADN), administrado pelo
 * governo federal (Receita Federal / Comite Gestor da NFS-e - CGNFS).
 *
 * E' descoberta pelo NFSUtils.getNFSeInstance(String) via OSGi Service
 * Locator (org.idempierelbr.nfs.util.NFSUtils), que itera todas as
 * INFSeFactory registradas ate encontrar uma que reconheca o valor de
 * LBR_NFSConfig.LBR_NFSModel configurado no C_DocType.
 *
 * O valor de LBR_NFSModel vem da lista de referencia LBR_NFSModel
 * (AD_Reference_ID = 800034), a mesma usada pelos demais modelos de NFS-e:
 * 01 ABRASF 1.0, 02 ABRASF 2.0, 03 NFS-e Paulistana e 04 NFS-e Padrao
 * Nacional (este plugin). O valor "04" precisa existir na lista (AD_Ref_List)
 * para aparecer como opcao em LBR_NFSConfig no iDempiere.
 */
public class NFSeNacionalFactory implements INFSeFactory {

	/** Valor da lista LBR_NFSModel (800034) que identifica o padrao nacional (ADN): 04 NFS-e Padrao Nacional */
	public static final String NFS_MODEL_NACIONAL = "04";

	@Override
	public INFSe newNFSeInstance(String nfsModel) {

		if (nfsModel == null)
			return null;

		if (NFS_MODEL_NACIONAL.equals(nfsModel))
			return new NFSeNacional();

		// Nao e' o nosso modelo - devolve null para o NFSUtils continuar
		// procurando entre as demais INFSeFactory registradas
		return null;
	}

}
