-- Cadastra os regimes de apuracao e de tributacao especial da NFS-e nacional
SELECT register_migration_script('202612231632_RegimesTributacaoNFSeNacional.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:32:15 BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800036,0,0,TO_TIMESTAMP('2026-12-23 16:32:15','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2026-12-23 16:32:15','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_NFSE_NAC_REGAPTRIBSN','1','Apuração da ME/EPP na NFS-e nacional (regApTribSN). 1 = tributos federais e ISSQN pelo Simples Nacional, 2 = apenas federais pelo Simples Nacional, 3 = ambos fora do Simples Nacional.','LBR','O','01a2a463-d56d-7ce1-b035-92f40b913fec')
;

-- 23 de dez. de 2026 16:32:16 BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800037,0,0,TO_TIMESTAMP('2026-12-23 16:32:16','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2026-12-23 16:32:16','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_NFSE_NAC_REGESPTRIB','0','Regime especial da NFS-e nacional (regEspTrib). 0 = nenhum, 1 = ato cooperado, 2 = estimativa, 3 = microempresa municipal, 4 = notário ou registrador, 5 = profissional autônomo, 6 = sociedade de profissionais, 9 = outros.','LBR','O','01a2a463-d89f-7dd7-80a9-8e0f71769248')
;

