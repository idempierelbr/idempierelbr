-- Contingência da NF-e
SELECT register_migration_script('202612111101_ContingenciaNFe.sql') FROM dual;

-- Dec 11, 2026, 11:01:23 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,Help,PrintName,EntityType,AD_Element_UU) VALUES (801141,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:22','YYYY-MM-DD HH24:MI:SS'),100,'LBR_ContingencyEndDate','Data de Saída da Contingência','Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.','Preencha quando a SEFAZ voltar a autorizar normalmente. A partir dessa data, as notas preparadas voltam à emissão normal (tpEmis 1). As notas emitidas em EPEC, FS-DA ou NFC-e off-line continuam com a forma de emissão em que nasceram e precisam ser transmitidas à SEFAZ.','Data de Saída da Contingência','LBR','01a26568-9737-77a5-9bd9-469134900586')
;

-- Dec 11, 2026, 11:01:32 AM BRT
INSERT INTO AD_Table (AD_Table_ID,Name,Description,TableName,AccessLevel,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSecurityEnabled,IsDeleteable,IsHighVolume,IsView,EntityType,IsChangeLog,ReplicationType,AD_Table_UU,Processing) VALUES (800134,'Contingência da NF-e','Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.','LBR_NFeContingency','3',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:32','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','N','LBR','Y','L','01a26568-bcc6-7df0-a94e-1a0d620b0965','N')
;

-- Dec 11, 2026, 11:01:33 AM BRT
INSERT INTO AD_Sequence (Name,CurrentNext,IsAudited,StartNewYear,Description,IsActive,IsTableID,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,AD_Sequence_ID,IsAutoSequence,StartNo,IncrementNo,CurrentNextSys,AD_Sequence_UU) VALUES ('LBR_NFeContingency',1000000,'N','N','Table LBR_NFeContingency','Y','Y',0,0,TO_TIMESTAMP('2026-12-11 11:01:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:32','YYYY-MM-DD HH24:MI:SS'),100,800789,'Y',1000000,1,200000,'01a26568-be74-72b2-82d3-303ddb3c9dc8')
;

-- Dec 11, 2026, 11:01:33 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,ReadOnlyLogic,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803088,0.0,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800134,'AD_Client_ID','@#AD_Client_ID@',10,'N','N','Y','N','N','N',30,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:33','YYYY-MM-DD HH24:MI:SS'),100,102,'N','N','1=1','LBR','N','01a26568-c12f-787a-931d-5b75474b02f4','N')
;

-- Dec 11, 2026, 11:01:34 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803089,0.0,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800134,'AD_Org_ID','@AD_Org_ID@',10,'N','N','Y','N','N','N',19,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:33','YYYY-MM-DD HH24:MI:SS'),100,113,'N','N','LBR','N','01a26568-c2fa-7e15-af8d-7e855196caea','N')
;

-- Dec 11, 2026, 11:01:34 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803090,0.0,'Created','Date this record was created','The Created field indicates the date that this record was created.',800134,'Created',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:34','YYYY-MM-DD HH24:MI:SS'),100,245,'N','N','LBR','N','01a26568-c49c-7630-9730-cf175bf6440e','N')
;

-- Dec 11, 2026, 11:01:35 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803091,0.0,'Created By','User who created this records','The Created By field indicates the user who created this record.',800134,'CreatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:34','YYYY-MM-DD HH24:MI:SS'),100,246,'N','N','LBR','N','01a26568-c65f-76dd-9377-44ce393e4c23','N')
;

-- Dec 11, 2026, 11:01:35 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803092,0.0,'Updated','Date this record was updated','The Updated field indicates the date that this record was updated.',800134,'Updated',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,607,'N','N','LBR','N','01a26568-c7f3-7275-85a2-3b14c3137b1f','N')
;

-- Dec 11, 2026, 11:01:35 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803093,0.0,'Updated By','User who updated this records','The Updated By field indicates the user who updated this record.',800134,'UpdatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,608,'N','N','LBR','N','01a26568-c995-7279-a39a-0ae4b6337a2d','N')
;

