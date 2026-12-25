-- Adiciona os dados para substituir NFS-e no modelo nacional
SELECT register_migration_script('202612231612_AmpliaChaveNFSeSubstituida.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:12:11 BRT
UPDATE AD_Column SET FieldLength=50,Updated=TO_TIMESTAMP('2026-12-23 16:12:11','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801130
;

-- 23 de dez. de 2026 16:12:11 BRT
ALTER TABLE LBR_NFS MODIFY LBR_NFSeSubstituida VARCHAR2(50 CHAR) DEFAULT NULL 
;

-- 23 de dez. de 2026 16:12:12 BRT
UPDATE AD_Field SET DisplayLogic='@SQL=SELECT 1 FROM dual WHERE ''@LBR_NFSeSubstituida:~@''<>''~'' OR EXISTS (SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'')', DisplayLength=50, IsReadOnly='N', ReadOnlyLogic='@SQL=!SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''',Updated=TO_TIMESTAMP('2026-12-23 16:12:12','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=801024
;

