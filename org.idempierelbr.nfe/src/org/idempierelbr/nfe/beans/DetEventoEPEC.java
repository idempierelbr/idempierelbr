package org.idempierelbr.nfe.beans;

import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

/**
 * Detalhe do EPEC, Evento Prévio de Emissão em Contingência (tpEvento 110140),
 * registrado no Ambiente Nacional antes da impressão do DANFE.
 *
 * <p>A ordem dos campos é a do leiaute (e110140_v1.00.xsd, pacote
 * Evento_EPEC_PL_v1.01): o XStream grava os campos na ordem em que são declarados.
 */
public class DetEventoEPEC implements I_DetEvento
{
	public static final String TP_EVENTO = "110140";

	/** cOrgao do evento: o EPEC é registrado no Ambiente Nacional */
	public static final String CORGAO_AN = "91";

	@XStreamAsAttribute
	private String versao;

	private final String descEvento = "EPEC";

	/** Código IBGE da UF do emitente */
	private String cOrgaoAutor;

	/** 1 = empresa emitente */
	private final String tpAutor = "1";

	private String verAplic;

	private String dhEmi;

	private String tpNF;

	/** IE do emitente */
	private String IE;

	private Dest dest;

	/** Destinatário e totais da NF-e */
	public static class Dest
	{
		/** UF do destinatário; EX para o exterior */
		private String UF;

		private String CNPJ;

		private String CPF;

		private String idEstrangeiro;

		/** IE do destinatário, só quando ele tem inscrição estadual */
		private String IE;

		private String vNF;

		private String vICMS;

		private String vST;

		public void setUF(String uf) { this.UF = uf; }
		public void setCNPJ(String cnpj) { this.CNPJ = cnpj; }
		public void setCPF(String cpf) { this.CPF = cpf; }
		public void setIdEstrangeiro(String idEstrangeiro) { this.idEstrangeiro = idEstrangeiro; }
		public void setIE(String ie) { this.IE = ie; }
		public void setVNF(String vNF) { this.vNF = vNF; }
		public void setVICMS(String vICMS) { this.vICMS = vICMS; }
		public void setVST(String vST) { this.vST = vST; }

		public String getUF() { return UF; }
		public String getCNPJ() { return CNPJ; }
		public String getCPF() { return CPF; }
		public String getIdEstrangeiro() { return idEstrangeiro; }
		public String getIE() { return IE; }
		public String getVNF() { return vNF; }
		public String getVICMS() { return vICMS; }
		public String getVST() { return vST; }
	}

	@Override
	public String getVersao() { return versao; }

	@Override
	public void setVersao(String versao) { this.versao = versao; }

	public String getDescEvento() { return descEvento; }
	public String getTpAutor() { return tpAutor; }

	public String getCOrgaoAutor() { return cOrgaoAutor; }
	public void setCOrgaoAutor(String cOrgaoAutor) { this.cOrgaoAutor = cOrgaoAutor; }

	public String getVerAplic() { return verAplic; }
	public void setVerAplic(String verAplic) { this.verAplic = verAplic; }

	public String getDhEmi() { return dhEmi; }
	public void setDhEmi(String dhEmi) { this.dhEmi = dhEmi; }

	public String getTpNF() { return tpNF; }
	public void setTpNF(String tpNF) { this.tpNF = tpNF; }

	public String getIE() { return IE; }
	public void setIE(String ie) { this.IE = ie; }

	public Dest getDest() { return dest; }
	public void setDest(Dest dest) { this.dest = dest; }
}
