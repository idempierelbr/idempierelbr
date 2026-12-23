-- SPED: leiaute 021 da EFD ICMS IPI e retirada da EFD-Contribuicoes
SELECT register_migration_script('202612230955_SPEDLeiaute021.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Dec 23, 2026, 9:55:38 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,Help,PrintName,EntityType,AD_Element_UU) VALUES (801176,0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR_SPED_IndustrialClass','Classificação do Estabelecimento Industrial','Classificação do estabelecimento industrial ou equiparado a industrial (tabela 4.5.5 da EFD ICMS/IPI)','Vai no registro 0002 da EFD ICMS/IPI, exigido quando a atividade é industrial ou equiparada a industrial. Quando houver mais de uma modalidade, informe a mais relevante no estabelecimento.','Classificação do Estabelecimento Industrial','LBR','01a2a2f8-b89e-703f-b611-323bc5a1c079')
;

-- Dec 23, 2026, 9:55:47 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,Help,PrintName,EntityType,AD_Element_UU) VALUES (801177,0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:46','YYYY-MM-DD HH24:MI:SS'),100,'LBR_SPED_BenefitIndicator','Indicador do Benefício Oneroso','Indica se o ajuste compõe o cálculo da repercussão econômica dos benefícios onerosos de ICMS (LC 214/2025, arts. 384 a 405)','Vai no campo IND_BENEFICIO do registro E111 da EFD ICMS/IPI a partir de janeiro de 2027 (NT 2026.001). Vazio equivale a 0, não compõe o cálculo.','Indicador do Benefício Oneroso','LBR','01a2a2f8-d952-7069-93b4-6b63ad3c5552')
;

-- Dec 23, 2026, 9:55:47 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,Help,PrintName,EntityType,AD_Element_UU) VALUES (801178,0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:47','YYYY-MM-DD HH24:MI:SS'),100,'LBR_From_City_ID','Cidade (Origem)','Cidade de início da prestação do serviço de transporte','Vai no campo COD_MUN_ORIG do registro D100 da EFD ICMS/IPI, com o código do IBGE. Cidade de outro país sai como 9999999 (exterior).','Cidade (Origem)','LBR','01a2a2f8-db54-701b-8170-e9ffa79c4a8e')
;

-- Dec 23, 2026, 9:55:55 AM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800142,'LBR_SPED_IndustrialClass','Classificação de Contribuintes do IPI (tabela 4.5.5 da EFD ICMS/IPI)','L',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:53','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:53','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a2f8-f950-7f60-8533-54e6a3003275','N')
;

-- Dec 23, 2026, 9:55:57 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800624,'00 - Industrial - Transformação',800142,'00',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:55','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:55','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-021c-7fab-bb3c-35831650aac2')
;

-- Dec 23, 2026, 9:55:58 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800625,'01 - Industrial - Beneficiamento',800142,'01',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:57','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:57','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-042b-7a43-80b0-8a6d50798e85')
;

-- Dec 23, 2026, 9:55:58 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800626,'02 - Industrial - Montagem',800142,'02',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:58','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-061e-7147-9523-9e62b7e9ff00')
;

-- Dec 23, 2026, 9:55:59 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800627,'03 - Industrial - Acondicionamento ou Reacondicionamento',800142,'03',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:58','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-085c-71c0-883a-ec52dea19276')
;

-- Dec 23, 2026, 9:55:59 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800628,'04 - Industrial - Renovação ou Recondicionamento',800142,'04',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:59','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-0a3d-73d3-9382-4555db06878a')
;

-- Dec 23, 2026, 9:56:00 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800629,'05 - Equiparado a industrial - Por opção',800142,'05',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:55:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:55:59','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-0c5c-7aad-af24-6c85da5601c7')
;

-- Dec 23, 2026, 9:56:00 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800630,'06 - Equiparado a industrial - Importação Direta',800142,'06',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:00','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-0e84-75db-8308-65aa70ab1330')
;

-- Dec 23, 2026, 9:56:02 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800631,'07 - Equiparado a industrial - Por lei específica',800142,'07',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:00','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-148c-7314-9b95-fc35bb1a6cde')
;

-- Dec 23, 2026, 9:56:02 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800632,'08 - Equiparado a industrial - Não enquadrado nos códigos 05, 06 ou 07',800142,'08',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:02','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:02','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-1684-7406-8c21-c4ccd00d90b9')
;

-- Dec 23, 2026, 9:56:03 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800633,'09 - Outros',800142,'09',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:03','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-1877-79bc-b0f5-c24c68213563')
;

-- Dec 23, 2026, 9:56:03 AM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800143,'LBR_SPED_BenefitIndicator','Repercussão econômica dos benefícios onerosos de ICMS (campo IND_BENEFICIO da EFD ICMS/IPI, NT 2026.001)','L',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:03','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a2a2f9-1a73-7689-86d6-9a4482d24b76','N')
;

-- Dec 23, 2026, 9:56:04 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800634,'0 - Não compõe o cálculo',800143,'0',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:04','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:04','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-1c8f-759a-b02c-42b0f73af8aa')
;

-- Dec 23, 2026, 9:56:05 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800635,'1 - Compõe o cálculo - alínea a','Compõe o cálculo da repercussão econômica prevista na alínea "a" do inciso V do art. 385 da Lei Complementar nº 214/2025',800143,'1',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:04','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:04','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-1e87-7982-befa-d0ec34edac80')
;

-- Dec 23, 2026, 9:56:05 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800636,'2 - Compõe o cálculo - alínea b','Compõe o cálculo da repercussão econômica prevista na alínea "b" do inciso V do art. 385 da Lei Complementar nº 214/2025',800143,'2',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:05','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-206a-7a46-afdc-e379852dd837')
;

-- Dec 23, 2026, 9:56:05 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800637,'3 - Compõe o cálculo - alínea c','Compõe o cálculo da repercussão econômica prevista na alínea "c" do inciso V do art. 385 da Lei Complementar nº 214/2025',800143,'3',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:05','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-2260-7d2a-9991-65d61ee286c0')
;

-- Dec 23, 2026, 9:56:06 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800638,'9 - Compõe o cálculo - não prevista nas alíneas','Compõe o cálculo de repercussão econômica não prevista nas alíneas "a", "b" ou "c" do inciso V do art. 385 da Lei Complementar nº 214/2025',800143,'9',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:06','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a2a2f9-2432-71c1-a39e-dad641302e6c')
;

-- Dec 23, 2026, 9:56:08 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803195,0,'Classificação do Estabelecimento Industrial','Classificação do estabelecimento industrial ou equiparado a industrial (tabela 4.5.5 da EFD ICMS/IPI)','Vai no registro 0002 da EFD ICMS/IPI, exigido quando a atividade é industrial ou equiparada a industrial. Quando houver mais de uma modalidade, informe a mais relevante no estabelecimento.',800028,'LBR_SPED_IndustrialClass',2,'N','N','N','N','N',0,'N',17,800142,0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:06','YYYY-MM-DD HH24:MI:SS'),100,801176,'Y','N','LBR','N','N','N','Y','01a2a2f9-2afa-7966-a054-b0ccb965fa12','Y',0,'N','N','N','N','N',10)
;

-- Dec 23, 2026, 9:56:08 AM BRT
ALTER TABLE LBR_SPEDOptions ADD LBR_SPED_IndustrialClass VARCHAR2(2 CHAR) DEFAULT NULL 
;

-- Dec 23, 2026, 9:56:09 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803196,0,'Indicador do Benefício Oneroso','Indica se o ajuste compõe o cálculo da repercussão econômica dos benefícios onerosos de ICMS (LC 214/2025, arts. 384 a 405)','Vai no campo IND_BENEFICIO do registro E111 da EFD ICMS/IPI a partir de janeiro de 2027 (NT 2026.001). Vazio equivale a 0, não compõe o cálculo.',800027,'LBR_SPED_BenefitIndicator',1,'N','N','N','N','N',0,'N',17,800143,0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:08','YYYY-MM-DD HH24:MI:SS'),100,801177,'Y','N','LBR','N','N','N','Y','01a2a2f9-2f59-7448-a444-c6188da024a0','Y',0,'N','N','N','N','N',10)
;

-- Dec 23, 2026, 9:56:09 AM BRT
ALTER TABLE LBR_TaxAssessmentLine ADD LBR_SPED_BenefitIndicator CHAR(1) DEFAULT NULL 
;

-- Dec 23, 2026, 9:56:09 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803197,0,'Cidade (Origem)','Cidade de início da prestação do serviço de transporte','Vai no campo COD_MUN_ORIG do registro D100 da EFD ICMS/IPI, com o código do IBGE. Cidade de outro país sai como 9999999 (exterior).',800031,'LBR_From_City_ID',10,'N','N','N','N','N',0,'N',30,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '8ec2c866-a1d6-4139-94ff-98087a5331ab'),0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:09','YYYY-MM-DD HH24:MI:SS'),100,801178,'Y','N','LBR','N','N','N','Y','01a2a2f9-319b-73c8-bac6-0a2e64b0c5cf','Y',0,'N','N','N','N','N',10)
;

