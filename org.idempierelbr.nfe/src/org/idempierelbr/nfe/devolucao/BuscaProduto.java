package org.idempierelbr.nfe.devolucao;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.compiere.model.MProduct;
import org.compiere.model.Query;
import org.compiere.util.Util;

/**
 * Acha um produto pelo que está na etiqueta ou na memória de quem devolve: código, EAN, código do
 * fornecedor ou parte do nome.
 */
public final class BuscaProduto {

	private static final String CODIGO_EXATO = "(UPPER(M_Product.Value)=? OR UPPER(M_Product.SKU)=? OR M_Product.UPC=?"
			+ " OR EXISTS (SELECT 1 FROM M_Product_PO po WHERE po.M_Product_ID=M_Product.M_Product_ID"
			+ " AND po.IsActive='Y' AND (UPPER(po.VendorProductNo)=? OR po.UPC=?)";

	private BuscaProduto() {
	}

	/**
	 * Um código que confere exatamente dispensa a busca por nome. O produto inativo também vem:
	 * sair de linha não impede de devolver.
	 *
	 * @param texto         o que foi digitado ou lido do código de barras
	 * @param C_BPartner_ID fornecedor, para o código dele; 0 para o de qualquer um
	 * @param maximo        número máximo de produtos
	 */
	public static List<MProduct> busca(Properties ctx, String texto, int C_BPartner_ID, int maximo,
			String trxName) {
		if (Util.isEmpty(texto, true))
			return new ArrayList<MProduct>();

		String codigo = texto.trim().toUpperCase();
		List<Object> params = new ArrayList<Object>(List.of(codigo, codigo, codigo, codigo, codigo));
		String where = CODIGO_EXATO + (C_BPartner_ID > 0 ? " AND po.C_BPartner_ID=?" : "") + "))";

		if (C_BPartner_ID > 0)
			params.add(C_BPartner_ID);

		List<MProduct> produtos = lista(ctx, where, params, maximo, trxName);
		return !produtos.isEmpty() ? produtos : buscaPorNome(ctx, codigo, maximo, trxName);
	}

	/** Todas as palavras, em qualquer ordem, no nome ou no código */
	private static List<MProduct> buscaPorNome(Properties ctx, String texto, int maximo, String trxName) {
		StringBuilder where = new StringBuilder();
		List<Object> params = new ArrayList<Object>();

		for (String palavra : texto.split("\\s+")) {
			where.append(where.length() > 0 ? " AND " : "")
				.append("(UPPER(M_Product.Name) LIKE ? OR UPPER(M_Product.Value) LIKE ?)");
			params.add("%" + palavra + "%");
			params.add("%" + palavra + "%");
		}

		return lista(ctx, where.toString(), params, maximo, trxName);
	}

	private static List<MProduct> lista(Properties ctx, String where, List<Object> params, int maximo,
			String trxName) {
		return new Query(ctx, MProduct.Table_Name, where + " AND M_Product.IsSummary='N'", trxName)
			.setParameters(params)
			.setClient_ID()
			.setApplyAccessFilter(true)
			.setOrderBy("M_Product.IsActive DESC, M_Product.Name")
			.setPage(maximo, 0)
			.list();
	}
}
