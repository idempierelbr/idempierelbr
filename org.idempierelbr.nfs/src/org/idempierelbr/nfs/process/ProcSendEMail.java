package org.idempierelbr.nfs.process;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MClient;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.EMail;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.MLBRNFSConfig;
import org.idempierelbr.nfs.factory.INFSe;
import org.idempierelbr.nfs.util.NFSUtils;

/**
 * Process to print DANFE of NFS
 *
 * @author pablo 21/06/2016 pblobp@gmail.com
 */
public class ProcSendEMail extends SvrProcess {

	/**
	 * Prepare - e.g., get Parameters.
	 */
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	} // prepare

	/**
	 * Do it
	 *
	 * @return info
	 * @throws Exception
	 */
	protected String doIt() throws Exception {

		if (getRecord_ID() < 1)
			throw new AdempiereException("Lote inválido");

		// send rps
		process(getCtx(), getRecord_ID(), get_TrxName());

		return "DANFSe enviado por e-mail.";
	} // doIt

	/**
	 * Send Sync NFS
	 * 
	 * @param ctx
	 * @param LBR_NFSLot_ID
	 * @param trxName
	 * @throws Exception
	 */
	public static void process(Properties ctx, int LBR_NFS_ID, String trxName)
			throws Exception {
		process(ctx, LBR_NFS_ID, trxName, ProcSendEMail::sendEmail);
	}

	/**
	 * Envia o DANFSe anexado ao contato selecionado na NFS-e.
	 * A sobrecarga permite testar o fluxo sem abrir conexão SMTP.
	 */
	public static void process(Properties ctx, int LBR_NFS_ID, String trxName, EmailSender emailSender)
			throws Exception {

		// lot
		MLBRNFS nfs = new MLBRNFS(ctx, LBR_NFS_ID, trxName);

		//
		if (!nfs.getDocStatus().equals(MLBRNFS.DOCSTATUS_Completed))
			throw new AdempiereException("NFS-e inválida!");

		if (!nfs.hasImmutableStatus())
			throw new AdempiereException("Estado da NFS-e é inválido!");

		//
		String nfsModel = nfs.getNFSConfig().getLBR_NFSModel();
		if (nfsModel == null || nfsModel.trim().isEmpty())
			throw new AdempiereException("Modelo de NFS-e não configurado.");

		// get instance
		INFSe nfsInstance = NFSUtils.getNFSeInstance(nfsModel);
		if (nfsInstance == null) {
			throw new AdempiereException(
					"Plugin não encontrado para para o modelo de NFS-e "
							+ nfsModel);
		}

		// process 
		nfsInstance.printDANFE(nfs);
		sendDANFEEmail(nfs, emailSender);
	}

	/**
	 * Transportador de e-mail do processo. Em testes, recebe a mensagem e o PDF
	 * sem transmitir a mensagem por SMTP.
	 */
	@FunctionalInterface
	public interface EmailSender {
		boolean send(Properties ctx, int clientId, int recipientUserId, String subject, String message,
				String fileName, byte[] attachment) throws Exception;
	}

	public static void sendDANFEEmail(MLBRNFS nfs, EmailSender emailSender) throws Exception {
		PdfAttachment danfe = findDanfe(nfs);
		sendDANFEEmail(nfs.getCtx(), nfs.getAD_Client_ID(), nfs.getAD_User_ID(), nfs.getDocumentNo(), danfe.name,
				danfe.data, emailSender);
	}

	public static void sendDANFEEmail(Properties ctx, int clientId, int userId, String documentNo, String fileName,
			byte[] attachment, EmailSender emailSender) throws Exception {
		if (userId < 1)
			throw new AdempiereException("Selecione o contato da NFS-e antes de enviar o DANFSe por e-mail.");

		String subject = "DANFSe da NFS-e " + documentNo;
		String message = "Segue em anexo o DANFSe da NFS-e.";
		if (!emailSender.send(ctx, clientId, userId, subject, message, fileName, attachment))
			throw new AdempiereException("Falha ao enviar o DANFSe. Verifique a configuração de e-mail do cliente.");
	}

	private static PdfAttachment findDanfe(MLBRNFS nfs) throws Exception {
		MLBRNFSConfig config = nfs.getNFSConfig();
		boolean nacional = config != null && MLBRNFSConfig.NFS_MODEL_NACIONAL.equals(config.getLBR_NFSModel());
		String esperado = "DANFSe-" + nfs.getLBR_NFSeID() + ".pdf";
		MAttachment attachment = nfs.getAttachment();
		if (attachment != null) {
			for (int i = attachment.getEntryCount() - 1; i >= 0; i--) {
				MAttachmentEntry entry = attachment.getEntry(i);
				String name = entry.getName();
				String upperName = name == null ? "" : name.toUpperCase(Locale.ROOT);
				boolean nomeValido = nacional ? esperado.equals(name) : upperName.endsWith(".PDF")
						&& (upperName.startsWith("DANFE") || upperName.startsWith("DANFSE"));
				if (!nomeValido)
					continue;
				try (InputStream input = entry.getInputStream(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
					byte[] buffer = new byte[4096];
					int read;
					while ((read = input.read(buffer)) != -1)
						output.write(buffer, 0, read);
					byte[] pdf = output.toByteArray();
					if (pdf.length > 5 && pdf[0] == '%' && pdf[1] == 'P' && pdf[2] == 'D'
							&& pdf[3] == 'F' && pdf[4] == '-')
						return new PdfAttachment(name, pdf);
				}
			}
		}
		throw new AdempiereException("O DANFSe não foi gerado ou não está anexado à NFS-e.");
	}

	private static boolean sendEmail(Properties ctx, int clientId, int recipientUserId, String subject, String message,
			String fileName, byte[] attachment) throws Exception {
		MUser user = MUser.get(ctx, recipientUserId);
		if (user == null)
			throw new AdempiereException("O contato selecionado na NFS-e não foi encontrado.");
		String recipient = user.getEMail();
		if (recipient == null || recipient.trim().isEmpty())
			throw new AdempiereException("O contato selecionado na NFS-e não possui e-mail cadastrado.");
		MClient client = MClient.get(ctx, clientId);
		EMail email = client.createEMail(recipient, subject, message);
		if (email == null)
			return false;
		email.addAttachment(attachment, "application/pdf", fileName);
		return EMail.SENT_OK.equals(email.send());
	}

	private static final class PdfAttachment {
		private final String name;
		private final byte[] data;

		private PdfAttachment(String name, byte[] data) {
			this.name = name;
			this.data = data;
		}
	}

} // CNABGenerate
