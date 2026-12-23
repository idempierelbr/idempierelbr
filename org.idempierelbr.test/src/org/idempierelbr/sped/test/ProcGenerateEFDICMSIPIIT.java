package org.idempierelbr.sped.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.compiere.model.MAttachment;
import org.compiere.model.MCity;
import org.compiere.model.MProcess;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ServerProcessCtl;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.Test;

/**
 * Geração do arquivo da EFD ICMS/IPI (processo LBR_ProcGenerateEFDICMSIPI) com os documentos do
 * GardenWorld: o arquivo sai inteiro, com a contagem certa e sem registro que ninguém referencia.
 * <p>
 * O conteúdo de cada registro está no {@link EFDDocumentosTest} e os campos, no {@link EFDLeiauteTest}.
 */
class ProcGenerateEFDICMSIPIIT extends AbstractLBRTestCase {

	private static final int ORG = DictionaryIDs.AD_Org.HQ.id;
	private static final Timestamp JANEIRO = Timestamp.valueOf("2027-01-01 00:00:00");
	private static final Timestamp FEVEREIRO = Timestamp.valueOf("2027-02-01 00:00:00");
	private static final Timestamp DEZEMBRO = Timestamp.valueOf("2026-12-01 00:00:00");

	@Test
	void arquivoDoComercio() {
		createSPEDOptions("2", true);
		PO icms = createAssessment("ICMSPROD", JANEIRO, "300.00", "100.00");
		addAjuste(icms, "3", "7.50"); // estorno de débitos
		Timestamp dia = Timestamp.valueOf("2027-01-10 00:00:00");

		int venda = addNotaFiscal(dia, true, "55", "100");
		addLinha(venda, 10, "5.102", "1000.00", "50.00", "180.00");
		addLinha(venda, 20, "5.102", "500.00", "0.00", "90.00");
		int cupom = addNotaFiscal(dia, true, "55", "100");
		addLinha(cupom, 10, "5.929", "80.00", "0", "14.40");
		int cancelada = addNotaFiscal(dia, true, "55", "101");
		addLinha(cancelada, 10, "5.102", "70.00", "0", "12.60");
		int consumidor = addNotaFiscal(dia, true, "65", "100");
		addLinha(consumidor, 10, "5.102", "30.00", "0", "5.40");
		int compra = addNotaFiscal(dia, false, "55", null);
		addLinha(compra, 10, "1.102", "400.00", "0", "72.00");
		int frete = addNotaFiscal(dia, false, "57", null);
		addLinha(frete, 10, "1.353", "60.00", "0", "7.20");
		int rejeitada = addNotaFiscal(dia, true, "55", "302");
		addLinha(rejeitada, 10, "5.102", "10.00", "0", "1.80");

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		List<String[]> arquivo = arquivo(pi);
		assertEstrutura(arquivo);

		assertThat(only(arquivo, "0000")[2]).as("COD_VER").isEqualTo("021");
		assertThat(only(arquivo, "0000")[15]).as("IND_ATIV").isEqualTo("1");
		assertThat(regs(arquivo, "C100")).as("a rejeitada fica fora").hasSize(5);
		assertThat(regs(arquivo, "C100")).filteredOn(r -> r[5].equals("65")).hasSize(1)
				.allSatisfy(r -> assertThat(r[4]).as("NFC-e sem participante").isEmpty());
		assertThat(regs(arquivo, "C100")).filteredOn(r -> r[6].equals("02")).hasSize(1);
		assertThat(regs(arquivo, "C100")).filteredOn(r -> r[6].equals("08")).hasSize(1);

		String[] c100 = regs(arquivo, "C100").stream()
				.filter(r -> r[8].equals(String.valueOf(venda))).findFirst().orElseThrow();
		assertThat(c100[12]).as("VL_DOC").isEqualTo("1550,00");
		assertThat(c100[16]).as("VL_MERC").isEqualTo("1500,00");
		assertThat(c100[18]).as("VL_FRT, somado das linhas").isEqualTo("50,00");
		assertThat(c100[22]).as("VL_ICMS").isEqualTo("270,00");

		assertThat(regs(arquivo, "C170")).as("só da nota de terceiro").hasSize(1);
		assertThat(regs(arquivo, "D100")).hasSize(1);
		assertThat(only(arquivo, "D100")[21]).as("VL_NT: todo o serviço é tributado").isEqualTo("0,00");
		assertThat(only(arquivo, "D190")[2]).as("CST do D190").isNotEmpty();
		assertThat(only(arquivo, "E110")[2]).as("VL_TOT_DEBITOS").isEqualTo("300,00");
		assertThat(only(arquivo, "E110")[9]).as("VL_ESTORNOS_DEB").isEqualTo("7,50");
		assertThat(only(arquivo, "E110")[13]).as("VL_ICMS_RECOLHER").isEqualTo("192,50");
		assertThat(only(arquivo, "E111")[5]).as("IND_BENEFICIO sem o indicador na linha").isEqualTo("0");
		assertThat(only(arquivo, "E116")[2]).as("COD_OR: ICMS a recolher").isEqualTo("000");
		assertThat(only(arquivo, "E116")[3]).as("VL_OR igual ao ICMS a recolher").isEqualTo("192,50");
		assertThat(regs(arquivo, "E500")).as("comércio não apura o IPI").isEmpty();
		assertThat(regs(arquivo, "H005")).as("inventário só em fevereiro").isEmpty();

		assertThat(pi.getLogInfo()).as("o que não saiu ou falta completar")
				.contains("Documentos não escriturados: 1 (sem autorização na SEFAZ)", "E116", "1 CT-e")
				.doesNotContain("0002");
	}

