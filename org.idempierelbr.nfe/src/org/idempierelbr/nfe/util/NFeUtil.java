/******************************************************************************
 * Product: ADempiereLBR - ADempiere Localization Brazil                      *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.idempierelbr.nfe.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.adempiere.exceptions.AdempiereException;
import org.apache.commons.io.IOUtils;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MClientInfo;
import org.compiere.model.MDocType;
import org.compiere.model.MImage;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProcess;
import org.compiere.model.MTaxProvider;
import org.compiere.model.X_C_TaxProviderCfg;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.idempierelbr.base.model.MLBRCSC;
import org.idempierelbr.base.model.MLBRNFeContingency;
import org.idempierelbr.base.model.MLBRNFeWebService;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalEvent;
import org.idempierelbr.base.model.MLBRNotaFiscalEventLine;
import org.idempierelbr.base.util.NFeContingency;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.base.NFeXMLGenerator;
import org.idempierelbr.nfe.beans.DetEventoEPEC;
import org.idempierelbr.nfe.beans.InfRespTec;
import org.idempierelbr.nfe.model.NFTaxProvider;
import org.idempierelbr.tax.provider.TaxProviderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRXmlDataSource;
import net.sf.jasperreports.engine.util.JRLoader;

/**
 * 	Utilitários para gerar a NFe.
 *
 * @author Ricardo Santana
 * @contributor Pablo, pablo@roundit.com.br, 27/09/2015
 */
public class NFeUtil {
	private MLBRNotaFiscal p_NF;
	
	public NFeUtil(MLBRNotaFiscal nf) {
		if (nf == null)
			throw new AdempiereException("MLBRNotaFiscal não pode ser null");
		
		this.p_NF = nf;
	}
	
	/**
	 * Get an object JasperPrint with jasper report and parameters (subreports
	 * and logo) used for generating DANFE PDF
	 * 
	 * @return JasperPrint
	 */
	public JasperPrint getJasperPrint() {
		// FS-DA, EPEC e NFC-e off-line: o DANFE é impresso antes da autorização (MOC 7.0, Anexo II)
		boolean isContingency = !p_NF.isStatusAutorizado() && !p_NF.isStatusCancelado()
				&& isPrintableInContingency(p_NF);
		if (!p_NF.isStatusAutorizado() && !p_NF.isStatusCancelado() && !isContingency)
			return null;

		//
		boolean isNFCe = p_NF.getLBR_NFeModel().equals(MLBRNotaFiscal.MODEL_NFCE);

		// Get distribution xml for NF and Events
		InputStream xmlInputStream = null;
		MAttachment attachNFe = p_NF.createAttachment();
		String events = "";
		String nfeXml = null;
		String epecXml = null;

		for (int i = 0; i < attachNFe.getEntryCount(); i++) {
			MAttachmentEntry entry = attachNFe.getEntry(i);
			if (isContingency && entry.getData() != null) {
				if (entry.getName().equals(p_NF.getLBR_NFeID() + MLBRNotaFiscal.INDIVIDUAL_FILE_EXT))
					nfeXml = new String(entry.getData(), StandardCharsets.UTF_8);
				else if (entry.getName().equals(p_NF.getLBR_NFeID() + "_" + DetEventoEPEC.TP_EVENTO
						+ MLBRNotaFiscalEvent.DISTRIBUICAO_FILE_EXT))
					epecXml = new String(entry.getData(), StandardCharsets.UTF_8);
			}

			if (entry.getName().endsWith(MLBRNotaFiscal.DISTRIBUICAO_FILE_EXT) || entry.getName().endsWith(MLBRNotaFiscal.DISTRIBUICAO_OLD_FILE_EXT)
					|| entry.getName().startsWith(MLBRNotaFiscal.IMPORTED_FILE_PREFIX)) 
				xmlInputStream = entry.getInputStream();
			

			if (entry.getName().endsWith(MLBRNotaFiscalEvent.DISTRIBUICAO_FILE_EXT)
					|| entry.getName().endsWith("-procEventoNFe.xml")) // Preserved for backward compatibility
				try {
					events += IOUtils.toString(entry.getInputStream());
				} catch (IOException e) {
					log.log(Level.SEVERE, "Não foi possível ler o XML do evento: " + entry.getName(), e);
				}
		}

		Map<String, Object> extraParameters = new HashMap<String, Object>();

		if (isContingency) {
			// O XML ainda não tem protocolo: o DANFE lê a NF-e assinada dentro de um nfeProc
			if (nfeXml == null)
				return null;

			xmlInputStream = new ByteArrayInputStream(
					NFeContingencyDanfe.wrapInNfeProc(nfeXml).getBytes(StandardCharsets.UTF_8));

			if (!isNFCe) {
				try {
					extraParameters.put("TextoContingencia", NFeContingencyDanfe.getNotice(nfeXml));

					if (NFeContingency.TPEMIS_FSDA.equals(p_NF.getLBR_NFeTpEmis()))
						extraParameters.put("DadosNFe", NFeContingencyDanfe.getDadosNFe(nfeXml));
				} catch (Exception e) {
					log.log(Level.SEVERE, "Não foi possível montar o DANFE em contingência.", e);
					throw new AdempiereException("Não foi possível montar o DANFE em contingência: " + e.getMessage(), e);
				}

				if (NFeContingency.TPEMIS_EPEC.equals(p_NF.getLBR_NFeTpEmis())) {
					String protocol = NFeContingencyDanfe.getEPECProtocol(epecXml);
					if (protocol == null) {
						MLBRNotaFiscalEventLine epec = MLBRNFeContingency.getRegisteredEPEC(p_NF);
						protocol = epec == null ? null : epec.getLBR_LotSendingProt();
					}
					extraParameters.put("ProtocoloEPEC", protocol);
				}
			}
		}

		if (xmlInputStream == null)
			return null;

		// Add org logo to parameters
		int logoID = 0;
		if (p_NF.isLBR_IsDocIssuedByOrg()) {
			MOrgInfo oi = MOrgInfo.get(p_NF.getCtx(), p_NF.getAD_Org_ID(), p_NF.get_TrxName());
			logoID = oi.getLogo_ID();
		} else {
			logoID = p_NF.getC_BPartner().getLogo_ID();
		}

		// generate NFCe QRCode inputstream
		if (isNFCe) {

			try {

				// check url
				if (p_NF.getLBR_NFCeQRCodeURL() == null || p_NF.getLBR_NFCeQRCodeURL().isEmpty())
					throw new AdempiereException("URL/QRCode da NFC-e é inválido!");
				
				// ws
				MLBRNFeWebService queryWS = MLBRNFeWebService.get(MLBRNFeWebService.SERVICE_NFCE_CONSULTA,
						MDocType.get(p_NF.getCtx(), p_NF.getC_DocType_ID()).get_ValueAsString("LBR_NFeEnv"),
						NFeUtil.VERSAO_QR_CODE, p_NF.getC_Region_ID(), p_NF.getLBR_NFeModel());
				if (queryWS == null)
					throw new AdempiereException("Link de Consulta da NFC-e é inválido!");
				
				//
				extraParameters.put("qrcode", createQRCodeImage(p_NF.getLBR_NFCeQRCodeURL()));
				extraParameters.put("urlconsulta", queryWS.getURL());
				

			} catch (Exception e) {

				log.log(Level.SEVERE, "Não foi possível gerar o DANFE da NFC-e.", e);
				throw new AdempiereException("Não foi possível gerar o QRCode da NFC-e.", e);
			}
		}

		return createDanfe(p_NF.getCtx(), xmlInputStream, events, logoID, isNFCe,
				extraParameters, p_NF.get_TrxName());
	}

