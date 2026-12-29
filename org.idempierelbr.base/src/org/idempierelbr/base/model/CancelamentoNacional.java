package org.idempierelbr.base.model;

import org.adempiere.exceptions.AdempiereException;

/** Motivo do evento e101101 conforme TSCodJustCanc, TSMotivo e TSString de tiposSimples_v1.01.xsd. */
public record CancelamentoNacional(String codigo, String justificativa) {

	public CancelamentoNacional {
		if (!X_LBR_NFS.LBR_NFSECANCELMOTIVO_ErroNaEmissão.equals(codigo)
				&& !X_LBR_NFS.LBR_NFSECANCELMOTIVO_ServiçoNãoPrestado.equals(codigo)
				&& !X_LBR_NFS.LBR_NFSECANCELMOTIVO_Outros.equals(codigo))
			throw new AdempiereException("Selecione o motivo do cancelamento nacional (1, 2 ou 9).");

		justificativa = justificativa == null ? "" : justificativa.trim();
		if (justificativa.length() < 15 || justificativa.length() > 255)
			throw new AdempiereException("Informe uma justificativa de cancelamento com 15 a 255 caracteres.");
		if (!justificativa.matches("[ -ÿ]+"))
			throw new AdempiereException("Remova quebras de linha e caracteres incompatíveis da justificativa de cancelamento.");
	}
}