	@Test
	void arquivoDaIndustriaComInventario() {
		PO options = createSPEDOptions("0", true);
		options.set_ValueOfColumn("LBR_SPED_IndustrialClass", "04");
		options.saveEx();
		createAssessment("ICMSPROD", FEVEREIRO, "0", "0");
		PO ipi = createAssessment("IPI", FEVEREIRO, "50.00", "0");
		addAjuste(ipi, "2", "4.00"); // outros créditos
		int venda = addNotaFiscal(Timestamp.valueOf("2027-02-10 00:00:00"), true, "55", "100");
		addLinha(venda, 10, "5.101", "1000.00", "0", "180.00");

		ProcessInfo pi = generate(FEVEREIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		List<String[]> arquivo = arquivo(pi);
		assertEstrutura(arquivo);
		assertThat(arquivo.get(2)).as("0002 logo depois da abertura do bloco 0").containsExactly("", "0002", "04", "");
		assertThat(pi.getLogInfo()).doesNotContain("0002");
		assertThat(only(arquivo, "E520")[6]).as("VL_OC_IPI").isEqualTo("4,00");
		assertThat(regs(arquivo, "E530")).hasSize(1);
		assertThat(regs(arquivo, "E116")).as("sem ICMS a recolher").isEmpty();
		assertThat(only(arquivo, "H005")[2]).as("DT_INV").isEqualTo("31122026");
		assertThat(regs(arquivo, "H010")).as("estoque do GardenWorld").isNotEmpty();
		assertThat(regs(arquivo, "0500")).as("conta do esquema contábil principal").isNotEmpty();
	}

	@Test
	void industriaSemClassificacaoAvisa() {
		createSPEDOptions("0", true);
		createAssessment("ICMSPROD", JANEIRO, "0", "0");
		createAssessment("IPI", JANEIRO, "0", "0");

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		assertThat(regs(arquivo(pi), "0002")).isEmpty();
		assertThat(pi.getLogInfo()).contains("0002");
	}

	@Test
	void ajusteComIndicadorDeBeneficio() {
		createSPEDOptions("2", true);
		PO ajuste = addAjuste(createAssessment("ICMSPROD", JANEIRO, "10.00", "0"), "2", "1.00");
		ajuste.set_ValueOfColumn("LBR_SPED_BenefitIndicator", "3");
		ajuste.saveEx();

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		assertThat(only(arquivo(pi), "E111")[5]).as("IND_BENEFICIO").isEqualTo("3");
	}

	/** Conhecimento lançado pela fatura, com as cidades nos Detalhes Fiscais */
	@Test
	void municipiosDoConhecimentoDeTransporte() {
		createSPEDOptions("2", true);
		createAssessment("ICMSPROD", JANEIRO, "0", "0");
		int origem = getC_City_ID("3550308");
		addCidades(addFatura("57", "1.353", "111", "100.00"), origem, getC_City_ID("4106902"));
		addCidades(addFatura("57", "1.353", "222", "100.00"), origem, createCidadeNoExterior());
		addCidades(addFatura("57", "1.353", "333", "100.00"), origem, 0);

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		List<String[]> arquivo = arquivo(pi);
		assertEstrutura(arquivo);
		assertThat(regs(arquivo, "D100").stream().map(r -> r[9] + " " + r[24] + " " + r[25]).toList())
				.as("NUM_DOC, COD_MUN_ORIG e COD_MUN_DEST")
				.containsExactlyInAnyOrder("111 3550308 4106902", "222 3550308 9999999", "333 3550308 ");
		assertThat(pi.getLogInfo()).as("só o que está sem a cidade de destino").contains("1 CT-e");
	}

	/** Energia lançada só pela fatura, com o documento fiscal em LBR_FiscalDoc e sem Nota Fiscal */
	@Test
	void contasDeEnergiaLancadasPelaFatura() {
		createSPEDOptions("2", true);
		createAssessment("ICMSPROD", JANEIRO, "0", "0");
		addFatura("06", "1.253", "111", "100.00", "50.00");
		addFatura("06", "1.253", "222", "30.00", "20.00");

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		List<String[]> arquivo = arquivo(pi);
		assertEstrutura(arquivo);
		assertThat(regs(arquivo, "C500")).as("um por fatura, mesmo no mesmo dia").hasSize(2);
		assertThat(regs(arquivo, "C500").stream().map(r -> r[10]).toList()).containsExactlyInAnyOrder("111", "222");
		assertThat(regs(arquivo, "C500").stream().map(r -> r[19]).toList()).as("VL_BC_ICMS, somada das linhas")
				.containsExactlyInAnyOrder("150,00", "50,00");
		assertThat(regs(arquivo, "C500").stream().map(r -> r[20]).toList()).as("VL_ICMS")
				.containsExactlyInAnyOrder("27,00", "9,00");
		assertThat(regs(arquivo, "C590")).as("linhas com o mesmo CST, CFOP e alíquota").hasSize(2);
	}

	@Test
	void leiaute020Em2026() {
		createSPEDOptions("2", true);
		addAjuste(createAssessment("ICMSPROD", DEZEMBRO, "10.00", "0"), "0", "1.00");

		ProcessInfo pi = generate(DEZEMBRO);

		assertThat(pi.isError()).as(pi.getSummary()).isFalse();
		List<String[]> arquivo = arquivo(pi);
		assertEstrutura(arquivo);
		assertThat(only(arquivo, "0000")[2]).isEqualTo("020");
		assertThat(only(arquivo, "E111")).as("REG e três campos, sem o IND_BENEFICIO").hasSize(6);
	}

	@Test
	void semApuracaoAvisa() {
		createSPEDOptions("2", true);

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).isTrue();
		assertThat(pi.getSummary()).contains("apuração de ICMS");
	}

