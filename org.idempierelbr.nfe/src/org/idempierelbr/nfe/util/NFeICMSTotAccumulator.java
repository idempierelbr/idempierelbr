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

import org.compiere.util.Env;
import org.idempierelbr.base.util.TextUtil;
import org.idempierelbr.nfe.beans.ValoresICMS;

/**
 * 	Soma, por grupo de imposto (LBR_TaxGroup), os impostos da nota que compõem o
 * 	grupo de totais ICMSTot da NF-e e da NFC-e.
 *
 * 	<p>Uma nota pode ter mais de um imposto (C_Tax) no mesmo grupo, por exemplo o
 * 	ICMSST e o IVA, ambos no grupo ICMSST. O NFTaxProvider acumula os valores do
 * 	grupo num só desses impostos e deixa os outros zerados. Os totais são a soma de
 * 	todos eles: valer só o último lido dependia da ordem das linhas no banco, e com
 * 	o imposto zerado lido por último o vST saía zero e a SEFAZ rejeitava a nota com a
 * 	610 ("Total da NF difere do somatório dos Valores compõe o valor Total da NF").
 */
public class NFeICMSTotAccumulator {

	private BigDecimal vBC = Env.ZERO;
	private BigDecimal vICMS = Env.ZERO;
	private BigDecimal vBCST = Env.ZERO;
	private BigDecimal vST = Env.ZERO;
	private BigDecimal vPIS = Env.ZERO;
	private BigDecimal vCOFINS = Env.ZERO;
	private BigDecimal vIPI = Env.ZERO;
	private BigDecimal vII = Env.ZERO;

	/**
	 * 	Soma um imposto da nota ao total do seu grupo. Grupos que não compõem o
	 * 	ICMSTot são ignorados.
	 *
	 * 	@param taxGroupName nome do grupo de imposto (LBR_TaxGroup), sem distinção de maiúsculas
	 * 	@param taxBaseAmt base de cálculo do imposto na nota
	 * 	@param taxAmt valor do imposto na nota
	 */
	public void add(String taxGroupName, BigDecimal taxBaseAmt, BigDecimal taxAmt) {
		if (taxGroupName == null)
			return;

		BigDecimal base = taxBaseAmt != null ? taxBaseAmt : Env.ZERO;
		BigDecimal amt = taxAmt != null ? taxAmt : Env.ZERO;

		switch (taxGroupName.toUpperCase()) {
		case "ICMSST":
			vBCST = vBCST.add(base);
			vST = vST.add(amt);
			break;
		case "ICMS":
			vBC = vBC.add(base);
			vICMS = vICMS.add(amt);
			break;
		case "PIS":
			vPIS = vPIS.add(amt);
			break;
		case "COFINS":
			vCOFINS = vCOFINS.add(amt);
			break;
		case "IPI":
			vIPI = vIPI.add(amt);
			break;
		case "II":
			vII = vII.add(amt);
			break;
		default:
			break;
		}
	}

	/**
	 * 	Grava os totais somados no grupo ICMSTot.
	 *
	 * 	@param valoresICMS grupo ICMSTot da nota
	 */
	public void applyTo(ValoresICMS valoresICMS) {
		valoresICMS.setvBC(TextUtil.bigdecimalToString(vBC)); // vBC - BC do ICMS
		valoresICMS.setvICMS(TextUtil.bigdecimalToString(vICMS)); // vICMS - Valor Total do ICMS
		valoresICMS.setvBCST(TextUtil.bigdecimalToString(vBCST)); // vBCST - BC do ICMS ST
		valoresICMS.setvST(TextUtil.bigdecimalToString(vST)); // vST - Valor Total do ICMS ST
		valoresICMS.setvPIS(TextUtil.bigdecimalToString(vPIS)); // vPIS - Valor do PIS
		valoresICMS.setvCOFINS(TextUtil.bigdecimalToString(vCOFINS)); // vCOFINS - Valor do COFINS
		valoresICMS.setvIPI(TextUtil.bigdecimalToString(vIPI)); // vIPI - Valor Total do IPI
		valoresICMS.setvII(TextUtil.bigdecimalToString(vII)); // vII - Valor Total do II
	}
}
