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
package org.idempierelbr.base.util;

import org.idempiere.model.IMappedModelFactory;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Registra os pacotes de modelo de um plugin no {@link IMappedModelFactory} do
 * core sem depender da ordem de ativação dos bundles.
 *
 * <p>O IMappedModelFactory é um componente DS do org.adempiere.base e pode ainda
 * não estar registrado quando o activator do plugin roda. No mesmo start level,
 * o Equinox ativa os bundles pela ordem do bundle ID, e numa instalação nova
 * (product com o LBR e outros plugins já instalados antes do primeiro start) os
 * IDs seguem a ordem alfabética: um plugin como {@code br.com.roundit.*} é
 * processado antes do {@code org.adempiere.base}, carrega uma classe do LBR e
 * ativa o LBR cedo demais. Chamar {@code Core.getMappedModelFactory().scan(...)}
 * direto no {@code start()} dava NullPointerException nesse caso, e o bundle não
 * subia.
 *
 * <p>Com o tracker, o scan roda na hora se o serviço já existe ou assim que ele
 * for registrado.
 */
public class MappedModelRegistrar
{
	private final ServiceTracker<IMappedModelFactory, IMappedModelFactory> tracker;

	/**
	 * @param context  contexto do bundle dono dos modelos
	 * @param packages pacotes com as classes anotadas com {@code @Model}
	 */
	public MappedModelRegistrar(BundleContext context, String... packages)
	{
		tracker = new ServiceTracker<IMappedModelFactory, IMappedModelFactory>(context, IMappedModelFactory.class, null)
		{
			@Override
			public IMappedModelFactory addingService(ServiceReference<IMappedModelFactory> reference)
			{
				IMappedModelFactory factory = super.addingService(reference);
				if (factory != null)
					factory.scan(context, packages);
				return factory;
			}
		};
	}

	/** Começa a acompanhar o serviço. Se ele já estiver registrado, o scan roda aqui. */
	public void open()
	{
		tracker.open();
	}

	/** Para de acompanhar o serviço. */
	public void close()
	{
		tracker.close();
	}
}