-- Dec 11, 2026, 11:01:36 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803094,0.0,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800134,'IsActive','Y',1,'N','N','Y','N','N','N',20,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:35','YYYY-MM-DD HH24:MI:SS'),100,348,'Y','N','LBR','N','01a26568-cb2e-720c-9dcc-2a72ccabfc17','N')
;

-- Dec 11, 2026, 11:01:36 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801142,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFeContingency_ID','Contingência da NF-e','Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.','Contingência da NF-e','LBR','01a26568-ccbf-7ff3-bc3a-e72ad116fce0')
;

-- Dec 11, 2026, 11:01:37 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803095,0.0,'Contingência da NF-e','Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.',800134,'LBR_NFeContingency_ID',22,'Y','N','Y','N','N','N',13,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:36','YYYY-MM-DD HH24:MI:SS'),100,801142,'N','N','LBR','N','01a26568-ce62-76f2-8e11-0fdd067b805e','N')
;

-- Dec 11, 2026, 11:01:37 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801143,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFeContingency_UU','LBR_NFeContingency_UU','LBR_NFeContingency_UU','LBR','01a26568-cff7-740a-8b61-30779f71c8eb')
;

-- Dec 11, 2026, 11:01:37 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803096,0.0,'LBR_NFeContingency_UU',800134,'LBR_NFeContingency_UU',36,'N','N','N','N','N','N',200231,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,801143,'Y','N','LBR','N','01a26568-d18d-7937-b7a7-ddf9dd9726ca','N')
;

-- Dec 11, 2026, 11:01:38 AM BRT
INSERT INTO AD_TableIndex (AD_Client_ID,AD_Org_ID,AD_TableIndex_ID,AD_TableIndex_UU,Created,CreatedBy,EntityType,IsActive,Name,Updated,UpdatedBy,AD_Table_ID,IsCreateConstraint,IsUnique,Processing,IsKey) VALUES (0,0,800234,'01a26568-d334-7ee4-8e2e-05440a629fcd',TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','LBR_NFeContingency_UU_idx',TO_TIMESTAMP('2026-12-11 11:01:37','YYYY-MM-DD HH24:MI:SS'),100,800134,'Y','Y','N','N')
;

-- Dec 11, 2026, 11:01:38 AM BRT
INSERT INTO AD_IndexColumn (AD_Client_ID,AD_Org_ID,AD_IndexColumn_ID,AD_IndexColumn_UU,Created,CreatedBy,EntityType,IsActive,Updated,UpdatedBy,AD_Column_ID,AD_TableIndex_ID,SeqNo) VALUES (0,0,800296,'01a26568-d4d1-7528-b856-2596ddcdc173',TO_TIMESTAMP('2026-12-11 11:01:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y',TO_TIMESTAMP('2026-12-11 11:01:38','YYYY-MM-DD HH24:MI:SS'),100,803096,800234,10)
;

-- Dec 11, 2026, 11:01:39 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803097,0.0,'Description','Optional short description of the record','A description is limited to 255 characters.',800134,'Description',255,'N','N','N','N','N','N',10,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:01:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:01:38','YYYY-MM-DD HH24:MI:SS'),100,275,'Y','N','LBR','N','01a26568-d6c2-7f68-9b6b-860d3272a490','N')
;

-- Dec 11, 2026, 11:02:04 AM BRT
INSERT INTO AD_Val_Rule (AD_Val_Rule_ID,Name,Description,Type,Code,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Val_Rule_UU) VALUES (800028,'LBR_NFeTpEmis de contingência por modelo','Formas de emissão em contingência aceitas pelo modelo: NF-e (55) usa EPEC, FS-DA, SVC-AN e SVC-RS; NFC-e (65) usa a off-line.','S','((''@LBR_NFeModel@''=''55'' AND AD_Ref_List.Value IN (''4'',''5'',''6'',''7'')) OR (''@LBR_NFeModel@''=''65'' AND AD_Ref_List.Value=''9''))',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:03','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a26569-38f2-7574-afe4-8d8c12b758ab')
;

-- Dec 11, 2026, 11:02:04 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803098,0,'NF Model',800134,'LBR_NFeModel','55',5,'N','N','Y','N','N',0,'N',17,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '84b4ec5f-53f1-4d1b-b084-06784a7069f7'),0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:04','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:04','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '0c00119b-ca69-4372-aa57-4a7bcd80a28f'),'Y','Y','LBR','N','N','N','Y','01a26569-3aee-725f-bc94-20cc66f721d3','Y',10,'N','N','N','N','N',10)
;

