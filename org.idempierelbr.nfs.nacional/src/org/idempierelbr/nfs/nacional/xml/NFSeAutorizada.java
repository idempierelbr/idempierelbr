package org.idempierelbr.nfs.nacional.xml;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.adempiere.exceptions.AdempiereException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

/** Dados conferidos no retorno da Sefin antes de vincular a nota à DPS local. */
public record NFSeAutorizada(String numero, String substituida) {

	public static Document lerXml(String xml) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newNSInstance();
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
			var parser = factory.newDocumentBuilder();
			parser.setErrorHandler(new DefaultHandler());
			return parser.parse(new InputSource(new StringReader(xml)));
		} catch (Exception e) {
			throw new AdempiereException("Não foi possível ler o XML da NFS-e. Consulte a autorização antes de reenviar.");
		}
	}

	public static NFSeAutorizada conferir(String xml, String chave, DPSData esperada) {
		Element raiz = lerXml(xml).getDocumentElement();
		if (!"NFSe".equals(raiz.getLocalName()) || !DPSXmlWriter.NAMESPACE.equals(raiz.getNamespaceURI()))
			throw divergencia();
		Element nota = filho(raiz, "infNFSe", true);
		String versao = raiz.getAttribute("versao");
		if (!ValidadorNacional.chaveValida(chave, versao) || !("NFS" + chave).equals(nota.getAttribute("Id")))
			throw divergencia();
		Element dps = filho(filho(nota, "DPS", true), "infDPS", true);
		if (esperada != null) {
			if (!esperada.versao.equals(((Element) dps.getParentNode()).getAttribute("versao")))
				throw divergencia();
			Element local = filho(lerXml(DPSXmlWriter.toXml(esperada)).getDocumentElement(), "infDPS", true);
			if (!local.getAttribute("Id").equals(dps.getAttribute("Id")) || !mesmoConteudo(local, dps))
				throw divergencia();
		}
		String numero = filho(nota, "nNFSe", true).getTextContent().trim();
		Element subst = filho(dps, "subst", false);
		String original = subst == null ? null : filho(subst, "chSubstda", true).getTextContent().trim();
		if (!numero.matches("[0-9]+") || (original != null && !ValidadorNacional.chaveValida(original, versao)))
			throw divergencia();
		return new NFSeAutorizada(numero, original);
	}

	static Element filho(Element pai, String nome, boolean obrigatorio) {
		Element encontrado = null;
		for (Element e : elementos(pai)) {
			if (nome.equals(e.getLocalName())) {
				if (encontrado != null || !DPSXmlWriter.NAMESPACE.equals(e.getNamespaceURI()))
					throw divergencia();
				encontrado = e;
			}
		}
		if (obrigatorio && encontrado == null)
			throw divergencia();
		return encontrado;
	}

	// A hora de emissão é recalculada em cada tentativa. Os demais campos devem coincidir.
	private static boolean mesmoConteudo(Element local, Element remoto) {
		if (!local.getLocalName().equals(remoto.getLocalName())
				|| !DPSXmlWriter.NAMESPACE.equals(remoto.getNamespaceURI()))
			return false;
		List<Element> a = elementos(local);
		List<Element> b = elementos(remoto);
		if (a.size() != b.size())
			return false;
		if (a.isEmpty())
			return "dhEmi".equals(local.getLocalName()) || local.getTextContent().equals(remoto.getTextContent());
		for (int i = 0; i < a.size(); i++)
			if (!mesmoConteudo(a.get(i), b.get(i)))
				return false;
		return true;
	}

	private static List<Element> elementos(Element pai) {
		List<Element> lista = new ArrayList<>();
		for (Node n = pai.getFirstChild(); n != null; n = n.getNextSibling())
			if (n instanceof Element e)
				lista.add(e);
		return lista;
	}

	private static AdempiereException divergencia() {
		return new AdempiereException("A NFS-e retornada não corresponde à chave ou à DPS local. Confira a autorização antes de reenviar.");
	}
}
