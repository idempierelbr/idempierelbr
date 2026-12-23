package org.idempierelbr.nfe.pucomex;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DUIMP lida da API do Portal Único: só o que a importação usa, sem nada do iDempiere resolvido.
 *
 * @author Alan Lescano
 */
public class DUIMPDocument {

	public String number;
	public String version;
	/** CNPJ ou CPF do importador, sem formatação */
	public String importerTaxID;
	public Timestamp registrationDate;
	/** Data do desembaraço, ou null se ainda não houve */
	public Timestamp clearanceDate;
	/** Situação da DUIMP, no domínio da API */
	public String status;
	/** Código da unidade da RFB do despacho */
	public String rfbUnitCode;
	/** Taxa de utilização do Siscomex da DUIMP toda, ou null */
	public BigDecimal siscomexAmt;
	public final List<Item> items = new ArrayList<Item>();

	/** A DUIMP foi cancelada pela aduana ou por apuração? */
	public boolean isCancelled() {
		return status != null && status.startsWith("CANCELADA");
	}

	/** Item da DUIMP */
	public static class Item {
		public int number;
		public boolean active = true;
		/** Número da adição, ou zero */
		public int additionNo;

		/** Raiz do CNPJ ou CPF do responsável pelo produto no Catálogo */
		public String productOwnerTaxID;
		public String productCode;
		public String productVersion;
		public String NCM;
		public String description;

		/** Importação direta, por conta e ordem ou por encomenda, no domínio da API */
		public String mediationType;
		/** CNPJ do adquirente ou do encomendante, ou null */
		public String buyerTaxID;

		public ForeignOperator exporter;
		public ForeignOperator manufacturer;

		public String uom;
		public BigDecimal qty;
		public BigDecimal netWeight;
		public String currency;
		public BigDecimal price;

		/** Valor da mercadoria no local de embarque (VMLE) */
		public BigDecimal boardingAmt;
		public BigDecimal freightAmt;
		public BigDecimal insuredAmt;
		public BigDecimal customsValue;
		public BigDecimal siscomexAmt;
		public BigDecimal afrmmAmt;
		/** Taxa de utilização do Mercante */
		public BigDecimal tumAmt;

		public final List<Tax> taxes = new ArrayList<Tax>();
	}

	/** Tributo calculado do item */
	public static class Tax {
		/** Tributo, no domínio da API, que é o da lista LBR_DI_TaxType */
		public String type;
		public BigDecimal baseAmt;
		/** Alíquota aplicada (%): a reduzida, quando há redução */
		public BigDecimal rate;
		public BigDecimal dueAmt;
		public BigDecimal suspendedAmt;
		public BigDecimal payableAmt;
		/** CST do IBS/CBS (3 dígitos), ou null */
		public String CST;
		/** cClassTrib do IBS/CBS (6 dígitos), ou null */
		public String classTrib;
	}

	/** Exportador ou fabricante, no cadastro de operadores estrangeiros do Portal */
	public static class ForeignOperator {
		/** Raiz do CNPJ ou CPF do responsável pelo cadastro */
		public String ownerTaxID;
		public String code;
		public String version;
		public String countryCode;

		/** Identifica o operador dentro da DUIMP */
		public String getKey() {
			return ownerTaxID + "/" + countryCode + "/" + code + "/" + version;
		}
	}
}