-- Dec 11, 2026, 11:02:05 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,AD_Val_Rule_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803099,0,'NFe Issue Type',800134,800028,'LBR_NFeTpEmis',1,'N','N','Y','N','Y',1,'N',17,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '0b1eb663-b63b-4be5-9093-01eb1e6b0ca1'),0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:05','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = 'acdf8d5c-fd08-4be2-92a4-6894cb88951b'),'Y','Y','LBR','N','N','N','Y','01a26569-3d8d-7385-a970-2e3682f954e1','Y',20,'N','N','N','N','N',10)
;

-- Dec 11, 2026, 11:02:06 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803100,0,'Contingency Date',800134,'LBR_ContingencyDate','@SQL=SELECT SYSDATE AS DefaultValue FROM DUAL',7,'N','N','Y','N','Y',2,'N',16,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:05','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '1cb5384d-0431-4e20-bab8-b4cb974e31cc'),'Y','Y','LBR','N','N','N','Y','01a26569-3f96-7daa-8d37-868ed88fb864','Y',30,'N','N','N','N','N',10)
;

-- Dec 11, 2026, 11:02:06 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803101,0,'Contingency Reason',800134,'LBR_ContingencyReason',256,'N','N','Y','N','N',0,'N',14,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:06','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '91498426-0c3b-438a-8f28-5d7a4a8b41f7'),'Y','N','LBR','N','N','N','Y','01a26569-418d-7922-a4e3-6ba2ae3e0f7e','Y',0,'N','N','N','N','N',10)
;

-- Dec 11, 2026, 11:02:07 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803102,0,'Data de Saída da Contingência','Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.','Preencha quando a SEFAZ voltar a autorizar normalmente. A partir dessa data, as notas preparadas voltam à emissão normal (tpEmis 1). As notas emitidas em EPEC, FS-DA ou NFC-e off-line continuam com a forma de emissão em que nasceram e precisam ser transmitidas à SEFAZ.',800134,'LBR_ContingencyEndDate',7,'N','N','N','N','N',0,'N',16,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:06','YYYY-MM-DD HH24:MI:SS'),100,801141,'Y','Y','LBR','N','N','N','Y','01a26569-435e-784c-aee8-0dcd5fc149fb','Y',40,'N','N','N','N','N',10)
;

-- Dec 11, 2026, 11:02:15 AM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADClient_LBRNFeContingency', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-11 11:02:15','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803088
;

-- Dec 11, 2026, 11:02:15 AM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADOrg_LBRNFeContingency', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-11 11:02:15','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803089
;

-- Dec 11, 2026, 11:02:15 AM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='CreatedBy_LBRNFeContingency', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-11 11:02:15','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803091
;

-- Dec 11, 2026, 11:02:15 AM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='UpdatedBy_LBRNFeContingency', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-11 11:02:15','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803093
;

-- Dec 11, 2026, 11:02:15 AM BRT
CREATE TABLE LBR_NFeContingency (AD_Client_ID NUMERIC(10) NOT NULL, AD_Org_ID NUMERIC(10) NOT NULL, Created TIMESTAMP NOT NULL, CreatedBy NUMERIC(10) NOT NULL, Description VARCHAR(255) DEFAULT NULL , IsActive CHAR(1) DEFAULT 'Y' CHECK (IsActive IN ('Y','N')) NOT NULL, LBR_ContingencyDate TIMESTAMP NOT NULL, LBR_ContingencyEndDate TIMESTAMP DEFAULT NULL , LBR_ContingencyReason VARCHAR(256) NOT NULL, LBR_NFeContingency_ID NUMERIC(10) NOT NULL, LBR_NFeContingency_UU UUID DEFAULT NULL , LBR_NFeModel VARCHAR(5) DEFAULT '55' NOT NULL, LBR_NFeTpEmis CHAR(1) NOT NULL, Updated TIMESTAMP NOT NULL, UpdatedBy NUMERIC(10) NOT NULL, CONSTRAINT LBR_NFeContingency_Key PRIMARY KEY (LBR_NFeContingency_ID), CONSTRAINT LBR_NFeContingency_UU_idx UNIQUE (LBR_NFeContingency_UU))
;

