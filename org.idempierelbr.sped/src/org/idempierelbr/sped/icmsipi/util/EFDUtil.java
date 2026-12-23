package org.idempierelbr.sped.icmsipi.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.model.POWrapper;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Location;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MCity;
import org.compiere.model.MCountry;
import org.compiere.model.MElementValue;
import org.compiere.model.MLocation;
import org.compiere.model.MOrg;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MPaySchedule;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.base.model.MLBRCestNCMProd;
import org.idempierelbr.base.model.MLBRNCM;
import org.idempierelbr.base.util.AdempiereLBR;
import org.idempierelbr.base.util.BPartnerUtil;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.base.wrapper.I_W_AD_OrgInfo;
import org.idempierelbr.sped.icmsipi.bean.R0000;
import org.idempierelbr.sped.icmsipi.bean.R0001;
import org.idempierelbr.sped.icmsipi.bean.R0002;
import org.idempierelbr.sped.icmsipi.bean.R0005;
import org.idempierelbr.sped.icmsipi.bean.R0100;
import org.idempierelbr.sped.icmsipi.bean.R0150;
import org.idempierelbr.sped.icmsipi.bean.R0190;
import org.idempierelbr.sped.icmsipi.bean.R0200;
import org.idempierelbr.sped.icmsipi.bean.R0400;
import org.idempierelbr.sped.icmsipi.bean.R0460;
import org.idempierelbr.sped.icmsipi.bean.R0500;
import org.idempierelbr.sped.icmsipi.bean.R1001;
import org.idempierelbr.sped.icmsipi.bean.R1010;
import org.idempierelbr.sped.icmsipi.bean.R1600;
import org.idempierelbr.sped.icmsipi.bean.RB001;
import org.idempierelbr.sped.icmsipi.bean.RC001;
import org.idempierelbr.sped.icmsipi.bean.RC100;
import org.idempierelbr.sped.icmsipi.bean.RC120;
import org.idempierelbr.sped.icmsipi.bean.RC170;
import org.idempierelbr.sped.icmsipi.bean.RC190;
import org.idempierelbr.sped.icmsipi.bean.RC195;
import org.idempierelbr.sped.icmsipi.bean.RC500;
import org.idempierelbr.sped.icmsipi.bean.RC590;
import org.idempierelbr.sped.icmsipi.bean.RD001;
import org.idempierelbr.sped.icmsipi.bean.RD100;
import org.idempierelbr.sped.icmsipi.bean.RD110;
import org.idempierelbr.sped.icmsipi.bean.RD190;
import org.idempierelbr.sped.icmsipi.bean.RD500;
import org.idempierelbr.sped.icmsipi.bean.RD590;
import org.idempierelbr.sped.icmsipi.bean.RE001;
import org.idempierelbr.sped.icmsipi.bean.RE100;
import org.idempierelbr.sped.icmsipi.bean.RE110;
import org.idempierelbr.sped.icmsipi.bean.RE111;
import org.idempierelbr.sped.icmsipi.bean.RE116;
import org.idempierelbr.sped.icmsipi.bean.RE200;
import org.idempierelbr.sped.icmsipi.bean.RE210;
import org.idempierelbr.sped.icmsipi.bean.RE250;
import org.idempierelbr.sped.icmsipi.bean.RE500;
import org.idempierelbr.sped.icmsipi.bean.RE510;
import org.idempierelbr.sped.icmsipi.bean.RE520;
import org.idempierelbr.sped.icmsipi.bean.RE530;
import org.idempierelbr.sped.icmsipi.bean.RG001;
import org.idempierelbr.sped.icmsipi.bean.RH001;
import org.idempierelbr.sped.icmsipi.bean.RH005;
import org.idempierelbr.sped.icmsipi.bean.RH010;
import org.idempierelbr.sped.icmsipi.bean.RK001;
import org.idempierelbr.sped.model.MLBRFactFiscal;
import org.idempierelbr.sped.model.MLBRFiscalDoc;
import org.idempierelbr.sped.model.MLBRSPEDOptions;
import org.idempierelbr.sped.model.MLBRTaxAssessment;
import org.idempierelbr.sped.model.X_LBR_TaxAssessmentLine;


/**
 * Utilitarios para o EFD
 * 
 * @author Mario Grigioni, mgrigioni
 * @version $Id: EFDUtil.java, 20/01/2011, 09:50:00, mgrigioni
 * 
 * @author Pablo Boff Pigozzo
 * @version $ 08/08/2012, 15:30 pablobp4 $
 * 
 * @author Priscila Pinheiro, Kenos
 * @version $ 02/02/2013, 15:30 ppinheiro $
 */
public class EFDUtil {

	/**
	 * Logger
	 */
	private static CLogger log = CLogger.getCLogger(EFDUtil.class);

	private static final String COD_FIN = "0"; 		// Remessa do Arquivo Original
	private static final String IND_PERFIL = "A"; 	// Perfil A
	private static final String COD_DOC_IMP = "0"; 	// Declaração de Importacao
	private static final String COD_DOC_IMP_DUIMP = "2"; 	// Declaração Única de Importação (DUIMP)
	private static final String IND_APUR = "0"; 	// Mensal (IPI - RC170)
	private static final String COD_MUN_EXTERIOR = "9999999"; 	// Município no exterior
	private static final String COD_OBS_SEM_CREDITO = "1"; 	// ICMS ST e IPI sem direito a crédito

	// Situações de NF-e cancelada na SEFAZ
	private static final List<String> NFE_STATUS_CANCELADA = Arrays.asList("101", "151", "155");

	// Modelos com a série em três posições no C100 e no D100
	private static final List<String> MODELOS_SERIE_3 = Arrays.asList("55", "65", "57", "67");

	// Código da natureza da conta/grupo de contas
	public static final String CONTA_ATIVO        = "01";
	public static final String CONTA_PASSIVO      = "02";
	public static final String PATRIMONIO_LIQUIDO = "03";
	public static final String CONTA_RESULTADO    = "04";
	public static final String CONTA_COMPENSACAO  = "05";
	public static final String OUTRAS             = "09";
	
	
	// 
	private static List<String> CFOP_DEVOL_ST = new ArrayList<String>(Arrays.asList("1410", "1411", "1414", "1415", "1660", 
			"1661", "1662", "2410", "2411", "2414", "2415", "2660", "2661", "2662"));
	

	/**
	 * Versão do leiaute do período, pela tabela 3.1.1 da NT EFD ICMS IPI 2026.001
	 * 
	 * @param dateFrom início do período
	 * @return 020 em 2026 e 021 a partir de 01/01/2027
	 */
	public static String getCOD_VER(Timestamp dateFrom)
	{
		int year = dateFrom.toLocalDateTime().getYear();
		if (year < 2026)
			throw new AdempiereException("A EFD ICMS/IPI só é gerada para períodos a partir de 01/01/2026 (leiaute 020)");
		
		return year == 2026 ? "020" : "021";
	}
	
	
	/**
	 * Verificar se é CFOP de devolução
	 * 
	 * Utilizado para apurar ST
	 *
	 *@param CFOP
	 */
	public static boolean isCFOPDevolST(String CFOP)
	{
		// 
		CFOP = TextUtil.toNumeric(CFOP);
		
		//
		for (String x : CFOP_DEVOL_ST)
			if(x.equals(CFOP))
				return true;
			
		// 
		return false;
		
	}
	
	
	/**
	 * Retornar o bloco de registro ao qual o modelo de documento pertence
	 * 
	 * @param nfModel
	 * @return C100, C400, C500, D100, D500
	 */
	public static String getBlocoNFModel(String nfModel) {

		
		//
		String nfReg = "";
		
		/*
		 * BLOCO C100 - Nota Fiscal Produto
		 */
		if (nfModel.equals("01") || nfModel.equals("1B")
				|| nfModel.equals("04") || nfModel.equals("55")
				|| nfModel.equals("65")) {
			nfReg = "C100";
		}

		/*
		 * BLOCO C400 - Cupom Fiscal
		 */
		else if (nfModel.equals("02") || nfModel.equals("2D")) {
			nfReg = "C400";
		}

		/*
		 * BLOCO C500 - Nota Fiscal Energia Elétrica
		 */
		else if (nfModel.equals("06") || nfModel.equals("28")
				|| nfModel.equals("29")) {
			nfReg = "C500";
		}

		/*
		 * BLOCO D100 - Serviço de Transporte
		 */
		else if (nfModel.equals("07") || nfModel.equals("08")
				|| nfModel.equals("8B") || nfModel.equals("09")
				|| nfModel.equals("10") || nfModel.equals("11")
				|| nfModel.equals("26") || nfModel.equals("27")
				|| nfModel.equals("57")) {
			nfReg = "D100";
		}

		/*
		 * BLOCO D500 - Serviço de Telecomunicações
		 */
		else if (nfModel.equals("21") || nfModel.equals("22")) {
			nfReg = "D500";
		}

		return nfReg;

	} // getNFHeaderReg
	
	
	
	/**
	 * Tratar NF Model. 
	 * 
	 * Obs: Se o modelo do documento fiscal é null ou vazio, então
	 * verificar se é NF-e, se sim, colocar 55 NF-e, senão, colocar 01 NF Normal  
	 * 
	 * @param nfModel
	 * @param nfID
	 * @return
	 */
	public static String getCOD_MOD(MLBRFactFiscal factFiscal)
	{
		//
		String nfModel = factFiscal.getLBR_NFeModel();
		
		//
		if (nfModel == null || nfModel.isEmpty())
		{
			if(factFiscal.getLBR_NFeID() != null && !factFiscal.getLBR_NFeID().isEmpty())
				nfModel = "55"; // NF-e
			else
				nfModel = "01"; // NF
		}
		
		return nfModel;
	}

	
	/**
	 * Retornar Código do Participante
	 * 
	 * TODO: VERIFICAR FORMA DE DEIXÁ-LO UNICO MESMO COM MAIS DE UM ENDERECO
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static String getCOD_PART(MLBRFactFiscal factFiscal) throws Exception
	{
		
		// Código do PN
		return TextUtil.retiraEspecial(factFiscal.getC_BPartner().getValue());
		
	}
	
	
	/**
	 * Retornar Código da Situação do Documento
	 * 
	 * Tabela 4.1.2
	 * 
	 * Utilizado o código '08' para regime especial ou norma específica 
	 * de acordo com o manual do SPED, descrição do registro C100. 
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static String getCOD_SIT(MLBRFactFiscal factFiscal) throws Exception
	{
		return getCOD_SIT(factFiscal.getLBR_NFeStatus(), factFiscal.isNFeNotAuthorized(), factFiscal.getLBR_CFOP_Value());
	}
	
	/**
	 * Retornar Código da Situação do Documento
	 * 
	 * @param nfeStatus situação na SEFAZ. O documento de terceiro pode ter sido lançado sem ela
	 * @param isNotAuthorized {@link MLBRFactFiscal#isNFeNotAuthorized()}, o mesmo critério da apuração
	 * @param CFOP
	 * @return código da tabela 4.1.2 ou null para não escriturar o documento
	 */
	public static String getCOD_SIT(String nfeStatus, boolean isNotAuthorized, String CFOP)
	{
		// cancelados
		if (nfeStatus != null && NFE_STATUS_CANCELADA.contains(nfeStatus.trim()))
			return "02";
		
		// rejeitados, sem transmissão e denegados. O código 04 só valeu até 31/12/2022
		if (isNotAuthorized)
			return null;
		
		// regime especial ou norma especifica. CFOP 5/6.929
		if (isCFOPCupom(CFOP))
			return "08";
		
		return "00";
	}
	
