package org.idempierelbr.sped.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.idempierelbr.sped.annotation.XMLFieldProperties;
import org.idempierelbr.sped.icmsipi.bean.RC100;
import org.idempierelbr.sped.icmsipi.util.RegSped;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Campos dos registros da EFD ICMS/IPI que o gerador escreve, na ordem do leiaute 021 (NT 2026.001
 * v1.0). Um campo a mais, a menos ou fora de ordem desloca os seguintes e o PVA recusa o arquivo.
 * <p>
 * A tabela foi tirada da NT, e não das classes. O nome segue o da NT, sem acento. Os campos 29 e 35 do
 * C170, que a NT chama de ALIQ_PIS e ALIQ_COFINS como os campos 27 e 33, levam o sufixo _REAIS.
 */
class EFDLeiauteTest {

	private static final String LEIAUTE_021 = """
			0000 COD_VER COD_FIN DT_INI DT_FIN NOME CNPJ CPF UF IE COD_MUN IM SUFRAMA IND_PERFIL IND_ATIV
			0001 IND_MOV
			0002 CLAS_ESTAB_IND
			0005 FANTASIA CEP END NUM COMPL BAIRRO FONE FAX EMAIL
			0100 NOME CPF CRC CNPJ CEP END NUM COMPL BAIRRO FONE FAX EMAIL COD_MUN
			0150 COD_PART NOME COD_PAIS CNPJ CPF IE COD_MUN SUFRAMA END NUM COMPL BAIRRO
			0190 UNID DESCR
			0200 COD_ITEM DESCR_ITEM COD_BARRA COD_ANT_ITEM UNID_INV TIPO_ITEM COD_NCM EX_IPI COD_GEN
			     COD_LST ALIQ_ICMS CEST
			0400 COD_NAT DESCR_NAT
			0460 COD_OBS TXT
			0500 DT_ALT COD_NAT_CC IND_CTA NIVEL COD_CTA NOME_CTA
			B001 IND_DAD
			C001 IND_MOV
			C100 IND_OPER IND_EMIT COD_PART COD_MOD COD_SIT SER NUM_DOC CHV_NFE DT_DOC DT_E_S VL_DOC
			     IND_PGTO VL_DESC VL_ABAT_NT VL_MERC IND_FRT VL_FRT VL_SEG VL_OUT_DA VL_BC_ICMS VL_ICMS
			     VL_BC_ICMS_ST VL_ICMS_ST VL_IPI VL_PIS VL_COFINS VL_PIS_ST VL_COFINS_ST
			C120 COD_DOC_IMP NUM_DOC_IMP PIS_IMP COFINS_IMP NUM_ACDRAW
			C170 NUM_ITEM COD_ITEM DESCR_COMPL QTD UNID VL_ITEM VL_DESC IND_MOV CST_ICMS CFOP COD_NAT
			     VL_BC_ICMS ALIQ_ICMS VL_ICMS VL_BC_ICMS_ST ALIQ_ST VL_ICMS_ST IND_APUR CST_IPI COD_ENQ
			     VL_BC_IPI ALIQ_IPI VL_IPI CST_PIS VL_BC_PIS ALIQ_PIS QUANT_BC_PIS ALIQ_PIS_REAIS VL_PIS
			     CST_COFINS VL_BC_COFINS ALIQ_COFINS QUANT_BC_COFINS ALIQ_COFINS_REAIS VL_COFINS COD_CTA
			     VL_ABAT_NT
			C190 CST_ICMS CFOP ALIQ_ICMS VL_OPR VL_BC_ICMS VL_ICMS VL_BC_ICMS_ST VL_ICMS_ST VL_RED_BC VL_IPI
			     COD_OBS
			C195 COD_OBS TXT_COMPL
			C500 IND_OPER IND_EMIT COD_PART COD_MOD COD_SIT SER SUB COD_CONS NUM_DOC DT_DOC DT_E_S VL_DOC
			     VL_DESC VL_FORN VL_SERV_NT VL_TERC VL_DA VL_BC_ICMS VL_ICMS VL_BC_ICMS_ST VL_ICMS_ST
			     COD_INF VL_PIS VL_COFINS TP_LIGACAO COD_GRUPO_TENSAO CHV_DOCe FIN_DOCe CHV_DOCe_REF
			     IND_DEST COD_MUN_DEST COD_CTA COD_MOD_DOC_REF HASH_DOC_REF SER_DOC_REF NUM_DOC_REF
			     MES_DOC_REF ENER_INJET OUTRAS_DED
			C590 CST_ICMS CFOP ALIQ_ICMS VL_OPR VL_BC_ICMS VL_ICMS VL_BC_ICMS_ST VL_ICMS_ST VL_RED_BC
			     COD_OBS
			D001 IND_MOV
			D100 IND_OPER IND_EMIT COD_PART COD_MOD COD_SIT SER SUB NUM_DOC CHV_CTE DT_DOC DT_A_P TP_CT_e
			     CHV_CTE_REF VL_DOC VL_DESC IND_FRT VL_SERV VL_BC_ICMS VL_ICMS VL_NT COD_INF COD_CTA
			     COD_MUN_ORIG COD_MUN_DEST
			D110 NUM_ITEM COD_ITEM VL_SERV VL_OUT
			D190 CST_ICMS CFOP ALIQ_ICMS VL_OPR VL_BC_ICMS VL_ICMS VL_RED_BC COD_OBS
			D500 IND_OPER IND_EMIT COD_PART COD_MOD COD_SIT SER SUB NUM_DOC DT_DOC DT_A_P VL_DOC VL_DESC
			     VL_SERV VL_SERV_NT VL_TERC VL_DA VL_BC_ICMS VL_ICMS COD_INF VL_PIS VL_COFINS COD_CTA
			     TP_ASSINANTE
			D590 CST_ICMS CFOP ALIQ_ICMS VL_OPR VL_BC_ICMS VL_ICMS VL_BC_ICMS_UF VL_ICMS_UF VL_RED_BC
			     COD_OBS
			E001 IND_MOV
			E100 DT_INI DT_FIN
			E110 VL_TOT_DEBITOS VL_AJ_DEBITOS VL_TOT_AJ_DEBITOS VL_ESTORNOS_CRED VL_TOT_CREDITOS
			     VL_AJ_CREDITOS VL_TOT_AJ_CREDITOS VL_ESTORNOS_DEB VL_SLD_CREDOR_ANT VL_SLD_APURADO
			     VL_TOT_DED VL_ICMS_RECOLHER VL_SLD_CREDOR_TRANSPORTAR DEB_ESP
			E111 COD_AJ_APUR DESCR_COMPL_AJ VL_AJ_APUR IND_BENEFICIO
			E116 COD_OR VL_OR DT_VCTO COD_REC NUM_PROC IND_PROC PROC TXT_COMPL MES_REF
			E200 UF DT_INI DT_FIN
			E210 IND_MOV_ST VL_SLD_CRED_ANT_ST VL_DEVOL_ST VL_RESSARC_ST VL_OUT_CRED_ST VL_AJ_CREDITOS_ST
			     VL_RETENCAO_ST VL_OUT_DEB_ST VL_AJ_DEBITOS_ST VL_SLD_DEV_ANT_ST VL_DEDUCOES_ST
			     VL_ICMS_RECOL_ST VL_SLD_CRED_ST_TRANSPORTAR DEB_ESP_ST
			E250 COD_OR VL_OR DT_VCTO COD_REC NUM_PROC IND_PROC PROC TXT_COMPL MES_REF
			E500 IND_APUR DT_INI DT_FIN
			E510 CFOP CST_IPI VL_CONT_IPI VL_BC_IPI VL_IPI
			E520 VL_SD_ANT_IPI VL_DEB_IPI VL_CRED_IPI VL_OD_IPI VL_OC_IPI VL_SC_IPI VL_SD_IPI
			E530 IND_AJ VL_AJ COD_AJ IND_DOC NUM_DOC DESCR_AJ
			G001 IND_MOV
			H001 IND_MOV
			H005 DT_INV VL_INV MOT_INV
			H010 COD_ITEM UNID QTD VL_UNIT VL_ITEM IND_PROP COD_PART TXT_COMPL COD_CTA VL_ITEM_IR
			K001 IND_MOV
			1001 IND_MOV
			1010 IND_EXP IND_CCRF IND_COMB IND_USINA IND_VA IND_EE IND_CART IND_FORM IND_AER IND_GIAF1
			     IND_GIAF3 IND_GIAF4 IND_REST_RESSARC_COMPL_ICMS
			""";

