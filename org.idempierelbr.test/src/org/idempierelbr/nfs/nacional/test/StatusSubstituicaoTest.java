package org.idempierelbr.nfs.nacional.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;

import org.compiere.model.Query;
import org.idempierelbr.base.model.MLBRNFS;
import org.idempierelbr.nfs.nacional.factory.NFSeNacionalFactory;
import org.idempierelbr.nfs.nacional.util.AttachmentUtil;
import org.idempierelbr.nfs.nacional.xml.DPSData;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import org.osgi.framework.FrameworkUtil;

class StatusSubstituicaoTest {

	@Test
	void marcaOriginalSomenteDepoisDeSalvarSubstituta() throws Exception {
		MLBRNFS original = mock(MLBRNFS.class);
		when(original.getLBR_NFSeStatus()).thenReturn(MLBRNFS.LBR_NFSESTATUS_Normal);
		MLBRNFS nova = autorizar(original, "1".repeat(50));
		InOrder ordem = inOrder(nova, original);
		ordem.verify(nova).setLBR_NFSeStatus(MLBRNFS.LBR_NFSESTATUS_Normal);
		ordem.verify(nova).saveEx();
		ordem.verify(original).setLBR_NFSeStatus(MLBRNFS.LBR_NFSESTATUS_Substituída);
		ordem.verify(original).saveEx();
	}

	@Test
	void preservaOriginalCancelada() throws Exception {
		MLBRNFS original = mock(MLBRNFS.class);
		when(original.getLBR_NFSeStatus()).thenReturn(MLBRNFS.LBR_NFSESTATUS_Cancelado);
		autorizar(original, "1".repeat(50));
		verify(original, never()).setLBR_NFSeStatus(MLBRNFS.LBR_NFSESTATUS_Substituída);
		verify(original, never()).saveEx();
	}

	@Test
	void emissaoSemSubstituicaoNaoConsultaOutraNota() throws Exception {
		MLBRNFS nova = autorizar(null, null);
		verify(nova).saveEx();
	}

	private MLBRNFS autorizar(MLBRNFS original, String chaveOriginal) throws Exception {
		MLBRNFS nova = mock(MLBRNFS.class);
		Class<?> tipo = FrameworkUtil.getBundle(NFSeNacionalFactory.class)
				.loadClass("org.idempierelbr.nfs.nacional.NFSeNacional");
		DPSData dps = DPSXmlWriterTest.dadosBasicos();
		dps.chSubstda = chaveOriginal;
		String chave = "2".repeat(50);
		String xml = DPSXmlWriterTest.retorno(dps);
		Method salvar = tipo.getDeclaredMethod("salvarRetorno", MLBRNFS.class, String.class, String.class, DPSData.class);
		salvar.setAccessible(true);
		try (var anexos = mockStatic(AttachmentUtil.class);
				MockedConstruction<Query> consultas = mockConstruction(Query.class, (consulta, contexto) -> {
			when(consulta.setClient_ID()).thenReturn(consulta);
			when(consulta.setParameters(chaveOriginal, nova.get_ID())).thenReturn(consulta);
			when(consulta.first()).thenReturn(original);
		})) {
			salvar.invoke(tipo.getConstructor().newInstance(), nova, chave, xml, dps);
			if (chaveOriginal == null)
				assertThat(consultas.constructed()).isEmpty();
			else
				verify(consultas.constructed().get(0)).first();
		}
		return nova;
	}
}
