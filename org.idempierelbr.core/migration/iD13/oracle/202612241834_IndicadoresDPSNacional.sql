-- Indicadores da DPS nacional para IBS e CBS - Anexo VII v1.03.00
SELECT register_migration_script('202612241834_IndicadoresDPSNacional.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 24 de dez. de 2026 18:34:22 BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800151,'LBR_NFSeIndOp','Indicador da operação IBS/CBS','L',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:21','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a9f9-fba4-7cea-a2cd-512cd711b254','N')
;

-- 24 de dez. de 2026 18:34:23 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800669,'010101 - Retirada no fornecedor',800151,'010101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:22','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9f9-ff4d-78ee-aa21-77c9dbabf414')
;

-- 24 de dez. de 2026 18:34:23 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800670,'010102 - Retirada fora do fornecedor',800151,'010102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:23','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-013c-7881-89bc-bb5c402edc54')
;

-- 24 de dez. de 2026 18:34:23 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800671,'010103 - Entrega no endereço indicado',800151,'010103',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:23','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-02e2-7a4a-bb58-bd44eb12b287')
;

-- 24 de dez. de 2026 18:34:24 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800672,'010106 - Locação centralizada de bem móvel',800151,'010106',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0463-7245-bef1-5ecf46969c49')
;

-- 24 de dez. de 2026 18:34:24 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800673,'020101 - Operação com imóvel',800151,'020101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-05e4-744d-8bee-d1d78d13d5af')
;

-- 24 de dez. de 2026 18:34:25 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800674,'020102 - Operação com imóvel especial',800151,'020102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:24','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0764-7b89-bea2-f5657ded3817')
;

-- 24 de dez. de 2026 18:34:25 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800675,'020201 - Serviço sobre imóvel',800151,'020201',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-08e9-7ee4-ade5-b42d3bbacb7c')
;

-- 24 de dez. de 2026 18:34:25 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800676,'020202 - Serviço sobre imóvel especial',800151,'020202',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0a6d-7492-bf24-5abe87fe5522')
;

-- 24 de dez. de 2026 18:34:26 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800677,'020301 - Administração ou intermediação imobiliária',800151,'020301',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:25','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0c0f-7b60-8b1f-c5c91cf867db')
;

-- 24 de dez. de 2026 18:34:26 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800678,'020401 - Locação de imóvel especial',800151,'020401',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:26','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0d9e-790e-a4b9-17619185a834')
;

-- 24 de dez. de 2026 18:34:27 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800679,'030101 - Serviço pessoal no fornecedor',800151,'030101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:26','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-0f35-7431-ab7d-6cf0da99523e')
;

-- 24 de dez. de 2026 18:34:27 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800680,'030102 - Serviço pessoal fora do fornecedor',800151,'030102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-10c1-72ff-8a84-d9ac9bbbcc53')
;

-- 24 de dez. de 2026 18:34:27 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800681,'040101 - Organização de evento',800151,'040101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1285-7400-8a67-9c521d2722ec')
;

-- 24 de dez. de 2026 18:34:28 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800682,'050101 - Serviço sobre bem móvel no fornecedor',800151,'050101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1423-70a1-a05c-b657c1a2c1c4')
;

-- 24 de dez. de 2026 18:34:28 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800683,'050102 - Serviço sobre bem móvel fora do fornecedor',800151,'050102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-15be-7571-8564-2f49bd3387a7')
;

-- 24 de dez. de 2026 18:34:29 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800684,'050201 - Serviço portuário',800151,'050201',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-172e-70f3-85e3-e46c584ebdf9')
;

-- 24 de dez. de 2026 18:34:29 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800685,'060101 - Transporte de passageiros',800151,'060101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-18b7-770c-a5f7-286761a9c942')
;

-- 24 de dez. de 2026 18:34:29 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800686,'070101 - Transporte de carga com entrega',800151,'070101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1a38-7955-8e3a-8208abf41c83')
;

-- 24 de dez. de 2026 18:34:30 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800687,'070102 - Transporte de carga com retirada',800151,'070102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1bb1-7062-b77f-92ef4e7490a7')
;

-- 24 de dez. de 2026 18:34:30 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800688,'100101 - Publicidade onerosa nacional',800151,'100101',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:30','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1d33-7e16-b2c8-d7f7b6f6c314')
;

-- 24 de dez. de 2026 18:34:31 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800689,'100102 - Publicidade onerosa com adquirente no exterior',800151,'100102',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:30','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-1eb6-7a52-a4fb-379bebe3377c')
;

-- 24 de dez. de 2026 18:34:31 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800690,'100201 - Publicidade não onerosa',800151,'100201',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-2034-77b3-bd6d-57ad6f081997')
;

-- 24 de dez. de 2026 18:34:31 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800691,'100301 - Demais serviços onerosos nacionais',800151,'100301',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-21bb-7074-868f-fc05bcef4ba0')
;

-- 24 de dez. de 2026 18:34:32 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800692,'100302 - Demais serviços com adquirente no exterior',800151,'100302',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-2331-7f01-961b-979d92694d06')
;

-- 24 de dez. de 2026 18:34:32 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800693,'100401 - Demais serviços não onerosos',800151,'100401',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:32','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-24d8-7439-abbf-31a0a443336a')
;