	/**
	 * Verificar se é CFOP de nota emitida em substituição ao cupom fiscal ou à NFC-e. O imposto já foi
	 * debitado no cupom, e a nota não entra na apuração
	 * 
	 * @param CFOP
	 */
	public static boolean isCFOPCupom(String CFOP)
	{
		String value = TextUtil.toNumeric(CFOP);
		return value.equals("5929") || value.equals("6929");
	}
	
	
	/**
	 * Retornar o Indicador de Frete
	 * 
	 * Obs.: A partir de 01/01/2012 passará a ser: Indicador do tipo do frete:
	 * 0- Por conta do emitente;
	 * 1- Por conta do destinatário/remetente;
	 * 2- Por conta de terceiros; 
	 * 9- Sem cobrança de frete.
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static String getIND_FRT(MLBRFactFiscal factFiscal) throws Exception
	{
		// null = sem frete
		if(factFiscal.getLBR_NFeModShipping() == null)
			return "9";
		

		return factFiscal.getLBR_NFeModShipping();
		
	}
	
	
	/**
	 * Retornar o Indicador de Pgto
	 * 
	 * 0- À vista;
	 * 1- A prazo;
	 * 2 - Outros
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static String getIND_PGTO(MLBRFactFiscal factFiscal) throws Exception
	{
		// sem fatura - ???
		if(factFiscal.getC_Invoice_ID() <= 0)
			// considera a vista
			return "0";
		
		// condição de pgto da fatura
		MPaymentTerm pt = new MPaymentTerm(factFiscal.getCtx(), 
				factFiscal.getC_Invoice().getC_PaymentTerm_ID(), 
				factFiscal.get_TrxName());
		MPaySchedule[] pts = pt.getSchedule(false);
		
		// se tiver dias devidos e/ou parcelas, então é a prazo
		if (pt.getNetDays() > 0	|| (pts != null && pts.length > 0))
			return "1";
		
		//
		return "0";
		
	}
	
	
	/**
	 * Retornar a Série da NF
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static String getSER(MLBRFactFiscal factFiscal) throws Exception
	{
		return getSER(factFiscal.getLBR_NFeSerie(), getCOD_MOD(factFiscal));
	}
	
	/**
	 * Retornar a Série do documento
	 * 
	 * @param serie série do documento
	 * @param COD_MOD modelo do documento
	 * @return série; na NF-e, na NFC-e e no CT-e, com três posições, e 000 quando não há série
	 */
	public static String getSER(String serie, String COD_MOD)
	{
		if (MODELOS_SERIE_3.contains(COD_MOD))
			return TextUtil.lPad(serie, 3);
		
		return serie != null ? serie : "";
	}
	
	/**
	 * Retornar o código de natureza da conta de acordo com o tipo no sistema
	 * 
	 * Código da natureza da conta/grupo de contas: 
	 * 01 - Contas de ativo;
	 * 02 - Contas de passivo;
	 * 03 - Patrimônio líquido;
	 * 04 - Contas de resultado;
	 * 05 - Contas de compensação; 
	 * 09 - Outras.
	 * 
	 * @param accountType
	 * @return
	 */
	public static String getCOD_NAT(String accountType){
		
		if (accountType == null || accountType.isEmpty())
			return OUTRAS;
		
		if (accountType.equals(MElementValue.ACCOUNTTYPE_Asset))
			return CONTA_ATIVO;
		
		if (accountType.equals(MElementValue.ACCOUNTTYPE_Liability))
			return CONTA_PASSIVO;
		
		if (accountType.equals(MElementValue.ACCOUNTTYPE_OwnerSEquity))
			return PATRIMONIO_LIQUIDO;
		
		if (accountType.equals(MElementValue.ACCOUNTTYPE_Revenue))
			return CONTA_RESULTADO;
		
		if (accountType.equals(MElementValue.ACCOUNTTYPE_Expense))
			return CONTA_RESULTADO;
		
		return OUTRAS;
	} //getCOD_NAT
	
	
	/**
	 * Verificar necessidade de criar o registros 0150, 0190, 0200
	 * 
	 *  Obs.: Se o registro RC100, ou RD100 for Cancelado, Denegado, Inutilizado, 
	 *  Emitido em Regime Especial ou de Emissão Própria, não é necessário
	 *  preencher os registros filhos. OBSERVAR EXCEÇÕES DOS REGISTROS RC100 E D100
	 * 
	 * @param factFiscal Fato fiscal gerador do registro
	 * @param reg Registro que será gerado. Ex.: R0150, R0190...
	 * @return true/false
	 */
	public static boolean needCreateR0s(MLBRFactFiscal factFiscal, Class reg) throws Exception
	{
		
		// 
		if(factFiscal == null)
			return false;
		
		// header - C100, D100...
		String header = getBlocoNFModel(getCOD_MOD(factFiscal));
		
		// COD_SIT
		String COD_SIT = getCOD_SIT(factFiscal);
		
		// IsNF-e
		boolean isNFe = (factFiscal.getLBR_NFeID() != null && !factFiscal.getLBR_NFeID().isEmpty()) && factFiscal.isLBR_IsDocIssuedByOrg();
		
		// C100
		if(header.equals("C100"))
		{
			/*
			 * Se for cancelada, denegada ou inutilizada, não deixar criar nada
			 */
			if(COD_SIT.equals("02") || COD_SIT.equals("03") || COD_SIT.equals("04") || COD_SIT.equals("05")) 
				return false;
				
			
			// NFC-e: só C100 e C190, sem o participante
			if(getCOD_MOD(factFiscal).equals("65"))
				return false;
			
			/*
			 * Se for em regime especial ou NF-e de emissão própria, criar só o Parceiro de Negócios
			 */
			if((COD_SIT.equals("08") || isNFe) && !reg.equals(R0150.class))
				return false;			
		}
		
		// D100
		else if(header.equals("D100"))
		{
			/*
			 * Se for cancelada, denegada ou inutilizada, não deixar criar nada
			 */
			if(COD_SIT.equals("02") || COD_SIT.equals("03") || COD_SIT.equals("04") || COD_SIT.equals("05")) 
				return false;
				
			
			/*
			 * Só a nota fiscal de serviço de transporte (07) tem itens (D110). Nos demais
			 * modelos, criar só o Parceiro de Negócios
			 */
			if((COD_SIT.equals("08") || !getCOD_MOD(factFiscal).equals("07")) && !reg.equals(R0150.class))
				return false;	
		}
		
		// C500, D500: sem itens, criar só o Parceiro de Negócios
		else if(!reg.equals(R0150.class))
			return false;

		// se não se enquadrar nas situações acima, criar registros
		return true;
	}
	
	
	/**
	 * REGISTRO 0000: ABERTURA DO ARQUIVO DIGITAL E IDENTIFICAÇÃO DA ENTIDADE
	 * 
	 * @param dateFrom
	 * @param dateTo
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */

	public static R0000 createR0000(Properties ctx, Timestamp dateFrom, Timestamp dateTo, int AD_Org_ID, String trxName) throws Exception {

		MOrgInfo oi = MOrgInfo.get(ctx, AD_Org_ID, trxName);
		MOrg org = new MOrg(ctx, oi.getAD_Org_ID(), trxName);
		MBPartner bpLinked2Org = new MBPartner( ctx , org.getLinkedC_BPartner_ID(trxName) , trxName );
		
		MLBRSPEDOptions spedOptions = MLBRSPEDOptions.getFromOrg(ctx, AD_Org_ID, trxName);
		
		if ( spedOptions == null ) {
			throw new AdempiereException("Não foi encontrado registro com as opções para o SPED da Organização");
		}
		
		//
		R0000 reg = new R0000();
		reg.setCOD_VER(getCOD_VER(dateFrom));
		reg.setCOD_FIN(COD_FIN);
		reg.setDT_INI(dateFrom);
		reg.setDT_FIN(dateTo);
		reg.setNOME( bpLinked2Org.getName() );
		reg.setCNPJ( TextUtil.removeCNPJMask(bpLinked2Org.get_ValueAsString("LBR_CNPJ")) );
		reg.setCPF(null);
		reg.setUF(oi.getC_Location().getC_Region().getName());
		reg.setIE( TextUtil.toNumeric(bpLinked2Org.get_ValueAsString("LBR_IE")) );

		//
		MCity city = new MCity(ctx, oi.getC_Location().getC_City_ID(), trxName);
		reg.setCOD_MUN(city.get_ValueAsString("lbr_CityCode"));
		
		//
		reg.setIM( TextUtil.toNumeric(bpLinked2Org.get_ValueAsString("LBR_CCM")) );
		reg.setSUFRAMA( TextUtil.toNumeric(bpLinked2Org.get_ValueAsString("LBR_Suframa")) );

		// Perfil de apresentação
		reg.setIND_PERFIL(spedOptions.getLBR_SPED_Profile());
		
		// 0 - Industria ou equiparado a Industrial / 1 - Outros
		reg.setIND_ATIV(  spedOptions.getLBR_SPED_Activity().equals("0") ? "0" : "1");

		// return
		return reg;
	}

	/**
	 * REGISTRO 0001: ABERTURA DO BLOCO 0
	 * 
	 * O bloco 0 tem sempre dados: o Guia Prático só aceita IND_MOV igual a 0
	 * 
	 * @return
	 * @throws Exception
	 */
	public static R0001 createR0001() throws Exception
	{
		R0001 reg = new R0001();
		reg.setIND_MOV("0");
		
		return reg;
	}
	
	/**
	 * REGISTRO 0002: CLASSIFICAÇÃO DO ESTABELECIMENTO INDUSTRIAL OU EQUIPARADO A INDUSTRIAL
	 * 
	 * @return registro ou null quando a atividade não é industrial ou falta a classificação
	 */
	public static R0002 createR0002(Properties ctx, int AD_Org_ID, String trxName) throws Exception
	{
		MLBRSPEDOptions spedOptions = MLBRSPEDOptions.getFromOrg(ctx, AD_Org_ID, trxName);
		if (!"0".equals(spedOptions.getLBR_SPED_Activity()) || spedOptions.getLBR_SPED_IndustrialClass() == null)
			return null;
		
		R0002 reg = new R0002();
		reg.setCLAS_ESTAB_IND(spedOptions.getLBR_SPED_IndustrialClass());
		
		return reg;
	}
	
