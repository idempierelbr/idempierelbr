-- SysConfig LBR_ICMS_BASE_INCLUDES_IBSCBS
SELECT register_migration_script('202612171807_SysConfigICMSBaseIBSCBS.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Dec 17, 2026, 6:07:15 PM BRT
INSERT INTO AD_SysConfig (AD_SysConfig_ID,AD_Client_ID,AD_Org_ID,Created,Updated,CreatedBy,UpdatedBy,IsActive,Name,Value,Description,EntityType,ConfigurationLevel,AD_SysConfig_UU) VALUES (800027,0,0,TO_TIMESTAMP('2026-12-17 18:07:15','YYYY-MM-DD HH24:MI:SS'),TO_TIMESTAMP('2026-12-17 18:07:15','YYYY-MM-DD HH24:MI:SS'),100,100,'Y','LBR_ICMS_BASE_INCLUDES_IBSCBS','N','Y: a partir de 2027, no regime regular, o IBS e a CBS compõem a base do ICMS próprio, como exigem alguns Fiscos estaduais. N: base do ICMS sem o IBS e a CBS (LC 214/2025)','LBR','O','01a285d4-a70c-7255-98ff-317bb239324f')
;

