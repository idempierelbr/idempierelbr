package org.idempierelbr.nfs.nacional.factory;

import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.factory.INFSeFactory;
import org.idempierelbr.nfs.nacional.NFSeNacional;

/**
 * Fábrica responsável por devolver a implementação de {@link INFSe} para o
 * padrão nacional de NFS-e (Sistema Nacional NFS-e / ADN), administrado pelo
 * governo federal (Receita Federal / Comitê Gestor da NFS-e - CGNFS).
 *
 * É descoberta pelo NFSUtils.getNFSeInstance(String) via OSGi Service
 * Locator (org.idempierelbr.nfs.util.NFSUtils), que itera todas as
 * INFSeFactory registradas até encontrar uma que reconheça o valor de
 * LBR_NFSConfig.LBR_NFSModel configurado no C_DocType.
 */
public class NFSeNacionalFactory implements INFSeFactory {

	/** Código da NFS-e Padrão Nacional na referência {@code LBR_NFSModel}. */
	public static final String NFS_MODEL_NACIONAL = MLBRNFSConfig.NFS_MODEL_NACIONAL;

	@Override
	public INFSe newNFSeInstance(String nfsModel) {

		if (nfsModel == null)
			return null;

		if (NFS_MODEL_NACIONAL.equals(nfsModel))
			return new NFSeNacional();

		// Não é o nosso modelo - devolve null para o NFSUtils continuar
		// procurando entre as demais INFSeFactory registradas
		return null;
	}

}
