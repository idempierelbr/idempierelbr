package org.idempierelbr.nfe.util;

import java.io.StringReader;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.idempierelbr.base.util.NFeContingency;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 * Dados que o DANFE impresso em contingência mostra antes da autorização, tirados
 * do XML da NF-e (MOC 7.0, Anexo II, itens 3.9.2 e 3.9.3, e Anexo III).
 *
 * <p>Sem acesso a banco: o relatório recebe o resultado como parâmetro.
 */
public final class NFeContingencyDanfe {

	/** Expressão obrigatória do DANFE em formulário de segurança (FS-DA) */
	public static final String NOTICE_FSDA = "DANFE em Contingência - impresso em decorrência de problemas técnicos";

	/** Expressão obrigatória do DANFE em contingência EPEC */
	public static final String NOTICE_EPEC = "DANFE impresso em contingência - EPEC regularmente recebida pela Receita Federal do Brasil";

	private static final String NFE_NS = "http://www.portalfiscal.inf.br/nfe";

	/** Código IBGE de município do exterior */
	private static final String CMUN_EXTERIOR = "9999999";

	private static final Pattern XML_DECLARATION = Pattern.compile("^\\s*<\\?xml[^>]*\\?>");
	private static final Pattern NPROT = Pattern.compile("<retEvento\\b.*?<nProt>([^<]+)</nProt>", Pattern.DOTALL);
	private static final Pattern DHREG = Pattern.compile("<retEvento\\b.*?<dhRegEvento>([^<]+)</dhRegEvento>", Pattern.DOTALL);

	private NFeContingencyDanfe() {
	}

	/**
	 * Põe o XML da NF-e ainda sem protocolo dentro de um {@code nfeProc}, para o
	 * DANFE ler pelos mesmos caminhos da nota autorizada.
	 */
	public static String wrapInNfeProc(String nfeXml) {
		return "<nfeProc xmlns=\"" + NFE_NS + "\" versao=\"" + NFeUtil.VERSAO + "\">"
				+ XML_DECLARATION.matcher(nfeXml).replaceFirst("")
				+ "</nfeProc>";
	}

	/**
	 * Código de barras adicional "Dados da NF-e" do DANFE em FS-DA.
	 *
	 * @param nfeXml XML da NF-e
	 * @return os 36 dígitos
	 */
	public static String getDadosNFe(String nfeXml) throws Exception {
		Document doc = parse(nfeXml);
		Element ide = first(doc, "ide");
		Element dest = first(doc, "dest");
		Element icmsTot = first(doc, "ICMSTot");

		String cUF = null;
		String cnpjCpf = null;
		if (dest != null && text(dest, "idEstrangeiro") == null) {
			Element enderDest = child(dest, "enderDest");
			String cMun = enderDest == null ? null : text(enderDest, "cMun");
			if (cMun != null && cMun.length() == 7 && !CMUN_EXTERIOR.equals(cMun)) {
				cUF = cMun.substring(0, 2);
				cnpjCpf = text(dest, "CNPJ") != null ? text(dest, "CNPJ") : text(dest, "CPF");
			}
		}

		String dhEmi = text(ide, "dhEmi");
		int day = Integer.parseInt(dhEmi.substring(8, 10));

		return NFeContingency.getFSDABarcode(cUF, text(ide, "tpEmis"), cnpjCpf, amount(icmsTot, "vNF"),
				amount(icmsTot, "vICMS").signum() > 0, amount(icmsTot, "vST").signum() > 0, day);
	}

	/**
	 * Expressão obrigatória da contingência, com a entrada e a justificativa, em HTML
	 * para o quadro de Informações Complementares.
	 *
	 * @param nfeXml XML da NF-e
	 * @return texto, ou null se a forma de emissão não pede aviso no DANFE (normal e SVC)
	 */
	public static String getNotice(String nfeXml) throws Exception {
		Element ide = first(parse(nfeXml), "ide");
		String tpEmis = text(ide, "tpEmis");

		String notice;
		if (NFeContingency.TPEMIS_FSDA.equals(tpEmis))
			notice = NOTICE_FSDA;
		else if (NFeContingency.TPEMIS_EPEC.equals(tpEmis))
			notice = NOTICE_EPEC;
		else
			return null;

		StringBuilder html = new StringBuilder("<b>").append(notice).append("</b>");
		String dhCont = text(ide, "dhCont");
		if (dhCont != null)
			html.append("<br>Entrada em contingência: ").append(formatDateTime(dhCont));

		String xJust = text(ide, "xJust");
		if (xJust != null)
			html.append(" - Justificativa: ").append(escapeHtml(xJust));

		return html.toString();
	}

	/**
	 * Número, data e hora do protocolo do EPEC, como o DANFE imprime no campo 2.
	 *
	 * @param procEventoXml XML de distribuição do EPEC (procEventoNFe)
	 * @return texto, ou null se o XML não tiver o protocolo
	 */
	public static String getEPECProtocol(String procEventoXml) {
		if (procEventoXml == null)
			return null;

		Matcher nProt = NPROT.matcher(procEventoXml);
		if (!nProt.find())
			return null;

		Matcher dhReg = DHREG.matcher(procEventoXml);
		return nProt.group(1).trim() + (dhReg.find() ? " - " + formatDateTime(dhReg.group(1).trim()) : "");
	}

	/**
	 * @param dateTime data e hora do leiaute (AAAA-MM-DDThh:mm:ssTZD)
	 * @return DD/MM/AAAA hh:mm:ss, no horário de quem emitiu
	 */
	static String formatDateTime(String dateTime) {
		if (dateTime == null || dateTime.length() < 19)
			return dateTime;

		return dateTime.substring(8, 10) + "/" + dateTime.substring(5, 7) + "/" + dateTime.substring(0, 4)
				+ " " + dateTime.substring(11, 19);
	}

	private static String escapeHtml(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private static Document parse(String xml) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
	}

	private static Element first(Document doc, String localName) {
		NodeList nodes = doc.getElementsByTagNameNS("*", localName);
		return nodes.getLength() > 0 ? (Element) nodes.item(0) : null;
	}

	private static Element child(Element parent, String localName) {
		if (parent == null)
			return null;

		for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
			if (node.getNodeType() == Node.ELEMENT_NODE && localName.equals(node.getLocalName()))
				return (Element) node;
		}
		return null;
	}

	private static String text(Element parent, String localName) {
		Element child = child(parent, localName);
		return child == null ? null : child.getTextContent().trim();
	}

	private static BigDecimal amount(Element parent, String localName) {
		String value = text(parent, localName);
		return value == null || value.isEmpty() ? BigDecimal.ZERO : new BigDecimal(value);
	}
}
