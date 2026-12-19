package org.idempierelbr.nfe.test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.idempierelbr.nfe.beans.ValoresICMS;
import org.idempierelbr.nfe.util.NFeICMSTotAccumulator;
import org.junit.jupiter.api.Test;

/**
 * Totais do ICMSTot somados por grupo de imposto ({@link NFeICMSTotAccumulator}).
 * Sem banco, sem rede.
 */
class NFeICMSTotAccumulatorTest {

	private static ValoresICMS apply(NFeICMSTotAccumulator acc) {
		ValoresICMS v = new ValoresICMS();
		acc.applyTo(v);
		return v;
	}

	@Test
	void icmsstZeradoLidoDepoisDoIva_naoZeraOvST() {
		// ICMSST e IVA no mesmo grupo: o valor fica num só e o outro vem zerado
		NFeICMSTotAccumulator acc = new NFeICMSTotAccumulator();
		acc.add("ICMSST", new BigDecimal("116.34"), new BigDecimal("6.18"));
		acc.add("ICMSST", BigDecimal.ZERO, BigDecimal.ZERO);

		ValoresICMS v = apply(acc);

		assertThat(v.getvBCST()).as("vBCST não pode depender da ordem de leitura").isEqualTo("116.34");
		assertThat(v.getvST()).as("vST zerado leva à rejeição 610").isEqualTo("6.18");
	}

	@Test
	void ordemDeLeituraNaoMudaOsTotais() {
		NFeICMSTotAccumulator a = new NFeICMSTotAccumulator();
		a.add("ICMSST", BigDecimal.ZERO, BigDecimal.ZERO);
		a.add("ICMSST", new BigDecimal("116.34"), new BigDecimal("6.18"));

		NFeICMSTotAccumulator b = new NFeICMSTotAccumulator();
		b.add("ICMSST", new BigDecimal("116.34"), new BigDecimal("6.18"));
		b.add("ICMSST", BigDecimal.ZERO, BigDecimal.ZERO);

		assertThat(apply(a).getvST()).isEqualTo(apply(b).getvST());
		assertThat(apply(a).getvBCST()).isEqualTo(apply(b).getvBCST());
	}

	@Test
	void cofinsEmDoisImpostosDoMesmoGrupo_soma() {
		NFeICMSTotAccumulator acc = new NFeICMSTotAccumulator();
		acc.add("COFINS", new BigDecimal("53.00"), new BigDecimal("4.03"));
		acc.add("COFINS", BigDecimal.ZERO, BigDecimal.ZERO);

		assertThat(apply(acc).getvCOFINS()).isEqualTo("4.03");
	}

	@Test
	void cadaGrupoVaiNoSeuCampo() {
		NFeICMSTotAccumulator acc = new NFeICMSTotAccumulator();
		acc.add("icms", new BigDecimal("80.00"), new BigDecimal("13.60"));
		acc.add("PIS", new BigDecimal("80.00"), new BigDecimal("1.32"));
		acc.add("COFINS", new BigDecimal("80.00"), new BigDecimal("6.08"));
		acc.add("IPI", new BigDecimal("80.00"), new BigDecimal("4.00"));
		acc.add("II", new BigDecimal("80.00"), new BigDecimal("8.00"));

		ValoresICMS v = apply(acc);

		assertThat(v.getvBC()).isEqualTo("80.00");
		assertThat(v.getvICMS()).isEqualTo("13.60");
		assertThat(v.getvPIS()).isEqualTo("1.32");
		assertThat(v.getvCOFINS()).isEqualTo("6.08");
		assertThat(v.getvIPI()).isEqualTo("4.00");
		assertThat(v.getvII()).isEqualTo("8.00");
		assertThat(v.getvST()).as("sem ICMSST na nota").isEqualTo("0.00");
	}

	@Test
	void grupoForaDoICMSTot_valoresNuloseGrupoNulo_saoIgnorados() {
		NFeICMSTotAccumulator acc = new NFeICMSTotAccumulator();
		acc.add("CBS", new BigDecimal("201.40"), new BigDecimal("1.82"));
		acc.add(null, new BigDecimal("10.00"), new BigDecimal("1.00"));
		acc.add("ICMSST", null, null);

		ValoresICMS v = apply(acc);

		assertThat(v.getvBC()).isEqualTo("0.00");
		assertThat(v.getvICMS()).isEqualTo("0.00");
		assertThat(v.getvBCST()).isEqualTo("0.00");
		assertThat(v.getvST()).isEqualTo("0.00");
		assertThat(v.getvPIS()).isEqualTo("0.00");
		assertThat(v.getvCOFINS()).isEqualTo("0.00");
		assertThat(v.getvIPI()).isEqualTo("0.00");
		assertThat(v.getvII()).isEqualTo("0.00");
	}
}