	@Test
	void semContadorAvisa() {
		createSPEDOptions("2", false);
		createAssessment("ICMSPROD", JANEIRO, "0", "0");

		ProcessInfo pi = generate(JANEIRO);

		assertThat(pi.isError()).isTrue();
		assertThat(pi.getSummary()).contains("contador");
	}

	// ---- arquivo

	/** O que o PVA confere antes do conteúdo: ordem dos blocos, contagens e tabelas do bloco 0 */
	private static void assertEstrutura(List<String[]> arquivo) {
		assertThat(arquivo.get(0)[1]).isEqualTo("0000");
		assertThat(arquivo.stream().map(r -> r[1]).filter(r -> r.endsWith("001")).toList())
				.containsExactly("0001", "B001", "C001", "D001", "E001", "G001", "H001", "K001", "1001", "9001");

		Map<String, Integer> total = new HashMap<>();
		for (String[] r : arquivo)
			total.merge(r[1], 1, Integer::sum);
		for (String[] r : regs(arquivo, "9900"))
			assertThat(r[3]).as("9900 do " + r[2]).isEqualTo(String.valueOf(total.get(r[2])));
		assertThat(regs(arquivo, "9900")).as("um 9900 por tipo de registro").hasSize(total.size());
		assertThat(only(arquivo, "9999")[2]).isEqualTo(String.valueOf(arquivo.size()));
		for (String bloco : new String[] { "0", "B", "C", "D", "E", "G", "H", "K", "1" })
			assertThat(only(arquivo, bloco + "990")[2]).as(bloco + "990").isEqualTo(String.valueOf(
					arquivo.stream().filter(r -> r[1].startsWith(bloco)).count()));

		assertReferencias(arquivo, "0150", ref("C100", 4), ref("C500", 4), ref("D100", 4));
		assertReferencias(arquivo, "0200", ref("C170", 3), ref("H010", 2));
		assertReferencias(arquivo, "0190", ref("C170", 6), ref("0200", 6), ref("H010", 3));
		assertReferencias(arquivo, "0400", ref("C170", 12));
		assertReferencias(arquivo, "0460", ref("C195", 2));
		assertThat(regs(arquivo, "0500").stream().map(r -> r[6]).toList()).as("contas do 0500")
				.containsExactlyInAnyOrderElementsOf(regs(arquivo, "H010").stream().map(r -> r[10])
						.filter(conta -> !conta.isEmpty()).distinct().toList());
	}

