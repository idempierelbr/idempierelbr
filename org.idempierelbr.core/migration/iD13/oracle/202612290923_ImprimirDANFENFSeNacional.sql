-- Imprimir DANFE disponível para consultar a NFS-e nacional sem chave, cancelada ou substituída
SELECT register_migration_script('202612290923_ImprimirDANFENFSeNacional.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Dec 29, 2026, 9:23:07 AM BRT
UPDATE AD_Field SET DisplayLogic='@SQL=SELECT 1 FROM dual WHERE ''@DocStatus:~@''=''CO'' AND ((''@LBR_NFSeID:~@''<>''~'' AND ''@LBR_NFSeStatus:0@''=''1'') OR EXISTS (SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''))',Updated=TO_TIMESTAMP('2026-12-29 09:23:07','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=801346
;