-- Dec 23, 2026, 9:56:10 AM BRT
UPDATE AD_Column SET FKConstraintName='LBRFromCity_LBRFiscalDoc', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:10','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803197
;

-- Dec 23, 2026, 9:56:10 AM BRT
ALTER TABLE LBR_FiscalDoc ADD LBR_From_City_ID NUMBER(10) DEFAULT NULL 
;

-- Dec 23, 2026, 9:56:10 AM BRT
ALTER TABLE LBR_FiscalDoc ADD CONSTRAINT LBRFromCity_LBRFiscalDoc FOREIGN KEY (LBR_From_City_ID) REFERENCES c_city(c_city_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 23, 2026, 9:56:11 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803198,0,'City (To)','Receiving City','The To City indicates the receiving city on a document',800031,'LBR_To_City_ID',10,'N','N','N','N','N',0,'N',30,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '8ec2c866-a1d6-4139-94ff-98087a5331ab'),0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:10','YYYY-MM-DD HH24:MI:SS'),100,800544,'Y','N','LBR','N','N','N','Y','01a2a2f9-3626-7fb3-80c4-79abd5d346a1','Y',0,'N','N','N','N','N',10)
;

-- Dec 23, 2026, 9:56:11 AM BRT
UPDATE AD_Column SET FKConstraintName='LBRToCity_LBRFiscalDoc', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:11','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803198
;

