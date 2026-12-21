-- /home/andre/tmp01
SELECT register_migration_script('202612211148_Desabilita_LBR_NFSE_NAC_CANCEL_MOTIVO.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 21 de dez. de 2026 11:48:20 BRT
UPDATE AD_Field SET IsDisplayed='N', IsDisplayedGrid='N',Updated=TO_TIMESTAMP('2026-12-21 11:48:20','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803121
;

