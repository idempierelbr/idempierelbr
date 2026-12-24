package org.idempierelbr.nfs.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.process.ProcSendEMail;
import org.junit.jupiter.api.Test;

/** Testa o envio do PDF sem usar SMTP nem banco de dados. */
class ProcSendEMailTest {

	@Test
	void encaminhaDanfeAnexadoAoContatoDaNfs() throws Exception {
		byte[] pdf = "%PDF-1.4 DANFSe sintético".getBytes(StandardCharsets.US_ASCII);
		Properties ctx = new Properties();

		ProcSendEMail.sendDANFEEmail(ctx, 11, 22, "NFS-TESTE", "DANFSe-CHAVE-TESTE.pdf", pdf,
				(sendCtx, clientId, recipientUserId, subject, message, fileName, attachment) -> {
			assertThat(sendCtx).isSameAs(ctx);
			assertThat(clientId).isEqualTo(11);
			assertThat(recipientUserId).isEqualTo(22);
			assertThat(subject).isEqualTo("DANFSe da NFS-e NFS-TESTE");
			assertThat(message).contains("DANFSe");
			assertThat(fileName).isEqualTo("DANFSe-CHAVE-TESTE.pdf");
			assertThat(attachment).isEqualTo(pdf);
			return true;
		});
	}

	@Test
	void rejeitaOutraChaveEConteudoQueNaoSejaPdf() throws Exception {
		var nota = mock(MLBRNFS.class);
		var config = mock(MLBRNFSConfig.class);
		var anexos = mock(MAttachment.class);
		var outro = mock(MAttachmentEntry.class);
		var invalido = mock(MAttachmentEntry.class);
		when(nota.getNFSConfig()).thenReturn(config);
		when(config.getLBR_NFSModel()).thenReturn(MLBRNFSConfig.NFS_MODEL_NACIONAL);
		when(nota.getLBR_NFSeID()).thenReturn("2".repeat(50));
		when(nota.getAttachment()).thenReturn(anexos);
		when(anexos.getEntryCount()).thenReturn(2);
		when(anexos.getEntry(1)).thenReturn(outro);
		when(anexos.getEntry(0)).thenReturn(invalido);
		when(outro.getName()).thenReturn("DANFSe-" + "3".repeat(50) + ".pdf");
		when(invalido.getName()).thenReturn("DANFSe-" + "2".repeat(50) + ".pdf");
		when(invalido.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[10]));
		assertThatThrownBy(() -> ProcSendEMail.sendDANFEEmail(nota, null))
				.isInstanceOf(AdempiereException.class).hasMessageContaining("não foi gerado");
	}

	@Test
	void exigeContatoSelecionado() {
		assertThatThrownBy(() -> ProcSendEMail.sendDANFEEmail(new Properties(), 11, 0, "NFS-TESTE",
				"DANFSe-CHAVE-TESTE.pdf", new byte[0], (ctx, clientId, recipientUserId, subject, message, fileName,
						attachment) -> true))
				.isInstanceOf(AdempiereException.class)
				.hasMessageContaining("Selecione o contato");
	}
}
