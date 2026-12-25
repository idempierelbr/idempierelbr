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

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MOrgInfo;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.idempierelbr.base.model.MLBRDigitalCertificate;
import org.idempierelbr.base.util.TextUtil;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 * 	Assina o arquivo XML
 * 
 * @contributor Ricardo Santana
 */
public class AssinaturaDigital {
	/** Document Type */
	public static final String RECEPCAO_NFE = "1";
	public static final String CANCELAMENTO_NFE = "2";
	public static final String INUTILIZACAO_NFE = "3";
	public static final String CARTADECORRECAO_CCE = "4";
	public static final String LOTE_RPS = "5";
	public static final String RECEPCAO_MDFE = "6";
	public static final String RPS = "7";
	public static final String INF_PREST_SERVICO = "8";
	public static final String NFS_CABECALHO = "9";

	/**
	 * Evento de MDF-e (cancelamento, encerramento, inclusao de condutor...).
	 * <p>
	 * Assina a tag {@code infEvento}, como a CC-e da NF-e. Existe como constante
	 * propria porque reusar {@link #CARTADECORRECAO_CCE} funcionaria pelo efeito
	 * mas mentiria no nome: quem lesse a chamada acharia que ha uma carta de
	 * correcao no meio de um MDF-e.
	 */
	public static final String EVENTO_MDFE = "10";
	
	/** DPS - NFS-e Nacional */
	public static final String DPS = "11";

	/**
	 * Pedido de registro de evento da NFS-e Nacional (cancelamento etc.).
	 * <p>
	 * Assina a tag {@code infPedReg}, que e' o que o contribuinte envia: o
	 * {@code infEvento} e' montado pela Sefin Nacional e devolvido na resposta.
	 * A {@code Signature} fica como ultimo filho de {@code pedRegEvento}, logo
	 * depois do {@code infPedReg}, como pede o TCPedRegEvt.
	 */
	public static final String PEDIDO_EVENTO_NFSE = "12";

	/** Algoritmos */
	private static final String C14N_TRANSFORM_METHOD = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";

	private static X509Certificate cert;
	private static KeyPair keyP;

	private static String certType = "";
	private static String cfgFile = "";
	private static boolean isToken = false;
	private static String alias = "";
	private static char[] senha = "".toCharArray();
	private static InputStream jksData = null;

	/**
	 * Serializa a assinatura inteira.
	 * <p>
	 * Certificado, alias, senha e o stream do keystore vivem em campos
	 * estaticos, e loadKeys sobrescreve todos eles a cada chamada. Duas
	 * assinaturas ao mesmo tempo - dois usuarios emitindo, ou um MDF-e e uma
	 * NF-e - se atropelam: uma troca o jksData enquanto a outra ainda o esta
	 * lendo, e o KeyStore recebe bytes de um stream ja parcialmente consumido.
	 * O sintoma e sempre um erro de parsing DER, do tipo "DerInputStream
	 * .getLength(): lengthTag=30, too big", que nao tem relacao aparente com
	 * concorrencia e manda quem investiga procurar defeito no certificado.
	 * <p>
	 * Assinar e rapido e nao e caminho de alta frequencia: serializar custa
	 * pouco perto de tornar o estado compartilhado seguro campo a campo.
	 */
	private static final Object TRAVA_ASSINATURA = new Object();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(AssinaturaDigital.class);

	/**
	 * Assina o arquivo XML
	 * 
	 * @param String
	 *            XML
	 * @param OrgInfo
	 * @throws Exception
	 */
	public static void Assinar(String xmlPath, MOrgInfo oi, String docType) throws Exception {
		// Lê o arquivo e assina (Assinar(StringBuilder...) ja serializa)
		StringBuilder xml = Assinar(new StringBuilder(TextUtil.readFile(new File(xmlPath))), oi, docType);

		// Grava o arquivo
		TextUtil.generateFile(xml.toString(), xmlPath);
	} // Assinar