	/**
	 * NF-e cujo DANFE vale antes da autorização: FS-DA, NFC-e off-line e EPEC já
	 * registrado no Ambiente Nacional. Nota denegada ou ainda sem XML não imprime.
	 */
	private static boolean isPrintableInContingency(MLBRNotaFiscal nf) {
		if (!NFeContingency.isPrintedBeforeAuthorization(nf.getLBR_NFeTpEmis())
				|| nf.getLBR_NFeID() == null || nf.getLBR_NFeID().trim().isEmpty()
				|| nf.isStatusDenegado())
			return false;

		if (NFeContingency.TPEMIS_EPEC.equals(nf.getLBR_NFeTpEmis()))
			return MLBRNFeContingency.hasRegisteredEPEC(nf);

		return true;
	}

	/**
	 * Imagem do QR Code da NFC-e, no formato que o relatório espera.
	 *
	 * @param qrCodeText o texto do QR Code — na NFC-e é a URL inteira, com o
	 *        hash, do jeito que ela vai no XML autorizado ({@code infNFeSupl})
	 * @return o PNG pronto para o jasper
	 */
	public static InputStream createQRCodeImage(String qrCodeText) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		MatrixToImageWriter.writeToStream(
				new QRCodeWriter().encode(qrCodeText, BarcodeFormat.QR_CODE, 300, 300), "PNG", out);

