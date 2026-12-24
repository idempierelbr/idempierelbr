-- Adiciona motivo e justificativa para substituir a NFS-e nacional
SELECT register_migration_script('202612231616_ColunasSubstituicaoNFSe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 23 de dez. de 2026 16:16:15 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801226,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:16:14','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:16:14','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeSubstMotivo','Motivo da substituição','Motivo da substituição','LBR','01a2a455-2d39-7891-83ad-118fa3560c0e')
;

-- 23 de dez. de 2026 16:16:15 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803362,0,'Motivo da substituição',800035,'LBR_NFSeSubstMotivo',2,'N','N','N','N','N',0,'N',17,800150,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:16:15','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:16:15','YYYY-MM-DD HH24:MI:SS'),100,801226,'Y','N','LBR','N','N','N','Y','01a2a455-2f73-723b-9237-03a5269f3150','N',0,'N','N','N','N','N',10)
;

-- 23 de dez. de 2026 16:16:16 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeSubstMotivo VARCHAR2(2 CHAR) DEFAULT NULL 
;

-- 23 de dez. de 2026 16:16:40 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801227,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:16:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:16:39','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeSubstJustificativa','Justificativa da substituição','Justificativa da substituição','LBR','01a2a455-8ddf-741f-828a-b84a0d358754')
;

-- 23 de dez. de 2026 16:16:40 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803363,0,'Justificativa da substituição',800035,'LBR_NFSeSubstJustificativa',255,'N','N','N','N','N',0,'N',14,0,0,'Y',TO_TIMESTAMP('2026-12-23 16:16:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 16:16:40','YYYY-MM-DD HH24:MI:SS'),100,801227,'Y','N','LBR','N','N','N','Y','01a2a455-90af-70bd-a833-c8a1fd847248','N',0,'N','N','N','N','N',10)
;

-- 23 de dez. de 2026 16:16:41 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeSubstJustificativa VARCHAR2(255 CHAR) DEFAULT NULL 
;