	/**
	 * REGISTRO 0005: DADOS COMPLEMENTARES DA ENTIDADE
	 * 
	 * @param factFiscal
	 * @return
	 */
	public static R0005 createR0005(Properties ctx, int AD_Org_ID, String trxName) throws Exception
	{
		// 
		MOrg org = new MOrg(ctx, AD_Org_ID, trxName);
		MBPartner bpLinked2Org = new MBPartner( ctx , org.getLinkedC_BPartner_ID(trxName) , trxName );
		MOrgInfo oi = MOrgInfo.get(ctx, AD_Org_ID, trxName);

		I_C_Location location = oi.getC_Location();
		
		//
		R0005 reg = new R0005();
		reg.setFANTASIA( bpLinked2Org.getName2() != null
				? bpLinked2Org.getName2() : bpLinked2Org.getName() );
		reg.setCEP(location.getPostal());
		reg.setEND(location.getAddress1());
		reg.setNUM(location.getAddress2());
		reg.setCOMPL(location.getAddress4());
		reg.setBAIRRO(location.getAddress3());
		reg.setFONE(oi.getPhone());
		reg.setEMAIL(oi.getEMail());
		
		// return
		return reg;			
	}



	/**
	 * REGISTRO 0100: DADOS DO CONTABILISTA
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static R0100 createR0100(Properties ctx, int AD_Org_ID, String trxName) throws Exception
	{

		MLBRSPEDOptions spedOptions = MLBRSPEDOptions.getFromOrg(ctx, AD_Org_ID, trxName);
		
		// carregar contador e endereço
		if (spedOptions == null || spedOptions.getLBR_BP_Accountant_ID() <= 0)
			throw new AdempiereException("Informe o contador nas opções para o SPED da Organização");
		
		MBPartner bpContador = (MBPartner) spedOptions.getLBR_BP_Accountant();
		MBPartnerLocation bpcontLoc = bpContador.getPrimaryC_BPartner_Location();
		if (bpcontLoc == null)
			throw new AdempiereException("O contador das opções para o SPED não tem endereço: " + bpContador.getName());
		
		MLocation contLoc = new MLocation(ctx, bpcontLoc.getC_Location_ID(), trxName);

		// 
		R0100 reg = new R0100();
		reg.setNOME(bpContador.getName());
		reg.setCPF(bpContador.get_ValueAsString("lbr_CPF"));
		reg.setCRC(spedOptions.getLBR_CRC());
		reg.setCNPJ(bpContador.get_ValueAsString("lbr_CNPJ"));
		reg.setCEP(contLoc.getPostal());
		reg.setEND(contLoc.getAddress1());
		reg.setNUM(contLoc.getAddress2());
		reg.setCOMPL(contLoc.getAddress4());
		reg.setBAIRRO(contLoc.getAddress3());
		reg.setFONE(bpcontLoc.getPhone());
		reg.setFAX(bpcontLoc.getFax());
		
		// email
		if (bpContador.getPrimaryAD_User_ID() > 0) 
			reg.setEMAIL(MUser.get(ctx, bpContador.getPrimaryAD_User_ID()).getEMail());

		// código do municipio do IBGE
		reg.setCOD_MUN(BPartnerUtil.getCityCode(contLoc));

		//
		return reg;				
				
	} // createR0100
	
	
	
	/**
	 * REGISTRO 0150: TABELA DE CADASTRO DO PARTICIPANTE
	 * 
	 * @param factFiscal
	 * @return
	 * 
	 * @throws Exception
	 */
	public static R0150 createR0150(MLBRFactFiscal factFiscal) throws Exception
	{
		// verificar necessidade de criar esse registro
		if(!needCreateR0s(factFiscal, R0150.class))
			return null;
		
		R0150 reg = new R0150();
		reg.setCOD_PART(getCOD_PART(factFiscal));
		reg.setNOME(factFiscal.getName());
		reg.setCOD_PAIS(String.valueOf(factFiscal.getLBR_CountryCode()));
		
		// CPF/CNPJ
		if(TextUtil.removeCNPJMask(factFiscal.getLBR_CNPJ()).length() == 11)
			reg.setCPF(factFiscal.getLBR_CNPJ());
		else
			reg.setCNPJ(factFiscal.getLBR_CNPJ());
		
		reg.setIE(factFiscal.getLBR_IE());
		reg.setCOD_MUN(factFiscal.getLBR_CityCode());
		reg.setSUFRAMA(factFiscal.getLBR_Suframa());
		reg.setEND(factFiscal.getAddress1());
		reg.setNUM(factFiscal.getAddress2());
		reg.setCOMPL(factFiscal.getAddress4());
		reg.setBAIRRO(factFiscal.getAddress3());

		return reg;
		
	} // createR0150

	

	/**
	 * Unidade do item, a mesma no 0190, no 0200 e no C170
	 */
	private static String getUNID(MLBRFactFiscal factFiscal)
	{
		return factFiscal.getUOMSymbol() == null ? "un" : factFiscal.getUOMSymbol();
	}
	
	/**
	 * REGISTRO 0190: IDENTIFICAÇÃO DAS UNIDADES DE MEDIDA
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static R0190 createR0190(MLBRFactFiscal factFiscal) throws Exception
	{
		// verificar necessidade de criar esse registro
		if(!needCreateR0s(factFiscal, R0190.class))
			return null;

		R0190 reg = new R0190();

		reg.setUNID(getUNID(factFiscal));
		reg.setDESCR(factFiscal.getLBR_UOM_Name() == null ? "un" : factFiscal.getLBR_UOM_Name());
		
		return reg;
		
	} 

	
	/**
	 * REGISTRO 0190: IDENTIFICAÇÃO DAS UNIDADES DE MEDIDA
	 * 
	 * @param product
	 * @return
	 * @throws Exception
	 */
	public static R0190 createR0190(MProduct product) {

		//
		MUOM uom = new MUOM(product.getCtx(), product.getC_UOM_ID(), product.get_TrxName());

		//
		R0190 reg = new R0190();
		reg.setUNID(AdempiereLBR.getUOM_trl(uom));
		reg.setDESCR(AdempiereLBR.getUOMName_trl(uom));
	
		//
		return reg;
	} // createR0190
	

	/**
	 * REGISTRO 0200: TABELA DE IDENTIFICAÇÃO DO ITEM (PRODUTO E SERVIÇOS)
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static R0200 createR0200(MLBRFactFiscal factFiscal) throws Exception
	{
		// verificar necessidade de criar esse registro
		if(!needCreateR0s(factFiscal, R0200.class))
			return null;
		
		//
		R0200 reg = new R0200();
		reg.setCOD_ITEM(factFiscal.getProductValue());
		reg.setDESCR_ITEM(factFiscal.getProductName());
		reg.setCOD_BARRA(factFiscal.getUPC());
		reg.setCOD_ANT_ITEM(null); // TODO
		reg.setUNID_INV(getUNID(factFiscal));

		/* * *
		 * FIXME (??) desativado - sem sentido
		if (factFiscal.isService() && factFiscal.getLBR_ItemTypeBR()==null)
			reg.setTIPO_ITEM(factFiscal.getLBR_ItemTypeBR());
		else
			reg.setTIPO_ITEM("09");//marcar como serviço quando for despesa
		
		// serviço na linha
		if(factFiscal.isService())
			reg.setTIPO_ITEM(factFiscal.getLBR_ItemTypeBR());
		/* * */

		reg.setTIPO_ITEM(factFiscal.getLBR_ItemTypeBR());

		//
		reg.setCOD_NCM(factFiscal.getLBR_NCM_Value());
		reg.setEX_IPI(null); // TODO
		reg.setCOD_GEN(null); // TODO
		reg.setCOD_LST(null); // TODO
		reg.setALIQ_ICMS(null);// TODO
		reg.setCEST(MLBRCestNCMProd.getValue(factFiscal.getCtx(), factFiscal.getM_Product_ID(), 
				factFiscal.getLBR_NCM_ID(), factFiscal.get_TrxName()));
		
