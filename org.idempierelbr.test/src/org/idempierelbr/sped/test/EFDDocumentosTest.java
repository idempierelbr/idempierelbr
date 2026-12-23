package org.idempierelbr.sped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import org.compiere.model.I_C_BPartner;
import org.idempierelbr.base.ibscbs.TotalIBSCBS;
import org.idempierelbr.sped.icmsipi.bean.R0150;
import org.idempierelbr.sped.icmsipi.bean.R0200;
import org.idempierelbr.sped.icmsipi.bean.RC100;
import org.idempierelbr.sped.icmsipi.bean.RC190;
import org.idempierelbr.sped.icmsipi.bean.RC195;
import org.idempierelbr.sped.icmsipi.bean.RC500;
import org.idempierelbr.sped.icmsipi.bean.RC590;
import org.idempierelbr.sped.icmsipi.bean.RD100;
import org.idempierelbr.sped.icmsipi.bean.RD190;
import org.idempierelbr.sped.icmsipi.bean.RE200;
import org.idempierelbr.sped.icmsipi.util.ArquivoEFD;
import org.idempierelbr.sped.icmsipi.util.EFDUtil;
import org.idempierelbr.sped.model.MLBRFactFiscal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

/**
 * Documentos fiscais na EFD ICMS/IPI (Guia Prático 3.2.5): situação, totais, registros analíticos e
 * exceções de preenchimento do C100. Sem banco: a linha da visão LBR_FactFiscal é simulada.
 */
class EFDDocumentosTest {

	private static final Timestamp DIA = Timestamp.valueOf("2027-01-15 00:00:00");
	private static final Timestamp FIM = Timestamp.valueOf("2027-01-31 00:00:00");

	// ---- arquivo