	/** Todo código usado está na tabela, e todo código da tabela é usado e único */
	private static void assertReferencias(List<String[]> arquivo, String tabela, Object[]... usos) {
		List<String> usados = new ArrayList<>();
		for (Object[] uso : usos)
			for (String[] r : regs(arquivo, (String) uso[0]))
				if (!r[(int) uso[1]].isEmpty())
					usados.add(r[(int) uso[1]]);
		assertThat(regs(arquivo, tabela).stream().map(r -> r[2]).toList()).as("códigos do " + tabela)
				.containsExactlyInAnyOrderElementsOf(usados.stream().distinct().toList());
	}

	private static Object[] ref(String reg, int campo) {
		return new Object[] { reg, campo };
	}

	private static List<String[]> regs(List<String[]> arquivo, String reg) {
		return arquivo.stream().filter(r -> r[1].equals(reg)).toList();
	}

	private static String[] only(List<String[]> arquivo, String reg) {
		assertThat(regs(arquivo, reg)).as(reg).hasSize(1);
		return regs(arquivo, reg).get(0);
	}

	/** Linhas do anexo. O índice do campo é o número dele no leiaute (01 = REG) */
	private List<String[]> arquivo(ProcessInfo pi) {
		MAttachment attachment = MAttachment.get(Env.getCtx(), pi.getTable_ID(), pi.getRecord_ID(), null, getTrxName());
		assertThat(attachment).as("arquivo anexado").isNotNull();
		assertThat(attachment.getEntryCount()).isEqualTo(1);
		String text = new String(attachment.getEntryData(0), StandardCharsets.ISO_8859_1);
		assertThat(text).endsWith("|\r\n").doesNotContain("null");
		return Arrays.stream(text.split("\r\n")).map(line -> line.split("\\|", -1)).toList();
	}

