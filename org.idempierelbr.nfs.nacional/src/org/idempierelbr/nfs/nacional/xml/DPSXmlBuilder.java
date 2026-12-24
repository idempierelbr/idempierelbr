package org.idempierelbr.nfs.nacional.xml;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MCity;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MProduct;
import org.compiere.model.MSysConfig;
import org.idempierelbr.base.model.MLBRDocLineDetails;
import org.idempierelbr.base.model.MLBRDocLineISSQN;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.base.model.X_LBR_DocLine_ISSQN;
import org.idempierelbr.base.model.X_LBR_NFS;

/**
 * Lê os dados de uma {@link MLBRNFS} e monta o DPS conforme o schema nacional
 * v1.01 (DPS_v1.01.xsd e tiposComplexos_v1.01.xsd).
 *
 * Convenções do LBR usadas no mapeamento (as mesmas do módulo NF-e):
 *  - C_Location: Address1 = logradouro, Address2 = número, Address3 = bairro,
 *    Address4 = complemento; município via C_City.LBR_CityCode (IBGE)
 *  - CNPJ/CPF: colunas LBR_CNPJ / LBR_CPF do C_BPartner
 *  - Inscrição municipal: LBR_CCM do C_BPartner
 *  - Regime: MSysConfig LBR_ICMS_REGIME (SN = Simples, TN = normal), com
 *    ajustes específicos do padrão nacional (todos opcionais, por org):
 *      LBR_NFSE_NAC_OPSIMPNAC   AUTO pelo regime de ICMS, 1 não optante, 2 MEI, 3 ME/EPP
 *      LBR_NFSE_NAC_REGAPTRIBSN 1, 2 ou 3 (só para ME/EPP; padrão 1)
 *      LBR_NFSE_NAC_REGESPTRIB  0 a 6 ou 9 (regime especial de tributação; padrão 0)
 *  - Ambiente: coluna LBR_NFeEnv do tipo de documento (1 = produção, 2 = homologação)
 *  - Substituição: chave de 50 dígitos, motivo e justificativa próprios da nota.
 *  - Serviço/ISSQN: MLBRDocLineISSQN da linha (LBR_DocLine_Details)
 */
public class DPSXmlBuilder {

	private static final DateTimeFormatter DH_EMI = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx");

	private static final Set<String> MOTIVOS_SUBSTITUICAO = Set.of(
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_DesenquadramentoDeNFS_EDoSimplesNacional,
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_EnquadramentoDeNFS_ENoSimplesNacional,
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_InclusãoRetroativaDeImunidadeIsençãoParaNFS_E,
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_ExclusãoRetroativaDeImunidadeIsençãoParaNFS_E,
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_RejeiçãoDeNFS_EPeloTomadorOuPeloIntermediárioSeResponsávelPeloRecolhimentoDoTributo,
			X_LBR_NFS.LBR_NFSESUBSTMOTIVO_Outros);

	private final MLBRNFS nfs;

	public DPSXmlBuilder(MLBRNFS nfs) {
		this.nfs = nfs;
	}

	/** Gera o XML do DPS, ainda SEM assinatura. */
	public String build() {
		return DPSXmlWriter.toXml(buildData());
	}

