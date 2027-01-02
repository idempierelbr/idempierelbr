package org.idempierelbr.nfe.devolucao;

import org.idempierelbr.base.model.MLBRDocLineIPI;

/**
 * CST do IPI da devolução. Ela repete a da nota de origem, mas a tabela separa entrada (00 a 49) e
 * saída (50 a 99), e a devolução de venda é uma entrada na empresa.
 */
public final class SituacaoIPIDevolucao {

	private static final String[][] ENTRADA_SAIDA = {
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_00_EntradaComRecuperacaoDeCredito, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_50_SaidaTributada },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_01_EntradaTributadaComAliquotaZero, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_51_SaidaTributadaComAliquotaZero },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_02_EntradaIsenta, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_52_SaidaIsenta },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_03_EntradaNao_Tributada, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_53_SaidaNao_Tributada },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_04_EntradaImune, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_54_SaidaImune },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_05_EntradaComSuspensao, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_55_SaidaComSuspensao },
			{ MLBRDocLineIPI.LBR_IPI_TAXSTATUS_49_OutrasEntradas, MLBRDocLineIPI.LBR_IPI_TAXSTATUS_99_OutrasSaidas } };

	private SituacaoIPIDevolucao() {
	}

	/**
	 * @param CST     CST do IPI na nota de origem
	 * @param entrada true se a nota de devolução é de entrada (devolução de venda)
	 * @return CST do mesmo tratamento no sentido da nota de devolução
	 */
	public static String getSituacao(String CST, boolean entrada) {
		for (String[] par : ENTRADA_SAIDA)
			if (par[0].equals(CST) || par[1].equals(CST))
				return entrada ? par[0] : par[1];

		return CST;
	}
}