	// ---- cenário

	private ProcessInfo generate(Timestamp inicio) {
		PO sped = MTable.get(Env.getCtx(), "LBR_SPED").getPO(0, getTrxName());
		sped.setAD_Org_ID(ORG);
		sped.set_ValueOfColumn("C_Period_ID", getC_Period_ID(inicio));
		sped.set_ValueOfColumn("C_Year_ID", DB.getSQLValueEx(getTrxName(),
				"SELECT C_Year_ID FROM C_Period WHERE C_Period_ID=?", getC_Period_ID(inicio)));
		sped.saveEx();

		MProcess process = new Query(Env.getCtx(), MProcess.Table_Name, "Value=?", null)
				.setParameters("LBR_ProcGenerateEFDICMSIPI").first();
		ProcessInfo pi = new ProcessInfo(process.getName(), process.get_ID());
		pi.setAD_Client_ID(getAD_Client_ID());
		pi.setAD_User_ID(getAD_User_ID());
		pi.setTable_ID(sped.get_Table_ID());
		pi.setRecord_ID(sped.get_ID());
		pi.setTransactionName(getTrxName());
		// managedTrx=false: o processo não confirma a transação do teste
		ServerProcessCtl.process(pi, getTrx(), false);
		return pi;
	}

	private int getC_Period_ID(Timestamp inicio) {
		int C_Period_ID = DB.getSQLValueEx(getTrxName(),
				"SELECT C_Period_ID FROM C_Period WHERE AD_Client_ID=? AND StartDate=?", getAD_Client_ID(), inicio);
		assertThat(C_Period_ID).as("período de " + inicio + " no GardenWorld").isPositive();
		return C_Period_ID;
	}

	private PO createSPEDOptions(String atividade, boolean contador) {
		PO options = MTable.get(Env.getCtx(), "LBR_SPEDOptions").getPO(0, getTrxName());
		options.setAD_Org_ID(ORG);
		options.set_ValueOfColumn("LBR_SPED_Activity", atividade);
		options.set_ValueOfColumn("LBR_SPED_Profile", "A");
		if (contador) {
			options.set_ValueOfColumn("LBR_BP_Accountant_ID", DictionaryIDs.C_BPartner.TREE_FARM.id);
			options.set_ValueOfColumn("LBR_CRC", "SP000000");
		}
		options.saveEx();

		// a visão só lista documentos de organização ligada a um parceiro. CNPJ fictício
		DB.executeUpdateEx("UPDATE C_BPartner SET AD_OrgBP_ID=?, LBR_CNPJ='11222333000181' WHERE C_BPartner_ID=?",
				new Object[] { ORG, DictionaryIDs.C_BPartner.SEED_FARM.id }, getTrxName());
		return options;
	}

	private PO createAssessment(String taxName, Timestamp inicio, String debitos, String creditos) {
		PO assessment = MTable.get(Env.getCtx(), "LBR_TaxAssessment").getPO(0, getTrxName());
		assessment.setAD_Org_ID(ORG);
		assessment.set_ValueOfColumn("LBR_TaxName_ID", DB.getSQLValueEx(getTrxName(),
				"SELECT LBR_TaxName_ID FROM LBR_TaxName WHERE Name=? AND AD_Client_ID=0", taxName));
		assessment.set_ValueOfColumn("C_Period_ID", getC_Period_ID(inicio));
		assessment.set_ValueOfColumn("CumulatedAmt", Env.ZERO);
		assessment.set_ValueOfColumn("LBR_SaldoCredorTransportar", Env.ZERO);
		assessment.set_ValueOfColumn("TotalAmt", Env.ZERO);
		assessment.saveEx();
		DB.executeUpdateEx("UPDATE LBR_TaxAssessment SET TotalDr=?, TotalCr=? WHERE LBR_TaxAssessment_ID=?",
				new Object[] { new BigDecimal(debitos), new BigDecimal(creditos), assessment.get_ID() }, getTrxName());
		return assessment;
	}

