-- SysConfig LBR_NFE_CANCEL
SELECT register_migration_script('202701020944_SysConfigCancelamentoNFe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Jan 2, 2027, 9:44:26 AM BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800042,0,0,TO_TIMESTAMP('2027-01-02 09:44:25','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2027-01-02 09:44:25','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_NFE_CANCEL','N','Cancelamento de NF-e e NFC-e. N: bloqueado. P: só no prazo (NF-e, 24 horas da autorização; NFC-e, 30 minutos). Y: sempre permitido. Com P ou Y, um aviso sobre a multa do art. 341-G, XVII, da LC 214/2025 aparece ao salvar o evento.','LBR','O','01a2d66e-0c0f-7d5a-bc35-f753f113e578')
;

