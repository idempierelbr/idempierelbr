-- Intermediador obrigatório só na emissão própria
SELECT register_migration_script('202612191101_IntermediadorEmissaoPropria.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Dec 19, 2026, 11:01:54 AM BRT
UPDATE AD_Column SET MandatoryLogic='@LBR_IsDocIssuedByOrg@=Y & (@LBR_NFeIndPres@=''2'' | @LBR_NFeIndPres@=''3'' | @LBR_NFeIndPres@=''4'' | @LBR_NFeIndPres@=''9'')',Updated=TO_TIMESTAMP('2026-12-19 11:01:54','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801694
;

-- Dec 19, 2026, 11:02:05 AM BRT
UPDATE AD_Column SET MandatoryLogic='@LBR_IsDocIssuedByOrg@=Y & @LBR_NFeIndIntermed@=''1''',Updated=TO_TIMESTAMP('2026-12-19 11:02:05','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801696
;

-- Dec 19, 2026, 11:02:05 AM BRT
UPDATE AD_Column SET MandatoryLogic='@LBR_IsDocIssuedByOrg@=Y & @LBR_NFeIndIntermed@=''1''',Updated=TO_TIMESTAMP('2026-12-19 11:02:05','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801699
;