	private PO addAjuste(PO assessment, String type, String amt) {
		PO line = MTable.get(Env.getCtx(), "LBR_TaxAssessmentLine").getPO(0, getTrxName());
		line.setAD_Org_ID(ORG);
		line.set_ValueOfColumn("LBR_TaxAssessment_ID", assessment.get_ID());
		line.set_ValueOfColumn("Type", type);
		line.set_ValueOfColumn("Amt", new BigDecimal(amt));
		line.set_ValueOfColumn("Description", "Ajuste de teste");
		line.saveEx();
		return line;
	}

	private int getC_City_ID(String codigo) {
		return DB.getSQLValueEx(getTrxName(), "SELECT C_City_ID FROM C_City WHERE LBR_CityCode=?", codigo);
	}

	private int createCidadeNoExterior() {
		MCity city = new MCity(Env.getCtx(), 0, getTrxName());
		city.setName("Montevideo");
		city.setC_Country_ID(DB.getSQLValueEx(getTrxName(), "SELECT C_Country_ID FROM C_Country WHERE CountryCode='UY'"));
		city.saveEx();
		return city.get_ID();
	}

	private void addCidades(PO fiscalDoc, int origem, int destino) {
		fiscalDoc.set_ValueOfColumn("LBR_From_City_ID", origem);
		if (destino > 0)
			fiscalDoc.set_ValueOfColumn("LBR_To_City_ID", destino);
		fiscalDoc.saveEx();
	}

	/** Fatura de compra com uma linha por valor, de ICMS a 18%, no dia 10/01/2027 */
	private PO addFatura(String modelo, String cfop, String numero, String... valores) {
		int client = getAD_Client_ID();
		Timestamp dia = Timestamp.valueOf("2027-01-10 00:00:00");
		int invoice = DB.getNextID(client, "C_Invoice", getTrxName());
		int parceiro = DictionaryIDs.C_BPartner.JOE_BLOCK.id;
		int docType = DB.getSQLValueEx(getTrxName(),
				"SELECT MIN(C_DocType_ID) FROM C_DocType WHERE AD_Client_ID=? AND DocBaseType='API'", client);
		BigDecimal total = Arrays.stream(valores).map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);

		DB.executeUpdateEx("INSERT INTO C_Invoice (C_Invoice_ID, AD_Client_ID, AD_Org_ID, CreatedBy, UpdatedBy, IsSOTrx, "
				+ "DocumentNo, DocStatus, DocAction, C_DocType_ID, C_DocTypeTarget_ID, DateInvoiced, DateAcct, C_BPartner_ID, "
				+ "C_BPartner_Location_ID, C_Currency_ID, PaymentRule, C_PaymentTerm_ID, M_PriceList_ID, GrandTotal, TotalLines) "
				+ "VALUES (?, ?, ?, 0, 0, 'N', ?, 'CO', 'CL', ?, ?, ?, ?, ?, "
				+ "(SELECT MIN(C_BPartner_Location_ID) FROM C_BPartner_Location WHERE C_BPartner_ID=?), 100, 'P', "
				+ "(SELECT MIN(C_PaymentTerm_ID) FROM C_PaymentTerm WHERE AD_Client_ID=?), "
				+ "(SELECT MIN(M_PriceList_ID) FROM M_PriceList WHERE AD_Client_ID=? AND IsSOPriceList='N'), ?, ?)",
				new Object[] { invoice, client, ORG, "FAT" + numero, docType, docType, dia, dia, parceiro, parceiro, client,
						client, total, total },
				getTrxName());