	public DPSData buildData() {

		DPSData d = new DPSData();

		// ---- ambiente ----
		d.tpAmb = getAmbiente(nfs);

		// ---- identificacao ----
		// Data/hora recuada 1 minuto para evitar rejeicao por relogio local adiantado
		d.dhEmi = OffsetDateTime.now().withNano(0).minusMinutes(1).format(DH_EMI);
		d.verAplic = "idempierelbr-1.0";
		preencherIdentificacao(d);
		d.dCompet = nfs.getDateDoc().toLocalDateTime().toLocalDate().toString();
		d.tpEmit = "1"; // emitido pelo prestador

		// ---- prestador ----
		MOrgInfo orgInfo = MOrgInfo.get(nfs.getCtx(), nfs.getAD_Org_ID(), nfs.get_TrxName());
		d.cLocEmi = cityCode(new MLocation(nfs.getCtx(), orgInfo.getC_Location_ID(), nfs.get_TrxName()),
				"Prestador");

		MBPartner prestador = getPrestador(nfs);
		String cnpj = digits(prestador.get_ValueAsString("LBR_CNPJ"));
		String cpf = digits(prestador.get_ValueAsString("LBR_CPF"));
		String inscricaoPrestador;
		String tipoInscricao;
		if (cnpj.length() == 14) {
			d.prestCNPJ = cnpj;
			inscricaoPrestador = cnpj;
			tipoInscricao = "2"; // TODO confirmar código (assumido 1 = CPF, 2 = CNPJ)
		} else if (cpf.length() == 11) {
			d.prestCPF = cpf;
			inscricaoPrestador = cpf;
			tipoInscricao = "1";
		} else
			throw new AdempiereException("Prestador sem CNPJ/CPF válido (LBR_CNPJ / LBR_CPF)");

		String im = prestador.get_ValueAsString("LBR_CCM").replaceAll("[^0-9A-Za-z]", "");
		if (!im.isEmpty())
			d.prestIM = im.length() > 15 ? im.substring(0, 15) : im;

		// Não enviamos xNome/end/fone/email do prestador: são opcionais no schema
		// e, quando o prestador emite, o ADN os obtém do cadastro nacional.

		fillRegime(d);

		d.id = DPSXmlWriter.buildId(d.cLocEmi, tipoInscricao, inscricaoPrestador, d.serie, d.nDPS);

		preencherSubstituicao(d);

		// ---- tomador ----
		fillTomador(d);

		// ---- serviço e valores ----
		fillServicoValores(d);

		return d;
	}

	private void preencherIdentificacao(DPSData d) {
		String serie = nfs.getLBR_RPSSerie();
		String numero = nfs.getLBR_RPSNumero();
		if (serie == null || !serie.matches("[0-9]{1,5}"))
			throw new AdempiereException("Informe uma série de DPS com 1 a 5 dígitos.");
		if (numero == null || !numero.matches("[0-9]{1,15}") || numero.matches("0+"))
			throw new AdempiereException("Informe um número de DPS positivo com até 15 dígitos.");
		d.serie = serie;
		d.nDPS = numero.replaceFirst("^0+", "");
	}

	/** TSChaveNFSe, TSCodJustSubst e TSMotivo de tiposSimples_v1.01.xsd. */
	private void preencherSubstituicao(DPSData d) {
		String chave = nfs.getLBR_NFSeSubstituida();
		String codigo = nfs.getLBR_NFSeSubstMotivo();
		String texto = nfs.getLBR_NFSeSubstJustificativa();
		if ((chave == null || chave.isEmpty()) && (codigo == null || codigo.isEmpty())
				&& (texto == null || texto.isBlank()))
			return;
		if (chave == null || !chave.matches("[0-9]{50}"))
			throw new AdempiereException("Informe os 50 dígitos da chave da NFS-e a substituir.");
		if (codigo == null || !MOTIVOS_SUBSTITUICAO.contains(codigo))
			throw new AdempiereException("Selecione o motivo da substituição (01 a 05 ou 99).");
		if (texto == null || !texto.trim().matches("[ -ÿ]{15,255}"))
			throw new AdempiereException("Informe a justificativa da substituição com 15 a 255 caracteres, sem quebras de linha.");
		d.chSubstda = chave;
		d.substCMotivo = codigo;
		d.substXMotivo = texto.trim();
	}

