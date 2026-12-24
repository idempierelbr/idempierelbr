-- Configura o Simples Nacional para a NFS-e nacional
SELECT register_migration_script('202612231634_SimplesNacionalNFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:34:51 BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800038,0,0,TO_TIMESTAMP('2026-12-23 16:34:50','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2026-12-23 16:34:50','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_NFSE_NAC_OPSIMPNAC','AUTO','Situação no Simples Nacional da NFS-e (opSimpNac). AUTO usa o regime de ICMS (SN gera 3, demais geram 1). Para definir manualmente, use 1 para não optante, 2 para MEI ou 3 para ME/EPP.','LBR','O','01a2a466-34a8-740d-8d68-53e2d291d980')
;

