package org.idempierelbr.nfs.nacional.xml;

/**
 * Dados do DPS (Declaração de Prestação de Serviço) já no formato final do
 * schema nacional v1.01 ou v1.02 (TCDPS / TCInfDPS). Não depende de nada do iDempiere,
 * o que permite testar o {@link DPSXmlWriter} isoladamente contra os XSDs.
 *
 * Campos null são opcionais e não são gravados no XML.
 */
public class DPSData {

	// --- DPS / infDPS ---
	/** Atributo versao de DPS (TVerNFSe: 1.01 ou 1.02) */
	public String versao = "1.01";
	/** Atributo Id de infDPS (TSIdDPS: DPS + 42 dígitos) */
	public String id;
	public String tpAmb;      // 1 - Produção; 2 - Homologação
	public String dhEmi;      // AAAA-MM-DDThh:mm:ss+hh:00
	public String verAplic;   // até 20 posições
	public String serie;      // até 5 dígitos
	public String nDPS;       // [1-9][0-9]{0,14}
	public String dCompet;    // AAAA-MM-DD
	public String tpEmit;     // 1 - Prestador; 2 - Tomador; 3 - Intermediário
	public String indDest;
	public String indFinal;
	public String cIndOp;
	public String cst;
	public String cClassTrib;
	public String cLocEmi;    // IBGE (7 dígitos)

	// --- subst (TCSubstituicao, opcional - grupo vem logo antes de "prest") ---
	public String chSubstda;  // chave da NFS-e substituída (50 caracteres)
	public String substCMotivo; // TSCodJustSubst: 01,02,03,04,05,99
	public String substXMotivo; // opcional, 15 a 255 caracteres

	// --- prest ---
	public String prestCNPJ;
	public String prestCPF;
	public String prestIM;
	public String opSimpNac;      // 1 - Não optante; 2 - MEI; 3 - ME/EPP
	public String regApTribSN;    // só quando opSimpNac = 3
	public String regEspTrib;     // 0 - Nenhum ...

	// --- toma (opcional) ---
	public String tomaCNPJ;
	public String tomaCPF;
	public String tomaNome;
	public Endereco tomaEnd;

	// --- serv ---
	public String cLocPrestacao;
	public String cTribNac;       // 6 dígitos
	public String cTribMun;       // 3 dígitos (opcional)
	public String xDescServ;
	public String cNBS;           // 9 dígitos (opcional)

	// --- valores ---
	public String vServ;
	public String vDescIncond;
	public String vDescCond;
	public String tribISSQN;      // 1 tributável; 2 imunidade; 3 exportação; 4 não incidência
	public String tpImunidade;    // opcional
	public String tpRetISSQN;     // 1 não retido; 2 retido tomador; 3 retido intermediário
	public String pAliq;          // opcional, até 9.99
	public String indTotTrib = "0";

	/** Endereço nacional (TCEndereco com endNac) */
	public static class Endereco {
		public String cMun;
		public String cep;
		public String xLgr;
		public String nro;
		public String xCpl;
		public String xBairro;
	}
}
