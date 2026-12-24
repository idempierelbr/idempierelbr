-- Cadastra os motivos para substituir a NFS-e nacional
SELECT register_migration_script('202612231614_MotivosSubstituicaoNFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:14:28 BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800150,'LBR_NFSeSubstMotivo','Motivo da substituição da NFS-e nacional','L',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:26','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a453-8a8e-7332-8725-cdd34888b668','N')
;

-- 23 de dez. de 2026 16:14:28 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800662,'Desenquadramento de NFS-e do Simples Nacional',800150,'01',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-8d9c-7e53-b92c-7e8626c3a6ec')
;

-- 23 de dez. de 2026 16:14:29 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800663,'Enquadramento de NFS-e no Simples Nacional',800150,'02',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-8fc1-7e10-9819-d46b9e76bf15')
;

-- 23 de dez. de 2026 16:14:29 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800664,'Inclusão Retroativa de Imunidade/Isenção para NFS-e',800150,'03',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-91d3-7a51-a8e5-eff3ad1fa408')
;

-- 23 de dez. de 2026 16:14:30 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800665,'Exclusão Retroativa de Imunidade/Isenção para NFS-e',800150,'04',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:30','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-93e2-7f32-942e-701012e98c7a')
;

-- 23 de dez. de 2026 16:14:31 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800666,'Rejeição de NFS-e pelo tomador ou pelo intermediário se responsável pelo recolhimento do tributo',800150,'05',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:30','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-961e-7143-8e99-76654d0ea105')
;

-- 23 de dez. de 2026 16:14:32 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800667,'Outros',800150,'99',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:14:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:14:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a453-9c28-72bd-90d6-c775209c3265')
;