	private void fillTomador(DPSData d) {

		MBPartner bp = new MBPartner(nfs.getCtx(), nfs.getC_BPartner_ID(), nfs.get_TrxName());
		String cnpj = digits(bp.get_ValueAsString("LBR_CNPJ"));
		String cpf = digits(bp.get_ValueAsString("LBR_CPF"));

		if (cnpj.length() == 14)
			d.tomaCNPJ = cnpj;
		else if (cpf.length() == 11)
			d.tomaCPF = cpf;
		else
			return; // tomador sem documento: bloco toma é opcional no schema

		d.tomaNome = bp.getName();

		if (nfs.getC_BPartner_Location_ID() > 0) {
			MLocation loc = new MBPartnerLocation(nfs.getCtx(), nfs.getC_BPartner_Location_ID(), nfs.get_TrxName())
					.getLocation(false);

			if (loc.getC_Country_ID() != MLBRNFS.BRAZIL)
				throw new AdempiereException("Tomador no exterior ainda não suportado (endExt/NIF)");

			DPSData.Endereco e = new DPSData.Endereco();
			e.cMun = cityCode(loc, "Tomador");
			e.cep = digits(loc.getPostal());
			e.xLgr = required(loc.getAddress1(), "Tomador: logradouro (Address1)");
			e.nro = required(loc.getAddress2(), "Tomador: número (Address2)");
			e.xBairro = required(loc.getAddress3(), "Tomador: bairro (Address3)");
			e.xCpl = loc.getAddress4() == null || loc.getAddress4().trim().isEmpty() ? null : loc.getAddress4().trim();
			if (e.cep.length() != 8)
				throw new AdempiereException("Tomador: CEP deve ter 8 dígitos");
			d.tomaEnd = e;
		}
	}