		PO fiscalDoc = MTable.get(Env.getCtx(), "LBR_FiscalDoc").getPO(0, getTrxName());
		fiscalDoc.setAD_Org_ID(ORG);
		fiscalDoc.set_ValueOfColumn("C_Invoice_ID", invoice);
		fiscalDoc.set_ValueOfColumn("LBR_NFeModel", modelo);
		fiscalDoc.set_ValueOfColumn("LBR_NFNo", numero);
		fiscalDoc.saveEx();

		int cfopId = DB.getSQLValueEx(getTrxName(), "SELECT LBR_CFOP_ID FROM LBR_CFOP WHERE Value=?", cfop);
		for (int i = 0; i < valores.length; i++) {
			BigDecimal valor = new BigDecimal(valores[i]);
			int line = DB.getNextID(client, "C_InvoiceLine", getTrxName());
			int details = DB.getNextID(client, "LBR_DocLine_Details", getTrxName());
			DB.executeUpdateEx("INSERT INTO C_InvoiceLine (C_InvoiceLine_ID, AD_Client_ID, AD_Org_ID, CreatedBy, UpdatedBy, "
					+ "C_Invoice_ID, Line, M_Product_ID, C_UOM_ID, C_Tax_ID, QtyEntered, QtyInvoiced, PriceEntered, PriceActual, "
					+ "LineNetAmt) VALUES (?, ?, ?, 0, 0, ?, ?, ?, ?, ?, 1, 1, ?, ?, ?)",
					new Object[] { line, client, ORG, invoice, (i + 1) * 10, DictionaryIDs.M_Product.OAK.id,
							DictionaryIDs.C_UOM.EACH.id, DictionaryIDs.C_Tax.EXEMPT.id, valor, valor, valor },
					getTrxName());
			DB.executeUpdateEx("INSERT INTO LBR_DocLine_Details (LBR_DocLine_Details_ID, AD_Client_ID, AD_Org_ID, IsActive, "
					+ "C_InvoiceLine_ID, LBR_CFOP_ID, LBR_GrossAmt) VALUES (?, ?, ?, 'Y', ?, ?, ?)",
					new Object[] { details, client, ORG, line, cfopId, valor }, getTrxName());
			DB.executeUpdateEx("INSERT INTO LBR_DocLine_ICMS (LBR_DocLine_ICMS_ID, AD_Client_ID, AD_Org_ID, IsActive, "
					+ "LBR_DocLine_Details_ID, LBR_TaxBaseAmt, LBR_TaxRate, LBR_TaxAmt) VALUES (?, ?, ?, 'Y', ?, ?, 18, ?)",
					new Object[] { DB.getNextID(client, "LBR_DocLine_ICMS", getTrxName()), client, ORG, details, valor,
							valor.multiply(new BigDecimal("0.18")) },
					getTrxName());
		}
		return fiscalDoc;
	}

	/** Direto nas tabelas: os validadores da Nota Fiscal precisam de uma configuração fiscal que o GardenWorld não tem */
	private int addNotaFiscal(Timestamp dia, boolean propria, String modelo, String status) {
		int nf = DB.getNextID(getAD_Client_ID(), "LBR_NotaFiscal", getTrxName());
		int parceiro = DictionaryIDs.C_BPartner.JOE_BLOCK.id;
		DB.executeUpdateEx("INSERT INTO LBR_NotaFiscal (LBR_NotaFiscal_ID, AD_Client_ID, AD_Org_ID, IsActive, "
				+ "Created, CreatedBy, Updated, UpdatedBy, DocumentNo, DateDoc, DateAcct, IsTaxIncluded, Processed, "
				+ "DocStatus, LBR_NFeStatus, LBR_IsDocIssuedByOrg, LBR_NFE_OperationType, LBR_NFeModel, LBR_NFeNatOp, "
				+ "C_BPartner_ID, C_BPartner_Location_ID, C_City_ID, C_Region_ID, LBR_NFE_DestinationType, "
				+ "LBR_NFeIndFinal, LBR_NFeIndPres, LBR_NFeID, LBR_NFeSerie) "
				+ "VALUES (?, ?, ?, 'Y', ?, 0, ?, 0, ?, ?, ?, 'N', 'Y', 'CO', ?, ?, '1', ?, 'Venda', ?, "
				+ "(SELECT MIN(C_BPartner_Location_ID) FROM C_BPartner_Location WHERE C_BPartner_ID=?), "
				+ "(SELECT MIN(C_City_ID) FROM C_City), (SELECT MIN(C_Region_ID) FROM C_Region), '1', '0', '1', ?, '1')",
				new Object[] { nf, getAD_Client_ID(), ORG, dia, dia, String.valueOf(nf), dia, dia, status,
						propria ? "Y" : "N", modelo, parceiro, parceiro, String.format("%044d", nf) },
				getTrxName());
		return nf;
	}

	private void addLinha(int nf, int linha, String cfop, String produtos, String frete, String icms) {
		int client = getAD_Client_ID();
		int line = DB.getNextID(client, "LBR_NotaFiscalLine", getTrxName());
		int details = DB.getNextID(client, "LBR_DocLine_Details", getTrxName());
		int icmsLine = DB.getNextID(client, "LBR_DocLine_ICMS", getTrxName());
		BigDecimal bruto = new BigDecimal(produtos);
		BigDecimal base = bruto.add(new BigDecimal(frete));
		int cfopId = DB.getSQLValueEx(getTrxName(), "SELECT LBR_CFOP_ID FROM LBR_CFOP WHERE Value=?", cfop);

		DB.executeUpdateEx("INSERT INTO LBR_NotaFiscalLine (LBR_NotaFiscalLine_ID, AD_Client_ID, AD_Org_ID, IsActive, "
				+ "LBR_NotaFiscal_ID, Line, M_Product_ID, C_Tax_ID, C_UOM_ID, Qty, PriceActual, LineNetAmt, Processed) "
				+ "VALUES (?, ?, ?, 'Y', ?, ?, ?, ?, ?, 1, ?, ?, 'Y')",
				new Object[] { line, client, ORG, nf, linha, DictionaryIDs.M_Product.OAK.id,
						DictionaryIDs.C_Tax.EXEMPT.id, DictionaryIDs.C_UOM.EACH.id, bruto, bruto },
				getTrxName());
		DB.executeUpdateEx("INSERT INTO LBR_DocLine_Details (LBR_DocLine_Details_ID, AD_Client_ID, AD_Org_ID, IsActive, "
				+ "LBR_NotaFiscalLine_ID, LBR_CFOP_ID, LBR_OwnCFOP_ID, LBR_GrossAmt, FreightAmt, ProductValue, ProductName) "
				+ "VALUES (?, ?, ?, 'Y', ?, ?, ?, ?, ?, 'OAK', 'Oak')",
				new Object[] { details, client, ORG, line, cfopId, cfopId, bruto, new BigDecimal(frete) }, getTrxName());
		DB.executeUpdateEx("INSERT INTO LBR_DocLine_ICMS (LBR_DocLine_ICMS_ID, AD_Client_ID, AD_Org_ID, IsActive, "
				+ "LBR_DocLine_Details_ID, LBR_TaxBaseAmt, LBR_TaxRate, LBR_TaxAmt) VALUES (?, ?, ?, 'Y', ?, ?, 18, ?)",
				new Object[] { icmsLine, client, ORG, details, base, new BigDecimal(icms) }, getTrxName());
		DB.executeUpdateEx("UPDATE LBR_NotaFiscal SET GrandTotal=COALESCE(GrandTotal, 0) + ? WHERE LBR_NotaFiscal_ID=?",
				new Object[] { base, nf }, getTrxName());
	}
}
