package org.idempierelbr.nfe.pucomex;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MCurrency;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.util.Env;
import org.compiere.util.TimeUtil;
import org.idempierelbr.base.model.MLBRDI;
import org.idempierelbr.base.model.MLBRDILine;
import org.idempierelbr.base.model.MLBRDILineTax;
import org.idempierelbr.base.model.MLBRNCM;
import org.idempierelbr.base.model.X_LBR_CST_IBSCBS;
import org.idempierelbr.base.model.X_LBR_ClassTrib_IBSCBS;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.ForeignOperator;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Item;
import org.idempierelbr.nfe.pucomex.DUIMPDocument.Tax;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Traz a DUIMP do Portal Único ({@link #fetch}) e grava na declaração de importação
 * ({@link #save}): cabeçalho, itens e tributos, com os valores da declaração.
 *
 * <p>O que a DUIMP identifica por código do Portal (produto, exportador, fabricante) é ligado ao
 * cadastro pelo código interno do Catálogo de Produtos. O que não casa fica em branco, com aviso,
 * para o usuário preencher na janela. Nada é cadastrado automaticamente.
 *
 * @author Alan Lescano
 */
public class DUIMPImportService {

	private static final String SQL_CNPJ_WITHOUT_MASK = "REPLACE(REPLACE(REPLACE(LBR_CNPJ,'.',''),'/',''),'-','')";

	/** Diferença por arredondamento entre o valor aduaneiro e a soma das parcelas dele */
	private static final BigDecimal ROUNDING_TOLERANCE = new BigDecimal("0.05");

	private final Properties ctx;
	private final PUCOMEXClient client;
	private final String trxName;
	private final Set<String> warnings = new LinkedHashSet<String>();

	/** Produto e parceiro já procurados nesta importação, inclusive os não encontrados (zero) */
	private final Map<String, Integer> products = new HashMap<String, Integer>();
	private final Map<String, Integer> partners = new HashMap<String, Integer>();
	private boolean catalogAvailable = true;

	public DUIMPImportService(Properties ctx, PUCOMEXClient client, String trxName) {
		this.ctx = ctx;
		this.client = client;
		this.trxName = trxName;
	}

	/** Avisos da importação, na ordem em que surgiram, para o log do processo */
	public List<String> getWarnings() {
		return new ArrayList<String>(warnings);
	}

	// ------------------------------------------------------------ consulta

	/**
	 * Consulta a versão vigente da DUIMP, com todos os itens.
	 *
	 * @param number número da DUIMP, com ou sem formatação
	 */
	public DUIMPDocument fetch(String number) {
		number = DUIMPParser.normalizeNumber(number);
		String version = DUIMPParser.parseVersion(client.getDUIMPVersions(number));
		String header = client.getDUIMP(number, version);

		DUIMPDocument duimp = DUIMPParser.parseDocument(header);
		if (duimp.version == null)
			duimp.version = version;
		Map<Integer, Integer> additions = DUIMPParser.parseAdditions(header);

		int first = 1;
		while (true) {
			List<Item> page;
			try {
				page = DUIMPParser.parseItems(client.getDUIMPItems(number, version, first), additions);
			} catch (PUCOMEXException e) {
				// A página anterior terminou no último item
				if (first > 1 && (e.getHttpStatus() == 404 || e.getHttpStatus() == 422))
					break;
				throw e;
			}

			for (Item item : page) {
				if (item.active)
					duimp.items.add(item);
				first = Math.max(first, item.number + 1);
			}
			if (page.size() < PUCOMEXClient.ITEMS_PER_PAGE)
				break;
		}
		if (duimp.items.isEmpty())
			throw new AdempiereException("A DUIMP " + number + " não tem itens ativos no Portal Único.");

		return duimp;
	}

	// ------------------------------------------------------------ gravação

	/**
	 * Grava a DUIMP na declaração de importação. Se ela já existe, atualiza os valores e mantém o
	 * que o usuário completou (produto, exportador, fabricante, unidade).
	 *
	 * @param AD_Org_ID organização importadora
	 * @param C_Region_ID UF do desembaraço, que a API não informa
	 * @param C_City_ID cidade do desembaraço, que a API não informa
	 * @param transpType via de transporte (LBR_DI_TranspType), que a API não informa
	 */
	public MLBRDI save(DUIMPDocument duimp, int AD_Org_ID, int C_Region_ID, int C_City_ID, String transpType) {
		checkImporter(duimp, AD_Org_ID);

		MLBRDI di = MLBRDI.getByDocumentNo(ctx, duimp.number, trxName);
		if (di == null)
			di = new MLBRDI(ctx, 0, trxName);
		else {
			String documentNo = di.getActiveNotaFiscalNo();
			if (documentNo != null)
				throw new AdempiereException("A DUIMP " + duimp.number + " já gerou a Nota Fiscal " + documentNo
						+ ". Exclua ou anule a nota antes de importar de novo.");
		}

		di.setAD_Org_ID(AD_Org_ID);
		di.setLBR_DI_DocType(MLBRDI.LBR_DI_DOCTYPE_DUIMP);
		di.setLBR_DI_No(duimp.number);
		di.setLBR_DUIMPVersion(duimp.version);
		di.setLBR_DUIMPStatus(duimp.status);
		di.setLBR_RFBUnitCode(duimp.rfbUnitCode);
		if (duimp.registrationDate == null)
			throw new AdempiereException("A DUIMP " + duimp.number + " ainda não foi registrada no Portal Único.");
		di.setDateDoc(day(duimp.registrationDate));
		if (duimp.clearanceDate != null)
			di.setLBR_ClearanceDate(day(duimp.clearanceDate));
		di.setC_Region_ID(C_Region_ID);
		di.setC_City_ID(C_City_ID);
		di.setLBR_DI_TranspType(transpType);
		setParties(di, duimp);
		prorateSiscomex(duimp);
		di.setLBR_AfrmmAmt(sumAfrmm(duimp));
		di.saveEx();

		Map<Integer, MLBRDILine> existing = new HashMap<Integer, MLBRDILine>();
		for (MLBRDILine line : di.getLines())
			existing.put(line.getLine(), line);
		for (Item item : duimp.items) {
			MLBRDILine line = existing.remove(item.number);
			saveLine(line != null ? line : new MLBRDILine(di), di, item);
		}
		// Itens que saíram da DUIMP numa retificação
		for (MLBRDILine line : existing.values())
			line.deleteEx(true);

		if (duimp.isCancelled())
			warnings.add("A DUIMP está cancelada no Portal Único (" + duimp.status + ").");
		else if (di.getLBR_ClearanceDate() == null)
			warnings.add("A DUIMP ainda não foi desembaraçada (" + duimp.status + "). Importe de novo depois do "
					+ "desembaraço para gerar a Nota Fiscal.");
		return di;
	}

	/**
	 * O importador da DUIMP tem de ser a empresa da organização: a nota é emitida por ela, com o
	 * certificado dela. Outro estabelecimento da mesma raiz só gera aviso.
	 */
	private void checkImporter(DUIMPDocument duimp, int AD_Org_ID) {
		MOrg org = new MOrg(ctx, AD_Org_ID, trxName);
		int C_BPartner_ID = org.getLinkedC_BPartner_ID(trxName);
		if (AD_Org_ID <= 0 || C_BPartner_ID <= 0)
			throw new AdempiereException("Escolha a organização importadora, com o Parceiro de Negócios vinculado a "
					+ "ela no cadastro (Organização Vinculada).");

		String orgTaxID = clean(new MBPartner(ctx, C_BPartner_ID, trxName).get_ValueAsString("LBR_CNPJ"));
		String importer = clean(duimp.importerTaxID);
		if (importer.length() != 14 || orgTaxID.length() != 14 || importer.equals(orgTaxID))
			return;

		String message = "A DUIMP é do importador com CNPJ " + importer + ", e o da organização " + org.getName()
				+ " é " + orgTaxID + ".";
		if (!importer.substring(0, 8).equals(orgTaxID.substring(0, 8)))
			throw new AdempiereException(message + " Escolha a organização que importou.");
		warnings.add(message + " Confira se a organização está certa.");
	}

	private void setParties(MLBRDI di, DUIMPDocument duimp) {
		int C_BPartner_ID = getPartnerByCNPJ(duimp.importerTaxID);
		if (C_BPartner_ID > 0)
			di.setLBR_BP_Importer_ID(C_BPartner_ID);

		Item first = duimp.items.get(0);
		for (Item item : duimp.items)
			if (item.mediationType != null && !item.mediationType.equals(first.mediationType))
				warnings.add("Os itens têm formas de importação diferentes. A declaração ficou com a do item "
						+ first.number + ": confira antes de gerar a Nota Fiscal.");
		di.setLBR_DI_MediationImpType(getMediationType(first.mediationType));

		if (first.buyerTaxID == null)
			return;
		C_BPartner_ID = getPartnerByCNPJ(first.buyerTaxID);
		if (C_BPartner_ID <= 0) {
			warnings.add("O adquirente ou encomendante, CNPJ " + first.buyerTaxID + ", não está cadastrado como "
					+ "Parceiro de Negócios. Informe-o na declaração.");
			return;
		}
		di.setLBR_BP_Buyer_ID(C_BPartner_ID);
		MBPartnerLocation[] locations = MBPartnerLocation.getForBPartner(ctx, C_BPartner_ID, trxName);
		if (di.getLBR_BP_BuyerLocation_ID() <= 0 && locations.length > 0)
			di.setLBR_BP_BuyerLocation_ID(locations[0].getC_BPartner_Location_ID());
	}

	private static String getMediationType(String indicator) {
		if ("IMPORTACAO_POR_CONTA_E_ORDEM".equals(indicator))
			return MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorContaEOrdem;
		if ("IMPORTACAO_POR_ENCOMENDA".equals(indicator))
			return MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorEncomenda;
		return MLBRDI.LBR_DI_MEDIATIONIMPTYPE_ImportacaoPorContaPropria;
	}

	/** A taxa do Siscomex vem rateada por item; sem o rateio, divide a da DUIMP pelo valor aduaneiro */
	private void prorateSiscomex(DUIMPDocument duimp) {
		if (duimp.siscomexAmt == null)
			return;
		List<BigDecimal> weights = new ArrayList<BigDecimal>();
		for (Item item : duimp.items) {
			if (item.siscomexAmt != null)
				return;
			weights.add(zeroIfNull(item.customsValue));
		}
		List<BigDecimal> shares = DUIMPParser.prorate(duimp.siscomexAmt, weights);
		for (int i = 0; i < shares.size(); i++)
			duimp.items.get(i).siscomexAmt = shares.get(i);
	}

	private static BigDecimal sumAfrmm(DUIMPDocument duimp) {
		BigDecimal sum = Env.ZERO;
		for (Item item : duimp.items)
			sum = sum.add(zeroIfNull(item.afrmmAmt));
		return sum;
	}

	private void saveLine(MLBRDILine line, MLBRDI di, Item item) {
		String label = "Item " + item.number + ": ";

		// Outro produto no mesmo número de item (retificação): o que foi ligado antes não vale mais
		if (!line.is_new() && item.productCode != null && !item.productCode.equals(line.getLBR_CatalogProductCode())) {
			line.set_Value(MLBRDILine.COLUMNNAME_M_Product_ID, null);
			line.set_Value(MLBRDILine.COLUMNNAME_LBR_BP_Exporter_ID, null);
			line.set_Value(MLBRDILine.COLUMNNAME_LBR_BP_Manufacturer_ID, null);
			line.set_Value(MLBRDILine.COLUMNNAME_C_UOM_ID, null);
		}

		line.setAD_Org_ID(di.getAD_Org_ID());
		line.setLine(item.number);
		line.setLBR_DI_AdditionNo(item.additionNo);
		line.setLBR_CatalogProductCode(item.productCode);
		line.setLBR_CatalogProductVersion(item.productVersion);
		line.setDescription(item.description);
		line.setQty(item.qty);
		line.setLBR_NetWeight(item.netWeight);
		line.setPriceActual(item.price);
		line.setLBR_BoardingAmt(item.boardingAmt);
		line.setFreightAmt(item.freightAmt);
		line.setInsuredAmount(item.insuredAmt);
		line.setLBR_CustomsValue(item.customsValue);
		line.setLBR_SiscomexAmt(item.siscomexAmt);
		line.setLBR_AfrmmAmt(item.afrmmAmt);

		if (line.getM_Product_ID() <= 0 && getProduct(item) > 0)
			line.setM_Product_ID(getProduct(item));
		if (line.getM_Product_ID() <= 0)
			warnings.add(label + "produto " + item.productCode + " do Catálogo não encontrado no cadastro. Informe o "
					+ "Produto no item.");

		int LBR_NCM_ID = getNCM(item.NCM);
		if (LBR_NCM_ID > 0)
			line.setLBR_NCM_ID(LBR_NCM_ID);
		else
			warnings.add(label + "NCM " + item.NCM + " não cadastrada.");

		if (line.getLBR_BP_Exporter_ID() <= 0 && getPartner(item.exporter, "exportador") > 0)
			line.setLBR_BP_Exporter_ID(getPartner(item.exporter, "exportador"));
		if (line.getLBR_BP_Manufacturer_ID() <= 0 && getPartner(item.manufacturer, "fabricante") > 0)
			line.setLBR_BP_Manufacturer_ID(getPartner(item.manufacturer, "fabricante"));

		if (line.getC_UOM_ID() <= 0 && getUOM(item.uom) > 0)
			line.setC_UOM_ID(getUOM(item.uom));
		if (line.getC_UOM_ID() <= 0)
			warnings.add(label + "unidade de medida " + item.uom + " não encontrada. Informe a Unidade no item.");

		MCurrency currency = item.currency != null ? MCurrency.get(ctx, item.currency) : null;
		if (currency != null)
			line.setC_Currency_ID(currency.getC_Currency_ID());
		else
			warnings.add(label + "moeda " + item.currency + " não cadastrada. Informe a Moeda no item.");

		line.saveEx();
		saveTaxes(line, item);
		checkAmounts(item, label);
	}

	private void saveTaxes(MLBRDILine line, Item item) {
		for (PO old : line.getTaxes())
			old.deleteEx(true);

		boolean hasIBSCBS = false;
		for (Tax tax : item.taxes) {
			MLBRDILineTax lineTax = new MLBRDILineTax(ctx, 0, trxName);
			lineTax.setAD_Org_ID(line.getAD_Org_ID());
			lineTax.setLBR_DI_Line_ID(line.getLBR_DI_Line_ID());
			lineTax.setLBR_DI_TaxType(tax.type);
			lineTax.setLBR_TaxBaseAmt(tax.baseAmt);
			lineTax.setLBR_TaxRate(tax.rate);
			lineTax.setLBR_DueAmt(tax.dueAmt);
			lineTax.setLBR_SuspendedAmt(tax.suspendedAmt);
			lineTax.setLBR_PayableAmt(tax.payableAmt);

			if (MLBRDILineTax.isIBSCBS(tax.type)) {
				hasIBSCBS = true;
				int CST_ID = getFiscalDomainID(X_LBR_CST_IBSCBS.Table_Name, tax.CST);
				int classTrib_ID = getFiscalDomainID(X_LBR_ClassTrib_IBSCBS.Table_Name, tax.classTrib);
				if (CST_ID > 0)
					lineTax.setLBR_CST_IBSCBS_ID(CST_ID);
				if (classTrib_ID > 0)
					lineTax.setLBR_ClassTrib_IBSCBS_ID(classTrib_ID);
				if (CST_ID <= 0 || classTrib_ID <= 0)
					warnings.add("Item " + item.number + ": CST " + tax.CST + " e cClassTrib " + tax.classTrib + " de "
							+ tax.type + " não encontradas nas tabelas do IBS/CBS. Vale a da Definição de Impostos.");
			}
			lineTax.saveEx();
		}
		if (!hasIBSCBS)
			warnings.add("A DUIMP não trouxe IBS e CBS em todos os itens. Nesses, o LBR calcula pela Definição de "
					+ "Impostos.");
	}

	private void checkAmounts(Item item, String label) {
		BigDecimal sum = zeroIfNull(item.boardingAmt).add(zeroIfNull(item.freightAmt)).add(zeroIfNull(item.insuredAmt));
		if (item.customsValue != null && sum.subtract(item.customsValue).abs().compareTo(ROUNDING_TOLERANCE) > 0)
			warnings.add(label + "o valor aduaneiro (" + item.customsValue + ") difere de mercadoria + frete + seguro ("
					+ sum + "), por acréscimos ou deduções. O total da Nota Fiscal usa a soma, e a base do II usa o valor "
					+ "aduaneiro.");
		if (item.tumAmt != null && item.tumAmt.signum() > 0)
			warnings.add(label + "a taxa do Mercante (TUM), de " + item.tumAmt + ", não entra na Nota Fiscal.");
	}

	// ------------------------------------------------------------ ligação com o cadastro

	/**
	 * Produto do item: o que foi ligado ao mesmo produto do Catálogo numa importação anterior ou,
	 * na primeira, o que tem como Código um dos códigos internos do Catálogo.
	 *
	 * @return M_Product_ID, ou zero
	 */
	private int getProduct(Item item) {
		if (item.productCode == null)
			return 0;
		return products.computeIfAbsent(item.productCode, code -> {
			MLBRDILine previous = new Query(ctx, MLBRDILine.Table_Name, "LBR_CatalogProductCode=? AND M_Product_ID>0",
					trxName)
				.setParameters(code)
				.setClient_ID()
				.setOnlyActiveRecords(true)
				.setOrderBy("Updated DESC")
				.first();
			if (previous != null)
				return previous.getM_Product_ID();

			if (item.productOwnerTaxID == null || item.productVersion == null)
				return 0;
			JsonObject product = askCatalog(() -> client.getCatalogProduct(item.productOwnerTaxID, code,
					item.productVersion));
			for (String internalCode : getInternalCodes(PUCOMEXJson.getArray(product, "codigosInterno"))) {
				int M_Product_ID = getByValue(MProduct.Table_Name, internalCode);
				if (M_Product_ID > 0)
					return M_Product_ID;
			}
			return 0;
		});
	}

	/** Códigos internos do produto: a API os devolve como texto ou como objeto com codigoInterno */
	private static List<String> getInternalCodes(JsonArray array) {
		List<String> codes = new ArrayList<String>();
		for (JsonElement element : array) {
			String code = element.isJsonObject() ? PUCOMEXJson.getString(element.getAsJsonObject(), "codigoInterno")
					: element.isJsonPrimitive() ? element.getAsString().trim() : null;
			if (code != null && !code.isEmpty())
				codes.add(code);
		}
		return codes;
	}

	/**
	 * Parceiro que corresponde ao operador estrangeiro: pelo código interno dele no Portal
	 * (Código do parceiro) ou pelo nome.
	 *
	 * @param role exportador ou fabricante, para o aviso
	 * @return C_BPartner_ID, ou zero
	 */
	private int getPartner(ForeignOperator operator, String role) {
		if (operator == null)
			return 0;
		return partners.computeIfAbsent(operator.getKey(), key -> {
			String name = null;
			if (operator.ownerTaxID != null && operator.version != null && operator.countryCode != null) {
				JsonObject json = askCatalog(() -> client.getForeignOperator(operator.ownerTaxID, operator.countryCode,
						operator.code, operator.version));
				String internalCode = PUCOMEXJson.getString(json, "codigoInterno");
				if (internalCode != null) {
					int C_BPartner_ID = getByValue(MBPartner.Table_Name, internalCode);
					if (C_BPartner_ID > 0)
						return C_BPartner_ID;
				}
				name = PUCOMEXJson.getString(json, "nome");
				if (name != null) {
					int C_BPartner_ID = new Query(ctx, MBPartner.Table_Name, "UPPER(Name)=?", trxName)
						.setParameters(name.toUpperCase())
						.setClient_ID()
						.setOnlyActiveRecords(true)
						.setOrderBy(MBPartner.COLUMNNAME_C_BPartner_ID)
						.firstId();
					if (C_BPartner_ID > 0)
						return C_BPartner_ID;
				}
			}
			warnings.add("O " + role + " " + (name != null ? name + " (" + operator.code + ", " + operator.countryCode
					+ ")" : operator.code + " (" + operator.countryCode + ")") + " não foi encontrado nos Parceiros de "
					+ "Negócios. Informe-o nos itens.");
			return 0;
		});
	}

	/** Uma consulta ao Catálogo de Produtos */
	private interface CatalogQuery {
		String run();
	}

	/**
	 * O Catálogo só ajuda a ligar os cadastros: se ele falhar, a DUIMP é importada sem isso.
	 *
	 * @return o registro, ou null
	 */
	private JsonObject askCatalog(CatalogQuery query) {
		if (!catalogAvailable)
			return null;
		try {
			return PUCOMEXJson.parseObject(query.run());
		} catch (AdempiereException e) {
			// Sem permissão, limite de consultas ou Portal fora do ar: as próximas dariam no mesmo
			boolean notFound = e instanceof PUCOMEXException && ((PUCOMEXException) e).getHttpStatus() == 404;
			if (!notFound)
				catalogAvailable = false;
			warnings.add("Catálogo de Produtos: " + e.getMessage());
			return null;
		}
	}

	private int getByValue(String tableName, String value) {
		return new Query(ctx, tableName, "UPPER(Value)=?", trxName)
			.setParameters(value.toUpperCase())
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.firstId();
	}

	private int getPartnerByCNPJ(String CNPJ) {
		if (CNPJ == null)
			return 0;
		return new Query(ctx, MBPartner.Table_Name, SQL_CNPJ_WITHOUT_MASK + "=?", trxName)
			.setParameters(clean(CNPJ))
			.setClient_ID()
			.setOnlyActiveRecords(true)
			.setOrderBy(MBPartner.COLUMNNAME_C_BPartner_ID)
			.firstId();
	}

	private int getNCM(String NCM) {
		if (NCM == null)
			return 0;
		return new Query(ctx, MLBRNCM.Table_Name, "REPLACE(Value,'.','')=? AND AD_Client_ID IN (0,?)", trxName)
			.setParameters(NCM, Env.getAD_Client_ID(ctx))
			.setOnlyActiveRecords(true)
			.setOrderBy("AD_Client_ID DESC")
			.firstId();
	}

	/** Unidade pelo código, símbolo ou nome, em qualquer idioma: na DUIMP ela é texto livre */
	private int getUOM(String uom) {
		if (uom == null)
			return 0;
		String text = uom.toUpperCase();
		return new Query(ctx, MUOM.Table_Name, "AD_Client_ID IN (0,?) AND (UPPER(X12DE355)=? OR UPPER(UOMSymbol)=? "
				+ "OR UPPER(Name)=? OR EXISTS (SELECT 1 FROM C_UOM_Trl t WHERE t.C_UOM_ID=C_UOM.C_UOM_ID "
				+ "AND (UPPER(t.UOMSymbol)=? OR UPPER(t.Name)=?)))", trxName)
			.setParameters(Env.getAD_Client_ID(ctx), text, text, text, text, text)
			.setOnlyActiveRecords(true)
			.setOrderBy("AD_Client_ID DESC, C_UOM_ID")
			.firstId();
	}

	private int getFiscalDomainID(String tableName, String value) {
		if (value == null)
			return 0;
		return new Query(ctx, tableName, "Value=? AND AD_Client_ID IN (0,?)", trxName)
			.setParameters(value, Env.getAD_Client_ID(ctx))
			.setOnlyActiveRecords(true)
			.setOrderBy("AD_Client_ID DESC")
			.firstId();
	}

	// ------------------------------------------------------------ apoio

	/** CNPJ ou CPF sem formatação */
	private static String clean(String taxID) {
		return taxID == null ? "" : taxID.replaceAll("[^0-9A-Za-z]", "").toUpperCase();
	}

	private static Timestamp day(Timestamp date) {
		return TimeUtil.getDay(date);
	}

	private static BigDecimal zeroIfNull(BigDecimal value) {
		return value != null ? value : Env.ZERO;
	}
}
