package org.idempierelbr.nfs.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.adempiere.util.Callback;
import org.adempiere.util.IProcessUI;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.process.ProcPrintDANFE;
import org.idempierelbr.nfs.util.NFSUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProcPrintDANFETest {

	@ParameterizedTest
	@CsvSource({"false,false,true", "true,true,true", "true,false,false"})
	void recuperaSemChaveOuRespeitaEscolhaAntesDeImprimir(boolean comChave, boolean resposta,
			boolean consultar) throws Exception {
		var ui = mock(IProcessUI.class);
		doAnswer(chamada -> {
			Callback<Boolean> callback = chamada.getArgument(1);
			callback.onCallback(resposta);
			return null;
		}).when(ui).ask(anyString(), any());
		var config = mock(MLBRNFSConfig.class);
		when(config.getLBR_NFSModel()).thenReturn(MLBRNFSConfig.NFS_MODEL_NACIONAL);
		var emissor = mock(INFSe.class);
		try (var servicos = mockStatic(NFSUtils.class);
				var notas = mockConstruction(MLBRNFS.class, (nota, contexto) -> {
					when(nota.getNFSConfig()).thenReturn(config);
					when(nota.hasImmutableStatus()).thenReturn(comChave);
					when(nota.isLBR_IsDocIssuedByOrg()).thenReturn(true);
					when(nota.getDocStatus()).thenReturn(MLBRNFS.DOCSTATUS_Completed);
				})) {
			servicos.when(() -> NFSUtils.getNFSeInstance(MLBRNFSConfig.NFS_MODEL_NACIONAL)).thenReturn(emissor);
			var processo = new ProcPrintDANFE() {
				@Override
				protected int getRecord_ID() {
					return 1;
				}

				@Override
				public String doIt() throws Exception {
					return super.doIt();
				}
			};
			processo.setProcessUI(ui);
			assertThat(processo.doIt().contains("consultada")).isEqualTo(consultar);
			var nota = notas.constructed().get(0);
			var ordem = inOrder(emissor);
			if (consultar)
				ordem.verify(emissor).queryNFSeByRPS(nota);
			ordem.verify(emissor).printDANFE(nota);
			verifyNoMoreInteractions(emissor);
		}
	}
}
