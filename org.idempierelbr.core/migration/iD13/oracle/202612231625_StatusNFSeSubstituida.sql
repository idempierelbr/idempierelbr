-- Adiciona o status de NFS-e substituida
SELECT register_migration_script('202612231625_StatusNFSeSubstituida.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:25:50 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800668,'Substituída',800030,'3',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:25:50','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:25:50','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a45d-f58b-7c56-a783-8425ff82f24d')
;