	static Stream<List<String>> registros() {
		List<List<String>> registros = new ArrayList<>();
		for (String token : LEIAUTE_021.trim().split("\\s+")) {
			// o nome do registro tem quatro posições e nenhum campo é assim
			if (token.matches("[0-9A-Z]\\d{3}"))
				registros.add(new ArrayList<>());
			registros.get(registros.size() - 1).add(token);
		}
		return registros.stream();
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("registros")
	void camposNaOrdemDoLeiaute021(List<String> registro) throws Exception {
		String reg = registro.get(0);
		List<String> campos = registro.subList(1, registro.size());

		assertThat(campos(create(reg), 21)).as("campos do registro " + reg).isEqualTo(campos);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("registros")
	void linhaTemTodosOsCampos(List<String> registro) throws Exception {
		RegSped reg = create(registro.get(0));
		reg.setLeiaute(21);

		String line = reg.toString();

		assertThat(line).as("um registro por linha").startsWith("|" + registro.get(0) + "|").endsWith("|\r\n");
		assertThat(line.chars().filter(c -> c == '|').count())
				.as("separadores: um antes do registro e um depois de cada campo")
				.isEqualTo(registro.size() + 1L);
	}

	@Test
	void leiaute020NaoTemOIndicadorDeBeneficio() throws Exception {
		RegSped e111 = create("E111");
		e111.setLeiaute(20);
		assertThat(e111.toString()).as("REG e três campos").isEqualTo("|E111||||\r\n");

		e111.setLeiaute(21);
		assertThat(e111.toString()).as("NT 2026.001: campo 05 IND_BENEFICIO").isEqualTo("|E111|||||\r\n");
	}

	/** Campos anotados, na ordem em que o RegSped os escreve */
	private static List<String> campos(RegSped reg, int leiaute) {
		return Arrays.stream(reg.getClass().getDeclaredFields())
				.map((Field field) -> field.getAnnotation(XMLFieldProperties.class))
				.filter(a -> a != null && a.isSPEDField() && a.leiaute() <= leiaute)
				.map(XMLFieldProperties::id)
				.toList();
	}

	private static RegSped create(String reg) throws Exception {
		return (RegSped) RC100.class.getClassLoader()
				.loadClass(RC100.class.getPackageName() + ".R" + reg)
				.getDeclaredConstructor().newInstance();
	}
}
