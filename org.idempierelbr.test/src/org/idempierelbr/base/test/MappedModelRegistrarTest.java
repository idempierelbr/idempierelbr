package org.idempierelbr.base.test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Hashtable;

import org.idempiere.model.IMappedModelFactory;
import org.idempierelbr.base.util.MappedModelRegistrar;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceRegistration;

/**
 * O scan dos modelos não pode depender de o IMappedModelFactory já estar
 * registrado quando o activator roda. Antes, o activator chamava
 * {@code Core.getMappedModelFactory().scan(...)} direto e dava
 * NullPointerException quando o LBR era ativado antes do org.adempiere.base
 * (instalação nova com os plugins já instalados antes do primeiro start).
 *
 * <p>Roda no OSGi do Tycho surefire, com um IMappedModelFactory falso
 * registrado no contexto do próprio bundle de testes. Os activators do
 * org.idempierelbr.base e do mdfe também rastreiam esse serviço e o varrem com
 * os pacotes deles, então as verificações olham só o contexto e o pacote do
 * teste.
 */
class MappedModelRegistrarTest {

	private static final String PACOTE = "org.idempierelbr.test.modelos.inexistentes";

	private BundleContext context;
	private MappedModelRegistrar registrar;
	private ServiceRegistration<IMappedModelFactory> registro;

	@BeforeEach
	void setUp() {
		context = FrameworkUtil.getBundle(MappedModelRegistrarTest.class).getBundleContext();
	}

	@AfterEach
	void tearDown() {
		if (registrar != null)
			registrar.close();
		if (registro != null)
			registro.unregister();
	}

	@Test
	void varreQuandoOServicoApareceDepoisDoOpen() {
		IMappedModelFactory factory = mock(IMappedModelFactory.class);
		registrar = new MappedModelRegistrar(context, PACOTE);
		registrar.open();

		verify(factory, never()).scan(eq(context), eq(PACOTE));

		registro = registrar(factory);

		verify(factory, times(1)).scan(eq(context), eq(PACOTE));
	}

	@Test
	void varreNaHoraQuandoOServicoJaExiste() {
		IMappedModelFactory factory = mock(IMappedModelFactory.class);
		registro = registrar(factory);

		registrar = new MappedModelRegistrar(context, PACOTE);
		registrar.open();

		verify(factory, times(1)).scan(eq(context), eq(PACOTE));
	}

	@Test
	void naoVarreDepoisDoClose() {
		IMappedModelFactory factory = mock(IMappedModelFactory.class);
		registrar = new MappedModelRegistrar(context, PACOTE);
		registrar.open();
		registrar.close();
		registrar = null;

		registro = registrar(factory);

		verify(factory, never()).scan(eq(context), eq(PACOTE));
	}

	private ServiceRegistration<IMappedModelFactory> registrar(IMappedModelFactory factory) {
		return context.registerService(IMappedModelFactory.class, factory, new Hashtable<>());
	}
}
