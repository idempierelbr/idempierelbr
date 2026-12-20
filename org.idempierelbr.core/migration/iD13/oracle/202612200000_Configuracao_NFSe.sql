--
SELECT register_migration_script('202612200000_CONFIGURAÇÃO_NFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 20 de dez. de 2026 00:00:37 BRT
INSERT INTO C_DocType (C_DocType_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,IsDocNoControlled,DocNoSequence_ID,GL_Category_ID,PrintName,DocBaseType,HasCharges,HasProforma,IsDefault,DocumentCopies,IsSOTrx,IsDefaultCounterDoc,IsPickQAConfirm,IsShipConfirm,IsInTransit,IsSplitWhenDifference,IsCreateCounter,IsIndexed,IsOverwriteSeqOnComplete,IsOverwriteDateOnComplete,IsPrepareSplitDocument,C_DocType_UU,IsChargeOrProductMandatory,IsNoPriceListCheck,IsAutoGenerateInvoice,IsAutoGenerateInout,IsAlwaysPosted,IsCanBeReactivated,LBR_RPSTipo,LBR_IsRPS,LBR_NFSConfig_ID,LBR_FinNFe,LBR_IsDocIssuedByOrg,LBR_NFeSerie,LBR_NFeEnv,LBR_DANFEFormat) VALUES (800001,11,0,'Y',TO_TIMESTAMP('2026-12-20 00:00:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-20 00:00:36','YYYY-MM-DD HH24:MI:SS'),100,'Nota Fiscal Serviço Nacional ','Y',390,108,'NFSe Nacional ','NFS','N','N','N',1,'Y','N','N','N','N','N','Y','N','N','N','Y','01a29164-dffa-7d51-b62d-250a42ebde68','N','N','N','N','N','N','1','Y',(SELECT LBR_NFSConfig_ID FROM LBR_NFSConfig WHERE LBR_NFSConfig_UU = '01a0fa6d-129a-7f85-a693-4fade51627b3'),'1','Y','100','2','2')
;

-- 20 de dez. de 2026 00:02:34 BRT
INSERT INTO LBR_NFSConfig (AD_Client_ID,AD_Org_ID,Created,CreatedBy,IsActive,LBR_NFSConfig_ID,LBR_NFSConfig_UU,Updated,UpdatedBy,LBR_NFSModel,LBR_ProcessingType,LBR_NFSPlayer) VALUES (11,12,TO_TIMESTAMP('2026-12-20 00:02:34','YYYY-MM-DD HH24:MI:SS'),100,'Y',800000,'01a29166-ac80-7abc-93f3-0c8306263cdc',TO_TIMESTAMP('2026-12-20 00:02:34','YYYY-MM-DD HH24:MI:SS'),100,'04','A','NACIONAL ')
;

-- 20 de dez. de 2026 00:03:52 BRT
INSERT INTO LBR_NFSeWS (AD_Client_ID,AD_Org_ID,Created,CreatedBy,IsActive,LBR_NFSeWS_ID,LBR_NFSeWS_UU,Name,URL,Updated,UpdatedBy,LBR_NFeEnv,LBR_NFSConfig_ID) VALUES (11,11,TO_TIMESTAMP('2026-12-20 00:03:52','YYYY-MM-DD HH24:MI:SS'),100,'Y',800000,'01a29167-dd8a-709e-9e22-2d2b98452fca','NACIONAL','https://sefin.producaorestrita.nfse.gov.br/API/SefinNacional	',TO_TIMESTAMP('2026-12-20 00:03:52','YYYY-MM-DD HH24:MI:SS'),100,'2',800000)
;

-- 20 de dez. de 2026 00:04:30 BRT
UPDATE LBR_NFSeWS SET VersionNo='1.0.1',Updated=TO_TIMESTAMP('2026-12-20 00:04:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE LBR_NFSeWS_ID=800000
;
