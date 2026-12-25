-- Exibe motivo e justificativa na nota substituta do modelo nacional
SELECT register_migration_script('202612231623_CamposSubstituicaoNFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:23:32 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803309,'Motivo da substituição',800043,803362,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'' AND LENGTH(TRIM(''@LBR_NFSeSubstituida:~@''))>0 AND ''@LBR_NFSeSubstituida:~@''<>''~''',2,141,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:23:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:23:32','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a45b-d978-7f61-9f0a-40ecaff18b95','N',271,1,5,1,'N','N','N','N','N')
;

-- 23 de dez. de 2026 16:23:33 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803310,'Justificativa da substituição',800043,803363,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'' AND LENGTH(TRIM(''@LBR_NFSeSubstituida:~@''))>0 AND ''@LBR_NFSeSubstituida:~@''<>''~''',255,142,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:23:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:23:32','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a45b-dbb6-7b02-9335-7189d2501b07','N',272,1,5,3,'N','N','N','N','N')
;