-- Dec 23, 2026, 9:56:11 AM BRT
ALTER TABLE LBR_FiscalDoc ADD LBR_To_City_ID NUMBER(10) DEFAULT NULL 
;

-- Dec 23, 2026, 9:56:11 AM BRT
ALTER TABLE LBR_FiscalDoc ADD CONSTRAINT LBRToCity_LBRFiscalDoc FOREIGN KEY (LBR_To_City_ID) REFERENCES c_city(c_city_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 23, 2026, 9:56:17 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,MandatoryLogic,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803209,'Classificação do Estabelecimento Industrial','Classificação do estabelecimento industrial ou equiparado a industrial (tabela 4.5.5 da EFD ICMS/IPI)','Vai no registro 0002 da EFD ICMS/IPI, exigido quando a atividade é industrial ou equiparada a industrial. Quando houver mais de uma modalidade, informe a mais relevante no estabelecimento.',800024,803195,'Y','@LBR_SPED_Activity@=0',2,35,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:16','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:16','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a2f9-4e28-78d3-9f86-19de9e3aa85e','Y',25,1,2,1,'N','@LBR_SPED_Activity@=0','N','N','N','N')
;

-- Dec 23, 2026, 9:56:17 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803210,'Indicador do Benefício Oneroso','Indica se o ajuste compõe o cálculo da repercussão econômica dos benefícios onerosos de ICMS (LC 214/2025, arts. 384 a 405)','Vai no campo IND_BENEFICIO do registro E111 da EFD ICMS/IPI a partir de janeiro de 2027 (NT 2026.001). Vazio equivale a 0, não compõe o cálculo.',800023,803196,'Y',1,90,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:17','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a2f9-50f4-7a13-9e8d-beab3a657e73','Y',65,1,2,1,'N','N','N','N','N')
;

-- Dec 23, 2026, 9:56:18 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803211,'Cidade (Origem)','Cidade de início da prestação do serviço de transporte','Vai no campo COD_MUN_ORIG do registro D100 da EFD ICMS/IPI, com o código do IBGE. Cidade de outro país sai como 9999999 (exterior).',800026,803197,'Y','@LBR_NFeModel@=57',10,162,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:17','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a2f9-52d2-793b-9d63-b389a20345eb','Y',122,1,2,1,'N','N','N','N','N')
;

-- Dec 23, 2026, 9:56:18 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803212,'City (To)','Receiving City','The To City indicates the receiving city on a document',800026,803198,'Y','@LBR_NFeModel@=57',10,164,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-23 09:56:18','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-23 09:56:18','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a2a2f9-54b3-7944-9cb6-959415054a7e','Y',124,4,2,1,'N','N','N','N','N')
;

-- Dec 23, 2026, 9:56:19 AM BRT
UPDATE AD_Field SET IsActive='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:19','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=800485
;

-- Dec 23, 2026, 9:56:19 AM BRT
UPDATE AD_Column SET IsActive='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:19','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=801004
;

-- Dec 23, 2026, 9:56:19 AM BRT
UPDATE AD_Element SET IsActive='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:19','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Element_ID=800266
;

-- Dec 23, 2026, 9:56:19 AM BRT
UPDATE AD_Process SET IsActive='N',Updated=TO_TIMESTAMP('2026-12-23 09:56:19','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Process_ID=800015
;