		return reg;
				
	} // createR0200

	
	/**
	 * REGISTRO 0200: TABELA DE IDENTIFICAÇÃO DO ITEM (PRODUTO E SERVIÇOS)
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static R0200 createR0200(MProduct product) throws Exception
	{

		
		//
		R0200 reg = new R0200();
		reg.setCOD_ITEM(product.getValue());
		reg.setDESCR_ITEM(product.getName());
		reg.setCOD_BARRA(product.getUPC());
		reg.setCOD_ANT_ITEM(null); // TODO
		
		// unidade
		reg.setUNID_INV(AdempiereLBR.getUOM_trl(new MUOM(product.getCtx(), product.getC_UOM_ID(), product.get_TrxName())));
		
		// tipo do item
		reg.setTIPO_ITEM(MLBRFactFiscal.getLBR_ItemTypeBR(product));
		
		// ncm
		Integer LBR_NCM_ID = (Integer) product.get_Value("LBR_NCM_ID");
		if (LBR_NCM_ID != null && LBR_NCM_ID > 0)
			reg.setCOD_NCM(new MLBRNCM(product.getCtx(), LBR_NCM_ID, product.get_TrxName()).getValue());
		else {
			reg.setCOD_NCM(null);
		}
		
		reg.setCEST(MLBRCestNCMProd.getValue(product.getCtx(), product.getM_Product_ID(), 
				LBR_NCM_ID != null ? LBR_NCM_ID : 0, product.get_TrxName()));
		
		// 
		reg.setEX_IPI(null); // TODO
		reg.setCOD_GEN(null); // TODO
		reg.setCOD_LST(null); // TODO
		reg.setALIQ_ICMS(null);// TODO
		
		//
		return reg;
	} 

	/**
	 * REGISTRO 0400: TABELA DE NATUREZA DA OPERAÇÃO/PRESTAÇÃO
	 * 
	 * Utiliza a descrição do CFOP como Natureza da Operação
	 * 
	 * @param factFiscal - FactFiscal a que se refere o registro
	 * @return
	 * @throws Exception
	 */
	public static R0400 createR0400(MLBRFactFiscal factFiscal) throws Exception 
	{
		// a natureza da operação só é referenciada no C170 dos documentos de terceiros
		if(factFiscal.isLBR_IsDocIssuedByOrg() || factFiscal.getLBR_CFOP_Description() == null 
				|| !needCreateR0s(factFiscal, R0400.class))
			return null;
		
		R0400 reg = new R0400();
		reg.setDESCR_NAT(factFiscal.getLBR_CFOP_Description());
		return reg;
	}
	
	/**
	 * REGISTRO 0460: TABELA DE OBSERVAÇÕES DO LANÇAMENTO FISCAL
	 * 
	 * Observação genérica das entradas sem direito a crédito. Os valores de cada nota vão no C195.
	 * 
	 * @return
	 */
	public static R0460 createR0460()
	{
		R0460 reg = new R0460();
		reg.setCOD_OBS(COD_OBS_SEM_CREDITO);
		reg.setTXT("ICMS ST E IPI SEM DIREITO A CREDITO INCLUIDOS NO VALOR DOS ITENS");
		
		return reg;
	}
	
	
	public static R0500 createR0500(MElementValue ev, Timestamp dateTo) throws Exception 
	{
		//
		R0500 reg = new R0500();
		
		// verificar se a data de alteração é posterior a data final do período
		Timestamp DT_ALT = ev.getUpdated();
		if (DT_ALT.after(dateTo))
			DT_ALT = dateTo;
		reg.setDT_ALT(DT_ALT);
		reg.setCOD_NAT_CC(getCOD_NAT(ev.getAccountType()));
		reg.setIND_CTA(ev.isSummary() ? "S" : "A");

		// somente pontos('.') + 1 
		reg.setNIVEL(ev.getValue().replaceAll("[^.]","").length() + 1);
		reg.setCOD_CTA(ev.getValue());
		reg.setNOME_CTA(ev.getName());
				
		return reg;
		
	} //createR0500
	
	
	
	/**
	 * REGISTRO B001: ABERTURA DO BLOCO B
	 * 
	 * @param hasInfo
	 * @return
	 */
	public static RB001 createRB001(boolean hasInfo)
	{
		RB001 reg = new RB001();
		reg.setIND_DAD(hasInfo ? "0" : "1");
		
		return reg;
	}
	
	
	/**
	 * REGISTRO C001: ABERTURA DO BLOCO C
	 * 
	 * @param hasInfo
	 * @return
	 * @throws Exception
	 */
	public static RC001 createRC001(boolean hasInfo) throws Exception
	{
		RC001 reg = new RC001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
		
		return reg;
	}
	

	/**
	 * REGISTRO C100: NOTA FISCAL (CÓDIGO 01), NOTA FISCAL AVULSA (CÓDIGO1B), NOTA FISCAL DE PRODUTOR (CÓDIGO 04) E NF-e (CÓDIGO 55).
	 * 
	 * @param factFiscal
	 * @param dateTo fim do período
	 * @return
	 * @throws Exception
	 */
	public static RC100 createRC100(MLBRFactFiscal factFiscal, Timestamp dateTo) throws Exception
	{
		//
		RC100 reg = new RC100();
		reg.setIND_OPER(factFiscal.getLBR_NFE_OperationType());
		reg.setIND_EMIT(factFiscal.isLBR_IsDocIssuedByOrg() ? "0" : "1");
		reg.setCOD_MOD(getCOD_MOD(factFiscal));
		reg.setCOD_SIT(getCOD_SIT(factFiscal));
		reg.setSER(getSER(factFiscal));
		reg.setNUM_DOC(factFiscal.getDocumentNo());
		reg.setCHV_NFE(factFiscal.getLBR_NFeID());
	
		reg.setCOD_PART(getCOD_PART(factFiscal));
		reg.setDT_DOC(factFiscal.getDateDoc());
		reg.setDT_E_S(factFiscal.getDateDelivered());
		
		// saída posterior ao período: a nota é declarada pela emissão, sem a data de saída
		if ("1".equals(reg.getIND_OPER()) && reg.getDT_E_S() != null 
				&& reg.getDT_E_S().toLocalDateTime().toLocalDate().isAfter(dateTo.toLocalDateTime().toLocalDate()))
			reg.setDT_E_S(null);
		
		reg.setVL_DOC(factFiscal.getvNF());
		reg.setIND_PGTO(getIND_PGTO(factFiscal));
		reg.setVL_DESC(Env.ZERO);
		
		// Abatimento da ZF - TODO
		// reg.setVL_ABAT_NT(factFiscal.getDiscountAmt());
		
		reg.setIND_FRT(getIND_FRT(factFiscal));
		
		// totais somados a cada item (RC100.addrC170)
		reg.setVL_MERC(Env.ZERO);
		reg.setVL_FRT(Env.ZERO);
		reg.setVL_SEG(Env.ZERO);
		reg.setVL_OUT_DA(Env.ZERO);
		reg.setVL_BC_ICMS(Env.ZERO);
		reg.setVL_ICMS(Env.ZERO);
		reg.setVL_BC_ICMS_ST(Env.ZERO);
		reg.setVL_ICMS_ST(Env.ZERO);
		reg.setVL_IPI(Env.ZERO);
		
		reg.setVL_PIS(factFiscal.getLBR_PIS_NFTaxAmt());
		reg.setVL_COFINS(factFiscal.getLBR_COFINS_NFTaxAmt());
		reg.setVL_PIS_ST(Env.ZERO);
		reg.setVL_COFINS_ST(Env.ZERO);
		
		/*
		 * Preencher a variável IND_ATIV para 
		 * posterior verificação e definição se deve-se
		 * ou não apurar alguns impostos bem como 
		 * IPI e ST
		 * 
		 * UF - Usado na apuração da ST
		 */
		
		String ia = factFiscal.getLBR_SPED_Activity();
		
		reg.setIND_ATIV(ia.equals(MLBRFactFiscal.LBR_SPED_ACTIVITY_IndustryOrEquivalent) ? "0" : "1");
		reg.setUF(factFiscal.getLBR_Region_Name());
		
		//
		return reg;
		
	} //createRC100
	
	/**
	 * Código do documento de importação do registro C120. A DUIMP só tem código próprio a partir do
	 * leiaute 021, de 01/01/2027 (NT EFD ICMS IPI 2026.001); até lá, vai como DI.
	 * 
	 * @param number número do documento de importação
	 * @param date data de entrada ou, sem ela, de emissão da nota
	 */
	public static String getCOD_DOC_IMP(String number, Timestamp date)
	{
		boolean isDUIMP = number != null && number.matches("\\d{2}BR\\d{11}");
		return isDUIMP && date != null && !date.before(Timestamp.valueOf("2027-01-01 00:00:00"))
				? COD_DOC_IMP_DUIMP : COD_DOC_IMP;
	}
	
	
	/**
	 * REGISTRO C120: OPERAÇÕES DE IMPORTAÇÃO (CÓDIGO 01)
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static RC120 createRC120(MLBRFactFiscal factFiscal) throws Exception
	{
		
		//
		RC120 reg = new RC120();
		reg.setCOD_DOC_IMP(getCOD_DOC_IMP(factFiscal.getLBR_DI_No(),
				factFiscal.getDateDelivered() != null ? factFiscal.getDateDelivered() : factFiscal.getDateDoc()));
		reg.setNUM_DOC_IMP(factFiscal.getLBR_DI_No());

		// valore preenchidos ao adicionar itens no RC100
		reg.setPIS_IMP(factFiscal.getLBR_PIS_NFTaxAmt());
		reg.setCOFINS_IMP(factFiscal.getLBR_COFINS_NFTaxAmt());
		
		// TODO - verificar valor a preencher
		reg.setNUM_ACDRAW("");
		
		//
		return reg;
	}
	
	
	/**
	 * REGISTRO C170: ITENS DO DOCUMENTO (CÓDIGO 01, 1B, 04 e 55).
	 * 
	 * @param factFiscal
0	 * @return
	 * @throws Exception
	 */
	public static RC170 createRC170(MLBRFactFiscal factFiscal, int NUM_ITEM) throws Exception
	{

		RC170 reg = new RC170();
		reg.setNUM_ITEM(NUM_ITEM);
		reg.setCOD_ITEM(factFiscal.getProductValue());
		
		// TODO - descrição da linha da NF
		reg.setDESCR_COMPL("");
		
		reg.setQTD(factFiscal.getQty());
		reg.setUNID(getUNID(factFiscal));
		
		TotalIBSCBS.Liquido amounts = factFiscal.getLineAmounts();
		reg.setVL_ITEM(amounts.getvProd());
		reg.setVL_DESC(amounts.getvDesc());
		reg.setVL_FRT(amounts.getvFrete());
		reg.setVL_SEG(amounts.getvSeg());
		reg.setVL_OUT_DA(amounts.getvOutro());
		
		// 0 - movimenta o estoque; 1 - não movimenta
		reg.setIND_MOV(factFiscal.isService() ? "1" : "0");
		
		//
		reg.setCFOP(factFiscal.getLBR_CFOP_Value());
		
		// icms
		reg.setCST_ICMS(factFiscal.getLBR_ICMS_TaxStatus());
		if ( factFiscal.getLBR_ICMS_TaxRate().compareTo(Env.ZERO) != 0 && !isCFOPCupom(factFiscal.getLBR_CFOP_Value()) ) {
			// apenas se alíquota <> 0
			reg.setVL_BC_ICMS(factFiscal.getLBR_ICMS_TaxBaseAmt());
			reg.setALIQ_ICMS(factFiscal.getLBR_ICMS_TaxRate());
			reg.setVL_ICMS(factFiscal.getLBR_ICMS_TaxAmt());
		} else {
			// se for alíquota 0 - zera tudo
			reg.setVL_BC_ICMS(Env.ZERO);
			reg.setALIQ_ICMS(Env.ZERO);
			reg.setVL_ICMS(Env.ZERO);
		}
		
		
		// st
		if ( factFiscal.getLBR_ICMSST_TaxRate().compareTo(Env.ZERO) != 0 ) {
			// apenas se alíquota <> 0
			reg.setVL_BC_ICMS_ST(factFiscal.getLBR_ICMSST_TaxBaseAmt());
			reg.setALIQ_ST(factFiscal.getLBR_ICMSST_TaxRate());
			reg.setVL_ICMS_ST(factFiscal.getLBR_ICMSST_TaxAmt());
		} else {
			// se for alíquota 0 - zera tudo
			reg.setVL_BC_ICMS_ST(Env.ZERO);
			reg.setALIQ_ST(Env.ZERO);
			reg.setVL_ICMS_ST(Env.ZERO);
		}
		
		
		// ipi
		reg.setIND_APUR(IND_APUR);
		reg.setCST_IPI(factFiscal.getLBR_IPI_TaxStatus());
		
		// TODO - ??
		reg.setCOD_ENQ("");
		if ( factFiscal.getLBR_IPI_TaxRate().compareTo(Env.ZERO) != 0 ) {
			// apenas se alíquota <> 0
			reg.setVL_BC_IPI(factFiscal.getLBR_IPI_TaxBaseAmt());
			reg.setALIQ_IPI(factFiscal.getLBR_IPI_TaxRate());
			reg.setVL_IPI(factFiscal.getLBR_IPI_TaxAmt());
		} else {
			// se for alíquota 0 - zera tudo
			reg.setVL_BC_IPI(Env.ZERO);
			reg.setALIQ_IPI(Env.ZERO);
			reg.setVL_IPI(Env.ZERO);
		}		

		// pis
		reg.setCST_PIS(factFiscal.getLBR_PIS_TaxStatus());
		if ( factFiscal.getLBR_PIS_TaxRate().compareTo(Env.ZERO) != 0 ) {
			// apenas se alíquota <> 0
			reg.setVL_BC_PIS(factFiscal.getLBR_PIS_TaxBaseAmt());
			reg.setALIQ_PIS(factFiscal.getLBR_PIS_TaxRate());
		} else {
			// se for alíquota 0 - zera tudo
			reg.setVL_BC_PIS(Env.ZERO);
			reg.setALIQ_PIS(Env.ZERO);
		}
		
		// TODO: BC e Aliq por Qtde
		reg.setQUANT_BC_PIS(null);
		reg.setALIQ_PIS_REAIS(null);
		
		//
		reg.setVL_PIS(factFiscal.getLBR_PIS_TaxAmt());
		
		// cofins
		reg.setCST_COFINS(factFiscal.getLBR_COFINS_TaxStatus());
		if ( factFiscal.getLBR_COFINS_TaxRate().compareTo(Env.ZERO) != 0 ) {
			// apenas se alíquota <> 0
			reg.setVL_BC_COFINS(factFiscal.getLBR_COFINS_TaxBaseAmt());
			reg.setALIQ_COFINS(factFiscal.getLBR_COFINS_TaxRate());
		} else {
			// se for alíquota 0 - zera tudo
			reg.setVL_BC_COFINS(Env.ZERO);
			reg.setALIQ_COFINS(Env.ZERO);
		}
		
		// TODO: BC e Aliq por Qtde
		reg.setQUANT_BC_COFINS(null);
		reg.setALIQ_COFINS_REAIS(null);
		
		//
		reg.setVL_COFINS(factFiscal.getLBR_COFINS_TaxAmt());

		// TODO: Código da conta contábil
		reg.setCOD_CTA("");
		
		
		/*
		 * Definir valor da operação no registro C170 para
		 * depois utilizar na geração do C190
		 */
		
		reg.setVL_OPR(factFiscal.getLineTotalAmt());
		reg.setVL_RED_BC(getVL_RED_BC(factFiscal));
	
		//
		return reg;
	}
	
	/**
	 * Valor não tributado em função da redução da base de cálculo do ICMS
	 * 
	 * @param factFiscal
	 * @return
	 */
	private static BigDecimal getVL_RED_BC(MLBRFactFiscal factFiscal)
	{
		return getVL_RED_BC(factFiscal.getLBR_ICMS_TaxStatus(), factFiscal.getLineTotalAmt(), 
				factFiscal.getLBR_ICMS_TaxBaseAmt(), factFiscal.getLBR_ICMS_TaxBase());
	}
	
	/**
	 * Valor não tributado em função da redução da base de cálculo do ICMS (VL_RED_BC do C190, C590, 
	 * D190 e D590)
	 * 
	 * @param CST_ICMS origem e CST. Só o 20 e o 70 têm redução
	 * @param VL_OPR valor da operação
	 * @param VL_BC_ICMS base de cálculo já reduzida
	 * @param percent percentual da redução
	 * @return
	 */
	public static BigDecimal getVL_RED_BC(String CST_ICMS, BigDecimal VL_OPR, BigDecimal VL_BC_ICMS, BigDecimal percent)
	{
		if (CST_ICMS == null || !CST_ICMS.matches("\\d(20|70).*"))
			return Env.ZERO;
		
		// sem o percentual, é a diferença para o valor da operação
		if (percent == null || percent.signum() <= 0 || percent.compareTo(Env.ONEHUNDRED) >= 0)
			return VL_OPR.subtract(VL_BC_ICMS).max(Env.ZERO);
		
		return VL_BC_ICMS.multiply(percent).divide(Env.ONEHUNDRED.subtract(percent), 2, RoundingMode.HALF_UP);
	}
	
	/**
	 * REGISTRO C195: OBSERVAÇOES DO LANÇAMENTO FISCAL (CÓDIGO 01, 1B E 55)
	 * 
	 * @param rc100 nota com os itens já adicionados
	 * @return observação com o ICMS ST e o IPI sem direito a crédito ou null quando a nota não os tem
	 */
	public static RC195 createRC195(RC100 rc100)
	{
		// NF-e de emissão própria só tem C195 com ajuste previsto na tabela 5.3 (C100, exceção 2)
		if (!"1".equals(rc100.getIND_EMIT()) || !"00".equals(rc100.getCOD_SIT()))
			return null;
		
		List<String> obs = new ArrayList<String>();
		if (rc100.getVL_ICMS_ST_SEM_CREDITO().signum() == 1)
			obs.add("ICMS ST: " + toDecimal(rc100.getVL_ICMS_ST_SEM_CREDITO()));
		if (rc100.getVL_IPI_SEM_CREDITO().signum() == 1)
			obs.add("IPI: " + toDecimal(rc100.getVL_IPI_SEM_CREDITO()));
		if (obs.isEmpty())
			return null;
		
		RC195 reg = new RC195();
		reg.setCOD_OBS(COD_OBS_SEM_CREDITO);
		reg.setTXT_COMPL(String.join(" / ", obs));
		
		return reg;
	}
	
	private static String toDecimal(BigDecimal value)
	{
		return value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
	}
	
	
	/**
	 * REGISTRO D001: ABERTURA DO BLOCO D
	 * 
	 * @param hasInfo
	 * @return
	 * @throws Exception
	 */
	public static RD001 createRD001(boolean hasInfo) throws Exception
	{
		RD001 reg = new RD001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
		
		return reg;
	}
	
	
	
	/**
	 * Dados complementares do documento fiscal
	 * 
	 * @param factFiscal
	 * @return documento fiscal da fatura ou um vazio, quando o documento foi lançado como Nota Fiscal
	 * @throws Exception
	 */
	private static MLBRFiscalDoc getFiscalDoc(MLBRFactFiscal factFiscal) throws Exception
	{
		MLBRFiscalDoc fiscalDoc = null;
		if (factFiscal.getC_Invoice_ID() > 0)
			fiscalDoc = MLBRFiscalDoc.get(factFiscal.getCtx(), factFiscal.getC_Invoice_ID(), factFiscal.get_TrxName());
		
		return fiscalDoc != null ? fiscalDoc : new MLBRFiscalDoc(factFiscal.getCtx(), 0, factFiscal.get_TrxName());
	}
	
	/**
	 * @return código do município no IBGE, 9999999 no exterior ou null sem a cidade
	 */
	private static String getCOD_MUN(Properties ctx, int C_City_ID, String trxName)
	{
		if (C_City_ID <= 0)
			return null;
		
		MCity city = new MCity(ctx, C_City_ID, trxName);
		if (!"BR".equals(MCountry.get(ctx, city.getC_Country_ID()).getCountryCode()))
			return COD_MUN_EXTERIOR;
		
		return (String) city.get_Value("LBR_CityCode");
	}
	
	
	/**
	 * REGISTRO D100: NOTA FISCAL DE SERVIÇO DE TRANSPORTE (CÓDIGO 07) E 
	 * CONHECIMENTOS DE TRANSPORTE RODOVIÁRIO DE CARGAS (CÓDIGO 08), 
	 * CONHECIMENTOS DE TRANSPORTE DE CARGAS AVULSO (CÓDIGO 8B), 
	 * AQUAVIÁRIO DE CARGAS (CÓDIGO 09), AÉREO (CÓDIGO 10), FERROVIÁRIO DE CARGAS (CÓDIGO 11) 
	 * E MULTIMODAL DE CARGAS (CÓDIGO 26), NOTA FISCAL DE TRANSPORTE 
	 * FERROVIÁRIO DE CARGA ( CÓDIGO 27) E CONHECIMENTO DE TRANSPORTE 
	 * ELETRÔNICO – CT-e (CÓDIGO 57).
	 * 
	 * @param rD100
	 * @return
	 * @throws Exception
	 */
	public static RD100 createRD100(MLBRFactFiscal factFiscal) throws Exception
	{
		
		MLBRFiscalDoc fiscalDoc = getFiscalDoc(factFiscal);
		
		//
		RD100 reg = new RD100();
		reg.setIND_OPER(factFiscal.getLBR_NFE_OperationType() );
		reg.setIND_EMIT(factFiscal.isLBR_IsDocIssuedByOrg() ? "0" : "1");
		reg.setCOD_PART(getCOD_PART(factFiscal));
		reg.setCOD_MOD(getCOD_MOD(factFiscal));
		reg.setCOD_SIT(getCOD_SIT(factFiscal));
		reg.setSER(getSER(factFiscal));
		
		reg.setSUB(fiscalDoc.getLBR_NFeSubSerie());
		
		reg.setNUM_DOC(fiscalDoc.getLBR_NFNo() != null ? fiscalDoc.getLBR_NFNo() : factFiscal.getDocumentNo());

		// dados do conhecimento
		reg.setCHV_CTE(fiscalDoc.getLBR_ChvCTe() != null ? fiscalDoc.getLBR_ChvCTe() : factFiscal.getLBR_NFeID());
		reg.setTP_CT_e(fiscalDoc.getLBR_TpCTe());
		reg.setCHV_CTE_REF(fiscalDoc.getLBR_ChvCTeRef());
		reg.setIND_FRT(fiscalDoc.getLBR_IndFrt() != null ? fiscalDoc.getLBR_IndFrt() : getIND_FRT(factFiscal));


		reg.setDT_DOC(factFiscal.getDateDoc());
		reg.setDT_A_P(factFiscal.getDateDelivered());
		
		//
		reg.setVL_DOC(factFiscal.getvNF());
		reg.setVL_DESC(Env.ZERO);	// somado a cada item
		
		// Total dos Itens + Total dos Serviços - ??
		reg.setVL_SERV(factFiscal.getTotalLines());
		
		// somados a cada registro analítico (RD100.addrD190)
		reg.setVL_BC_ICMS(Env.ZERO);
		reg.setVL_ICMS(Env.ZERO);
		
		// 
		reg.setCOD_INF(null);
		reg.setCOD_CTA(null);
		
		// início e fim da prestação
		reg.setCOD_MUN_ORIG(getCOD_MUN(factFiscal.getCtx(), fiscalDoc.getLBR_From_City_ID(), factFiscal.get_TrxName()));
		reg.setCOD_MUN_DEST(getCOD_MUN(factFiscal.getCtx(), fiscalDoc.getLBR_To_City_ID(), factFiscal.get_TrxName()));
		
		//
		return reg;
	}
	
	
	/**
	 * REGISTRO D110: ITENS DO DOCUMENTO - NOTA FISCAL DE 
	 * SERVIÇOS DE TRANSPORTE (CÓDIGO 07)
	 * 
	 * @param factFiscal
	 * @return
	 * @throws Exception
	 */
	public static RD110 createRD110(MLBRFactFiscal factFiscal, int NUM_ITEM) throws Exception
	{
		//
		RD110 reg = new RD110();
		reg.setNUM_ITEM(NUM_ITEM);
		reg.setCOD_ITEM(factFiscal.getProductValue());
		
		// Valor bruto
		reg.setVL_SERV(factFiscal.getLineNetAmt());
		
		// TODO - ??
		reg.setVL_OUT(null);
		
		//
		return reg;
	}
	
	public static RD190 createRD190(MLBRFactFiscal factFiscal) throws Exception
	{
		//
		RD190 reg = new RD190();
		
		/*
		 * Valores auxiliares somente utilizados para apurar
		 * o registro D190
		 */
		reg.setCST_ICMS(factFiscal.getLBR_ICMS_TaxStatus());
		reg.setCFOP(factFiscal.getLBR_CFOP_Value());
		reg.setALIQ_ICMS(factFiscal.getLBR_ICMS_TaxRate());
		reg.setVL_BC_ICMS(factFiscal.getLBR_ICMS_TaxBaseAmt());
		reg.setVL_RED_BC(getVL_RED_BC(factFiscal));
		reg.setVL_ICMS(factFiscal.getLBR_ICMS_TaxAmt());
		reg.setVL_OPR(factFiscal.getLineTotalAmt());
		
		//
		return reg;
	}
	
	/**
	 * REGISTRO C500: NOTA FISCAL DE ENERGIA
	 * 
	 * @param rC500
	 * @return
	 * @throws Exception
	 */
	public static RC500 createRC500(MLBRFactFiscal factFiscal) throws Exception
	{

		MLBRFiscalDoc fiscalDoc = getFiscalDoc(factFiscal);

		//
		RC500 reg = new RC500();
		reg.setIND_OPER(factFiscal.getLBR_NFE_OperationType() );
		reg.setIND_EMIT(factFiscal.isLBR_IsDocIssuedByOrg() ? "0" : "1");
		reg.setCOD_PART(getCOD_PART(factFiscal));
		reg.setCOD_MOD(getCOD_MOD(factFiscal));
		reg.setCOD_SIT(getCOD_SIT(factFiscal));
		reg.setSER(getSER(factFiscal));
		
		reg.setSUB(fiscalDoc.getLBR_NFeSubSerie()); 

		// dados específicos para eletricidade
		reg.setCOD_CONS(fiscalDoc.getLBR_CodCons());
		reg.setTP_LIGACAO(fiscalDoc.getLBR_TpLigacao());
		reg.setCOD_GRUPO_TENSAO(fiscalDoc.getLBR_CodGrupoTensao());
		
		reg.setNUM_DOC(fiscalDoc.getLBR_NFNo() != null ? fiscalDoc.getLBR_NFNo() : factFiscal.getDocumentNo());

		reg.setDT_DOC(factFiscal.getDateDoc());
		reg.setDT_E_S(factFiscal.getDateDelivered());
		
		//
		reg.setVL_DOC(factFiscal.getvNF());
		reg.setVL_DESC(Env.ZERO);	// somado a cada item
		reg.setVL_FORN(reg.getVL_DOC());

		// somados a cada registro analítico (RC500.addrC590)
		reg.setVL_BC_ICMS(Env.ZERO);
		reg.setVL_ICMS(Env.ZERO);
		reg.setVL_BC_ICMS_ST(Env.ZERO);
		reg.setVL_ICMS_ST(Env.ZERO);
		
		// Valores cobrados em nome de terceiros
		reg.setVL_TERC(fiscalDoc.getLBR_VlTerc());
		
		// Valores Outras Despesas
		reg.setVL_DA(Env.ZERO);
		
		//
		reg.setCOD_INF(null);
		
		//
		reg.setVL_PIS(factFiscal.getLBR_PIS_NFTaxAmt());
		reg.setVL_COFINS(factFiscal.getLBR_COFINS_NFTaxAmt());

		
		//
		return reg;
	}
	
	public static RC590 createRC590(MLBRFactFiscal factFiscal) throws Exception
	{
		//
		RC590 reg = new RC590();
		
		/*
		 * Valores auxiliares somente utilizados para apurar
		 * o registro C590
		 */
		reg.setCST_ICMS(factFiscal.getLBR_ICMS_TaxStatus());
		reg.setCFOP(factFiscal.getLBR_CFOP_Value());
		reg.setALIQ_ICMS(factFiscal.getLBR_ICMS_TaxRate());
		reg.setVL_OPR(factFiscal.getLineTotalAmt());
		reg.setVL_BC_ICMS(factFiscal.getLBR_ICMS_TaxBaseAmt());
		reg.setVL_ICMS(factFiscal.getLBR_ICMS_TaxAmt());
		reg.setVL_BC_ICMS_ST(factFiscal.getLBR_ICMSST_TaxBaseAmt());
		reg.setVL_ICMS_ST(factFiscal.getLBR_ICMSST_TaxAmt());
		reg.setVL_RED_BC(getVL_RED_BC(factFiscal));
		reg.setCOD_OBS("");

		//
		return reg;
	}
	
	/**
	 * REGISTRO D500: NOTA FISCAL DE TELEFONIA
	 * 
	 * @param rD500
	 * @return
	 * @throws Exception
	 */
	public static RD500 createRD500(MLBRFactFiscal factFiscal) throws Exception
	{
		
		MLBRFiscalDoc fiscalDoc = getFiscalDoc(factFiscal);
		
		//
		RD500 reg = new RD500();
		reg.setIND_OPER(factFiscal.getLBR_NFE_OperationType() );
		reg.setIND_EMIT(factFiscal.isLBR_IsDocIssuedByOrg() ? "0" : "1");
		reg.setCOD_PART(getCOD_PART(factFiscal));
		reg.setCOD_MOD(getCOD_MOD(factFiscal));
		reg.setCOD_SIT(getCOD_SIT(factFiscal));
		reg.setSER(getSER(factFiscal));
		
		reg.setSUB(fiscalDoc.getLBR_NFeSubSerie());
		
		reg.setNUM_DOC(factFiscal.getDocumentNo());
		reg.setDT_DOC(factFiscal.getDateDoc());
		reg.setDT_A_P(factFiscal.getDateDelivered());

		
		//
		reg.setVL_DOC(factFiscal.getvNF());
		reg.setVL_DESC(Env.ZERO);	// somado a cada item

		
		// Total dos Itens + Total dos Serviços - ??
		reg.setVL_SERV(factFiscal.getTotalLines());
		
		// Valores do ICMS, somados a cada registro analítico (RD500.addrD590)
		reg.setVL_BC_ICMS(Env.ZERO);
		reg.setVL_ICMS(Env.ZERO);
		
		// Valores cobrados em nome de terceiros
		reg.setVL_TERC( fiscalDoc.getLBR_VlTerc() );
		
		// Valores Outras Despesas
		reg.setVL_DA(Env.ZERO);
		
		//
		reg.setCOD_INF(null);
		
		//
		reg.setVL_PIS(factFiscal.getLBR_PIS_NFTaxAmt());
		reg.setVL_COFINS(factFiscal.getLBR_COFINS_NFTaxAmt());
		
		// 
		reg.setCOD_CTA(null);
		
		// 
		reg.setTP_ASSINANTE("1");
		//
		return reg;
	}
	
	public static RD590 createRD590(MLBRFactFiscal factFiscal) throws Exception
	{
		//
		RD590 reg = new RD590();
		
		/*
		 * Valores auxiliares somente utilizados para apurar
		 * o registro D190
		 */
		reg.setCST_ICMS(factFiscal.getLBR_ICMS_TaxStatus());
		reg.setCFOP(factFiscal.getLBR_CFOP_Value());
		reg.setALIQ_ICMS(factFiscal.getLBR_ICMS_TaxRate());
		reg.setVL_OPR(factFiscal.getLineTotalAmt());
		reg.setVL_BC_ICMS(factFiscal.getLBR_ICMS_TaxBaseAmt());
		reg.setVL_ICMS(factFiscal.getLBR_ICMS_TaxAmt());
		
		// parcela do ICMS de outras UFs, que não há na nota recebida
		reg.setVL_BC_ICMS_UF(Env.ZERO);
		reg.setVL_ICMS_UF(Env.ZERO);
		reg.setVL_RED_BC(getVL_RED_BC(factFiscal));
		reg.setCOD_OBS("");

		//
		return reg;
	}
	
	/**
	 * REGISTRO H001: ABERTURA DO BLOCO H
	 * 
	 * @param hasInfo
	 * @return
	 * @throws Exception
	 */
	public static RH001 createRH001(boolean hasInfo) throws Exception
	{
		RH001 reg = new RH001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
		
		return reg;
	}
	
	
	/**
	 * REGISTRO H005: TOTAIS DO INVENTÁRIO
	 * 
	 * @param dtInv
	 * @return
	 * @throws Exception
	 */
	public static RH005 createRH005(Timestamp dtInv) throws Exception 
	{
		RH005 reg = new RH005();
		reg.setDT_INV(dtInv);
		
		// fazer soma do total ao adicionar as linhas do inventário
		reg.setVL_INV(Env.ZERO);
		
		// TODO: Motivo do Inventário - 01 – No final no período;
		reg.setMOT_INV("01");
		
		return reg;
	
	}
	
	
	/**
	 * REGISTRO H010: INVENTÁRIO.
	 * 
	 * @return
	 * @throws Exception
	 */
	public static RH010 createRH010(String COD_ITEM, String UNID, BigDecimal QTD, 
			BigDecimal VL_UNIT, BigDecimal VL_ITEM, String IND_PROP, String COD_CTA) throws Exception 
	{
		
		RH010 reg = new RH010();
		reg.setCOD_ITEM(COD_ITEM);
		reg.setUNID(UNID);
		reg.setQTD(QTD);
		reg.setVL_UNIT(VL_UNIT);
		reg.setVL_ITEM(VL_ITEM);
		reg.setIND_PROP(IND_PROP);
		reg.setCOD_CTA(COD_CTA);
		reg.setCOD_PART(null);
		reg.setTXT_COMPL(null);
		reg.setVL_ITEM_IR(null);
		
		return reg;
	}
	
	

	
	
	
	
	/**
	 * REGISTRO E001: ABERTURA DO BLOCO E
	 * 
	 * O E100 e o E110 são obrigatórios: o Guia Prático só aceita IND_MOV igual a 0
	 * 
	 * @return
	 * @throws Exception
	 */
	public static RE001 createRE001() throws Exception
	{
		RE001 reg = new RE001();
		reg.setIND_MOV("0");
		
		return reg;
	}
	

	/**
	 * REGISTRO E100: PERÍODO DA APURAÇÃO DO ICMS.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * @param dtIni
	 * @param dtFin
	 * @return
	 * @throws Exception
	 */
	public static RE100 createRE100(Timestamp dtIni, Timestamp dtFin) throws Exception
	{
		RE100 reg = new RE100();
		reg.setDT_INI(dtIni);
		reg.setDT_FIN(dtFin);
		
		return reg;
	}
	
	/**
	 * REGISTRO E110: APURAÇÃO DO ICMS – OPERAÇÕES PRÓPRIAS.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * 
	 * @return
	 * @throws Exception
	 */
	public static RE110 createRE110(MLBRTaxAssessment m_taxassessment) throws Exception
	{

		
		
		RE110 reg = new RE110();
		// total de debito
		// reg.setVL_TOT_DEBITOS(AmtDr.abs());
		reg.setVL_TOT_DEBITOS(m_taxassessment.getTotalDr());
		
		// total ajuste débito
		reg.setVL_AJ_DEBITOS(Env.ZERO);
		
		// total ajuste débitos
		reg.setVL_TOT_AJ_DEBITOS(m_taxassessment.getAmtByType(X_LBR_TaxAssessmentLine.TYPE_OtherDebits).abs());
		
		// total de estorno de créditos
		reg.setVL_ESTORNOS_CRED(m_taxassessment.getAmtByType(X_LBR_TaxAssessmentLine.TYPE_CreditReversal).abs());
		
		// total de créditos
		reg.setVL_TOT_CREDITOS(m_taxassessment.getTotalCr());
		
		// total de ajustes de créditos
		reg.setVL_AJ_CREDITOS(Env.ZERO);
		
		// total ajuste créditos
		reg.setVL_TOT_AJ_CREDITOS(m_taxassessment.getAmtByType(X_LBR_TaxAssessmentLine.TYPE_OtherCredits).abs());
		
		// total estorno débitos
		reg.setVL_ESTORNOS_DEB(m_taxassessment.getAmtByType(X_LBR_TaxAssessmentLine.TYPE_DebitReversal).abs());
		
		// Saldo anterior
		reg.setVL_SLD_CREDOR_ANT(MLBRTaxAssessment.getCumulatedAmt(m_taxassessment.getCtx(), 
				m_taxassessment.getC_Period_ID(),
				m_taxassessment.getAD_Org_ID(), 
				m_taxassessment.getLBR_TaxName_ID()).abs());
		
		/*
		 * Campo 11 - Validação: O valor informado deve ser preenchido com base na expressão: 
		 * 	soma do total de débitos (VL_TOT_DEBITOS) com total de ajustes (VL_AJ_DEBITOS + VL_TOT_AJ_DEBITOS) 
		 * 	com total de estorno de crédito (VL_ESTORNOS_CRED) menos a soma do total de créditos (VL_TOT_CREDITOS) 
		 * 	com total de ajuste de créditos (VL_,AJ_CREDITOS + VL_TOT_AJ_CREDITOS) com total de estorno de débito 
		 * 	(VL_ESTORNOS_DEB) com saldo credor do período anterior (VL_SLD_CREDOR_ANT). Se o valor da expressão 
		 * 	for maior ou igual a “0” (zero), então este valor deve ser informado neste campo e o 
		 * 	campo 14 (VL_SLD_CREDOR_TRANSPORTAR) deve ser igual a “0” (zero). Se o valor da expressão
		 * 	for menor que “0” (zero), então este campo deve ser preenchido com “0” (zero) e o valor absoluto 
		 * 	da expressão deve ser informado no campo VL_SLD_CREDOR_TRANSPORTAR.
		 * 
		 * 
		 *  ((VL_TOT_DEBITOS + VL_TOT_AJ_DEBITOS + VL_ESTORNOS_CRED) - 
		 *  	(VL_AJ_CREDITOS + VL_TOT_AJ_CREDITOS + VL_ESTORNOS_DEB)) + 
		 *  	(VL_SLD_CREDOR_ANT)
		 *  
		 */
		BigDecimal saldo = ((
				reg.getVL_TOT_DEBITOS()
				.add(reg.getVL_TOT_AJ_DEBITOS())
				.add(reg.getVL_ESTORNOS_CRED()))
				.subtract(
						reg.getVL_TOT_CREDITOS().
						add(reg.getVL_TOT_AJ_CREDITOS()).
						add(reg.getVL_ESTORNOS_DEB())
				.add(reg.getVL_SLD_CREDOR_ANT()))).setScale(2, RoundingMode.HALF_UP);
		
		// 
		if(saldo.signum() == 1)
		{
			reg.setVL_SLD_APURADO(saldo.abs());
			reg.setVL_SLD_CREDOR_TRANSPORTAR(Env.ZERO);
		}	
		else
		{
			reg.setVL_SLD_APURADO(Env.ZERO);
			reg.setVL_SLD_CREDOR_TRANSPORTAR(saldo.abs());			
		}
		

		// TODO
		reg.setVL_TOT_DED(Env.ZERO);

		//  VL_SLD_APURADO - VL_TOT_DED
		reg.setVL_ICMS_RECOLHER(reg.getVL_SLD_APURADO().abs());
		
		// TODO
		reg.setDEB_ESP(Env.ZERO);
		
		//
		return reg;
		
	}
	
	
	/**
	 * REGISTRO E111: AJUSTE/BENEFÍCIO/INCENTIVO DA APURAÇÃO DO ICMS.
	 * 
	 * O código de ajuste (tabela 5.1.1) vem completo da linha da apuração, com 8 posições:
	 * 
	 * 1. Os dois primeiros caracteres (UF) referem-se à unidade da federação do estabelecimento;
	 * 
	 * 2. O caracter seguinte refere-se à apuração própria ou da substituição tributária, onde:
	 * 	0 – ICMS e
	 * 	1 – ICMS ST.
	 * 
	 * 3. O quarto caracter refere-se à UTILIZAÇÃO e identificará o campo a ser ajustado:
	 * 	0 – Outros débitos;
	 * 	1 – Estorno de créditos;
	 * 	2 – Outros créditos;
	 * 	3 – Estorno de débitos;
	 * 	4 – Deduções do imposto apurado.
	 * 
	 * 4. Os quatro caracteres seguintes são a sequência do ajuste na tabela da UF.
	 * 
	 * @param line linha da apuração
	 * @param COD_VER versão do leiaute do arquivo
	 * @return
	 * @throws Exception
	 */
	public static RE111 createRE111(X_LBR_TaxAssessmentLine line, String COD_VER) throws Exception
	{
		RE111 reg = new RE111();
		reg.setLeiaute(Integer.parseInt(COD_VER));
		reg.setCOD_AJ_APUR(line.getLBR_Cod_Aj_Apur());
		reg.setDESCR_COMPL_AJ(line.getDescription());
		reg.setVL_AJ_APUR(line.getAmt().abs());
		
		// repercussão econômica dos benefícios onerosos (LC 214/2025, art. 385): sem o indicador, não compõe o cálculo
		reg.setIND_BENEFICIO(line.getLBR_SPED_BenefitIndicator() != null ? line.getLBR_SPED_BenefitIndicator() : "0");
		
		return reg;
	}
	
	/**
	 * REGISTRO E116: OBRIGAÇÕES DO ICMS RECOLHIDO OU A RECOLHER – OPERAÇÕES PRÓPRIAS.
	 * 
	 * @param m_taxAssessment apuração, com o código da obrigação (tabela 5.4), o vencimento e o código da receita
	 * @param VL_ICMS_RECOLHER ICMS a recolher do E110
	 *
	 * @return registro ou null quando não há ICMS a recolher
	 * @throws Exception
	 */
	public static RE116 createRE116(MLBRTaxAssessment m_taxAssessment, BigDecimal VL_ICMS_RECOLHER) throws Exception
	{
		// a soma do E116 tem de ser igual ao ICMS a recolher do E110
		if (VL_ICMS_RECOLHER.signum() == 0)
			return null;
		
		RE116 reg = new RE116();
		// 000 - ICMS a recolher
		reg.setCOD_OR(TextUtil.toNumeric(m_taxAssessment.getLBR_Cod_OR()).isEmpty() ? "000" : m_taxAssessment.getLBR_Cod_OR());
		reg.setVL_OR(VL_ICMS_RECOLHER);
		reg.setDT_VCTO(m_taxAssessment.getDueDate());
		reg.setCOD_REC(m_taxAssessment.getLBR_Cod_Rec());  
		reg.setNUM_PROC(m_taxAssessment.getLBR_Num_Proc());	
		reg.setIND_PROC(m_taxAssessment.getLBR_Ind_Proc());	
		reg.setPROC(m_taxAssessment.getLBR_Proc());	
		reg.setTXT_COMPL(m_taxAssessment.getLBR_Txt_Compl());
		reg.setMES_REF(TextUtil.timeToString(m_taxAssessment.getC_Period().getEndDate(), "MMyyyy"));
		
		return reg;
	}
	
	
	/**
	 * REGISTRO E200: PERÍODO DA APURAÇÃO DO ICMS - SUBSTITUIÇÃO TRIBUTÁRIA.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * @param UF
	 * @param dtIni
	 * @param dtFin
	 * @return
	 * @throws Exception
	 */
	public static RE200 createRE200(String UF, Timestamp dtIni, Timestamp dtFin) throws Exception
	{
		
		RE200 reg = new RE200();
		reg.setUF(UF);
		reg.setDT_INI(dtIni);
		reg.setDT_FIN(dtFin);
		
		return reg;
	}
	
	
	/**
	 * REGISTRO E210: APURAÇÃO DO ICMS – SUBSTITUIÇÃO TRIBUTÁRIA.
	 * 
	 * @return
	 * @throws Exception
	 */
	public static RE210 createRE210() throws Exception
	{
		
		// só é criado para a UF com retenção ou devolução de ST
		RE210 reg = new RE210();
		reg.setIND_MOV_ST("1");
		reg.setVL_SLD_CRED_ANT_ST(Env.ZERO);
		reg.setVL_DEVOL_ST(Env.ZERO);
		reg.setVL_RESSARC_ST(Env.ZERO);
		reg.setVL_OUT_CRED_ST(Env.ZERO);
		reg.setVL_AJ_CREDITOS_ST(Env.ZERO);
		reg.setVL_RETENCAO_ST(Env.ZERO);
		reg.setVL_OUT_DEB_ST(Env.ZERO);
		reg.setVL_AJ_DEBITOS_ST(Env.ZERO);
		reg.setVL_SLD_DEV_ANT_ST(Env.ZERO);
		reg.setVL_DEVOL_ST(Env.ZERO);
		reg.setVL_ICMS_RECOL_ST(Env.ZERO);
		reg.setVL_SLD_CRED_ST_TRANSPORTAR(Env.ZERO);
		reg.setVL_DEDUCOES_ST(Env.ZERO);
		reg.setDEB_ESP_ST(Env.ZERO);
		
		return reg;		
	}
	
	
	/**
	 * REGISTRO E250: OBRIGAÇÕES DO ICMS RECOLHIDO OU A RECOLHER – SUBSTITUIÇÃO TRIBUTÁRIA.
	 * 
	 * Código da obrigação a recolher, conforme a Tabela 5.4
	 * 002 - Saídas para o Estados
	 * 999 - Saídas para outros Estados
	 * 
	 * @param isSameRegion mesmo estado do emitente
	 * @param DT_VCTO data de vcto
	 * @param VL_OR valor da obrigação de icms st a recolher
	 * @param MES_REF mês de referência
	 *
	 * @return
	 * @throws Exception
	 */
	public static RE250 createRE250(boolean isSameRegion, Timestamp DT_VCTO, BigDecimal VL_OR, Timestamp dateTo, String DocumentNo) throws Exception
	{
		//
		String COD_OR = "002";
		if(!isSameRegion)
			COD_OR = "999";
			
		RE250 reg = new RE250();
		reg.setCOD_OR(COD_OR);
		reg.setVL_OR(VL_OR);
		reg.setDT_VCTO(DT_VCTO);
		
		// GNRE do ICMS ST por operação, para outra UF. Na própria UF, o código é o da tabela do estado
		reg.setCOD_REC(isSameRegion ? null : "100099");
		reg.setNUM_PROC("");		// TODO ???
		reg.setIND_PROC("");		// TODO ???
		reg.setPROC("");			// TODO ???
		reg.setTXT_COMPL(DocumentNo);
		reg.setMES_REF(TextUtil.timeToString(dateTo, "MMyyyy"));
		
		return reg;
	}
	
	
	/**
	 * REGISTRO E500: PERÍODO DE APURAÇÃO DO IPI.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * @param dtIni
	 * @param dtFin
	 * @return
	 * @throws Exception
	 */
	public static RE500 createRE500(Timestamp dtIni, Timestamp dtFin) throws Exception
	{
		RE500 reg = new RE500();
		reg.setIND_APUR(IND_APUR);
		reg.setDT_INI(dtIni);
		reg.setDT_FIN(dtFin);
		
		return reg;
	}
	
	
	/**
	 * REGISTRO E510: CONSOLIDAÇÃO DOS VALORES DO IPI.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * @param dtIni
	 * @param dtFin
	 * @return
	 * @throws Exception
	 */
	public static RE510 createRE510(RC190 rc190) throws Exception
	{
		RE510 reg = new RE510();
		reg.setCFOP(rc190.getCFOP());
		reg.setCST_IPI(rc190.getCST_IPI());
		reg.setVL_CONT_IPI(rc190.getVL_OPR());
		reg.setVL_BC_IPI(rc190.getVL_BC_IPI());
		reg.setVL_IPI(rc190.getVL_IPI());
		
		return reg;
	}
	
	/**
	 * REGISTRO E520: APURAÇÃO DO IPI.
	 * 
	 * TODO: Origem dos Dados?
	 * 
	 * @param dtIni
	 * @param dtFin
	 * @return
	 * @throws Exception
	 */
	public static RE520 createRE520(MLBRTaxAssessment m_taxassessment, List<RE510> re510s) throws Exception
	{
		RE520 reg = new RE520();
		
		// valores defaults == zero
		reg.setVL_SD_ANT_IPI(Env.ZERO);
		reg.setVL_DEB_IPI(Env.ZERO);
		reg.setVL_CRED_IPI(Env.ZERO);
		reg.setVL_OD_IPI(Env.ZERO);
		reg.setVL_OC_IPI(Env.ZERO);
		reg.setVL_SC_IPI(Env.ZERO);
		reg.setVL_SD_IPI(Env.ZERO);
		
		
		// saldo anterior
		reg.setVL_SD_ANT_IPI(MLBRTaxAssessment.getCumulatedAmt(m_taxassessment.getCtx(), 
				m_taxassessment.getC_Period_ID(), 
				m_taxassessment.getAD_Org_ID(), 
				m_taxassessment.getLBR_TaxName_ID()));
		
		// crédito e débito baseado nos RE510s
		for(RE510 re510 : re510s)
		{
			// se for compra é crédito, venda é débito
			if(re510.getCFOP().startsWith("1") 
					|| re510.getCFOP().startsWith("2") 
					|| re510.getCFOP().startsWith("3"))
				reg.setVL_CRED_IPI(reg.getVL_CRED_IPI().add(re510.getVL_IPI()));	
			
			else if(re510.getCFOP().startsWith("5") 
					|| re510.getCFOP().startsWith("6"))
				reg.setVL_DEB_IPI(reg.getVL_DEB_IPI().add(re510.getVL_IPI()));
		}
		
		// ajustes
		BigDecimal ajDebits = Env.ZERO;
		BigDecimal ajCredits = Env.ZERO;
		X_LBR_TaxAssessmentLine[] taxAssessmentLines = m_taxassessment.getLines();
		for ( X_LBR_TaxAssessmentLine taLine : taxAssessmentLines ) {
			String talType = taLine.getType();
			if ( talType.equals(X_LBR_TaxAssessmentLine.TYPE_OtherCredits) ||
					talType.equals(X_LBR_TaxAssessmentLine.TYPE_DebitReversal))
				ajCredits = ajCredits.add(taLine.getAmt().abs());
			else if ( talType.equals(X_LBR_TaxAssessmentLine.TYPE_OtherDebits) ||
					talType.equals(X_LBR_TaxAssessmentLine.TYPE_CreditReversal))
				ajDebits = ajDebits.add(taLine.getAmt().abs());
			
			reg.addrE530(createRE530(taLine));
		}
		
		// somas do E530, com os estornos
		reg.setVL_OD_IPI(ajDebits);
		reg.setVL_OC_IPI(ajCredits);
		reg.setVL_SC_IPI(Env.ZERO);
		reg.setVL_SD_IPI(Env.ZERO);
		
		
		/* 
			Campo 07 - Validação: se a soma dos campos VL_DEB_IPI e VL_OD_IPI 
			menos a soma dos campos VL_SD_ANT_IPI, VL_CRED_IPI e VL_OC_IPI 
			for menor que “0” (zero), então o campo VL_SC_IPI deve ser igual 
			ao valor absoluto da expressão, e o valor do campo VL_SD_IPI deve 
			ser igual a “0” (zero).
			 
			 
			Campo 08 - Validação: se a soma dos campos VL_DEB_IPI e VL_OD_IPI 
			menos a soma dos campos VL_SD_ANT_IPI, VL_CRED_IPI e VL_OC_IPI for
			maior ou igual a “0” (zero), então o campo 08 (VL_SD_IPI) deve ser
			igual ao resultado da expressão, e o valor do campo VL_SC_IPI deve
			ser igual a “0” (zero).
		 */
		BigDecimal SLD = (reg.getVL_DEB_IPI().add(reg.getVL_OD_IPI()))
				.subtract((reg.getVL_SD_ANT_IPI().add(reg.getVL_CRED_IPI()).add(reg.getVL_OC_IPI())));

		if(SLD.signum() == -1)
			reg.setVL_SC_IPI(SLD.abs());
		else
			reg.setVL_SD_IPI(SLD);		
		
		return reg;
	}
	
	private static RE530 createRE530(X_LBR_TaxAssessmentLine taLine) {
		
		RE530 reg = new RE530();

		String talType = taLine.getType();
		if ( talType.equals(X_LBR_TaxAssessmentLine.TYPE_OtherCredits) ||
				talType.equals(X_LBR_TaxAssessmentLine.TYPE_DebitReversal))
			reg.setIND_AJ("1");
		else if ( talType.equals(X_LBR_TaxAssessmentLine.TYPE_OtherDebits) ||
				talType.equals(X_LBR_TaxAssessmentLine.TYPE_CreditReversal))
			reg.setIND_AJ("0");

		reg.setVL_AJ(taLine.getAmt().abs());
		reg.setDESCR_AJ(taLine.getDescription());
		
		// TODO: codigo de ajuste
		reg.setCOD_AJ( reg.getIND_AJ().equals("1") ? "099" : "199" );

		// TODO: indicador de origem do documento
		reg.setIND_DOC("9");
		
		return reg;
	}


	
	/**
	 * REGISTRO G001: ABERTURA DO BLOCO G
	 * 
	 * @param hasInfo
	 * @return
	 * @throws Exception
	 */
	public static RG001 createRG001(boolean hasInfo) throws Exception
	{
		RG001 reg = new RG001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
		
		return reg;
	}
	
	
	
	
	
	
	
	
	
	
	/**
	 * REGISTRO K001: ABERTURA DO BLOCO K
	 * 
	 * @param hasInfo
	 * @return
	 */
	public static RK001 createRK001(boolean hasInfo)
	{
		RK001 reg = new RK001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
		
		return reg;
	}
	
	/**
	 * REGISTRO 1001: ABERTURA DO BLOCO 1
	 * 
	 * @param hasInfo
	 * @return
	 * @throws Exception
	 */
	public static R1001 createR1001(boolean hasInfo) throws Exception
	{
		R1001 reg = new R1001();
		reg.setIND_MOV(hasInfo ? "0" : "1");
//		createR1010(); //Registro Obrigatório
		
		return reg;
	}
	
	/**
	 * REGISTRO 1010: REGISTROS DO BLOCO 1
	 * 
	 * @return
	 * @throws Exception
	 */
	public static R1010 createR1010() throws Exception
	{
		// FIXME: remover hardcoded
		
		R1010 reg = new R1010();
		reg.setREG("1010");
		reg.setIND_EXP("N");
		reg.setIND_CCRF("N");
		reg.setIND_COMB("N");
		reg.setIND_USINA("N");
		reg.setIND_VA("N");
		reg.setIND_EE("N");
		reg.setIND_CART("N");
		reg.setIND_FORM("N");
		reg.setIND_AER("N");
		reg.setIND_GIAF1("N");
		reg.setIND_GIAF3("N");
		reg.setIND_GIAF4("N");
		reg.setIND_REST_RESSARC_COMPL_ICMS("N");
		
		return reg;
	}
	
	/**
	 * REGISTRO 1600: INFORMACAO DE REGISTROS DE CARTAO DE CREDITO E DEBITO
	 * 
	 * @return
	 * @throws Exception
	 */
	// TODO: suportar cartão de crédito e R1600
