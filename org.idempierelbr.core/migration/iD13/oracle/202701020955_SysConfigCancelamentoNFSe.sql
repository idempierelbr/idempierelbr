-- SysConfig do cancelamento de NFS-e
SELECT register_migration_script('202701020955_SysConfigCancelamentoNFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Jan 2, 2027, 9:55:05 AM BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800043,0,0,TO_TIMESTAMP('2027-01-02 09:55:05','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2027-01-02 09:55:05','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_NFSE_CANCEL','N','Cancelamento de NFS-e: N=bloqueado (padrão), Y=permitido. Cancelar depois do serviço prestado gera multa de até 66% do tributo de referência (LC 214/2025, art. 341-G, XVII).','LBR','O','01a2d677-cff6-7ccc-9fe9-2be92c8c06bc')
;