	/**
	 * Assina o arquivo XML
	 * 
	 * @param String
	 *            XML
	 * @param OrgInfo
	 * @throws Exception
	 */
	public static StringBuilder Assinar(StringBuilder xml, MOrgInfo oi, String docType) throws Exception {
		// loadKeys e assinarDocumento tem que ser um bloco so: separadas, outra
		// thread carrega outro certificado entre as duas e o documento sai
		// assinado com a chave errada - ou nem sai.
		synchronized (TRAVA_ASSINATURA) {
			AssinaturaDigital.loadKeys(oi);
			return AssinaturaDigital.assinarDocumento(xml, docType);
		}
	} // Assinar

	private static PrivateKey getChavePrivada() throws Exception {
		return keyP.getPrivate();
	} // getChavePrivada

	private static void loadKeys(MOrgInfo oi) throws Exception {
		Integer cert_ID = (Integer) oi.get_Value("LBR_DC_Org_ID");
		MLBRDigitalCertificate dc = new MLBRDigitalCertificate(Env.getCtx(), cert_ID, null);
		alias = dc.getAlias();
		senha = dc.getPassword().toCharArray();
		//
		if (dc.getLBR_CertType() == null)
			throw new Exception("Certificate Type is NULL");
		else if (dc.getLBR_CertType().equals(MLBRDigitalCertificate.LBR_CERTTYPE_PKCS11)) {
			certType = "PKCS11";
			isToken = true;
			jksData = null;
			//
			cfgFile = dc.getConfigurationFile();
		} else if (dc.getLBR_CertType().equals(MLBRDigitalCertificate.LBR_CERTTYPE_PKCS12)) {
			certType = "PKCS12";
			// isToken so era ligado, nunca desligado: depois de um certificado
			// em token, todo PKCS12 seguinte continuava marcado como token.
			isToken = false;
			jksData = new FileInputStream(NFeUtil.getAttachmentEntryFile((dc.getAttachment().getEntry(0))));
		} else if (dc.getLBR_CertType().equals(MLBRDigitalCertificate.LBR_CERTTYPE_JavaKeyStore)) {
			certType = "JKS";
			isToken = false;
		}
		else
			throw new Exception("Unknow Certificate Type or Not implemented yet");

		if (isToken) {
			// Provider p = new sun.security.pkcs11.SunPKCS11(cfgFile);
			// Security.addProvider(p);
		}
		//
		KeyStore keystore = KeyStore.getInstance(certType);
		keystore.load(jksData, senha);
		Key key = keystore.getKey(alias, senha);
		//
		if (key instanceof PrivateKey) {
			java.security.cert.Certificate certTmp = keystore.getCertificate(alias);
			PublicKey publicKey = certTmp.getPublicKey();
			cert = (X509Certificate) keystore.getCertificate(alias);
			keyP = new KeyPair(publicKey, (PrivateKey) key);
		}
		cert.checkValidity();
	} // loadKeys

	/**
	 * Assina o Documento XML
	 * 
	 * @param localDocumento
	 * @param docType
	 * @throws Exception
	 */
	public static StringBuilder assinarDocumento(StringBuilder xml, String docType) throws Exception {
		return assinarDocumento(xml, docType, getChavePrivada(), cert);
	}