-- Dec 11, 2026, 11:02:15 AM BRT
ALTER TABLE LBR_NFeContingency ADD CONSTRAINT ADClient_LBRNFeContingency FOREIGN KEY (AD_Client_ID) REFERENCES ad_client(ad_client_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 11, 2026, 11:02:15 AM BRT
ALTER TABLE LBR_NFeContingency ADD CONSTRAINT ADOrg_LBRNFeContingency FOREIGN KEY (AD_Org_ID) REFERENCES ad_org(ad_org_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 11, 2026, 11:02:15 AM BRT
ALTER TABLE LBR_NFeContingency ADD CONSTRAINT CreatedBy_LBRNFeContingency FOREIGN KEY (CreatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 11, 2026, 11:02:15 AM BRT
ALTER TABLE LBR_NFeContingency ADD CONSTRAINT UpdatedBy_LBRNFeContingency FOREIGN KEY (UpdatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 11, 2026, 11:02:30 AM BRT
INSERT INTO AD_Window (AD_Window_ID,Name,Description,Help,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,WindowType,Processing,EntityType,IsSOTrx,IsDefault,WinHeight,WinWidth,IsBetaFunctionality,AD_Window_UU) VALUES (800050,'Contingência da NF-e','Períodos de emissão de NF-e e NFC-e em contingência, por organização.','Registre aqui cada período em que a SEFAZ autorizadora não consegue autorizar NF-e ou NFC-e. Enquanto o período estiver aberto (sem Data de Saída), a nota preparada na organização sai com a forma de emissão, a data de entrada e a justificativa deste registro. SVC-AN e SVC-RS: só depois que a SEFAZ de origem ativar o SVC; a nota é autorizada pelo SVC. EPEC: o evento prévio vai ao Ambiente Nacional, e a nota precisa ser transmitida à SEFAZ de origem em até 168 horas. FS-DA: DANFE em formulário de segurança; a nota é transmitida quando a SEFAZ voltar. NFC-e off-line: a nota é transmitida até o fim do primeiro dia útil seguinte. Use Consultar Status da SEFAZ para ver se a SEFAZ de origem e o SVC estão em operação.',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:29','YYYY-MM-DD HH24:MI:SS'),100,'M','N','LBR','Y','N',0,0,'N','01a26569-9e5a-770f-a26a-d0638c8110a9')
;

-- Dec 11, 2026, 11:02:31 AM BRT
INSERT INTO AD_Tab (AD_Tab_ID,Name,AD_Window_ID,SeqNo,IsSingleRow,AD_Table_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,HasTree,IsInfoTab,IsTranslationTab,IsReadOnly,OrderByClause,Processing,ImportFields,TabLevel,IsSortTab,EntityType,IsInsertRecord,IsAdvancedTab,AD_Tab_UU,TreeDisplayedOn,IsLookupOnlySelection,IsAllowAdvancedLookup,MaxQueryRecords) VALUES (800143,'Contingência da NF-e',800050,10,'Y',800134,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:30','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','N','LBR_NFeContingency.LBR_ContingencyDate DESC','N','N',0,'N','LBR','Y','N','01a26569-a12b-7d8c-86b7-2b2b73039ba9','B','N','Y',0)
;

-- Dec 11, 2026, 11:02:31 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803109,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800143,803088,'Y',10,10,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:31','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-a38d-7035-982f-6c8cdc93e407','N',2)
;

-- Dec 11, 2026, 11:02:32 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsAllowCopy,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan) VALUES (803110,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800143,803089,'Y',10,20,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:31','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-a58c-75a9-b314-dea75e202823','Y','Y',10,4,2)
;

-- Dec 11, 2026, 11:02:32 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803111,'Description','Optional short description of the record','A description is limited to 255 characters.',800143,803097,'Y',255,30,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:32','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-a733-734d-b0de-021a1a0df731','Y',20,5)
;

-- Dec 11, 2026, 11:02:33 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803112,'Contingência da NF-e','Períodos em que a organização emite NF-e ou NFC-e em contingência. Enquanto um período estiver aberto, a nota preparada sai com a forma de emissão, a data de entrada e a justificativa dele.',800143,803095,'N',22,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:32','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-a8d4-78aa-bf48-fc7e79db349c','N',2)
;

-- Dec 11, 2026, 11:02:33 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803113,'LBR_NFeContingency_UU',800143,803096,'N',36,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-aa62-750b-91d8-995f72541bf6','N',2)
;

-- Dec 11, 2026, 11:02:33 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803114,'NF Model',800143,803098,'Y',5,40,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-abfb-7082-8ed9-eba8ec3d1c1d','Y',30,2)
;

-- Dec 11, 2026, 11:02:34 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803115,'NFe Issue Type',800143,803099,'Y',1,50,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:33','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-ad9c-777b-ad08-50defc58e996','Y',40,2)
;

-- Dec 11, 2026, 11:02:34 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803116,'Contingency Date',800143,803100,'Y',7,60,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:34','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-af2f-72de-8286-511e364d47f4','Y',50,2)
;

-- Dec 11, 2026, 11:02:35 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan,NumLines) VALUES (803117,'Contingency Reason',800143,803101,'Y',256,70,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:34','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-b0c7-7dbe-8bec-e037c3580ec0','Y',60,5,3)
;

-- Dec 11, 2026, 11:02:35 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803118,'Data de Saída da Contingência','Quando a contingência terminou. Enquanto estiver vazia, a contingência está em vigor.','Preencha quando a SEFAZ voltar a autorizar normalmente. A partir dessa data, as notas preparadas voltam à emissão normal (tpEmis 1). As notas emitidas em EPEC, FS-DA ou NFC-e off-line continuam com a forma de emissão em que nasceram e precisam ser transmitidas à SEFAZ.',800143,803102,'Y',7,80,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:35','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-b253-7ee1-bf45-4848e5a52ea4','Y',70,2)
;

-- Dec 11, 2026, 11:02:35 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan) VALUES (803119,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800143,803094,'Y',1,90,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:35','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a26569-b3c6-74dc-9f39-6edb6bcc6c3d','Y',80,2,2)
;

-- Dec 11, 2026, 11:02:47 AM BRT
UPDATE AD_Field SET IsSameLine='Y', XPosition=4,Updated=TO_TIMESTAMP('2026-12-11 11:02:47','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803115
;

-- Dec 11, 2026, 11:02:47 AM BRT
UPDATE AD_Field SET SeqNo=65, IsSameLine='Y', XPosition=4,Updated=TO_TIMESTAMP('2026-12-11 11:02:47','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803118
;

-- Dec 11, 2026, 11:02:47 AM BRT
UPDATE AD_Field SET SeqNo=85,Updated=TO_TIMESTAMP('2026-12-11 11:02:47','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803111
;

-- Dec 11, 2026, 11:02:54 AM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,"action",AD_Window_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,IsSOTrx,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800093,'Contingência da NF-e','Períodos de emissão de NF-e e NFC-e em contingência, por organização.','W',800050,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:02:54','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:02:54','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','LBR','Y','01a26569-fdf2-7b83-b76d-abb956356afc')
;

-- Dec 11, 2026, 11:02:54 AM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', statement_timestamp(), 100, statement_timestamp(), 100,t.AD_Tree_ID, 800093, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800093)
;

-- Dec 11, 2026, 11:02:58 AM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000016, SeqNo=30,Updated=TO_TIMESTAMP('2026-12-11 11:02:58','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800093
;

-- Dec 11, 2026, 11:03:19 AM BRT
INSERT INTO AD_Process (AD_Process_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,IsReport,Value,IsDirectPrint,Classname,AccessLevel,EntityType,Statistic_Count,Statistic_Seconds,IsBetaFunctionality,ShowHelp,CopyFromProcess,AD_Process_UU,AllowMultipleExecution) VALUES (800120,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:19','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:19','YYYY-MM-DD HH24:MI:SS'),100,'Consultar Status da SEFAZ','Consulta se a SEFAZ autorizadora da organização e o SVC da UF estão em operação.','Consulta o serviço de status (NFeStatusServico4) da SEFAZ autorizadora da UF da organização e, para a NF-e (modelo 55), também o do SVC que atende a UF (SVC-AN ou SVC-RS). Mostra o código e o motivo de cada um. O SVC só autoriza notas depois que a SEFAZ de origem o ativa: com a SEFAZ fora e o SVC em operação, registre a contingência na janela Contingência da NF-e.','N','LBR_NFeStatusServico','N','org.idempierelbr.nfe.process.NFeStatusServico','3','LBR',0,0,'N','Y','N','01a2656a-5e5a-75e8-8594-92d5cf3bf917','P')
;

-- Dec 11, 2026, 11:03:20 AM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800176,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:19','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:19','YYYY-MM-DD HH24:MI:SS'),100,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800120,10,18,130,'N',10,'Y','@#AD_Org_ID@','AD_Org_ID','Y','LBR',113,'01a2656a-6125-7b6e-ae7b-b35b4b2162a0','N','N','D','N')
;

-- Dec 11, 2026, 11:03:20 AM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800177,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:20','YYYY-MM-DD HH24:MI:SS'),100,'NF Model',800120,20,17,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '84b4ec5f-53f1-4d1b-b084-06784a7069f7'),'N',5,'Y','55','LBR_NFeModel','Y','LBR',(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '0c00119b-ca69-4372-aa57-4a7bcd80a28f'),'01a2656a-631c-729b-9544-7ea47c84f5ee','N','N','D','N')
;

-- Dec 11, 2026, 11:03:21 AM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800178,0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:20','YYYY-MM-DD HH24:MI:SS'),100,'Sefaz NF-e Environment',800120,30,17,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '492806a9-e053-4007-a07e-c611ceeab964'),'N',1,'Y','1','LBR_NFeEnv','Y','LBR',(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '66862c66-9bdb-497e-a406-14231e9a9145'),'01a2656a-64bf-7557-a59b-314b7231b6ca','N','N','D','N')
;

-- Dec 11, 2026, 11:03:21 AM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,"action",AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,AD_Process_ID,IsSOTrx,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800094,'Consultar Status da SEFAZ','Consulta se a SEFAZ autorizadora da organização e o SVC da UF estão em operação.','P',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:21','YYYY-MM-DD HH24:MI:SS'),100,'N',800120,'Y','N','LBR','Y','01a2656a-66c0-7b23-88ab-cd9f5559e253')
;

-- Dec 11, 2026, 11:03:21 AM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', statement_timestamp(), 100, statement_timestamp(), 100,t.AD_Tree_ID, 800094, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800094)
;

-- Dec 11, 2026, 11:03:27 AM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000016, SeqNo=31,Updated=TO_TIMESTAMP('2026-12-11 11:03:27','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800094
;

-- Dec 11, 2026, 11:03:27 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800576,'EPEC','Evento Prévio de Emissão em Contingência (tpEvento 110140), registrado no Ambiente Nacional.',(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = 'a88d3ec5-bc38-4933-a834-9e62b93455b9'),'EPC',0,0,'Y',TO_TIMESTAMP('2026-12-11 11:03:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2656a-7f50-728f-9437-1840ebc54fbb')
;

-- Dec 11, 2026, 11:03:28 AM BRT
UPDATE AD_Field SET IsReadOnly='Y',Updated=TO_TIMESTAMP('2026-12-11 11:03:28','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_UU='6d0ed535-4a60-4799-9bdb-f10157f2d21c'
;

-- Dec 11, 2026, 11:03:28 AM BRT
UPDATE AD_Field SET DisplayLogic='@LBR_NFeTpEmis@!1', IsReadOnly='Y',Updated=TO_TIMESTAMP('2026-12-11 11:03:28','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_UU='31107c19-31a0-4ab9-8360-dc40aab15b41'
;

-- Dec 11, 2026, 11:03:28 AM BRT
UPDATE AD_Field SET DisplayLogic='@LBR_NFeTpEmis@!1', IsReadOnly='Y',Updated=TO_TIMESTAMP('2026-12-11 11:03:28','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_UU='613ea934-d36a-468b-a9fd-d72fc649ed97'
;

-- Dec 11, 2026, 11:03:37 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:37','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a676-7562-ab39-bbe2bd73c535','Y','NFeAutorizacao','4.00','1','https://www.sefazvirtual.fazenda.gov.br/NFeAutorizacao4/NFeAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a69b-772f-980f-8e82f211be49','Y','NFeAutorizacao','4.00','1','https://nfe.svrs.rs.gov.br/ws/NfeAutorizacao/NFeAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a6b3-77b6-9b3d-44ab28cbb29b','Y','NFeRetAutorizacao','4.00','1','https://www.sefazvirtual.fazenda.gov.br/NFeRetAutorizacao4/NFeRetAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a6c9-7ce3-ac09-5b56a5c13a25','Y','NFeRetAutorizacao','4.00','1','https://nfe.svrs.rs.gov.br/ws/NfeRetAutorizacao/NFeRetAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a6dd-78eb-a069-11cb8206bc4d','Y','NfeStatusServico','4.00','1','https://www.sefazvirtual.fazenda.gov.br/NFeStatusServico4/NFeStatusServico4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a6ef-7952-9c5c-82de8470cfff','Y','NfeStatusServico','4.00','1','https://nfe.svrs.rs.gov.br/ws/NfeStatusServico/NfeStatusServico4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a704-7ec1-bf82-827c97c27023','Y','RecepcaoEvento','1.00','1','https://www.sefazvirtual.fazenda.gov.br/NFeRecepcaoEvento4/NFeRecepcaoEvento4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a71e-745e-beb8-5582696d10bc','Y','RecepcaoEvento','1.00','1','https://nfe.svrs.rs.gov.br/ws/recepcaoevento/recepcaoevento4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a734-7a10-bd35-6bb8b2630d56','Y','NFeAutorizacao','4.00','2','https://hom.sefazvirtual.fazenda.gov.br/NFeAutorizacao4/NFeAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a74e-7e50-96c2-667a485bc3f5','Y','NFeAutorizacao','4.00','2','https://nfe-homologacao.svrs.rs.gov.br/ws/NfeAutorizacao/NFeAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a76a-7588-877b-c55198f01212','Y','NFeRetAutorizacao','4.00','2','https://hom.sefazvirtual.fazenda.gov.br/NFeRetAutorizacao4/NFeRetAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a788-7a8f-b3a1-19890d8ed45a','Y','NFeRetAutorizacao','4.00','2','https://nfe-homologacao.svrs.rs.gov.br/ws/NfeRetAutorizacao/NFeRetAutorizacao4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a79e-75ed-8472-6267263148e4','Y','NfeStatusServico','4.00','2','https://hom.sefazvirtual.fazenda.gov.br/NFeStatusServico4/NFeStatusServico4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a7ba-7edb-9bbf-294eda6bde94','Y','NfeStatusServico','4.00','2','https://nfe-homologacao.svrs.rs.gov.br/ws/NfeStatusServico/NfeStatusServico4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','AN',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a7cd-755d-b04e-3d5be52ab55d','Y','RecepcaoEvento','1.00','2','https://hom.sefazvirtual.fazenda.gov.br/NFeRecepcaoEvento4/NFeRecepcaoEvento4.asmx')
;

-- Dec 11, 2026, 11:03:38 AM BRT
INSERT INTO LBR_NFeWebService (LBR_NFeModel,LBR_Autorizador,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,LBR_NFeWebService_ID,LBR_NFeWebService_UU,IsActive,Name,VersionNo,LBR_NFeEnv,URL) VALUES ('55','RS',0,0,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-11 11:03:38','YYYY-MM-DD HH24:MI:SS'),100,nextidfunc(1000057,'N'),'01a2656a-a7ec-7dc6-a0f8-fc0bd73c5000','Y','RecepcaoEvento','1.00','2','https://nfe-homologacao.svrs.rs.gov.br/ws/recepcaoevento/recepcaoevento4.asmx')
;

-- Dec 11, 2026, 11:25:29 AM BRT
UPDATE AD_Ref_List SET Name='EPEC',Updated=TO_TIMESTAMP('2026-12-11 11:25:29','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Ref_List_ID=800021
;

