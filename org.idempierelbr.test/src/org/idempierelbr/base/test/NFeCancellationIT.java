package org.idempierelbr.base.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MSysConfig;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.idempiere.test.DictionaryIDs;
import org.idempierelbr.base.model.MLBRNotaFiscal;
import org.idempierelbr.base.model.MLBRNotaFiscalEvent;
import org.idempierelbr.base.model.MLBRNotaFiscalEventLine;
import org.idempierelbr.base.model.MLBRNotaFiscalLot;
import org.idempierelbr.base.model.MLBRNotaFiscalLotLine;
import org.idempierelbr.base.util.NFeCancellation;
import org.idempierelbr.nfe.util.NFeEventUtil;
import org.idempierelbr.test.AbstractLBRTestCase;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * Trava do cancelamento de NF-e e NFC-e (SysConfig LBR_NFE_CANCEL) na linha do evento e no
 * envio do lote. Tudo fica na transação do teste, desfeita no fim; nada é enviado à
 * SEFAZ.
 */
class NFeCancellationIT extends AbstractLBRTestCase {

	/** Chave sintética, sem os dois últimos dígitos: cada nota do teste tem a sua */
	private static final String NFE_ID_PREFIX = "352703112223330001815500100000012311234567";

	private int nfCount = 0;

	@Test
	void blockedCancellationIsNotSaved() {
		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.BLOCKED)) {
			for (String model : new String[] { MLBRNotaFiscal.MODEL_NFE, MLBRNotaFiscal.MODEL_NFCE }) {
				MLBRNotaFiscal nf = nf(model, 0);

				// saveEx é o que os processos e os plugins de cliente usam
				assertThatThrownBy(() -> line(nf, MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).saveEx())
						.as("modelo %s", model)
						.isInstanceOf(AdempiereException.class).hasMessageContaining(NFeCancellation.SYSCONFIG);
			}
		}
	}

	@Test
	void blockDoesNotReachOtherEvents() {
		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.BLOCKED)) {
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFE, 1), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Correction).save())
					.as("carta de correção").isTrue();
			assertThat(CLogger.retrieveWarning()).as("sem aviso de multa na carta de correção").isNull();
		}
	}

	@Test
	void allowedCancellationWarnsAboutTheFine() {
		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.ALLOWED)) {
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFE, 48), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.isTrue();
			assertThat(CLogger.retrieveWarningString(null)).as("aviso que a janela mostra ao salvar")
					.isEqualTo(NFeCancellation.getWarning(MLBRNotaFiscal.MODEL_NFE));
		}
	}

	@Test
	void deadlineUsesTheIssueDateWhenThereIsNoLot() {
		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.DEADLINE)) {
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFE, 23), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("23 horas da emissão").isTrue();
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFE, 25), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("25 horas da emissão").isFalse();
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFCE, 0), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("NFC-e recém-emitida").isTrue();
			assertThat(line(nf(MLBRNotaFiscal.MODEL_NFCE, 1), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("NFC-e com 1 hora").isFalse();
		}
	}

	@Test
	void deadlineCountsFromTheLotThatAuthorizedTheNote() {
		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.DEADLINE)) {
			MLBRNotaFiscal recent = nf(MLBRNotaFiscal.MODEL_NFE, 72);
			authorize(recent, 2);
			assertThat(line(recent, MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("emitida há 72 horas, autorizada há 2").isTrue();

			MLBRNotaFiscal old = nf(MLBRNotaFiscal.MODEL_NFE, 72);
			authorize(old, 30);
			assertThat(line(old, MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation).save())
					.as("autorizada há 30 horas").isFalse();
		}
	}

	@Test
	void eventSavedBeforeTheBlockIsNotSentButAcceptsTheSefazAnswer() throws Exception {
		MLBRNotaFiscalEventLine line;

		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.ALLOWED)) {
			line = line(nf(MLBRNotaFiscal.MODEL_NFE, 1), MLBRNotaFiscalEventLine.LBR_NFEEVENTTYPE_Cancellation);
			line.saveEx();
		}

		try (MockedStatic<MSysConfig> config = policy(NFeCancellation.BLOCKED)) {
			MLBRNotaFiscalEvent event = new MLBRNotaFiscalEvent(Env.getCtx(), line.getLBR_NotaFiscalEvent_ID(),
					getTrxName());
			assertThat(new NFeEventUtil(event).sendLot()).contains(NFeCancellation.SYSCONFIG);
			assertThat(event.isLBR_LotSent()).isFalse();

			line.setLBR_NFeStatus("135");
			assertThat(line.save()).as("o retorno da SEFAZ sempre é gravado").isTrue();
		}
	}

	/** Regra da organização, sem gravar SysConfig no banco */
	private static MockedStatic<MSysConfig> policy(String value) {
		MockedStatic<MSysConfig> config = mockStatic(MSysConfig.class, CALLS_REAL_METHODS);
		config.when(() -> MSysConfig.getValue(eq(NFeCancellation.SYSCONFIG), anyString(), anyInt(), anyInt()))
				.thenReturn(value);
		return config;
	}

	private static Timestamp hoursAgo(int hours) {
		return new Timestamp(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(hours));
	}

	private MLBRNotaFiscalEventLine line(MLBRNotaFiscal nf, String eventType) {
		MLBRNotaFiscalEvent event = new MLBRNotaFiscalEvent(Env.getCtx(), 0, getTrxName());
		event.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		event.saveEx();

		MLBRNotaFiscalEventLine line = new MLBRNotaFiscalEventLine(Env.getCtx(), 0, getTrxName());
		line.setLBR_NotaFiscalEvent_ID(event.get_ID());
		line.setLBR_NFeEventSeqNo(1);
		line.setLBR_NotaFiscal_ID(nf.get_ID());
		line.setLBR_NFeEventType(eventType);
		line.setLBR_Justification("Cancelamento de teste da trava");
		return line;
	}

	/** Lote enviado que autorizou a nota */
	private void authorize(MLBRNotaFiscal nf, int hoursAgo) {
		MLBRNotaFiscalLot lot = new MLBRNotaFiscalLot(Env.getCtx(), 0, getTrxName());
		lot.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		lot.setLBR_ProcessingType("S");
		lot.setLBR_LotSent(true);
		lot.setLBR_LotQueried(true);
		lot.setLBR_LotSentOn(hoursAgo(hoursAgo));
		lot.saveEx();

		MLBRNotaFiscalLotLine line = new MLBRNotaFiscalLotLine(Env.getCtx(), 0, getTrxName());
		line.setLBR_NotaFiscalLot_ID(lot.get_ID());
		line.setLBR_NotaFiscal_ID(nf.get_ID());
		line.saveEx();
		line.setLBR_NFeStatus("100");
		line.saveEx();
	}

	private MLBRNotaFiscal nf(String model, int hoursAgo) {
		MLBRNotaFiscal nf = new MLBRNotaFiscal(Env.getCtx(), 0, getTrxName());
		nf.setAD_Org_ID(GARDEN_WORLD_HQ_ORG);
		nf.setDocumentNo("CANCEL" + model + hoursAgo);
		nf.setLBR_IsDocIssuedByOrg(true);
		nf.setLBR_NFeModel(model);
		nf.setDateDoc(hoursAgo(hoursAgo));
		nf.setDateAcct(nf.getDateDoc());
		nf.setC_BPartner_ID(DictionaryIDs.C_BPartner.JOE_BLOCK.id);
		nf.setC_BPartner_Location_ID(new Query(Env.getCtx(), "C_BPartner_Location", "C_BPartner_ID=?", getTrxName())
				.setParameters(nf.getC_BPartner_ID()).firstIdOnly());
		nf.setC_Region_ID(MOrgInfo.get(Env.getCtx(), GARDEN_WORLD_HQ_ORG, getTrxName()).getC_Location().getC_Region_ID());
		int city = new Query(Env.getCtx(), "C_City", "LBR_CityCode=? AND AD_Client_ID=0", getTrxName())
				.setParameters("3550308").firstIdOnly();
		assertThat(city).as("pré-condição: cidade no cadastro do LBR").isPositive();
		nf.setC_City_ID(city);
		nf.setLBR_NFE_DestinationType(MLBRNotaFiscal.LBR_NFE_DESTINATIONTYPE_OperacaoInterna);
		nf.setLBR_NFeIndFinal(MLBRNotaFiscal.LBR_NFEINDFINAL_No);
		nf.setLBR_NFeIndPres(MLBRNotaFiscal.LBR_NFEINDPRES_OperacaoPresencial);
		nf.setLBR_NFeNatOp("Venda");
		nf.setLBR_TransactionType("RES");
		nf.setLBR_NFeID(NFE_ID_PREFIX + String.format("%02d", ++nfCount));
		nf.setIsTaxIncluded(true);
		nf.setProcessed(false);
		nf.saveEx();
		return nf;
	}
}
