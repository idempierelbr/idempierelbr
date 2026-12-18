/******************************************************************************
 * Product: ADempiereLBR - ADempiere Localization Brazil					  *
 * This program is free software; you can redistribute it and/or modify it	  *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.		      *
 * See the GNU General Public License for more details.					      *
 * You should have received a copy of the GNU General Public License along	  *
 * with this program; if not, write to the Free Software Foundation, Inc.,	  *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.					  *
 *****************************************************************************/
package org.idempierelbr.nfe.util;

import java.math.BigDecimal;
import java.util.List;

import org.compiere.util.Env;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.beans.DetalhesProdServBean;
import org.idempierelbr.nfe.beans.IBSCBSTot;
import org.idempierelbr.nfe.beans.Valores;

/**
 * 	Grupo de totais do IBS e da CBS (total/IBSCBSTot) da NF-e e da NFC-e (NT 2025.002-RTC).
 */
public final class NFeIBSCBSTotUtil {

	private NFeIBSCBSTotUtil() {
	}

	/**
	 * 	Garante o IBSCBSTot quando algum item tem o grupo IBSCBS e o total ainda não foi montado.
	 *
	 * 	<p>É o caso da nota em que nenhum item tem o gIBSCBS, como a de itens imunes ou sem
	 * 	incidência (CST 410): o gerador só monta o total a partir dos valores do gIBSCBS e do
	 * 	gTribSN. A regra W34-20 exige o grupo quando algum item tem o IBSCBS (rejeição 1119, "Total
	 * 	de IBS e CBS não informado"), e a W34-10 o proíbe quando nenhum tem (rejeição 1118). O
	 * 	vBCIBSCBS é a soma das bases dos itens (W35-10): zero quando nenhum item tem base.
	 *
	 * 	@param valores totais da nota; o IBSCBSTot já montado é mantido
	 * 	@param items itens da nota
	 * 	@param vBCIBSCBS soma das bases (gIBSCBS/vBC) dos itens, ou null se nenhum item tem base
	 */
	public static void ensureIBSCBSTot(Valores valores, List<DetalhesProdServBean> items, BigDecimal vBCIBSCBS) {
		if (valores.getIBSCBSTot() != null || !anyItemHasIBSCBS(items))
			return;

		IBSCBSTot ibsCbsTot = new IBSCBSTot();
		ibsCbsTot.setvBCIBSCBS(TextUtil.bigdecimalToString(vBCIBSCBS != null ? vBCIBSCBS : Env.ZERO));
		valores.setIBSCBSTot(ibsCbsTot);
	}

	/**
	 * 	@param items itens da nota
	 * 	@return true se algum item tem o grupo IBSCBS
	 */
	public static boolean anyItemHasIBSCBS(List<DetalhesProdServBean> items) {
		if (items == null)
			return false;

		for (DetalhesProdServBean item : items) {
			if (item != null && item.imposto != null && item.imposto.getIBSCBS() != null)
				return true;
		}

		return false;
	}
}
