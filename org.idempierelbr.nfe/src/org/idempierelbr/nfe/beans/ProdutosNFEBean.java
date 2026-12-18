/******************************************************************************
 * Product: ADempiereLBR - ADempiere Localization Brazil                      *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.idempierelbr.nfe.beans;

import java.util.ArrayList;
import java.util.List;

public class ProdutosNFEBean {

	// Produtos e Serviços da NF-E

	private String prod;
	private String cProd;
	private String cEAN;
	//
	private String xProd;
	private String NCM;
	private String CEST;
	private String cBenef;
	private String CFOP;
	private String uCom;
	private String qCom;
	private String vUnCom;
	private String vProd;
	private String cEANTrib;
	//
	private String uTrib;
	private String qTrib;
	private String vUnTrib;
	private String vFrete;
	private String vSeg;
	private String vDesc;
	private String vOutro;
	private String indTot;
	private String cAtivSN;
	private String xPed;
	private String nItemPed;
	private String nFCI;
	private Comb comb;
	private List<DeclaracaoDI> DI = new ArrayList<DeclaracaoDI>();

	public String getProd() {
		return prod;
	}
	public void setProd(String prod) {
		if (prod != null)
			prod = prod.trim();

		this.prod = prod;
	}
	public String getcProd() {
		return cProd;
	}
	public void setcProd(String cProd) {
		if (cProd != null)
			cProd = cProd.trim();

		this.cProd = cProd;
	}
	public String getcEAN() {
		return cEAN;
	}
	public void setcEAN(String cEAN) {
		if (cEAN != null)
			cEAN = cEAN.trim();

		this.cEAN = cEAN;
	}
	public String getxProd() {
		return xProd;
	}
	public void setxProd(String xProd) {
		if (xProd != null)
			xProd = xProd.trim();

		this.xProd = xProd;
	}
	public String getNCM() {
		return NCM;
	}
	public void setNCM(String nCM) {
		if (nCM != null)
			nCM = nCM.trim();

		NCM = nCM;
	}
	public String getCEST() {
		return CEST;
	}
	public void setCEST(String cEST) {
		if (cEST != null)
			cEST = cEST.trim();
		
		CEST = cEST;
	}
	public String getCBenef() {
		return cBenef;
	}
	public void setCBenef(String cBenef) {
		if (cBenef != null)
			cBenef = cBenef.trim();

		this.cBenef = cBenef;
	}
	public String getCFOP() {
		return CFOP;
	}
	public void setCFOP(String cFOP) {
		if (cFOP != null)
			cFOP = cFOP.trim();

		CFOP = cFOP;
	}
	public String getuCom() {
		return uCom;
	}
	public void setuCom(String uCom) {
		if (uCom != null)
			uCom = uCom.trim();

		this.uCom = uCom;
	}
	public String getqCom() {
		return qCom;
	}
	public void setqCom(String qCom) {
		if (qCom != null)
			qCom = qCom.trim();

		this.qCom = qCom;
	}
	public String getvUnCom() {
		return vUnCom;
	}
	public void setvUnCom(String vUnCom) {
		if (vUnCom != null)
			vUnCom = vUnCom.trim();

		this.vUnCom = vUnCom;
	}
	public String getvProd() {
		return vProd;
	}
	public void setvProd(String vProd) {
		if (vProd != null)
			vProd = vProd.trim();

		this.vProd = vProd;
	}
	public String getcEANTrib() {
		return cEANTrib;
	}
	public void setcEANTrib(String cEANTrib) {
		if (cEANTrib != null)
			cEANTrib = cEANTrib.trim();

		this.cEANTrib = cEANTrib;
	}
	public String getuTrib() {
		return uTrib;
	}
	public void setuTrib(String uTrib) {
		if (uTrib != null)
			uTrib = uTrib.trim();

		this.uTrib = uTrib;
	}
	public String getqTrib() {
		return qTrib;
	}
	public void setqTrib(String qTrib) {
		if (qTrib != null)
			qTrib = qTrib.trim();

		this.qTrib = qTrib;
	}
	public String getvUnTrib() {
		return vUnTrib;
	}
	public void setvUnTrib(String vUnTrib) {
		if (vUnTrib != null)
			vUnTrib = vUnTrib.trim();

		this.vUnTrib = vUnTrib;
	}
	public String getvFrete() {
		return vFrete;
	}
	public void setvFrete(String vFrete) {
		this.vFrete = vFrete;
	}
	public String getvSeg() {
		return vSeg;
	}
	public void setvSeg(String vSeg) {
		this.vSeg = vSeg;
	}
	public String getvDesc() {
		return vDesc;
	}
	public void setvDesc(String vDesc) {
		this.vDesc = vDesc;
	}
	public String getvOutro() {
		return vOutro;
	}
	public void setvOutro(String vOutro) {
		this.vOutro = vOutro;
	}
	public String getIndTot() {
		return indTot;
	}
	public void setIndTot(String indTot) {
		this.indTot = indTot;
	}
	public String getcAtivSN() {
		return cAtivSN;
	}
	public void setcAtivSN(String cAtivSN) {
		this.cAtivSN = cAtivSN;
	}
	public String getxPed() {
		return xPed;
	}
	public void setxPed(String xPed) {
		this.xPed = xPed;
	}
	public String getnItemPed() {
		return nItemPed;
	}
	public void setnItemPed(String nItemPed) {
		this.nItemPed = nItemPed;
	}
	
	public void addDI( DeclaracaoDI DI ) {
		this.DI.add(DI);
	}
	
	public List<DeclaracaoDI> getDI () {
		return DI;
	}
	
	public void setDI( List<DeclaracaoDI> DI ) {
		this.DI = DI;
	}
	
	public String getnFCI() {
		return nFCI;
	}
	public void setnFCI(String nFCI) {
		this.nFCI = nFCI;
	}
	public Comb getComb() {
		return comb;
	}
	public void setComb(Comb comb) {
		this.comb = comb;
	}
}
