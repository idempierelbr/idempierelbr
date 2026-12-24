package org.idempierelbr.nfs.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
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
	void exigeContatoSelecionado() {
		assertThatThrownBy(() -> ProcSendEMail.sendDANFEEmail(new Properties(), 11, 0, "NFS-TESTE",
				"DANFSe-CHAVE-TESTE.pdf", new byte[0], (ctx, clientId, recipientUserId, subject, message, fileName,
						attachment) -> true))
				.isInstanceOf(AdempiereException.class)
				.hasMessageContaining("Selecione o contato");
	}
}