	private void fillServicoValores(DPSData d) {

		MLBRDocLineDetails details = MLBRDocLineDetails.getOfPO(nfs);
		if (details == null)
			throw new AdempiereException("NFS sem detalhes de linha (LBR_DocLine_Details)");
		MLBRDocLineISSQN[] issqns = MLBRDocLineISSQN.getOfDetails(details);
		if (issqns.length == 0)
			throw new AdempiereException("NFS sem ISSQN calculado (LBR_DocLine_ISSQN)");
		// O DPS descreve um único serviço (um cTribNac, uma alíquota). Várias
		// linhas de ISSQN só são aceitas se forem a mesma tributação.
		MLBRDocLineISSQN issqn = issqns[0];
		for (int i = 1; i < issqns.length; i++) {
			MLBRDocLineISSQN o = issqns[i];
			if (!Objects.equals(o.getLBR_ServiceCodeOfCity(), issqn.getLBR_ServiceCodeOfCity())
					|| !Objects.equals(o.getLBR_CodigoNBS(), issqn.getLBR_CodigoNBS())
					|| !Objects.equals(o.getLBR_ServiceCode(), issqn.getLBR_ServiceCode())
					|| !Objects.equals(o.getLBR_ServiceType(), issqn.getLBR_ServiceType())
					|| !Objects.equals(o.getLBR_ISS_Chargeability(), issqn.getLBR_ISS_Chargeability())
					|| o.isLBR_HasWithHold() != issqn.isLBR_HasWithHold()
					|| !Objects.equals(o.getLBR_ResponsavelRetencao(), issqn.getLBR_ResponsavelRetencao())
					|| o.getLBR_IncidenceCity_ID() != issqn.getLBR_IncidenceCity_ID()
					|| compare(o.getLBR_TaxRate(), issqn.getLBR_TaxRate()) != 0)
				throw new AdempiereException("O DPS do padrão nacional comporta um único serviço, mas as linhas de ISSQN "
						+ "desta NFS tem tributações diferentes (código de serviço, código municipal, NBS, exigibilidade, retenção, município de "
						+ "incidência ou alíquota). Emita uma NFS-e para cada serviço.");
		}

		// -- local da prestação: município de incidência, ou o do prestador
		d.cLocPrestacao = d.cLocEmi;
		if (issqn.getLBR_IncidenceCity_ID() > 0) {
			String code = new MCity(nfs.getCtx(), issqn.getLBR_IncidenceCity_ID(), nfs.get_TrxName())
					.get_ValueAsString("LBR_CityCode");
			if (code != null && !code.trim().isEmpty())
				d.cLocPrestacao = leftPad(digits(code), 7);
		}

		// -- código de tributação nacional (6 dígitos)
		d.cTribNac = digits(issqn.getLBR_ServiceCode());
		if (d.cTribNac.length() != 6)
			d.cTribNac = digits(issqn.getLBR_ServiceType());
		if (d.cTribNac.length() != 6)
			throw new AdempiereException("Informe o código de tributação nacional (6 dígitos: item + subitem + desdobro da LC 116) "
					+ "em LBR_ServiceCode (ISSQN da linha)");

		String cTribMun = digits(issqn.getLBR_ServiceCodeOfCity());
		if (cTribMun.matches("[0-9]{3}"))
			d.cTribMun = cTribMun;
		String nbs = digits(issqn.getLBR_CodigoNBS());
		if (nbs.length() == 9)
			d.cNBS = nbs;

		String desc = nfs.getDescription();
		if (desc == null || desc.trim().isEmpty()) {
			if (nfs.getM_Product_ID() > 0)
				desc = new MProduct(nfs.getCtx(), nfs.getM_Product_ID(), nfs.get_TrxName()).getName();
		}
		desc = required(desc, "Descrição do serviço");
		d.xDescServ = desc.length() > 2000 ? desc.substring(0, 2000) : desc;

		// -- valores
		BigDecimal gross = details.getLBR_GrossAmt();
		if (gross == null || gross.signum() <= 0)
			gross = nfs.getTotalLines();
		if (gross == null || gross.signum() <= 0)
			throw new AdempiereException("Valor do serviço deve ser maior que zero");
		d.vServ = money(gross);
		BigDecimal descIncond = BigDecimal.ZERO;
		BigDecimal descCond = BigDecimal.ZERO;
		for (MLBRDocLineISSQN i : issqns) {
			if (i.getLBR_UncondDiscountAmt() != null)
				descIncond = descIncond.add(i.getLBR_UncondDiscountAmt());
			if (i.getLBR_CondDiscountAmt() != null)
				descCond = descCond.add(i.getLBR_CondDiscountAmt());
		}
		if (descIncond.signum() > 0)
			d.vDescIncond = money(descIncond);
		if (descCond.signum() > 0)
			d.vDescCond = money(descCond);

		// -- tributação do ISSQN
		String charge = issqn.getLBR_ISS_Chargeability();
		if (X_LBR_DocLine_ISSQN.LBR_ISS_CHARGEABILITY_Exigivel.equals(charge))
			d.tribISSQN = "1";
		else if (X_LBR_DocLine_ISSQN.LBR_ISS_CHARGEABILITY_NaoIncidencia.equals(charge))
			d.tribISSQN = "4";
		else if (X_LBR_DocLine_ISSQN.LBR_ISS_CHARGEABILITY_Exportacao.equals(charge))
			d.tribISSQN = "3";
		else
			throw new AdempiereException("Exigibilidade do ISS (LBR_ISS_Chargeability = " + charge
					+ ") ainda não mapeada para o padrão nacional (imunidade, isenção e exigibilidade suspensa exigem dados adicionais)");

		// -- retenção
		if (!issqn.isLBR_HasWithHold())
			d.tpRetISSQN = "1";
		else if (X_LBR_DocLine_ISSQN.LBR_RESPONSAVELRETENCAO_Tomador.equals(issqn.getLBR_ResponsavelRetencao()))
			d.tpRetISSQN = "2";
		else if (X_LBR_DocLine_ISSQN.LBR_RESPONSAVELRETENCAO_Intermediário.equals(issqn.getLBR_ResponsavelRetencao()))
			d.tpRetISSQN = "3";
		else
			throw new AdempiereException("ISS retido: informe o responsável pela retenção (LBR_ResponsavelRetencao)");

		// -- alíquota (não informada quando o ISSQN é apurado dentro do Simples Nacional / MEI)
		boolean issNoSimples = "2".equals(d.opSimpNac) || ("3".equals(d.opSimpNac) && "1".equals(d.regApTribSN));
		if ("1".equals(d.tribISSQN) && !issNoSimples) {
			BigDecimal rate = issqn.getLBR_TaxRate();
			if (rate == null || rate.signum() <= 0 || rate.compareTo(BigDecimal.TEN) >= 0)
				throw new AdempiereException("Alíquota do ISS (LBR_TaxRate) deve estar entre 0,01 e 9,99");
			d.pAliq = money(rate);
		}
	}

