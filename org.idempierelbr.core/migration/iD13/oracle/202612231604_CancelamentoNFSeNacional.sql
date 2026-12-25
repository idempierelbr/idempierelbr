-- Configura o cancelamento nacional de NFS-e
SELECT register_migration_script('202612231604_CancelamentoNFSeNacional.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 10:16:56 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801204,0,0,'Y',TO_TIMESTAMP('2026-12-23 10:16:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 10:24:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR_JustificativaCancelamentoNFS','Justificativa do Cancelamento','Justificativa do Cancelamento','LBR','01a2a30c-35bb-735c-a2e3-6ac126381636')
;

-- 23 de dez. de 2026 10:19:39 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey) VALUES (803360,0,'Justificativa do Cancelamento',800035,'LBR_JustificativaCancelamentoNFS',255,'N','N','N','N','N',0,'N',14,0,0,'Y',TO_TIMESTAMP('2026-12-23 10:19:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 10:31:09','YYYY-MM-DD HH24:MI:SS'),100,801204,'Y','N','LBR','N','N','N','Y','01a2a30e-b558-776f-85fc-2427678389f7','Y',10,'N','N','N','N','N')
;

-- 23 de dez. de 2026 10:20:00 BRT
ALTER TABLE LBR_NFS ADD LBR_JustificativaCancelamentoNFS VARCHAR2(255 CHAR) DEFAULT NULL 
;

-- 23 de dez. de 2026 10:26:00 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm) VALUES (803307,'Justificativa do Cancelamento',800043,803360,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'' AND ''@LBR_NFSeStatus:0@''=''2''',255,132,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 10:26:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:04:03','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a2a314-8528-771c-af31-ffef732ecedf','Y',610,1,5,3,'N','N','N','N')
;

-- 23 de dez. de 2026 11:04:24 BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800149,'LBR_NFSeCancelMotivo','Motivo do cancelamento da NFS-e Nacional','L',0,0,'Y',TO_TIMESTAMP('2026-12-23 11:04:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 11:09:42','YYYY-MM-DD HH24:MI:SS'),100,'LBR','N','01a2a337-ab76-7fee-af81-ae32d8a3f57e','N')
;

-- 23 de dez. de 2026 11:05:59 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800658,'Erro na emissão',800149,'1',0,0,'Y',TO_TIMESTAMP('2026-12-23 11:05:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 11:17:45','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a339-1f8a-787b-80f9-1ae9fac865b1')
;

-- 23 de dez. de 2026 11:13:38 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800659,'Serviço não prestado',800149,'2',0,0,'Y',TO_TIMESTAMP('2026-12-23 11:13:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 11:13:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a340-1ef1-7724-96c0-f6c1e7718d95')
;

-- 23 de dez. de 2026 11:17:28 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800660,'Outros',800149,'9',0,0,'Y',TO_TIMESTAMP('2026-12-23 11:17:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:02:15','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a343-a1cc-743c-b511-5e3d9c8b2d09')
;

-- 23 de dez. de 2026 11:32:21 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801225,0,0,'Y',TO_TIMESTAMP('2026-12-23 11:32:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:02:15','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeCancelMotivo','Motivo do cancelamento nacional','Motivo do cancelamento nacional','LBR','01a2a351-42c6-7a92-aa54-bad8fdecf689')
;

-- 23 de dez. de 2026 16:03:06 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803361,0,'Motivo do cancelamento nacional',800035,'LBR_NFSeCancelMotivo',1,'N','N','N','N','N',0,'N',17,800149,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:03:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:03:06','YYYY-MM-DD HH24:MI:SS'),100,801225,'Y','N','LBR','N','N','N','Y','01a2a449-2524-7755-916e-523ffff81f3a','Y',0,'N','N','N','N','N',10)
;

-- 23 de dez. de 2026 16:03:08 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeCancelMotivo CHAR(1) DEFAULT NULL 
;


-- 23 de dez. de 2026 16:04:02 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803308,'Motivo do cancelamento nacional',800043,803361,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'' AND ''@LBR_NFSeStatus:0@''=''2''',1,131,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 16:04:02','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:04:02','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a2a449-ff57-718d-acfa-46eb53ebbab5','Y',620,1,1,1,'N','N','N','N','N')
;

-- 23 de dez. de 2026 16:04:03 BRT
UPDATE AD_Field SET DisplayLogic='@SQL=SELECT 1 FROM dual WHERE ''@LBR_NFSeStatus:0@''=''2'' AND NOT EXISTS (SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04'')',Updated=TO_TIMESTAMP('2026-12-23 16:04:03','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=801342
;

-- 23 de dez. de 2026 16:04:04 BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,FieldLength,IsMandatory,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,DisplayLogic,AD_Process_Para_UU,IsEncrypted,MandatoryLogic,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800188,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:04:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:04:03','YYYY-MM-DD HH24:MI:SS'),100,'Motivo do cancelamento nacional',800043,20,17,800149,'N',1,'N','LBR_NFSeCancelMotivo','Y','LBR',801225,'@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''','01a2a44a-04f7-76c8-bb9c-5fa44d1bee24','N','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''','N','D','N')
;

-- 23 de dez. de 2026 16:04:04 BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,IsRange,FieldLength,IsMandatory,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,DisplayLogic,AD_Process_Para_UU,IsEncrypted,MandatoryLogic,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800189,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:04:04','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:04:04','YYYY-MM-DD HH24:MI:SS'),100,'Justificativa do Cancelamento',800043,30,14,'N',255,'N','LBR_JustificativaCancelamentoNFS','Y','LBR',801204,'@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''','01a2a44a-07f9-79d0-8e6d-1d0d2bd4a419','N','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''','N','D','N')
;

-- 23 de dez. de 2026 16:04:05 BRT
UPDATE AD_Process_Para SET DisplayLogic='@SQL=!SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''',Updated=TO_TIMESTAMP('2026-12-23 16:04:05','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Process_Para_ID=800130
;
