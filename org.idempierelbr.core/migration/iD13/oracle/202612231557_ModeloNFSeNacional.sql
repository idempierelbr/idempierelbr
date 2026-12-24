-- Adiciona o modelo nacional de NFS-e
SELECT register_migration_script('202612231557_ModeloNFSeNacional.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 15:57:28 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800661,'NFS-e Padrão Nacional',800034,'04',0,0,'Y',TO_TIMESTAMP('2026-12-23 15:57:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 15:57:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a443-fa58-7d44-a7e7-7e8666d1261c')
;

