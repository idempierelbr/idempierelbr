-- /home/andre/tmp01
SELECT register_migration_script('202612201503_Status_Substituída.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 20 de dez. de 2026 15:03:55 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800607,'Substituída',800030,'3',0,0,'Y',TO_TIMESTAMP('2026-12-20 15:03:55','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-20 15:03:55','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2949f-e294-716d-bd7f-c52aae648c17')
;

-- 20 de dez. de 2026 15:07:33 BRT
UPDATE AD_Column SET Help='Situação do RPS 
1 – Normal
2 – Cancelado 3 - Substituida',Updated=TO_TIMESTAMP('2026-12-20 15:07:33','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801128
;

-- 20 de dez. de 2026 15:08:12 BRT
UPDATE AD_Column SET Help='Situação do RPS 
1 – Normal
2 – Cancelado  3 - Substituida',Updated=TO_TIMESTAMP('2026-12-20 15:08:12','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801128
;

-- 20 de dez. de 2026 15:08:15 BRT
ALTER TABLE LBR_NFS MODIFY LBR_RPSStatus CHAR(1) DEFAULT NULL 
;