//	public static R1600 createR1600(MLBRSalesCardTotal card) throws Exception
//	{
//		R1600 reg = new R1600();
//		reg.setCOD_PART(TextUtil.retiraEspecial(card.getC_BPartner().getValue()));
//		reg.setTOT_CREDITO(card.getLBR_CreditCardAmt());
//		reg.setTOT_DEBITO(card.getLBR_DebitCardAmt());
//		return reg;
//	}
	

	
	
	
	/**
	 * Retornar a conta de estoque do produto, no esquema contábil principal da empresa
	 * 
	 * @param M_Product_ID
	 * @return C_ElementValue_ID ou 0, se não houver
	 */
	public static int getProductAsseAcct(int M_Product_ID, String trxName) throws Exception
	{
		String sql = "SELECT ev.C_ElementValue_ID" +
				" FROM M_Product_Acct pa" +
				" INNER JOIN AD_ClientInfo ci ON ci.AD_Client_ID = pa.AD_Client_ID AND ci.C_AcctSchema1_ID = pa.C_AcctSchema_ID" +
				" INNER JOIN C_ValidCombination vc ON vc.C_ValidCombination_ID = pa.P_Asset_Acct" +
				" INNER JOIN C_ElementValue ev ON ev.C_ElementValue_ID = vc.Account_ID" +
				" WHERE pa.M_Product_ID = ? AND ev.IsActive = 'Y'";
		
		return Math.max(DB.getSQLValueEx(trxName, sql, M_Product_ID), 0);
	}
	
	
	/**
	 * Retornar a query para buscar as informações do inventário
	 * 
	 * Parametros do SQL
	 * 
	 * #1 - C_Period_ID
	 * #2 - CostingMethod
	 * #3 - AD_Client_ID
	 * #4 - AD_Org_ID
	 * #5 - MovementDate
	 * 
	 * 
	 * @return Sql String
	 */
	public static String getSQLInv()  throws Exception
	{
		// sql
		String sql = " SELECT 																			" +
				" 	mt.M_Product_ID,																	" +
				"   ROUND(SUM(MovementQty), 4) AS QtyOnHand, 											" +
				// sem suporte para tipo de depósito (ainda)
				// "	MAX(wh.lbr_WarehouseType) AS lbr_WarehouseType,										" +
				"	getCurrentCost(mt.AD_Client_ID, mt.M_Product_ID, ?::NUMERIC) AS CurrentCostPrice			    " + // # 1
				" FROM M_Transaction mt																	" +
				"	INNER JOIN M_Product p ON mt.M_Product_id = p.M_Product_id							" +
				"	INNER JOIN M_Locator l ON mt.M_Locator_id = l.M_Locator_id 							" +
				"	INNER JOIN M_Warehouse wh ON wh.M_Warehouse_id = l.M_Warehouse_id					" +
				" WHERE mt.AD_Client_ID = ? 															" + // # 2
				"   AND mt.AD_Org_ID = ?																" + // # 3
				"	AND mt.MovementDate <= ?															" +	// # 4
				"	AND wh.AD_Org_ID = mt.AD_Org_ID 													" +
				" GROUP BY																				" +
				" 	mt.AD_Client_ID, 																	" +
				"	mt.M_Product_ID																		" +
				" HAVING SUM(MovementQty) > 0															" +
				" ORDER BY mt.M_Product_ID																";

		//
		return sql;
	}
	
} // EFDUtil