	@Test
	void contagemDasLinhas() {
		ArquivoEFD arquivo = new ArquivoEFD();
		arquivo.addBloco("0", "|0000|021|\r\n|0001|0|\r\n|0150|A|\r\n|0150|B|\r\n");
		arquivo.addBloco("B", "|B001|1|\r\n");

		assertThat(arquivo.close().split("\r\n")).containsExactly(
				"|0000|021|", "|0001|0|", "|0150|A|", "|0150|B|", "|0990|5|",
				"|B001|1|", "|B990|2|",
				"|9001|0|",
				"|9900|0000|1|", "|9900|0001|1|", "|9900|0150|2|", "|9900|0990|1|",
				"|9900|B001|1|", "|9900|B990|1|", "|9900|9001|1|",
				"|9900|9900|10|", "|9900|9990|1|", "|9900|9999|1|",
				"|9990|13|", // 9001, os dez 9900, ele mesmo e o 9999
				"|9999|20|");
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({ "2026-01-01, 020", "2026-12-01, 020", "2027-01-01, 021", "2027-03-01, 021" })
	void versaoDoLeiaute(String inicio, String versao) {
		assertThat(EFDUtil.getCOD_VER(Timestamp.valueOf(inicio + " 00:00:00"))).isEqualTo(versao);
	}

	@Test
	void periodoAnteriorA2026NaoTemLeiaute() {
		assertThatThrownBy(() -> EFDUtil.getCOD_VER(Timestamp.valueOf("2025-12-01 00:00:00")))
				.isInstanceOf(RuntimeException.class);
	}

	// ---- situação do documento

	@ParameterizedTest(name = "cStat {0}, não autorizada {1}, CFOP {2} -> {3}")
	@CsvSource(nullValues = "NULL", value = {
			"100,   false, 5.102, 00",
			"NULL,  false, 1.102, 00", // terceiro lançado sem o protocolo
			"NULL,  false, NULL,  00",
			"101,   true,  5.102, 02", // cancelada
			"151,   true,  5.102, 02",
			"155,   true,  5.102, 02",
			"' 101 ', true, 5.102, 02",
			"110,   true,  5.102, NULL", // denegada: o código 04 valeu até 31/12/2022
			"NULL,  true,  5.102, NULL", // própria e nunca transmitida
			"100,   false, 5.929, 08",
			"100,   false, 6929,  08",
			"100,   false, 5.353, 00",
	})
	void situacaoDoDocumento(String status, boolean naoAutorizada, String cfop, String esperado) {
		assertThat(EFDUtil.getCOD_SIT(status, naoAutorizada, cfop)).isEqualTo(esperado);
	}

	// ---- redução da base

	@ParameterizedTest(name = "CST {0}, operação {1}, base {2}, redução {3}% -> {4}")
	@CsvSource(nullValues = "NULL", value = {
			"020,  1000, 600, 40,   400",
			"070,  1000, 600, 40,   400",
			"020,  1100, 600, 40,   400", // o IPI está na operação e não na redução
			"020,  1000, 600, 0,    400", // sem o percentual: a diferença
			"020,  1000, 600, NULL, 400",
			"020,  1000, 0,   100,  1000",
			"000,  1000, 600, 40,   0",
			"0101, 1000, 0,   0,    0",
			"NULL, 1000, 0,   0,    0",
	})
	void valorDaReducaoDaBase(String cst, BigDecimal operacao, BigDecimal base, BigDecimal percentual,
			BigDecimal esperado) {
		assertThat(EFDUtil.getVL_RED_BC(cst, operacao, base, percentual)).isEqualByComparingTo(esperado);
	}

	// ---- C100

	@Test
	void totaisDaNotaSaoASomaDosItens() throws Exception {
		MLBRFactFiscal item1 = venda("100.00", "10.00", "5.00");
		MLBRFactFiscal item2 = venda("200.00", "0.00", "15.00");
		// o frete da visão é o do cabeçalho e não pode ser somado por item
		doReturn(new BigDecimal("20.00")).when(item1).getFreightAmt();
		doReturn(new BigDecimal("20.00")).when(item2).getFreightAmt();

		RC100 nota = nota(item1, item2);

		assertThat(nota.getVL_MERC()).isEqualByComparingTo("300.00");
		assertThat(nota.getVL_DESC()).isEqualByComparingTo("10.00");
		assertThat(nota.getVL_FRT()).isEqualByComparingTo("20.00");
		assertThat(nota.getVL_BC_ICMS()).isEqualByComparingTo("310.00");
		assertThat(nota.getVL_ICMS()).isEqualByComparingTo("55.80");
		assertThat(nota.getrC190()).as("mesmo CST, CFOP e alíquota").hasSize(1);
		assertThat(nota.getrC190().get(0).getVL_OPR()).as("produtos - desconto + frete").isEqualByComparingTo("310.00");
	}

	@Test
	void aliquotasIguaisComEscalasDiferentesFicamNoMesmoC190() throws Exception {
		MLBRFactFiscal item1 = venda("100.00", "0", "0");
		MLBRFactFiscal item2 = venda("100.00", "0", "0");
		doReturn(new BigDecimal("18")).when(item2).getLBR_ICMS_TaxRate();

		assertThat(nota(item1, item2).getrC190()).hasSize(1);
	}

	@Test
	void nfeDeEmissaoPropriaSoTemC190() throws Exception {
		RC100 nota = nota(venda("100.00", "0", "0"));
		nota.checkExceptions();

		assertThat(nota.getrC170()).isEmpty();
		assertThat(nota.getrC190()).hasSize(1);
		assertThat(campos(nota).get(4)).as("COD_PART").isEqualTo("CLI1");
	}

	@Test
	void notaCanceladaSoTemAIdentificacao() throws Exception {
		MLBRFactFiscal item = venda("100.00", "0", "0");
		doReturn("101").when(item).getLBR_NFeStatus();
		RC100 nota = nota(item);
		nota.checkExceptions();

		assertThat(nota.toString()).isEqualTo("|C100|1|0||55|02|001|123|" + item.getLBR_NFeID() + "|"
				+ "|".repeat(20) + "\r\n");
		assertThat(nota.getrC170()).isEmpty();
		assertThat(nota.getrC190()).isEmpty();
	}

	@Test
	void notaDeCupomMantemChaveESerieESaiSemICMS() throws Exception {
		MLBRFactFiscal item1 = venda("100.00", "0", "0");
		MLBRFactFiscal item2 = venda("50.00", "0", "0");
		doReturn("5.929").when(item1).getLBR_CFOP_Value();
		doReturn("5.929").when(item2).getLBR_CFOP_Value();
		RC100 nota = nota(item1, item2);
		nota.checkExceptions();

		assertThat(nota.getCOD_SIT()).isEqualTo("08");
		assertThat(nota.getSER()).isEqualTo("001");
		assertThat(nota.getCHV_NFE()).isEqualTo(item1.getLBR_NFeID());
		assertThat(nota.getrC170()).isEmpty();
		RC190 analitico = nota.getrC190().get(0);
		assertThat(analitico.getVL_OPR()).isEqualByComparingTo("150.00");
		assertThat(analitico.getVL_ICMS()).as("já debitado no cupom").isEqualByComparingTo("0");
	}

	@Test
	void nfceSemParticipanteESemSTIPIEPISCOFINS() throws Exception {
		MLBRFactFiscal item = venda("100.00", "0", "0");
		doReturn("65").when(item).getLBR_NFeModel();
		RC100 nota = nota(item);
		nota.checkExceptions();

		List<String> campos = campos(nota);
		assertThat(campos.get(4)).as("COD_PART").isEmpty();
		assertThat(campos.get(5)).as("COD_MOD").isEqualTo("65");
		assertThat(campos.subList(21, 23)).as("BC e ICMS").containsExactly("100,00", "18,00");
		assertThat(campos.subList(23, 30)).as("do VL_BC_ICMS_ST ao VL_COFINS_ST").containsOnly("");
		assertThat(nota.getrC190()).hasSize(1);
		assertThat(EFDUtil.needCreateR0s(item, R0150.class)).as("0150 sem quem o referencie").isFalse();
	}

	@Test
	void saidaPosteriorAoPeriodoFicaSemAData() throws Exception {
		MLBRFactFiscal item = venda("100.00", "0", "0");
		doReturn(Timestamp.valueOf("2027-02-02 00:00:00")).when(item).getDateDelivered();
		assertThat(nota(item).getDT_E_S()).isNull();

		doReturn(Timestamp.valueOf("2027-01-31 18:30:00")).when(item).getDateDelivered();
		assertThat(nota(item).getDT_E_S()).as("no último dia, com hora").isNotNull();
	}

	// ---- entrada sem direito a crédito

	@Test
	void entradaDeComercioLevaSTEIPIParaOValorDoItem() throws Exception {
		MLBRFactFiscal comST = compra("1000.00");
		doReturn(new BigDecimal("18")).when(comST).getLBR_ICMSST_TaxRate();
		doReturn(new BigDecimal("1400.00")).when(comST).getLBR_ICMSST_TaxBaseAmt();
		doReturn(new BigDecimal("72.00")).when(comST).getLBR_ICMSST_TaxAmt();
		doReturn(new BigDecimal("5")).when(comST).getLBR_IPI_TaxRate();
		doReturn(new BigDecimal("1000.00")).when(comST).getLBR_IPI_TaxBaseAmt();
		doReturn(new BigDecimal("50.00")).when(comST).getLBR_IPI_TaxAmt();
		MLBRFactFiscal semST = compra("500.00");

		RC100 nota = nota(comST, semST);
		nota.checkExceptions();

		assertThat(nota.getVL_MERC()).as("1.000 + 72 + 50 + 500").isEqualByComparingTo("1622.00");
		assertThat(nota.getVL_ICMS_ST()).isEqualByComparingTo("0");
		assertThat(nota.getVL_IPI()).isEqualByComparingTo("0");
		assertThat(nota.getVL_ICMS()).as("só o crédito do item sem ST").isEqualByComparingTo("90.00");
		assertThat(nota.getrC170().get(0).getVL_ITEM()).isEqualByComparingTo("1122.00");
		assertThat(nota.getrC170().get(1).getVL_ITEM()).isEqualByComparingTo("500.00");

		RC195 obs = EFDUtil.createRC195(nota);
		assertThat(obs.toString()).isEqualTo("|C195|1|ICMS ST: 72,00 / IPI: 50,00|\r\n");
		assertThat(EFDUtil.createR0460().getCOD_OBS()).isEqualTo(obs.getCOD_OBS());
	}

	@Test
	void entradaSemSTNemIPINaoTemObservacao() throws Exception {
		assertThat(EFDUtil.createRC195(nota(compra("500.00")))).isNull();
	}

	@Test
	void industriaMantemOCreditoDeIPI() throws Exception {
		MLBRFactFiscal item = compra("1000.00");
		doReturn(MLBRFactFiscal.LBR_SPED_ACTIVITY_IndustryOrEquivalent).when(item).getLBR_SPED_Activity();
		doReturn(new BigDecimal("5")).when(item).getLBR_IPI_TaxRate();
		doReturn(new BigDecimal("50.00")).when(item).getLBR_IPI_TaxAmt();

		RC100 nota = nota(item);

		assertThat(nota.getVL_MERC()).isEqualByComparingTo("1000.00");
		assertThat(nota.getVL_IPI()).isEqualByComparingTo("50.00");
		assertThat(EFDUtil.createRC195(nota)).isNull();
	}

	@Test
	void servicoNaoMovimentaEstoque() throws Exception {
		MLBRFactFiscal item = compra("10.00");
		assertThat(EFDUtil.createRC170(item, 1).getIND_MOV()).as("0 - movimenta").isEqualTo("0");

		doReturn(true).when(item).isService();
		assertThat(EFDUtil.createRC170(item, 1).getIND_MOV()).as("1 - não movimenta").isEqualTo("1");
	}

	@Test
	void unidadeVaziaEAMesmaEmTodosOsRegistros() throws Exception {
		MLBRFactFiscal item = compra("10.00");
		doReturn(null).when(item).getUOMSymbol();

		assertThat(EFDUtil.createRC170(item, 1).getUNID())
				.isEqualTo(EFDUtil.createR0190(item).getUNID())
				.isNotBlank();
	}

	// ---- C500 e D100

	@Test
	void energiaAgrupaPorCSTCFOPEAliquotaESomaNoCabecalho() {
		RC500 conta = new RC500();
		conta.setVL_DOC(new BigDecimal("300.00"));
		conta.setVL_BC_ICMS(BigDecimal.ZERO);
		conta.setVL_ICMS(BigDecimal.ZERO);
		conta.setVL_BC_ICMS_ST(BigDecimal.ZERO);
		conta.setVL_ICMS_ST(BigDecimal.ZERO);
		conta.addrC590(c590("000", "18", "100.00", "18.00"));
		conta.addrC590(c590("000", "18.00", "50.00", "9.00"));
		conta.addrC590(c590("040", "0", "0", "0"));

		assertThat(conta.getrC590()).hasSize(2);
		assertThat(conta.getVL_BC_ICMS()).isEqualByComparingTo("150.00");
		assertThat(conta.getVL_ICMS()).isEqualByComparingTo("27.00");
		assertThat(conta.getVL_SERV_NT()).as("300 - 150").isEqualByComparingTo("150.00");
	}

	@Test
	void fretePorCSTCFOPEAliquota() {
		RD100 cte = new RD100();
		cte.setVL_SERV(new BigDecimal("150.00"));
		cte.setVL_BC_ICMS(BigDecimal.ZERO);
		cte.setVL_ICMS(BigDecimal.ZERO);
		cte.addrD190(d190("100.00", "12.00"));
		cte.addrD190(d190("50.00", "6.00"));

		assertThat(cte.getrD190()).hasSize(1);
		assertThat(cte.getVL_BC_ICMS()).as("a base, e não o valor do ICMS").isEqualByComparingTo("150.00");
		assertThat(cte.getVL_ICMS()).isEqualByComparingTo("18.00");
		assertThat(cte.getVL_NT()).isEqualByComparingTo("0");
	}

	@Test
	void conhecimentoDeTransporteSoCriaOParticipante() throws Exception {
		MLBRFactFiscal cte = compra("10.00");
		doReturn("57").when(cte).getLBR_NFeModel();

		assertThat(EFDUtil.needCreateR0s(cte, R0150.class)).isTrue();
		assertThat(EFDUtil.needCreateR0s(cte, R0200.class)).as("0200 sem quem o referencie").isFalse();
	}

	// ---- ST por UF

	@Test
	void saldoCredorDaSTSaiSemSinal() throws Exception {
		RE200 uf = EFDUtil.createRE200("PR", DIA, FIM);
		uf.setrE210(EFDUtil.createRE210());
		uf.getrE210().addrE250(EFDUtil.createRE250(false, DIA, new BigDecimal("30.00"), FIM, "123"));
		uf.addValuesE210(new BigDecimal("100.00"), new BigDecimal("30.00"));

		assertThat(uf.getrE210().getVL_SLD_CRED_ST_TRANSPORTAR()).isEqualByComparingTo("70.00");
		assertThat(uf.getrE210().getVL_ICMS_RECOL_ST()).isEqualByComparingTo("0");
	}

	// ---- cenário

	/** Venda da organização, NF-e autorizada, ICMS de 18% sobre produtos - desconto + frete */
	private static MLBRFactFiscal venda(String produtos, String desconto, String frete) throws Exception {
		MLBRFactFiscal fact = fact(true, "5.102", produtos, desconto, frete);
		doReturn("1").when(fact).getLBR_NFE_OperationType();
		doReturn("100").when(fact).getLBR_NFeStatus();
		return fact;
	}

	/** Compra de um comércio, lançada sem o protocolo da SEFAZ, com ICMS de 18% */
	private static MLBRFactFiscal compra(String produtos) throws Exception {
		MLBRFactFiscal fact = fact(false, "1.102", produtos, "0", "0");
		doReturn("0").when(fact).getLBR_NFE_OperationType();
		return fact;
	}

	private static MLBRFactFiscal fact(boolean propria, String cfop, String produtos, String desconto, String frete)
			throws Exception {
		MLBRFactFiscal fact = mock(MLBRFactFiscal.class, invocation -> invocation.getMethod().getReturnType() == BigDecimal.class
				? BigDecimal.ZERO : Mockito.RETURNS_DEFAULTS.answer(invocation));
		BigDecimal base = new BigDecimal(produtos).subtract(new BigDecimal(desconto)).add(new BigDecimal(frete));

		doCallRealMethod().when(fact).getLineTotalAmt();
		doCallRealMethod().when(fact).isNFeNotAuthorized();
		doReturn(TotalIBSCBS.liquido(new BigDecimal(produtos), new BigDecimal(desconto), new BigDecimal(frete), null, null,
				null)).when(fact).getLineAmounts();
		doReturn(propria).when(fact).isLBR_IsDocIssuedByOrg();
		doReturn("55").when(fact).getLBR_NFeModel();
		doReturn("1").when(fact).getLBR_NFeSerie();
		doReturn("123").when(fact).getDocumentNo();
		// chave fictícia: só o modelo tem significado
		doReturn("0".repeat(20) + "55" + "0".repeat(22)).when(fact).getLBR_NFeID();
		I_C_BPartner parceiro = mock(I_C_BPartner.class);
		doReturn("CLI1").when(parceiro).getValue();
		doReturn(parceiro).when(fact).getC_BPartner();
		doReturn(DIA).when(fact).getDateDoc();
		doReturn(DIA).when(fact).getDateDelivered();
		doReturn("2").when(fact).getLBR_SPED_Activity();
		doReturn("PROD1").when(fact).getProductValue();
		doReturn("UN").when(fact).getUOMSymbol();
		doReturn(cfop).when(fact).getLBR_CFOP_Value();
		doReturn("000").when(fact).getLBR_ICMS_TaxStatus();
		doReturn(new BigDecimal("18.00")).when(fact).getLBR_ICMS_TaxRate();
		doReturn(base).when(fact).getLBR_ICMS_TaxBaseAmt();
		doReturn(base.multiply(new BigDecimal("0.18"))).when(fact).getLBR_ICMS_TaxAmt();
		return fact;
	}

	private static RC100 nota(MLBRFactFiscal... itens) throws Exception {
		RC100 nota = EFDUtil.createRC100(itens[0], FIM);
		for (int i = 0; i < itens.length; i++)
			nota.addrC170(EFDUtil.createRC170(itens[i], i + 1));
		return nota;
	}

	/** Campos da linha: o índice é o número do campo no leiaute (01 = REG) */
	private static List<String> campos(RC100 nota) {
		return Arrays.asList(nota.toString().replace("\r\n", "").split("\\|", -1));
	}

	private static RC590 c590(String cst, String aliquota, String base, String icms) {
		RC590 reg = new RC590();
		reg.setCST_ICMS(cst);
		reg.setCFOP("1253");
		reg.setALIQ_ICMS(new BigDecimal(aliquota));
		reg.setVL_OPR(new BigDecimal(base));
		reg.setVL_BC_ICMS(new BigDecimal(base));
		reg.setVL_ICMS(new BigDecimal(icms));
		reg.setVL_BC_ICMS_ST(BigDecimal.ZERO);
		reg.setVL_ICMS_ST(BigDecimal.ZERO);
		reg.setVL_RED_BC(BigDecimal.ZERO);
		return reg;
	}

	private static RD190 d190(String base, String icms) {
		RD190 reg = new RD190();
		reg.setCST_ICMS("000");
		reg.setCFOP("1353");
		reg.setALIQ_ICMS(new BigDecimal("12"));
		reg.setVL_OPR(new BigDecimal(base));
		reg.setVL_BC_ICMS(new BigDecimal(base));
		reg.setVL_ICMS(new BigDecimal(icms));
		reg.setVL_RED_BC(BigDecimal.ZERO);
		return reg;
	}
}
