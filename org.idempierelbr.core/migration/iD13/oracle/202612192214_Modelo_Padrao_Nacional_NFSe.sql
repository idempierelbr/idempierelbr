-- /home/andre/tmp01
SELECT register_migration_script('202612192214_PlaceholderForTicket.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 19 de dez. de 2026 22:14:51 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,ValidFrom,ValidTo,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800606,'NFS-e Padrão Nacional',800034,TO_TIMESTAMP('1990-01-01','YYYY-MM-DD'),TO_TIMESTAMP('2099-12-31','YYYY-MM-DD'),'04',0,0,'Y',TO_TIMESTAMP('2026-12-19 22:13:44','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-19 22:13:44','YYYY-MM-DD HH24:MI:SS'),100,'D','01a29104-0e12-7e16-83d2-18cbdfe40b14')
;
