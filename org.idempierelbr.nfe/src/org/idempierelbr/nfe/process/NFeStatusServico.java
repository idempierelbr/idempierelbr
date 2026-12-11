package org.idempierelbr.nfe.process;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

import javax.net.ssl.SSLContext;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MLocation;
import org.compiere.model.MOrgInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.Util;
import org.idempierelbr.base.model.MLBRNFeWebService;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.util.BPartnerUtil;
import org.idempierelbr.base.util.NFeContingency;
import org.idempierelbr.nfe.util.DigitalCertificateUtil;
import org.idempierelbr.nfe.util.NFeUtil;
import org.idempierelbr.nfe.util.SefazHttpClient;
import org.idempierelbr.nfe.util.SefazSoapUtils;
import org.w3c.dom.Document;

/**
 * Consultar Status da SEFAZ: consulta o serviço de status (NFeStatusServico4) da
 * SEFAZ autorizadora da UF da organização e, na NF-e, também o do SVC que atende
 * a UF. Ajuda a decidir a entrada e a saída da contingência.
 *
 * <p>Códigos de retorno mais comuns: 107 (serviço em operação), 108 (paralisado
 * momentaneamente), 109 (paralisado sem previsão), 113 (SVC em processo de
 * desativação) e 114 (SVC desabilitado pela SEFAZ de origem).
 */
public class NFeStatusServico extends SvrProcess
{
	private int p_AD_Org_ID = 0;
	private String p_LBR_NFeModel = MLBRNotaFiscal.MODEL_NFE;
	private String p_LBR_NFeEnv = NFeUtil.ENV_PRODUCAO;

	@Override
	protected void prepare()
	{
		for (ProcessInfoParameter para : getParameter())
		{
			String name = para.getParameterName();

			if (para.getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (name.equals("LBR_NFeModel"))
				p_LBR_NFeModel = para.getParameterAsString();
			else if (name.equals("LBR_NFeEnv"))
				p_LBR_NFeEnv = para.getParameterAsString();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception
	{
		if (p_AD_Org_ID <= 0)
			throw new AdempiereException("Escolha a organização emitente");

		MOrgInfo orgInfo = MOrgInfo.get(getCtx(), p_AD_Org_ID, get_TrxName());
		if (orgInfo == null || orgInfo.getC_Location_ID() <= 0)
			throw new AdempiereException("A organização não tem endereço");

		MLocation orgLoc = new MLocation(getCtx(), orgInfo.getC_Location_ID(), get_TrxName());
		String cUF = BPartnerUtil.getRegionCode(orgLoc);
		if (NFeContingency.getUF(cUF) == null || orgLoc.getC_Region_ID() <= 0)
			throw new AdempiereException("Não foi possível identificar a UF da organização (código IBGE da cidade)");

		SSLContext sslContext = DigitalCertificateUtil.buildSSLContext(getCtx(), p_AD_Org_ID);

		StringBuilder summary = new StringBuilder();
		summary.append(query(sslContext, orgLoc.getC_Region_ID(), cUF, null, "SEFAZ " + NFeContingency.getUF(cUF)));

		// O SVC só autoriza NF-e (modelo 55)
		if (MLBRNotaFiscal.MODEL_NFE.equals(p_LBR_NFeModel)) {
			String svcTpEmis = NFeContingency.getSVCTpEmis(cUF);
			String label = NFeContingency.TPEMIS_SVCAN.equals(svcTpEmis) ? "SVC-AN" : "SVC-RS";
			summary.append("; ").append(query(sslContext, orgLoc.getC_Region_ID(), cUF,
					NFeContingency.getAutorizador(svcTpEmis), label));
		}

		return summary.toString();
	}

	/**
	 * Consulta o status de um autorizador e registra o retorno no log do processo.
	 *
	 * @param autorizador null para a SEFAZ de origem, AN ou RS para o SVC
	 * @return resumo do retorno
	 */
	private String query(SSLContext sslContext, int C_Region_ID, String cUF, String autorizador, String label)
	{
		String request = "<consStatServ xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"" + NFeUtil.VERSAO_APP + "\">"
				+ "<tpAmb>" + p_LBR_NFeEnv + "</tpAmb>"
				+ "<cUF>" + cUF + "</cUF>"
				+ "<xServ>STATUS</xServ>"
				+ "</consStatServ>";

		String line;
		try {
			SefazHttpClient client = new SefazHttpClient(sslContext, NFeUtil.VERSAO_APP, C_Region_ID,
					MLBRNFeWebService.SERVICE_NFE_STATUS_SERVICO, NFeUtil.ENV_HOMOLOGACAO.equals(p_LBR_NFeEnv),
					p_LBR_NFeModel, autorizador);
			String response = client.send(request);

			Document doc = SefazSoapUtils.newHardenedDocumentBuilder().parse(
					new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));

			line = label + ": " + NFeUtil.getValue(doc, "cStat") + " - " + NFeUtil.getValue(doc, "xMotivo");

			String dhRetorno = NFeUtil.getValue(doc, "dhRetorno");
			if (!Util.isEmpty(dhRetorno, true))
				line += ". Previsão de retorno: " + dhRetorno;

			String xObs = NFeUtil.getValue(doc, "xObs");
			if (!Util.isEmpty(xObs, true))
				line += ". " + xObs;
		} catch (Exception e) {
			log.log(Level.WARNING, label + ": falha na consulta de status", e);
			line = label + ": sem resposta (" + e.getMessage() + ")";
		}

		addLog(line);
		return line;
	}
}