	/** Assina com a chave e o certificado fornecidos pelo fluxo de carregamento. */
	private static StringBuilder assinarDocumento(StringBuilder xml, String docType,
			PrivateKey chavePrivada, X509Certificate certificado) throws Exception {
		log.fine("Signing document: " + xml);

		// Carrega o documento
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document doc = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(xml.toString())));

		// Factory
		XMLSignatureFactory sig = XMLSignatureFactory.getInstance("DOM");

		// Transformações
		ArrayList<Transform> transformList = new ArrayList<Transform>();

		// Adiciona Transformação (1) Enveloped
		// (http://www.w3c.org/2000/09/xmldsig#enveloped-signature)
		transformList.add(sig.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null));

		// Adiciona Transformação (2) C14N
		// (http://www.w3c.org/TR/2001/REC-xml-c14n-20010315)
		transformList.add(sig.newTransform(C14N_TRANSFORM_METHOD, (TransformParameterSpec) null));

		// TAG de Referência para posicionar a Assinatura
		String tag = null;

		if (docType.equals(RECEPCAO_NFE))
			tag = "infNFe";
		else if (docType.equals(CANCELAMENTO_NFE))
			tag = "infCanc";
		else if (docType.equals(INUTILIZACAO_NFE))
			tag = "infInut";
		else if (docType.equals(CARTADECORRECAO_CCE) || docType.equals(EVENTO_MDFE))
			tag = "infEvento";
		else if (docType.equals(LOTE_RPS))
			tag = "LoteRps";
		else if (docType.equals(RECEPCAO_MDFE))
			tag = "infMDFe";
		else if (docType.equals(RPS))
			tag = "Rps";
		else if (docType.equals(INF_PREST_SERVICO))
			tag = "InfDeclaracaoPrestacaoServico";
		else if (docType.equals(NFS_CABECALHO))
			tag = "Cabecalho";
		else if (docType.equals(DPS))
		    tag = "infDPS";
		else if (docType.equals(PEDIDO_EVENTO_NFSE))
			tag = "infPedReg";
		
		
		//
		Reference r = null;

		/**
		 * Para RPS não é necessário assinar uma URI especifica
		 */
		if (docType.equals(RPS) || docType.equals(NFS_CABECALHO))
			r = sig.newReference("", sig.newDigestMethod(DigestMethod.SHA1, null), transformList, null, null);
		else {
			/**
			 * Encontra a URI ID para assiná-la
			 */
			NodeList elements = doc.getElementsByTagName(tag);
			org.w3c.dom.Element el = (org.w3c.dom.Element) elements.item(0);
			String id = el.getAttribute("Id");
			el.setIdAttribute("Id", true);
			//
			r = sig.newReference("#".concat(id), sig.newDigestMethod(DigestMethod.SHA1, null), transformList, null,
					null);
		}

		SignedInfo si = sig.newSignedInfo(
				sig.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE, (C14NMethodParameterSpec) null),
				sig.newSignatureMethod(SignatureMethod.RSA_SHA1, null), Collections.singletonList(r));

		KeyInfoFactory kif = sig.getKeyInfoFactory();
		List<X509Certificate> x509Content = new ArrayList<X509Certificate>();
		x509Content.add(certificado);
		X509Data xd = kif.newX509Data(x509Content);
		KeyInfo ki = kif.newKeyInfo(Collections.singletonList(xd));
		
		DOMSignContext dsc = new DOMSignContext(chavePrivada, doc.getDocumentElement());
		
		XMLSignature signature = sig.newXMLSignature(si, ki);
		signature.sign(dsc);

		//
		StringWriter sw = new StringWriter();

		//
		TransformerFactory tf = TransformerFactory.newInstance();
		Transformer trans = tf.newTransformer();
		trans.transform(new DOMSource(doc), new StreamResult(sw));

		return new StringBuilder(sw.toString());
	} // assinarDocumento

	/**
	 * Assinatura RPS usando SHA1withRSA + Base64
	 * 
	 * @param ascii
	 * @return
	 */
	public static String signASCII(String ascii, int AD_Org_ID) {
		log.fine("Signing: " + ascii);
		//
		try {
			byte[] encoded = signASCIIb(ascii, AD_Org_ID);
			return new String(Base64.getEncoder().encodeToString(encoded).getBytes(), "UTF-8");
		} catch (Exception ex) {
			throw new AdempiereException("Error siging RPS");
		}
	} // signASCII
	
	public static byte[] signASCIIb(String ascii, int AD_Org_ID) {
		log.fine("Signing: " + ascii);
		//
		try {
			// Prepare Certificates
			loadKeys(MOrgInfo.get(Env.getCtx(), AD_Org_ID, null));
			//
			Signature dsa = Signature.getInstance("SHA1withRSA");
			dsa.initSign(getChavePrivada());
			dsa.update(ascii.getBytes("UTF-8"));
			return dsa.sign();
		} catch (Exception ex) {
			throw new AdempiereException("Error siging RPS");
		}
	} // signASCIIb
} // AssinaturaDigital