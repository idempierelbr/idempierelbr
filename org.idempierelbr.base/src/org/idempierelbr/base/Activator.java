package org.idempierelbr.base;

import org.adempiere.plugin.utils.Incremental2PackActivator;
import org.idempierelbr.base.util.MappedModelRegistrar;
import org.osgi.framework.BundleContext;

public class Activator extends Incremental2PackActivator {	
	private MappedModelRegistrar modelRegistrar;

	@Override
	public void start(BundleContext context) throws Exception {
		modelRegistrar = new MappedModelRegistrar(context, "org.idempierelbr.base.model");
		modelRegistrar.open();

		super.start(context);
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		if (modelRegistrar != null) {
			modelRegistrar.close();
			modelRegistrar = null;
		}

		super.stop(context);
	}
}