		return new ByteArrayInputStream(out.toByteArray());
	}

	/**
	 * Monta a DANFE a partir do XML de distribuição.
	 *
	 * <p>A impressão sempre foi feita sobre o XML — a {@code LBR_NotaFiscal}
	 * entra só para achar o anexo, o logotipo e os eventos. Separando as duas
	 * coisas, um XML de terceiro guardado na {@code LBR_NFeXML} imprime pelo
	 * mesmo caminho, com o mesmo leiaute, sem precisar virar nota.
	 *
	 * @param ctx contexto
	 * @param xmlInputStream XML de distribuição ({@code nfeProc})
	 * @param events XMLs de evento concatenados, ou vazio
	 * @param logoID {@code AD_Image_ID} do logotipo, ou 0
	 * @param isNFCe true para o leiaute da NFC-e
	 * @param extraParameters parâmetros adicionais do jasper ({@code qrcode} e
	 *        {@code urlconsulta}, na NFC-e), ou nulo
	 * @param trxName transação
	 * @return a impressão pronta, ou nulo se não há XML ou processo da DANFE
	 */
	public static JasperPrint createDanfe(Properties ctx, InputStream xmlInputStream, String events,
			int logoID, boolean isNFCe, Map<String, Object> extraParameters, String trxName) {

		if (xmlInputStream == null)
			return null;

		// Check process
		if (MLBRNotaFiscal.GENERATE_DANFE_PROCESS_ID == null) {
			MLBRNotaFiscal.GENERATE_DANFE_PROCESS_ID = MLBRNotaFiscal.getGenerateDanfeProcessID(trxName);
		}

		if (MLBRNotaFiscal.GENERATE_DANFE_PROCESS_ID == null || MLBRNotaFiscal.GENERATE_DANFE_PROCESS_ID <= 0)
			return null;

		// jasper NF-e / NFC-e
		String JASPER_FILENAME = isNFCe ? "DanfeNFCe.jasper" : "DanfeMainPortraitA4.jasper";

		// get jasper file(s) and parameters
		Map<String, Object> jasperParameters = new HashMap<String, Object>();

		if (extraParameters != null)
			jasperParameters.putAll(extraParameters);

		// Try to get jasper from process attachment first
		InputStream mainJasperInputStream = null;
		MProcess process = new MProcess(ctx, MLBRNotaFiscal.GENERATE_DANFE_PROCESS_ID, trxName);
		MAttachment attachProcess = process.createAttachment();

		for (int i = attachProcess.getEntryCount() - 1; i >= 0; i--) {
			if (attachProcess.getEntry(i).getName().equals(JASPER_FILENAME))
				mainJasperInputStream = attachProcess.getEntry(i).getInputStream();
		}

		// If attachment not found, get from resources
		if (mainJasperInputStream == null) {
			mainJasperInputStream = NFeUtil.class.getClassLoader()
					.getResourceAsStream("org/idempierelbr/nfe/report/" + JASPER_FILENAME);
		}

		jasperParameters.put("REPORT_LOCALE", new Locale("pt", "BR"));

		// only for nfe
		if (!isNFCe)
			jasperParameters.put("DanfeMainPortraitA4", mainJasperInputStream);

		// check DANFE
		if (mainJasperInputStream == null)
			throw new AdempiereException("Arquivo da DANFE não foi encontrado!");

		if (logoID > 0) {
			MImage mImage = MImage.get(ctx, logoID);
			if (mImage != null && mImage.getBinaryData() != null) {
				InputStream is = new ByteArrayInputStream(mImage.getBinaryData());
				jasperParameters.put("logotipo", is);
			}
		}

		// events of nfe
		if (!isNFCe && events != null && !events.equals("")) {
			jasperParameters.put("Eventos_Datasource",
					IOUtils.toInputStream("<LBREventList>" + events + "</LBREventList>"));
		}

		// Load report file and datasource
		JasperReport jasperReport = null;
		JRXmlDataSource dataSource = null;

		try {
			jasperReport = (JasperReport) JRLoader.loadObject(mainJasperInputStream);
			dataSource = new JRXmlDataSource(xmlInputStream, jasperReport.getQuery().getText());
		} catch (JRException e1) {
			log.log(Level.SEVERE, "Não foi possível carregar o arquivo da DANFE.", e1);
			throw new AdempiereException("Não foi possível carregar o arquivo da DANFE", e1);
		}

		// Generate JasperPrint
		JasperPrint jasperPrint = null;

		try {
			jasperPrint = JasperFillManager.fillReport(jasperReport, jasperParameters, dataSource);
		} catch (Exception e) {
			log.log(Level.WARNING, "Falha ao gerar impressão do DANFE", e);
			throw new AdempiereException("Falha ao gerar impressão do DANFE", e);
		}

		return jasperPrint;
	}
	
	public String generateXML() {
		String msg = null;
		
		try
		{
			if (p_NF.getC_DocType_ID() > 0)
			{
				MDocType dt = new MDocType(p_NF.getCtx(), p_NF.getC_DocType_ID(), p_NF.get_TrxName());
				String model = dt.get_ValueAsString("LBR_NFBModel");

				if (model == null)
					log.log(Level.INFO, "NF Model is null");
				else if (model.equals(MLBRNotaFiscal.MODEL_NFE) || model.equals(MLBRNotaFiscal.MODEL_NFCE))
					msg = NFeXMLGenerator.geraCorpoNFe(p_NF.getCtx(), p_NF.getLBR_NotaFiscal_ID(), p_NF.get_TrxName());
			}
		} 
		catch(Exception ex)
		{
			//	Preserva a mensagem original, sem prefixá-la com o nome da classe
			throw new AdempiereException(ex.getMessage(), ex);
		}

		return msg;
	}
	
	/**
	 * 	Calculate Tax and Total
	 * 	@return true if tax total calculated
	 */
	public boolean calculateTaxTotal()
	{
		log.fine("");
		//	Delete Taxes
		DB.executeUpdateEx("DELETE FROM LBR_NotaFiscalTax WHERE LBR_NotaFiscal_ID=" + p_NF.get_ID(), p_NF.get_TrxName());
		p_NF.m_taxes = null;
		
		MTaxProvider[] providers = p_NF.getTaxProviders();
		for (MTaxProvider provider : providers)
		{
			if (provider.getC_TaxProviderCfg_ID() > 0) {
				X_C_TaxProviderCfg cfg = new X_C_TaxProviderCfg(p_NF.getCtx(), provider.getC_TaxProviderCfg_ID(), p_NF.get_TrxName());
				
				if (cfg.getTaxProviderClass() == null || !cfg.getTaxProviderClass().equals(TaxProviderFactory.DEFAULT_TAX_PROVIDER))
					continue;
			}
			
			NFTaxProvider calculator = new NFTaxProvider();
			if (!calculator.calculateNFTaxTotal(provider, p_NF))
				return false;
		}
		return true;
	}	//	calculateTaxTotal
	
	/**	Logger				*/
	private static CLogger log = CLogger.getCLogger(NFeUtil.class);

	/** Ambiente de transmissão NF-e (tpAmb) */
	public static final String ENV_PRODUCAO    = "1";
	public static final String ENV_HOMOLOGACAO = "2";

	/** Versão				*/
	public static final String VERSAO			= "4.00";
	public static final String VERSAO_APP		= "4.00";
	public static final String VERSAO_EVENTO	= "1.00";
	public static final String VERSAO_CCE		= "1.00";
	public static final String VERSAO_CAN		= "1.00";
	public static final String VERSAO_MAN		= "1.00";
	public static final String VERSAO_EPEC		= "1.00";
	public static final String VERSAO_QR_CODE 	= "2";
	public static final String VERSAO_DISTRIBUICAO = "1.00";
	
	/*
	 * Formas de pagamento para a tag tpag NF-e 4.00
	 */
	public static final String NFCe_TPAG_DINHEIRO 			= "01";
	public static final String NFCe_TPAG_CHEQUE 			= "02";
	public static final String NFCe_TPAG_CARTAO_CREDITO		= "03";
	public static final String NFCe_TPAG_CARTAO_DEBITO		= "04";
	public static final String NFCe_TPAG_CREDITO_LOJA 		= "05";
	public static final String NFCe_TPAG_VALE_ALIMENTACAO	= "10";
	public static final String NFCe_TPAG_VALE_REFEICAO		= "11";
	public static final String NFCe_TPAG_VALE_PRESENTE		= "12";
	public static final String NFCe_TPAG_VALE_COMBUSTIVEL	= "13";
	public static final String NFCe_TPAG_BOLETO_BANCARIO	= "15";
	public static final String NFCe_TPAG_DEPOSITO_BANCARIO	= "16";
	public static final String NFCe_TPAG_PIX				= "17";
	public static final String NFCe_TPAG_TRANSF_BANCARIA	= "18";
	public static final String NFCe_TPAG_FIDELIDADE			= "19";
	public static final String NFCe_TPAG_SEM_PAGAMENTO		= "90";
	public static final String NFCe_TPAG_OUTROS				= "99";
	
	/** XML					*/
	public static final long XML_SIZE = 500;	
	
	/** Reference NFeStatus */
	//public static final int REFERENCE_ID_LBR_NFeStatus = 1000039;
	
	/**
	 * Gera o cabeçalho da NFe
	 *
	 * @return cabecalho
	 */
	public static String geraCabecNFe(){
		String cabecalho = "<NFe xmlns=\"http://www.portalfiscal.inf.br/nfe\">";
		return cabecalho;
	} //geraCabecNFe

	/**
	 * Gera o rodapé da NFe
	 *
	 * return rodape
	 */
	public static String geraRodapNFe(){
		String rodape = "</NFe>";
		return rodape;
	} //geraRodapNFe

	/**
	 * removeIndent
	 * @param xml
	 * @return
	 */
	public static String removeIndent(String xml){
		
		StringBuilder newXML = new StringBuilder("");
		
		int i = 0;
		while (i < xml.length()){
			int end = xml.indexOf(">", i);
			if (end != -1){
				newXML.append(xml.substring(i, end+1));
				i = end + 1;
				
				int newTag = xml.indexOf("<", i);
				int endTag = xml.indexOf("</", i);
				
				if (endTag > newTag){
					i = newTag;
				}
				
				//check if value is blank
				if (endTag != -1){
					String value = xml.substring(i, endTag);
					if (value.trim().isEmpty())
						i = endTag;
				}
				
			}
		}
					
		return newXML.toString();
	} //removeIndent
	
	/**
	 * Valida tamanho do Arquivo XML
	 * @param file
	 * @return error or null
	 */
	public static String validateSize(File file){

		long size = file.length(); //bytes
		if ((size/1024) > XML_SIZE){ //check kbytes
			String erro = "Tamanho do Arquivo XML inválido > " + XML_SIZE + " kbytes";
			log.severe(erro);
			return erro;
		}

		return null;
	} //validateSize
	
	/**
	 * Valida tamanho do Arquivo XML
	 * @param file
	 * @return error or null
	 */
	public static String validateSize(String str){

		long size = str.getBytes().length; //bytes
		if ((size/1024) > XML_SIZE){ //check kbytes
			String erro = "Tamanho do Arquivo XML inválido > " + XML_SIZE + " kbytes";
			log.severe(erro);
			return erro;
		}

		return null;
	} //validateSize
	
	
	
	/**
	 * Get Attachment
	 *
	 * @param entry
	 * @return
	 */
	public static File getAttachmentEntryFile(MAttachmentEntry entry)
	{
		//BF - Attachment on FileSystem
		String fileName = entry.toString();
		if(fileName!=null && fileName.lastIndexOf(File.separator) != -1)
			fileName = fileName.substring(fileName.lastIndexOf(File.separator)+1);
		
		String localFile = System.getProperty("java.io.tmpdir")
				+ System.getProperty("file.separator") + fileName;
		String downloadedLocalFile = System.getProperty("java.io.tmpdir")
				+ System.getProperty("file.separator") + "TMP" + fileName;
		File attachedFile = new File(localFile);
		if (attachedFile.exists())
		{
			String localMD5hash = DigestOfFile.GetLocalMD5Hash(attachedFile);
			String entryMD5hash = DigestOfFile.getMD5Hash(entry.getData());
			if (localMD5hash.equals(entryMD5hash))
			{
				log.fine("no need to download: local file is up-to-date");
			}
			else
			{
				log.fine("file attached is different that local one, download and replace");
				File downloadedFile = new File(downloadedLocalFile);
				entry.getFile(downloadedFile);
				attachedFile.delete();
				downloadedFile.renameTo(attachedFile);
			}
		}
		else
		{
			entry.getFile(attachedFile);
		}
		return attachedFile;
	}	//	getAttachmentEntryFile
	
	public static String XMLtoString(File xml) throws Exception{

		String dados = "";
		if (xml == null)
			return dados;

		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        InputStream inputStream = new FileInputStream(xml);
        org.w3c.dom.Document doc = documentBuilderFactory.newDocumentBuilder().parse(inputStream);
        StringWriter stw = new StringWriter();
        Transformer serializer = TransformerFactory.newInstance().newTransformer();
        serializer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        serializer.transform(new DOMSource(doc), new StreamResult(stw));
        dados = stw.toString();

        if (dados.indexOf("<NFe") != -1){
	        dados = dados.substring(dados.indexOf("<NFe"),dados.indexOf("</NFe>")+6);
	        if (dados.startsWith("<NFe>")){
	        	dados = geraCabecNFe() + dados.substring(5);
	        }
        }

        return dados;
	} //XMLtoString
	
	/**
	 * 	Get Value from XML
	 *
	 * @param node
	 * @param Tag
	 * @return
	 */
	public static String getValue (Document doc, String Tag)
	{
		if (doc.getElementsByTagName(Tag) == null)
			return "";

		if (doc.getElementsByTagName(Tag).item(0) == null)
			return "";

		return doc.getElementsByTagName(Tag).item(0).getTextContent();
	}	//	getValue
	
	/**
	 * 	Get Value from XML
	 *
	 * @param node
	 * @param Tag
	 * @return
	 */
	public static String getValue (Node node, String Tag)
	{
		if (node == null)
			return "";

		NodeList nl = ((Element) node).getElementsByTagName(Tag);
		if (nl == null)
			return "";

		Element el = (Element) nl.item(0);
		if (el == null)
			return "";

		nl = el.getChildNodes();
		if (nl == null)
			return "";

		return nl.item(0).getNodeValue();
	}	//	getValue
	
	/**
	 * String para Timestamp
	 * @param dhRecbto
	 * @return
	 */
	public static Timestamp stringToTime(String dhRecbto){
		return TextUtil.stringToTime(dhRecbto.replace('T', ' '), "yyyy-MM-dd HH:mm:ss");
	} //StringToDate

	/**
	 * Timestamp para String
	 * @param dhRecbto
	 * @return
	 */
	public static String timeToString(Timestamp dhRecbto){
		return TextUtil.timeToString(dhRecbto, "yyyy-MM-dd HH:mm:ss").replace(' ', 'T');
	} //DateToString
	
	public static File generateDistribution(MLBRNotaFiscal nf, Node node) throws Exception{
		String fileExt = ".xml";
		File attach = null;

		if (nf.getLBR_LotSendingProt() == null || nf.getLBR_LotSendingProt().equals(""))
			return attach;
		
		if (nf.isStatusAutorizado())
			fileExt = MLBRNotaFiscal.DISTRIBUICAO_FILE_EXT;
		else if (nf.isStatusCancelado())
			fileExt = MLBRNotaFiscalEvent.INDIVIDUAL_CANCELAMENTO_FILE_EXT;

		// Busca pela chave atual: ao reativar a NF, o anexo pode manter a entrada do XML anterior
		File xml = null;
		MAttachment attachNFe = nf.getAttachment();
		String xmlName = nf.getLBR_NFeID() + MLBRNotaFiscal.INDIVIDUAL_FILE_EXT;

		if (attachNFe != null) {
			for (MAttachmentEntry entry : attachNFe.getEntries()) {
				if (entry.getName().equals(xmlName)) {
					xml = getAttachmentEntryFile(entry);
					break;
				}
			}
		}

		if (xml == null) // Sem XML individual ou já está no padrão de distribuição
			return attach;

		StringBuilder newXmlContent = new StringBuilder();
		newXmlContent.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>");
		newXmlContent.append("<nfeProc xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"");
		newXmlContent.append(VERSAO);
		newXmlContent.append("\">");
		newXmlContent.append(XMLtoString(xml));
		newXmlContent.append("<protNFe xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"");
		newXmlContent.append(VERSAO);
		newXmlContent.append("\">");
		newXmlContent.append("<infProt>");
		
		String tpAmb	= NFeUtil.getValue(node, "tpAmb");
		String verAplic	= NFeUtil.getValue(node, "verAplic");
		String chNFe	= NFeUtil.getValue(node, "chNFe");
		String dhRecbto	= NFeUtil.getValue(node, "dhRecbto");
		String cStat	= NFeUtil.getValue(node, "cStat");
		String xMotivo	= NFeUtil.getValue(node, "xMotivo");
		
		newXmlContent.append("<tpAmb>");
		newXmlContent.append(tpAmb);
		newXmlContent.append("</tpAmb>");
		newXmlContent.append("<verAplic>");
		newXmlContent.append(verAplic);
		newXmlContent.append("</verAplic>");
		newXmlContent.append("<chNFe>");
		newXmlContent.append(chNFe);
		newXmlContent.append("</chNFe>");
		newXmlContent.append("<dhRecbto>");
		newXmlContent.append(dhRecbto);
		newXmlContent.append("</dhRecbto>");
		newXmlContent.append("<nProt>");
		newXmlContent.append(nf.getLBR_LotSendingProt());
		newXmlContent.append("</nProt>");
		newXmlContent.append("<digVal>");
		newXmlContent.append(nf.getLBR_DigestValue());
		newXmlContent.append("</digVal>");
		newXmlContent.append("<cStat>");
		newXmlContent.append(cStat);
		newXmlContent.append("</cStat>");
		newXmlContent.append("<xMotivo>");
		newXmlContent.append(xMotivo);
		newXmlContent.append("</xMotivo>");
		newXmlContent.append("</infProt></protNFe></nfeProc>");

		attach = new File(TextUtil.generateTmpFile(newXmlContent.toString(), nf.getLBR_NFeID() + fileExt));
		return attach;
	} //NFeDistribution
	
	/**
	 * update Attachment
	 * @param nf
	 * @param xml
	 * @return true = success, false = error
	 */
	public static boolean updateAttach(MLBRNotaFiscal nf, File xml){
		if (xml != null){
			MAttachment attachDist = nf.createAttachment();
			attachDist.addEntry(xml);
			return attachDist.save();
		}

		return true;
	}
	
	/**
	 * Recebe partes de um endereço e monta tudo numa string, evitando nulls.
	 * @param partesEndereco
	 * @return
	 */
	public static String montaEndereco(String...partesEndereco){
		
		String enderecoStr = "";
		for (String parteEndereco : partesEndereco) {
			if(parteEndereco != null){
				if(!enderecoStr.isEmpty()) enderecoStr += " ";
				enderecoStr += parteEndereco;
			}
		}
		return enderecoStr;
	}
	
	/**
	 * Converte timestamp para o formato UTC utilizado na NF-e 4.00.
	 * @param ts
	 * @return
	 */
	public static String timeToUTC(Timestamp ts){
		
		String timeToString = TextUtil.timeToString(ts, "yyyy-MM-dd'T'HH:mm:ssZ");
		timeToString = timeToString.substring(0, timeToString.length()-2)+":"+timeToString.substring(timeToString.length()-2);
		
		return timeToString;
	}
	
	/**
	 * Retorna true se o BP é consumidor não identificado
	 * @param ctx
	 * @param bp
	 * @return
	 */
	public static boolean isBPartnerCashTrx(Properties ctx, I_C_BPartner bp) {
		
		MClientInfo mClientInfo = MClientInfo.get(ctx, bp.getAD_Client_ID());
		
		int c_BPartnerCashTrx_ID = mClientInfo.getC_BPartnerCashTrx_ID();
		
		return bp.getC_BPartner_ID() == c_BPartnerCashTrx_ID;
	}
		
	
	/**
	 * Monta parâmetros a serem colocados em uma URL
	 * 
	 * @param parametros
	 * @return
	 */
	public static String generateQRCodeParamsURL(Map<String, String> parametros) {

		String ret = "";
		int nParameter = 0;

		for (String key : parametros.keySet()) {

			if (nParameter > 0)
				ret += "&";

			ret += key + "=" + parametros.get(key);

			nParameter++;
		}

		return ret;
	}

	/**
	 * Encode byte array to Digest Code in SHA-1 method
	 * 
	 * Source:
	 * http://www.guj.com.br/17236-nota-fiscal-eletronica---validar-assinatura
	 * 
	 * @param data
	 *            byte[]
	 * @return String digest
	 */
	public static String getDigestBase64String(byte[] data) throws Exception {
		MessageDigest messageDisgester = MessageDigest.getInstance("SHA-1");
		return java.util.Base64.getEncoder().encodeToString(messageDisgester.digest(data));
	}

	/**
	 * Monta o grupo ZD (Responsável Técnico, NT 2018.005) a partir das SysConfig LBR_RESPTEC_*.
	 * O CSRT é opcional; quando informado, o hashCSRT é o SHA-1 em Base64 de CSRT + chave de acesso.
	 *
	 * @param chNFe chave de acesso da NF-e (44 posições)
	 * @return grupo preenchido, ou null quando LBR_RESPTEC_CNPJ não está configurada
	 * @throws AdempiereException configuração incompleta ou fora do leiaute
	 */
	public static InfRespTec createInfRespTec(String cnpj, String contact, String email, String phone,
			String idCSRT, String csrt, String chNFe) throws Exception {
		cnpj = TextUtil.removeCNPJMask(cnpj).trim();
		if (cnpj.isEmpty())
			return null;

		contact = contact == null ? "" : contact.trim();
		email = email == null ? "" : email.trim();
		phone = TextUtil.toNumeric(phone);
		idCSRT = idCSRT == null ? "" : idCSRT.trim();
		csrt = csrt == null ? "" : csrt.trim();

		if (cnpj.length() != 14)
			throw new AdempiereException("LBR_RESPTEC_CNPJ deve ter 14 posições");
		if (contact.length() < 2 || contact.length() > 60)
			throw new AdempiereException("LBR_RESPTEC_CONTACT deve ter de 2 a 60 caracteres");
		if (email.length() < 6 || email.length() > 60)
			throw new AdempiereException("LBR_RESPTEC_EMAIL deve ter de 6 a 60 caracteres");
		if (phone.length() < 6 || phone.length() > 14)
			throw new AdempiereException("LBR_RESPTEC_PHONE deve ter de 6 a 14 dígitos");
		if (idCSRT.isEmpty() != csrt.isEmpty())
			throw new AdempiereException("LBR_RESPTEC_IDCSRT e LBR_RESPTEC_CSRT devem ser informadas juntas");
		if (!idCSRT.isEmpty() && !idCSRT.matches("[0-9]{2}"))
			throw new AdempiereException("LBR_RESPTEC_IDCSRT deve ter 2 dígitos (ex.: 01)");

		InfRespTec infRespTec = new InfRespTec();
		infRespTec.setCNPJ(cnpj);
		infRespTec.setxContato(contact);
		infRespTec.setEmail(email);
		infRespTec.setFone(phone);

		if (!csrt.isEmpty()) {
			infRespTec.setIdCSRT(idCSRT);
			infRespTec.setHashCSRT(getDigestBase64String((csrt + chNFe).getBytes(StandardCharsets.UTF_8)));
		}

		return infRespTec;
	}

	/**
	 * Maps {@code tpEmis} from an NF-e XML payload to the contingency autorizador code.
	 * @return {@code "AN"} for SVC-AN (tpEmis=6), {@code "RS"} for SVC-RS (tpEmis=7),
	 *         {@code null} for normal emission (tpEmis=1) or absent/unknown value
	 */
	public static String autorizadorFromTpEmis(String xml) {
		if (xml == null) return null;
		int idx = xml.indexOf("<tpEmis>");
		if (idx < 0) return null;
		String tpEmis = xml.substring(idx + 8, idx + 9);
		return NFeContingency.getAutorizador(tpEmis);
	}

	/**
	 * Generate QRCode
	 * 
	 * @param nf
	 * @param digestValue
	 * @param nfeID
	 * @return
	 * @throws Exception
	 */
	public static String generateQRCodeNFCeURL(MLBRNotaFiscal nf, String digestValue, String nfeID, String cDest, String vICMS, String tpAmb) throws Exception {
	
		// url
		String url = MLBRNFeWebService.getURL(MLBRNFeWebService.SERVICE_NFCE_CONSULTA_QRCODE,
				MDocType.get(nf.getCtx(), nf.getC_DocType_ID()).get_ValueAsString("LBR_NFeEnv"), NFeUtil.VERSAO_QR_CODE,
				nf.getC_Region_ID(), nf.getLBR_NFeModel());

		// csc
		MLBRCSC csc = MLBRCSC.get(nf.getAD_Org_ID(), tpAmb);
		
		// 
		String chNFe = nfeID;
		String nVersao = NFeUtil.VERSAO_QR_CODE;
		// vNF da nota: sem o IBS/CBS/IS, que a partir de 2027 vai no vNFTot
		String vNF = TextUtil.bigdecimalToString(nf.getvNF());
		String digest = digestValue;
		String tokenID = csc.getValue();
		String token = csc.getName();
		Timestamp dhEmi = nf.getDateDoc();

		// NFC-e emitida em contingência off-line: o QR Code leva os dados da nota, porque
		// a SEFAZ ainda não a conhece quando o consumidor consulta
		if (NFeContingency.TPEMIS_OFFLINE.equals(nf.getLBR_NFeTpEmis())) {
			if (url == null || url.isEmpty())
				throw new Exception("URL de consulta pelo QrCode é inválida");

			return url + "?p=" + generateQRCodeNFCeOfflineParams(chNFe, tpAmb,
					Integer.parseInt(TextUtil.timeToString(dhEmi, "dd")), nf.getvNF(), digest, tokenID, token);
		}

		// generate
		return generateQRCodeNFCeURL(chNFe, nVersao, tpAmb, cDest, dhEmi, vNF, vICMS, digest, tokenID, token, url);
	}

	/**
	 * Parâmetros do QR Code versão 2 da NFC-e emitida em contingência off-line
	 * (tpEmis 9): {@code chave|2|tpAmb|dia da emissão|vNF|digVal|cIdToken|hash}.
	 *
	 * <p>O digVal vai em hexadecimal (o texto do DigestValue da assinatura), o
	 * identificador do CSC sem zeros à esquerda, e o hash é o SHA-1, em hexadecimal
	 * maiúsculo, dos sete primeiros parâmetros separados por "|" e seguidos do CSC
	 * (Manual de Padrões Técnicos do DANFE NFC-e e QR Code, versão 6.1, item 4.3).
	 *
	 * @param chNFe chave de acesso
	 * @param tpAmb ambiente (1 ou 2)
	 * @param day dia da emissão (ide/dhEmi)
	 * @param vNF valor total da nota
	 * @param digest DigestValue da assinatura do XML
	 * @param tokenID identificador do CSC
	 * @param token CSC
	 * @return o valor do parâmetro {@code p} da URL do QR Code
	 */
	public static String generateQRCodeNFCeOfflineParams(String chNFe, String tpAmb, int day, BigDecimal vNF,
			String digest, String tokenID, String token) throws Exception {
		if (tokenID == null || tokenID.isEmpty() || token == null || token.isEmpty())
			throw new Exception(
					"CSC inválido! Empresa não possui chave de segurança para o QR-Code cadastrada na UF, ou as chaves existentes foram revogadas");

		if (digest == null || digest.isEmpty())
			throw new Exception("O XML da NFC-e não foi assinado: falta o DigestValue para o QR Code off-line");

		String params = chNFe + "|" + VERSAO_QR_CODE + "|" + tpAmb + "|" + TextUtil.lPad(String.valueOf(day), 2)
				+ "|" + TextUtil.bigdecimalToString(vNF) + "|" + TextUtil.convertStringToHex(digest)
				+ "|" + zerosEsquerda(tokenID);

		return params + "|" + TextUtil.byteArrayToHexString(TextUtil.generateSHA1(params + token));
	}
	
	
	/**
	 * Generate NFC-e QRCode
	 * 
	 * Especs:
	 * http://www.nfe.fazenda.gov.br/portal/exibirArquivo.aspx?conteudo=jKHRw%
	 * 20g4V%20E=
	 * 
	 * @param chNFe
	 * @param nVersao
	 * @param tpAmb
	 * @param cDest
	 * @param dhEmi
	 * @param vNF
	 * @param vICMS
	 * @param digest
	 * @param tokenID
	 * @param token
	 * @param url
	 * @return
	 * @throws Exception
	 */
	public static String generateQRCodeNFCeURL(String chNFe, String nVersao, String tpAmb, String cDest,
			Timestamp dhEmi, String vNF, String vICMS, String digest, String tokenID, String token, String url)
					throws Exception {
		
		// 
		if (url == null || url.isEmpty())
			throw new Exception("URL de consulta pelo QrCode é inválida");
		
		//
		if (tokenID == null || tokenID.isEmpty() || token == null || token.isEmpty())
			throw new Exception(
					"CSC inválido! Empresa não possui chave de segurança para o QR-Code cadastrada na UF, ou as chaves existentes foram revogadas");

		//
		Map<String, String> parametros = new LinkedHashMap<String, String>();
		parametros.put("chNFe", chNFe);
		parametros.put("nVersao","2");
		parametros.put("tpAmb", tpAmb);
		if (!TextUtil.toNumeric(cDest).isEmpty())
			parametros.put("cDest", TextUtil.toNumeric(cDest));
		parametros.put("dhEmi", TextUtil.convertStringToHex(TextUtil.timeToUTC(dhEmi)));
		parametros.put("vNF", vNF);
		parametros.put("vICMS", vICMS);
		parametros.put("digVal", TextUtil.convertStringToHex(digest));
		parametros.put("cIdToken", TextUtil.lPad(tokenID, 6) + token);

		// Calcula o hash do QR Code:
		String hashQRCodeStr = generateQRCodeParamsURL(parametros);
		String hashQRCode = TextUtil.byteArrayToHexString(TextUtil.generateSHA1(hashQRCodeStr));

		parametros.put("cIdToken", TextUtil.lPad(tokenID, 6));
		parametros.put("cHashQRCode", hashQRCode);		
		
		String cIdToken = zerosEsquerda(tokenID);
		String hash_in =  chNFe + "|" + NFeUtil.VERSAO_QR_CODE + "|" + tpAmb + "|" + cIdToken + token ;
		String hash_out = TextUtil.byteArrayToHexString(TextUtil.generateSHA1(hash_in));

		return url + "?p=" + chNFe + "|"+ NFeUtil.VERSAO_QR_CODE+"|" +tpAmb+"|" + cIdToken + "|" + hash_out ;


	}
	
	
	/**
	 * Check EAN Code
	 * 
	 * Validade digit calculator Link:
	 * http://www.gs1.org/how-calculate-check-digit-manually
	 * 
	 * @param value
	 *            ean
	 * @return
	 */
	public static boolean isValidEAN(String value) {
	    if (value == null || value.isEmpty()) {
	        return Boolean.FALSE;
	    }

	    try {
	        if (value.contains("GTIN")) {
	            return Boolean.TRUE;
	        }

	        if (value.length() == 8 || value.length() == 12 || value.length() == 13 || value.length() == 14) {
	            int factor = 3;
	            int sum = 0;

	            for (int index = value.length() - 1; index > 0; --index) {
	                String substring = value.substring(index - 1, index);
	                int mult = Integer.parseInt(substring); // Using parseInt for simpler syntax
	                sum += mult * factor;
	                factor = 4 - factor;
	            }

	            int cc = (1000 - sum) % 10;
	            int ca = Integer.parseInt(value.substring(value.length() - 1));

	            return cc == ca ? Boolean.TRUE : Boolean.FALSE;
	        }
	    } catch (NumberFormatException nfe) {
	        log.info("Erro formato UCP/EAN: " + nfe.getMessage());
	    }

	    return Boolean.FALSE;
	}

	// criado para normalizar o csc segundo a regra
	public static String zerosEsquerda(String str) {		
		return String.valueOf(Integer.parseInt(str));	
	}
	
}	//	NFeUtil