-- 24 de dez. de 2026 18:34:33 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800694,'100501 - Demais bens onerosos nacionais',800151,'100501',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:32','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-2679-71e1-9a34-ed7fa732087a')
;

-- 24 de dez. de 2026 18:34:33 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800695,'100502 - Demais bens com adquirente no exterior',800151,'100502',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-2812-7129-9bb8-526e0ebe0ed5')
;

-- 24 de dez. de 2026 18:34:33 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800696,'100601 - Demais bens não onerosos',800151,'100601',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-29aa-7fcc-b529-6cb104181059')
;

-- 24 de dez. de 2026 18:34:34 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801228,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeIndOp','Indicador da operação IBS/CBS','Indicador da operação IBS/CBS','LBR','01a2a9fa-2b48-795a-a1a9-d802694474d8')
;

-- 24 de dez. de 2026 18:34:35 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803364,0.0,'Indicador da operação IBS/CBS',800035,'LBR_NFSeIndOp',6,'N','N','N','N','N',0,'N',17,800151,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:34','YYYY-MM-DD HH24:MI:SS'),100,801228,'Y','N','LBR','N','N','N','Y','01a2a9fa-2e0d-7ac5-a080-520bcc37a476','N',0,'N','N','N','N','N',10)
;

-- 24 de dez. de 2026 18:34:36 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeIndOp VARCHAR2(6 CHAR) DEFAULT NULL 
;

-- 24 de dez. de 2026 18:34:36 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803311,'Indicador da operação IBS/CBS',800043,803364,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''',36,143,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:36','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a9fa-3537-7a56-8662-0c40b071b6d6','N',630,1,5,1,'N','N','N','N','N')
;

-- 24 de dez. de 2026 18:34:37 BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800152,'LBR_NFSeIndFinal','Uso ou consumo pessoal','L',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a9fa-380f-794d-bf25-279799617c8d','N')
;

-- 24 de dez. de 2026 18:34:38 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800697,'Não',800152,'0',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-39bd-71ab-a594-49cf34c091bf')
;

-- 24 de dez. de 2026 18:34:38 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800698,'Sim',800152,'1',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-3b41-7d94-a5e7-d379a5bd312e')
;

-- 24 de dez. de 2026 18:34:38 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801229,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeIndFinal','Uso ou consumo pessoal','Uso ou consumo pessoal','LBR','01a2a9fa-3cde-7c03-b9da-5d62d3013e6f')
;

-- 24 de dez. de 2026 18:34:39 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803365,0.0,'Uso ou consumo pessoal',800035,'LBR_NFSeIndFinal',1,'N','N','N','N','N',0,'N',17,800152,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:38','YYYY-MM-DD HH24:MI:SS'),100,801229,'Y','N','LBR','N','N','N','Y','01a2a9fa-3e7b-75e8-8e69-bf19a09cfa6c','N',0,'N','N','N','N','N',10)
;

-- 24 de dez. de 2026 18:34:39 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeIndFinal CHAR(1) DEFAULT NULL 
;

-- 24 de dez. de 2026 18:34:40 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803312,'Uso ou consumo pessoal',800043,803365,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''',36,144,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:39','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a9fa-41be-75bf-b2cc-d6e781cfb387','N',640,1,5,1,'N','N','N','N','N')
;

-- 24 de dez. de 2026 18:34:40 BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800153,'LBR_NFSeIndDest','Destinatário do serviço','L',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a9fa-4350-78ee-a9f3-0bdb308bddcc','N')
;

-- 24 de dez. de 2026 18:34:40 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800699,'Próprio tomador',800153,'0',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-44de-7e08-b51f-60ea7867d977')
;

-- 24 de dez. de 2026 18:34:41 BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800700,'Outro destinatário',800153,'1',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:40','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a9fa-465b-71e6-bcbc-29dae34abf63')
;

-- 24 de dez. de 2026 18:34:41 BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801230,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:41','YYYY-MM-DD HH24:MI:SS'),100,'LBR_NFSeIndDest','Destinatário do serviço','Destinatário do serviço','LBR','01a2a9fa-47c8-7ea5-ad15-e1601911dbd9')
;

-- 24 de dez. de 2026 18:34:42 BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803366,0.0,'Destinatário do serviço',800035,'LBR_NFSeIndDest',1,'N','N','N','N','N',0,'N',17,800153,0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:41','YYYY-MM-DD HH24:MI:SS'),100,801230,'Y','N','LBR','N','N','N','Y','01a2a9fa-4959-7d62-9497-a34bfb475b54','N',0,'N','N','N','N','N',10)
;

-- 24 de dez. de 2026 18:34:42 BRT
ALTER TABLE LBR_NFS ADD LBR_NFSeIndDest CHAR(1) DEFAULT NULL 
;

-- 24 de dez. de 2026 18:34:42 BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803313,'Destinatário do serviço',800043,803366,'Y','@SQL=SELECT 1 FROM C_DocType d JOIN LBR_NFSConfig c ON c.LBR_NFSConfig_ID=d.LBR_NFSConfig_ID WHERE d.C_DocType_ID=@C_DocTypeTarget_ID:0@ AND c.LBR_NFSModel=''04''',36,145,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-24 18:34:42','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-24 18:34:42','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a9fa-4bfe-7701-8dcc-41835216cb72','N',650,1,5,1,'N','N','N','N','N')
;