	/** Regime de tributação do prestador (regTrib) */
	private void fillRegime(DPSData d) {

		int client = nfs.getAD_Client_ID();
		int org = nfs.getAD_Org_ID();

		// AUTO é interno. TSOpSimpNac (v1.01) aceita apenas 1, 2 e 3 na DPS.
		String opSimpNac = MSysConfig.getValue("LBR_NFSE_NAC_OPSIMPNAC", "AUTO", client, org).trim();
		if (opSimpNac.isEmpty() || "AUTO".equalsIgnoreCase(opSimpNac)) {
			String regime = MSysConfig.getValue("LBR_ICMS_REGIME", "TN", client, org);
			opSimpNac = "SN".equals(regime) ? "3" : "1"; // ME/EPP ou não optante
		}
		if (!opSimpNac.matches("[123]"))
			throw new AdempiereException("Informe AUTO, 1 (não optante), 2 (MEI) ou 3 (ME/EPP) em LBR_NFSE_NAC_OPSIMPNAC.");
		d.opSimpNac = opSimpNac;

		if ("3".equals(opSimpNac)) {
			String regAp = MSysConfig.getValue("LBR_NFSE_NAC_REGAPTRIBSN", "1", client, org).trim();
			if (!regAp.matches("[123]"))
				throw new AdempiereException("LBR_NFSE_NAC_REGAPTRIBSN deve ser 1, 2 ou 3");
			d.regApTribSN = regAp;
		}

		String regEsp = MSysConfig.getValue("LBR_NFSE_NAC_REGESPTRIB", "0", client, org).trim();
		if (!regEsp.matches("[0-69]"))
			throw new AdempiereException("LBR_NFSE_NAC_REGESPTRIB deve ser de 0 a 6 ou 9");
		d.regEspTrib = regEsp;
	}

	// ------------------------------------------------------------------

	/**
	 * Ambiente (1 = produção, 2 = homologação), da coluna LBR_NFeEnv do tipo
	 * de documento - o mesmo campo usado pelo NF-e. Usa o tipo de documento
	 * alvo (o mesmo de {@link MLBRNFS#getNFSConfig()}), pois o C_DocType_ID
	 * pode ainda não estar preenchido num documento em rascunho.
	 */
	public static String getAmbiente(MLBRNFS nfs) {
		int docTypeId = nfs.getC_DocTypeTarget_ID() > 0 ? nfs.getC_DocTypeTarget_ID() : nfs.getC_DocType_ID();
		if (docTypeId <= 0)
			throw new AdempiereException("NFS sem tipo de documento definido");
		String env = MDocType.get(nfs.getCtx(), docTypeId).get_ValueAsString("LBR_NFeEnv");
		if (!"1".equals(env) && !"2".equals(env))
			throw new AdempiereException("Ambiente (LBR_NFeEnv) do tipo de documento deve ser 1 (produção) ou 2 (homologação)");
		return env;
	}

	/** Parceiro vinculado a organização (prestador), com mensagem clara se faltar */
	public static MBPartner getPrestador(MLBRNFS nfs) {
		MBPartner prestador = nfs.getPrestador();
		if (prestador == null)
			throw new AdempiereException("Organização sem parceiro de negócio vinculado (prestador). "
					+ "Vincule um parceiro a organização para emitir a NFS-e.");
		return prestador;
	}

	private static int compare(BigDecimal a, BigDecimal b) {
		return (a == null ? BigDecimal.ZERO : a).compareTo(b == null ? BigDecimal.ZERO : b);
	}

	private String cityCode(MLocation loc, String quem) {
		if (loc.getC_City_ID() <= 0)
			throw new AdempiereException(quem + ": cidade (C_City) não definida no endereço");
		String code = digits(new MCity(nfs.getCtx(), loc.getC_City_ID(), nfs.get_TrxName())
				.get_ValueAsString("LBR_CityCode"));
		if (code.isEmpty())
			throw new AdempiereException(quem + ": cidade sem código IBGE (LBR_CityCode)");
		return leftPad(code, 7);
	}

	private static String required(String s, String campo) {
		if (s == null || s.trim().isEmpty())
			throw new AdempiereException(campo + " não informado");
		return s.trim();
	}

	private static String money(BigDecimal v) {
		return v.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	public static String digits(String s) {
		return s == null ? "" : s.replaceAll("[^0-9]", "");
	}

	private static String leftPad(String s, int size) {
		StringBuilder sb = new StringBuilder();
		for (int i = s.length(); i < size; i++)
			sb.append('0');
		return sb.append(s).toString();
	}

}
