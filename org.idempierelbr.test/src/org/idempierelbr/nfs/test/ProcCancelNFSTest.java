package org.idempierelbr.nfs.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;
import org.adempiere.util.IProcessUI;
import org.compiere.model.MSysConfig;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.process.ProcCancelNFS;
import org.idempierelbr.nfs.util.NFSUtils;
import org.idempierelbr.nfs.util.NFSeCancellation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Trava do cancelamento de NFS-e (SysConfig LBR_NFSE_CANCEL). Sem banco, sem rede: nada é
 * enviado à prefeitura.
 */
class ProcCancelNFSTest {

	private static final String MODELO_MUNICIPAL = "teste";

	private final INFSe emissor = mock(INFSe.class);

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "N", "", " ", "P", "S", "true" })
	void soYPermite(String valor) {
		assertThat(NFSeCancellation.getError(valor)).contains("bloqueado", NFSeCancellation.SYSCONFIG);
	}

	@Test
	void bloqueadoNaoChegaAoEmissor() throws Exception {
		comPolitica(NFSeCancellation.BLOCKED, () -> {
			// Usado por processos e plugins, sem passar pela tela
			assertThatThrownBy(() -> ProcCancelNFS.process(new Properties(), 1, "1", null))
					.isInstanceOf(AdempiereException.class).hasMessageContaining(NFSeCancellation.SYSCONFIG);

			IProcessUI ui = ui(true);
			assertThatThrownBy(() -> processo(ui).doIt())
					.isInstanceOf(AdempiereException.class).hasMessageContaining(NFSeCancellation.SYSCONFIG);
			verify(ui, never()).ask(anyString(), any());
		});
		verify(emissor, never()).cancelNFSe(any());
	}

	@Test
	void permitidoSoEnviaComConfirmacao() throws Exception {
		comPolitica(NFSeCancellation.ALLOWED, () -> {
			IProcessUI naoConfirmou = ui(false);
			assertThat(processo(naoConfirmou).doIt()).contains("não cancelada");
			verify(naoConfirmou).ask(eq(NFSeCancellation.CONFIRMATION), any());
			verify(emissor, never()).cancelNFSe(any());

			assertThat(processo(ui(true)).doIt()).contains("sucesso");
			verify(emissor).cancelNFSe(any());
		});
	}

	@Test
	void permitidoForaDaTelaNaoPergunta() throws Exception {
		comPolitica(NFSeCancellation.ALLOWED, () -> assertThat(processo(null).doIt()).contains("sucesso"));
		verify(emissor).cancelNFSe(any());
	}

	private interface Acao {
		void executar() throws Exception;
	}

	private void comPolitica(String valor, Acao acao) throws Exception {
		var config = mock(MLBRNFSConfig.class);
		when(config.getLBR_NFSModel()).thenReturn(MODELO_MUNICIPAL);
		try (var sysConfig = mockStatic(MSysConfig.class);
				var servicos = mockStatic(NFSUtils.class);
				var notas = mockConstruction(MLBRNFS.class, (nota, contexto) -> {
					when(nota.getDocStatus()).thenReturn(MLBRNFS.DOCSTATUS_Completed);
					when(nota.hasImmutableStatus()).thenReturn(true);
					when(nota.getNFSConfig()).thenReturn(config);
				})) {
			sysConfig.when(() -> MSysConfig.getValue(eq(NFSeCancellation.SYSCONFIG), anyString(), anyInt(), anyInt()))
					.thenReturn(valor);
			servicos.when(() -> NFSUtils.getNFSeInstance(MODELO_MUNICIPAL)).thenReturn(emissor);
			acao.executar();
		}
	}

	private static IProcessUI ui(boolean resposta) {
		var ui = mock(IProcessUI.class);
		doAnswer(chamada -> {
			Callback<Boolean> callback = chamada.getArgument(1);
			callback.onCallback(resposta);
			return null;
		}).when(ui).ask(anyString(), any());
		return ui;
	}

	private static Processo processo(IProcessUI ui) {
		var processo = new Processo();
		processo.setProcessUI(ui);
		return processo;
	}

	private static class Processo extends ProcCancelNFS {
		@Override
		protected int getRecord_ID() {
			return 1;
		}

		@Override
		public String doIt() throws Exception {
			return super.doIt();
		}
	}
}
