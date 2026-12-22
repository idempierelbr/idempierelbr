-- Importacao de mercadorias via DUIMP
SELECT register_migration_script('202612221447_ImportacaoDUIMP.sql') FROM dual;

-- Dec 22, 2026, 2:47:28 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801158,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_DocType','Tipo de Declaração','Tipo da declaração de importação: DUIMP ou DI','Tipo de Declaração','LBR','01a29edd-8898-75ba-965a-0654778d0025')
;

-- Dec 22, 2026, 2:47:46 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801159,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:46','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DUIMPVersion','Versão da DUIMP','Versão vigente da DUIMP no Portal Único no momento da importação','Versão da DUIMP','LBR','01a29edd-d177-7d02-949f-65f037228020')
;

-- Dec 22, 2026, 2:47:47 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801160,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DUIMPStatus','Situação da DUIMP','Situação da DUIMP informada pelo Portal Único','Situação da DUIMP','LBR','01a29edd-d35f-7508-9cb1-66583f0169bb')
;

-- Dec 22, 2026, 2:47:47 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801161,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,'LBR_RFBUnitCode','Unidade da RFB','Código da unidade da Receita Federal responsável pelo despacho aduaneiro','Unidade da RFB','LBR','01a29edd-d54c-7caa-8668-26f70fabb9bf')
;

-- Dec 22, 2026, 2:47:48 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801162,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:47','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_AdditionNo','Número da Adição','Número da adição a que o item pertence na declaração de importação','Número da Adição','LBR','01a29edd-d73e-7769-8e47-8a8a5957d209')
;

-- Dec 22, 2026, 2:47:48 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801163,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:48','YYYY-MM-DD HH24:MI:SS'),100,'LBR_CatalogProductCode','Código no Catálogo de Produtos','Código do produto no Catálogo de Produtos do Portal Único','Código no Catálogo de Produtos','LBR','01a29edd-d932-729e-a725-f76e6a200665')
;

-- Dec 22, 2026, 2:47:49 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801164,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:48','YYYY-MM-DD HH24:MI:SS'),100,'LBR_CatalogProductVersion','Versão no Catálogo de Produtos','Versão do produto no Catálogo de Produtos do Portal Único','Versão no Catálogo de Produtos','LBR','01a29edd-db18-709c-aa17-1d5ca6988f2b')
;

-- Dec 22, 2026, 2:47:49 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801165,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:49','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:49','YYYY-MM-DD HH24:MI:SS'),100,'LBR_BoardingAmt','Valor no Local de Embarque','Valor da mercadoria no local de embarque (VMLE), em reais','Valor no Local de Embarque','LBR','01a29edd-dd08-7595-836c-6d63ff4deeed')
;

-- Dec 22, 2026, 2:47:50 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801166,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:49','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:49','YYYY-MM-DD HH24:MI:SS'),100,'LBR_CustomsValue','Valor Aduaneiro','Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação','Valor Aduaneiro','LBR','01a29edd-df08-703e-8f51-fc16857fe8bf')
;

-- Dec 22, 2026, 2:47:50 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801167,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:50','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:50','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_TaxType','Tributo da Importação','Tributo calculado na declaração de importação','Tributo da Importação','LBR','01a29edd-e102-7223-8381-2bb5f7a49a9f')
;

-- Dec 22, 2026, 2:47:51 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801168,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:50','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:50','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DueAmt','Valor Devido','Valor devido do tributo, em reais','Valor Devido','LBR','01a29edd-e2ec-7c66-bfe1-cd58e5f65ea7')
;

-- Dec 22, 2026, 2:47:51 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801169,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:51','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:51','YYYY-MM-DD HH24:MI:SS'),100,'LBR_PayableAmt','Valor a Recolher','Valor a recolher do tributo, em reais','Valor a Recolher','LBR','01a29edd-e4d5-72c2-bf63-196b1922b817')
;

-- Dec 22, 2026, 2:47:52 PM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800140,'LBR_DI_DocType','Tipo da declaração de importação','L',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:51','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:51','YYYY-MM-DD HH24:MI:SS'),100,'LBR','N','01a29edd-e6ee-74db-b4f7-588d4fc6c1fb','N')
;

-- Dec 22, 2026, 2:47:53 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800608,'DUIMP',800140,'DUIMP',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:52','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:52','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-e944-7d6c-9153-4e71e134dfb6')
;

-- Dec 22, 2026, 2:47:53 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800609,'DI',800140,'DI',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:53','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:53','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-eb7f-76e8-875e-d6dfe354fa0c')
;

-- Dec 22, 2026, 2:47:54 PM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800141,'LBR_DI_TaxType','Tributos da DUIMP, conforme o domínio da API do Portal Único','L',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:53','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:53','YYYY-MM-DD HH24:MI:SS'),100,'LBR','N','01a29edd-ed69-71e3-9f04-014c64bd5fbe','N')
;

-- Dec 22, 2026, 2:47:54 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800610,'Imposto de Importação (II)',800141,'II',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:54','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:54','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-ef4a-7237-9d7e-0db3f4ef7f20')
;

-- Dec 22, 2026, 2:47:55 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800611,'IPI',800141,'IPI',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:54','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:54','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-f15f-79f8-8982-8c9b2df7b9c2')
;

-- Dec 22, 2026, 2:47:55 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800612,'PIS-Importação',800141,'PIS',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:55','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:55','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-f350-7dfa-815c-f1a546bed438')
;

-- Dec 22, 2026, 2:47:56 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800613,'COFINS-Importação',800141,'COFINS',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:55','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:55','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-f517-7661-bc9a-f32aba5c7654')
;

-- Dec 22, 2026, 2:47:56 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800614,'CBS',800141,'CBS',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:56','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:56','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-f708-708b-ad41-c6c837155927')
;

-- Dec 22, 2026, 2:47:56 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800615,'IBS Estadual',800141,'IBS_ESTADUAL',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:56','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:56','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-f8af-75bf-9a39-d17d9fd65dd8')
;

-- Dec 22, 2026, 2:47:57 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800616,'IBS Municipal',800141,'IBS_MUNICIPAL',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-fa8d-7491-a934-1bbebcfd4e50')
;

-- Dec 22, 2026, 2:47:57 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800617,'CIDE',800141,'CIDE',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-fc4f-7799-8b15-aca3e4fd880d')
;

-- Dec 22, 2026, 2:47:58 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800618,'Antidumping',800141,'ANTIDUMPING',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:57','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-fe12-7d77-8bb0-82f7deac75ff')
;

-- Dec 22, 2026, 2:47:58 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800619,'Medidas Compensatórias',800141,'MEDIDAS_COMPENSATORIAS',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:58','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29edd-fff6-7e1c-bf24-cbddc3839051')
;

-- Dec 22, 2026, 2:47:59 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800620,'Salvaguarda',800141,'SALVAGUARDA',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:58','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29ede-01c7-7e93-b7d2-3dcec07b6ce7')
;

-- Dec 22, 2026, 2:47:59 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800621,'Courier',800000,'11',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:59','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29ede-0389-78bc-983f-79fb630ff6a1')
;

-- Dec 22, 2026, 2:48:00 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800622,'Em mãos',800000,'12',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:47:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:47:59','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29ede-0563-7c67-abc6-bb8979e1081b')
;

-- Dec 22, 2026, 2:48:00 PM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800623,'Por reboque',800000,'13',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:00','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a29ede-0761-7e99-bb91-a104c1eb82a7')
;

-- Dec 22, 2026, 2:48:01 PM BRT
UPDATE AD_Column SET FieldLength=15,Updated=TO_TIMESTAMP('2026-12-22 14:48:01','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=800010
;

-- Dec 22, 2026, 2:48:01 PM BRT
INSERT INTO t_alter_column values('lbr_di','LBR_DI_No','VARCHAR(15)',null,null)
;

-- Dec 22, 2026, 2:48:26 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803128,0,'Tipo de Declaração','Tipo da declaração de importação: DUIMP ou DI',800000,'LBR_DI_DocType',5,'N','N','N','N','N',0,'N',17,800140,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:25','YYYY-MM-DD HH24:MI:SS'),100,801158,'Y','N','LBR','N','N','N','Y','01a29ede-6bc7-76e9-8795-cebd35535a5d','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:26 PM BRT
ALTER TABLE LBR_DI ADD COLUMN LBR_DI_DocType VARCHAR(5) DEFAULT NULL 
;

-- Dec 22, 2026, 2:48:27 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803129,0,'Versão da DUIMP','Versão vigente da DUIMP no Portal Único no momento da importação',800000,'LBR_DUIMPVersion',4,'N','N','N','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:26','YYYY-MM-DD HH24:MI:SS'),100,801159,'Y','N','LBR','N','N','N','Y','01a29ede-6eba-71d4-9896-23130053f312','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:27 PM BRT
ALTER TABLE LBR_DI ADD COLUMN LBR_DUIMPVersion VARCHAR(4) DEFAULT NULL 
;

-- Dec 22, 2026, 2:48:28 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803130,0,'Situação da DUIMP','Situação da DUIMP informada pelo Portal Único',800000,'LBR_DUIMPStatus',60,'N','N','N','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:27','YYYY-MM-DD HH24:MI:SS'),100,801160,'Y','N','LBR','N','N','N','Y','01a29ede-7265-79d7-b575-fefbdf45eb8e','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:28 PM BRT
ALTER TABLE LBR_DI ADD COLUMN LBR_DUIMPStatus VARCHAR(60) DEFAULT NULL 
;

-- Dec 22, 2026, 2:48:29 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803131,0,'Unidade da RFB','Código da unidade da Receita Federal responsável pelo despacho aduaneiro',800000,'LBR_RFBUnitCode',7,'N','N','N','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:28','YYYY-MM-DD HH24:MI:SS'),100,801161,'Y','N','LBR','N','N','N','Y','01a29ede-75d0-785a-bcc6-119f5906120c','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:29 PM BRT
ALTER TABLE LBR_DI ADD COLUMN LBR_RFBUnitCode VARCHAR(7) DEFAULT NULL 
;

-- Dec 22, 2026, 2:48:30 PM BRT
INSERT INTO AD_Table (AD_Table_ID,Name,Description,TableName,AccessLevel,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSecurityEnabled,IsDeleteable,IsHighVolume,IsView,EntityType,IsChangeLog,ReplicationType,AD_Table_UU,Processing) VALUES (800136,'Item da Declaração de Importação','Item da DUIMP ou da DI','LBR_DI_Line','1',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:29','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','N','LBR','Y','L','01a29ede-79d8-7997-ad35-fe9b7ac51e20','N')
;

-- Dec 22, 2026, 2:48:30 PM BRT
INSERT INTO AD_Sequence (Name,CurrentNext,IsAudited,StartNewYear,Description,IsActive,IsTableID,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,AD_Sequence_ID,IsAutoSequence,StartNo,IncrementNo,CurrentNextSys,AD_Sequence_UU) VALUES ('LBR_DI_Line',1000000,'N','N','Table LBR_DI_Line','Y','Y',0,0,TO_TIMESTAMP('2026-12-22 14:48:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:30','YYYY-MM-DD HH24:MI:SS'),100,800791,'Y',1000000,1,200000,'01a29ede-7b96-7166-b3cf-83d8ae6e5c8a')
;

-- Dec 22, 2026, 2:48:31 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,ReadOnlyLogic,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803132,0.0,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800136,'AD_Client_ID','@#AD_Client_ID@',10,'N','N','Y','N','N','N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:30','YYYY-MM-DD HH24:MI:SS'),100,102,'N','N','1=1','LBR','N','01a29ede-7da6-790f-8718-3a9f388cf90f','N')
;

-- Dec 22, 2026, 2:48:31 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803133,0.0,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800136,'AD_Org_ID','@AD_Org_ID@',10,'N','N','Y','N','N','N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:31','YYYY-MM-DD HH24:MI:SS'),100,113,'N','N','LBR','N','01a29ede-7f88-759e-8c86-d55e557886d7','N')
;

-- Dec 22, 2026, 2:48:32 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803134,0.0,'Created','Date this record was created','The Created field indicates the date that this record was created.',800136,'Created',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:31','YYYY-MM-DD HH24:MI:SS'),100,245,'N','N','LBR','N','01a29ede-81e0-7f6e-a3b8-2cdf8acb309a','N')
;

-- Dec 22, 2026, 2:48:32 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803135,0.0,'Created By','User who created this records','The Created By field indicates the user who created this record.',800136,'CreatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:32','YYYY-MM-DD HH24:MI:SS'),100,246,'N','N','LBR','N','01a29ede-8380-78fe-916d-e83dbaa8e6ef','N')
;

-- Dec 22, 2026, 2:48:33 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803136,0.0,'Updated','Date this record was updated','The Updated field indicates the date that this record was updated.',800136,'Updated',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:32','YYYY-MM-DD HH24:MI:SS'),100,607,'N','N','LBR','N','01a29ede-85e6-756f-ad9e-b30eae395921','N')
;

-- Dec 22, 2026, 2:48:33 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803137,0.0,'Updated By','User who updated this records','The Updated By field indicates the user who updated this record.',800136,'UpdatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:33','YYYY-MM-DD HH24:MI:SS'),100,608,'N','N','LBR','N','01a29ede-87c9-7102-9884-523372ac319d','N')
;

-- Dec 22, 2026, 2:48:34 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803138,0.0,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800136,'IsActive','Y',1,'N','N','Y','N','N','N',20,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:33','YYYY-MM-DD HH24:MI:SS'),100,348,'Y','N','LBR','N','01a29ede-89da-7b32-a7a5-fcd80bde6bea','N')
;

-- Dec 22, 2026, 2:48:34 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801170,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:34','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_Line_ID','Item da Declaração de Importação','Item da DUIMP ou da DI','Item da Declaração de Importação','LBR','01a29ede-8b90-717e-acf6-12b166a3182d')
;

-- Dec 22, 2026, 2:48:35 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803139,0.0,'Item da Declaração de Importação','Item da DUIMP ou da DI',800136,'LBR_DI_Line_ID',22,'Y','N','Y','N','N','N',13,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:34','YYYY-MM-DD HH24:MI:SS'),100,801170,'N','N','LBR','N','01a29ede-8d7a-7484-a0ec-640562d541ad','N')
;

-- Dec 22, 2026, 2:48:35 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801171,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:35','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_Line_UU','LBR_DI_Line_UU','LBR_DI_Line_UU','LBR','01a29ede-8f2d-70aa-bda8-841dd1a0c4a1')
;

-- Dec 22, 2026, 2:48:36 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803140,0.0,'LBR_DI_Line_UU',800136,'LBR_DI_Line_UU',36,'N','N','N','N','N','N',200231,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:35','YYYY-MM-DD HH24:MI:SS'),100,801171,'Y','N','LBR','N','01a29ede-9164-7f17-a67e-603eba1f440c','N')
;

-- Dec 22, 2026, 2:48:36 PM BRT
INSERT INTO AD_TableIndex (AD_Client_ID,AD_Org_ID,AD_TableIndex_ID,AD_TableIndex_UU,Created,CreatedBy,EntityType,IsActive,Name,Updated,UpdatedBy,AD_Table_ID,IsCreateConstraint,IsUnique,Processing,IsKey) VALUES (0,0,800235,'01a29ede-9327-7603-9dc4-b16e709e8c7c',TO_TIMESTAMP('2026-12-22 14:48:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','LBR_DI_Line_UU_idx',TO_TIMESTAMP('2026-12-22 14:48:36','YYYY-MM-DD HH24:MI:SS'),100,800136,'Y','Y','N','N')
;

-- Dec 22, 2026, 2:48:37 PM BRT
INSERT INTO AD_IndexColumn (AD_Client_ID,AD_Org_ID,AD_IndexColumn_ID,AD_IndexColumn_UU,Created,CreatedBy,EntityType,IsActive,Updated,UpdatedBy,AD_Column_ID,AD_TableIndex_ID,SeqNo) VALUES (0,0,800297,'01a29ede-95cb-762d-a0b4-b5deb1bf1911',TO_TIMESTAMP('2026-12-22 14:48:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y',TO_TIMESTAMP('2026-12-22 14:48:36','YYYY-MM-DD HH24:MI:SS'),100,803140,800235,10)
;

-- Dec 22, 2026, 2:48:38 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803141,0,'Import Declaration (DI)','Identifies an Import Declaration (DI)','The DI is a document used in a product/service import.',800136,'LBR_DI_ID',10,'N','Y','Y','N','Y',1,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:37','YYYY-MM-DD HH24:MI:SS'),100,800000,'N','N','LBR','N','N','N','Y','01a29ede-98fa-7405-ab5e-17e4fc1da9cc','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:38 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803142,0,'Line No','Unique line for this document','Indicates the unique line for a document.  It will also control the display order of the lines within a document.',800136,'Line','@SQL=SELECT COALESCE(MAX(Line),0)+1 AS DefaultValue FROM LBR_DI_Line WHERE LBR_DI_ID=@LBR_DI_ID@',10,'N','N','Y','N','Y',2,'N',11,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:38','YYYY-MM-DD HH24:MI:SS'),100,439,'Y','N','LBR','N','N','N','Y','01a29ede-9b65-7939-8ad0-4028cf004588','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:39 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803143,0,'Número da Adição','Número da adição a que o item pertence na declaração de importação',800136,'LBR_DI_AdditionNo',10,'N','N','N','N','N',0,'N',11,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:38','YYYY-MM-DD HH24:MI:SS'),100,801162,'Y','N','LBR','N','N','N','Y','01a29ede-9e3d-7b44-98ad-9393484d6a04','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:39 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,AD_Val_Rule_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803144,0,'Product','Product, Service, Item','Identifies an item which is either purchased or sold in this organization.',800136,231,'M_Product_ID',10,'N','N','N','N','N',0,'N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:39','YYYY-MM-DD HH24:MI:SS'),100,454,'Y','N','LBR','N','N','N','Y','01a29ede-a09c-7c91-8897-fdb6ddf7fd12','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:40 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803145,0,'Description','Optional short description of the record','A description is limited to 255 characters.',800136,'Description',4000,'N','N','N','N','N',0,'N',14,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:40','YYYY-MM-DD HH24:MI:SS'),100,275,'Y','N','LBR','N','N','N','Y','01a29ede-a2e9-71fe-8ce9-fcf89ead8196','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:41 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803146,0,'Código no Catálogo de Produtos','Código do produto no Catálogo de Produtos do Portal Único',800136,'LBR_CatalogProductCode',10,'N','N','N','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:40','YYYY-MM-DD HH24:MI:SS'),100,801163,'Y','N','LBR','N','N','N','Y','01a29ede-a552-7a8d-a9d9-a71e19aae35a','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:41 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803147,0,'Versão no Catálogo de Produtos','Versão do produto no Catálogo de Produtos do Portal Único',800136,'LBR_CatalogProductVersion',7,'N','N','N','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:41','YYYY-MM-DD HH24:MI:SS'),100,801164,'Y','N','LBR','N','N','N','Y','01a29ede-a7ac-7c2d-b849-f26ba48707f5','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:42 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803148,0,'NCM','NCM stands for Nomenclatura Comum do MERCOSUL',800136,'LBR_NCM_ID',10,'N','N','N','N','N',0,'N',30,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '3d20574f-c33e-4369-bb7c-a2806bd53f6f'),0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:41','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '17b475c9-2cc0-46b1-ba1d-303850be26a4'),'Y','N','LBR','N','N','N','Y','01a29ede-aa3f-7cce-8cb1-815e252a370f','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:43 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803149,0,'Business Partner (Exporter)','Identifies a Business Partner','A Business Partner is anyone with whom you transact.  This can include Vendor, Customer, Employee or Salesperson',800136,'LBR_BP_Exporter_ID',10,'N','N','N','N','N',0,'N',30,138,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:42','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:42','YYYY-MM-DD HH24:MI:SS'),100,800010,'Y','N','LBR','N','N','N','Y','01a29ede-aca0-7c14-b27e-34bd24e1263b','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:43 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803150,0,'Business Partner (Manufacturer)','Identifies a Business Partner','A Business Partner is anyone with whom you transact.  This can include Vendor, Customer, Employee or Salesperson',800136,'LBR_BP_Manufacturer_ID',10,'N','N','N','N','N',0,'N',30,138,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:43','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:43','YYYY-MM-DD HH24:MI:SS'),100,800011,'Y','N','LBR','N','N','N','Y','01a29ede-aee3-7555-bb7a-5575ca57cb54','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:44 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803151,0,'UOM','Unit of Measure','The UOM defines a unique non monetary Unit of Measure',800136,'C_UOM_ID',10,'N','N','N','N','N',0,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:43','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:43','YYYY-MM-DD HH24:MI:SS'),100,215,'Y','N','LBR','N','N','N','Y','01a29ede-b165-7c95-8940-81d453e9d5fc','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:44 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803152,0,'Quantity','Quantity','The Quantity indicates the number of a specific product or item for this document.',800136,'Qty',22,'N','N','N','N','N',0,'N',29,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:44','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:44','YYYY-MM-DD HH24:MI:SS'),100,526,'Y','N','LBR','N','N','N','Y','01a29ede-b3b7-73f9-90e6-1eb1a0cca178','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:45 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803153,0,'Net Weight','Net Weight of a product','The Net Weight indicates the net weight  of the product in the Weight UOM of the Client',800136,'LBR_NetWeight',22,'N','N','N','N','N',0,'N',29,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:45','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:45','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '947c10d6-8c73-42f7-bb41-fc428f01e81c'),'Y','N','LBR','N','N','N','Y','01a29ede-b642-7966-8c25-1c189a3ba16c','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:46 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803154,0,'Currency','The Currency for this record','Indicates the Currency to be used when processing or reporting on this record',800136,'C_Currency_ID',10,'N','N','N','N','N',0,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:45','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:45','YYYY-MM-DD HH24:MI:SS'),100,193,'Y','N','LBR','N','N','N','Y','01a29ede-b875-7950-9677-a037da7a5bcf','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:46 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803155,0,'Unit Price','Actual Price ','The Actual or Unit Price indicates the Price for a product in source currency.',800136,'PriceActual',22,'N','N','N','N','N',0,'N',37,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:46','YYYY-MM-DD HH24:MI:SS'),100,519,'Y','N','LBR','N','N','N','Y','01a29ede-baf9-7838-9745-f00b0bac529a','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:47 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803156,0,'Valor no Local de Embarque','Valor da mercadoria no local de embarque (VMLE), em reais',800136,'LBR_BoardingAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:46','YYYY-MM-DD HH24:MI:SS'),100,801165,'Y','N','LBR','N','N','N','Y','01a29ede-bd63-78b2-a17e-b37d6fc72243','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:47 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803157,0,'Freight Amount','Freight Amount ','The Freight Amount indicates the amount charged for Freight in the document currency.',800136,'FreightAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:47','YYYY-MM-DD HH24:MI:SS'),100,306,'Y','N','LBR','N','N','N','Y','01a29ede-bfc9-7f41-a7c5-905c59aad2b6','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:48 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803158,0,'Insured Amount',800136,'InsuredAmount',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:48','YYYY-MM-DD HH24:MI:SS'),100,200277,'Y','N','LBR','N','N','N','Y','01a29ede-c299-71c5-b83f-caff290cbd78','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:49 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803159,0,'Valor Aduaneiro','Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação',800136,'LBR_CustomsValue',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:48','YYYY-MM-DD HH24:MI:SS'),100,801166,'Y','N','LBR','N','N','N','Y','01a29ede-c500-758f-9349-942252961574','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:49 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803160,0,'Siscomex Amount',800136,'LBR_SiscomexAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:49','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:49','YYYY-MM-DD HH24:MI:SS'),100,800103,'Y','N','LBR','N','N','N','Y','01a29ede-c739-72f1-89c3-7150d71d66c8','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:50 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803161,0,'AFRMM Amount',800136,'LBR_AfrmmAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:48:49','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:48:49','YYYY-MM-DD HH24:MI:SS'),100,800018,'Y','N','LBR','N','N','N','Y','01a29ede-c9db-7993-a177-63ad6f257b6c','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:48:50 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADClient_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:50','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803132
;

-- Dec 22, 2026, 2:48:50 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADOrg_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:50','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803133
;

-- Dec 22, 2026, 2:48:50 PM BRT
UPDATE AD_Column SET FKConstraintName='CCurrency_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:50','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803154
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='CreatedBy_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803135
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET FKConstraintName='CUOM_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803151
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRBPExporter_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803149
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRBPManufacturer_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803150
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET IsUpdateable='N', FKConstraintName='LBRDI_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803141
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRNCM_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803148
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET FKConstraintName='MProduct_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803144
;

-- Dec 22, 2026, 2:48:51 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='UpdatedBy_LBRDILine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:48:51','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803137
;

-- Dec 22, 2026, 2:48:51 PM BRT
CREATE TABLE LBR_DI_Line (AD_Client_ID NUMERIC(10) NOT NULL, AD_Org_ID NUMERIC(10) NOT NULL, C_Currency_ID NUMERIC(10) DEFAULT NULL , Created TIMESTAMP NOT NULL, CreatedBy NUMERIC(10) NOT NULL, C_UOM_ID NUMERIC(10) DEFAULT NULL , Description TEXT DEFAULT NULL , FreightAmt NUMERIC DEFAULT NULL , InsuredAmount NUMERIC DEFAULT NULL , IsActive CHAR(1) DEFAULT 'Y' CHECK (IsActive IN ('Y','N')) NOT NULL, LBR_AfrmmAmt NUMERIC DEFAULT NULL , LBR_BoardingAmt NUMERIC DEFAULT NULL , LBR_BP_Exporter_ID NUMERIC(10) DEFAULT NULL , LBR_BP_Manufacturer_ID NUMERIC(10) DEFAULT NULL , LBR_CatalogProductCode VARCHAR(10) DEFAULT NULL , LBR_CatalogProductVersion VARCHAR(7) DEFAULT NULL , LBR_CustomsValue NUMERIC DEFAULT NULL , LBR_DI_AdditionNo NUMERIC(10) DEFAULT NULL , LBR_DI_ID NUMERIC(10) NOT NULL, LBR_DI_Line_ID NUMERIC(10) NOT NULL, LBR_DI_Line_UU UUID DEFAULT NULL , LBR_NCM_ID NUMERIC(10) DEFAULT NULL , LBR_NetWeight NUMERIC DEFAULT NULL , LBR_SiscomexAmt NUMERIC DEFAULT NULL , Line NUMERIC(10) NOT NULL, M_Product_ID NUMERIC(10) DEFAULT NULL , PriceActual NUMERIC DEFAULT NULL , Qty NUMERIC DEFAULT NULL , Updated TIMESTAMP NOT NULL, UpdatedBy NUMERIC(10) NOT NULL, CONSTRAINT LBR_DI_Line_Key PRIMARY KEY (LBR_DI_Line_ID), CONSTRAINT LBR_DI_Line_UU_idx UNIQUE (LBR_DI_Line_UU))
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT ADClient_LBRDILine FOREIGN KEY (AD_Client_ID) REFERENCES ad_client(ad_client_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT ADOrg_LBRDILine FOREIGN KEY (AD_Org_ID) REFERENCES ad_org(ad_org_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT CCurrency_LBRDILine FOREIGN KEY (C_Currency_ID) REFERENCES c_currency(c_currency_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT CreatedBy_LBRDILine FOREIGN KEY (CreatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT CUOM_LBRDILine FOREIGN KEY (C_UOM_ID) REFERENCES c_uom(c_uom_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT LBRBPExporter_LBRDILine FOREIGN KEY (LBR_BP_Exporter_ID) REFERENCES c_bpartner(c_bpartner_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT LBRBPManufacturer_LBRDILine FOREIGN KEY (LBR_BP_Manufacturer_ID) REFERENCES c_bpartner(c_bpartner_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT LBRDI_LBRDILine FOREIGN KEY (LBR_DI_ID) REFERENCES lbr_di(lbr_di_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT LBRNCM_LBRDILine FOREIGN KEY (LBR_NCM_ID) REFERENCES lbr_ncm(lbr_ncm_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT MProduct_LBRDILine FOREIGN KEY (M_Product_ID) REFERENCES m_product(m_product_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:48:51 PM BRT
ALTER TABLE LBR_DI_Line ADD CONSTRAINT UpdatedBy_LBRDILine FOREIGN KEY (UpdatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:08 PM BRT
INSERT INTO AD_Table (AD_Table_ID,Name,Description,TableName,AccessLevel,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSecurityEnabled,IsDeleteable,IsHighVolume,IsView,EntityType,IsChangeLog,ReplicationType,AD_Table_UU,Processing) VALUES (800137,'Tributo do Item da Declaração de Importação','Tributo calculado na declaração para o item','LBR_DI_LineTax','1',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','N','LBR','Y','L','01a29edf-102f-7131-9415-b7e80d4c246b','N')
;

-- Dec 22, 2026, 2:49:08 PM BRT
INSERT INTO AD_Sequence (Name,CurrentNext,IsAudited,StartNewYear,Description,IsActive,IsTableID,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,AD_Sequence_ID,IsAutoSequence,StartNo,IncrementNo,CurrentNextSys,AD_Sequence_UU) VALUES ('LBR_DI_LineTax',1000000,'N','N','Table LBR_DI_LineTax','Y','Y',0,0,TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,800792,'Y',1000000,1,200000,'01a29edf-11d2-7100-afce-95a4529d5224')
;

-- Dec 22, 2026, 2:49:09 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,ReadOnlyLogic,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803162,0.0,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800137,'AD_Client_ID','@#AD_Client_ID@',10,'N','N','Y','N','N','N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:08','YYYY-MM-DD HH24:MI:SS'),100,102,'N','N','1=1','LBR','N','01a29edf-1381-706f-9a7f-44631810e80f','N')
;

-- Dec 22, 2026, 2:49:09 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803163,0.0,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800137,'AD_Org_ID','@AD_Org_ID@',10,'N','N','Y','N','N','N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:09','YYYY-MM-DD HH24:MI:SS'),100,113,'N','N','LBR','N','01a29edf-1582-7e87-9e70-609e6615a71e','N')
;

-- Dec 22, 2026, 2:49:10 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803164,0.0,'Created','Date this record was created','The Created field indicates the date that this record was created.',800137,'Created',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:09','YYYY-MM-DD HH24:MI:SS'),100,245,'N','N','LBR','N','01a29edf-1767-7e7f-9d74-b9698d0ab0c6','N')
;

-- Dec 22, 2026, 2:49:10 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803165,0.0,'Created By','User who created this records','The Created By field indicates the user who created this record.',800137,'CreatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:10','YYYY-MM-DD HH24:MI:SS'),100,246,'N','N','LBR','N','01a29edf-1914-71f9-aaee-ac4ebd22dbb7','N')
;

-- Dec 22, 2026, 2:49:11 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803166,0.0,'Updated','Date this record was updated','The Updated field indicates the date that this record was updated.',800137,'Updated',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:10','YYYY-MM-DD HH24:MI:SS'),100,607,'N','N','LBR','N','01a29edf-1ab8-72f0-acd6-37ca19a74170','N')
;

-- Dec 22, 2026, 2:49:11 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803167,0.0,'Updated By','User who updated this records','The Updated By field indicates the user who updated this record.',800137,'UpdatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:11','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:11','YYYY-MM-DD HH24:MI:SS'),100,608,'N','N','LBR','N','01a29edf-1c5b-7f32-b93d-fea589689672','N')
;

-- Dec 22, 2026, 2:49:12 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803168,0.0,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800137,'IsActive','Y',1,'N','N','Y','N','N','N',20,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:11','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:11','YYYY-MM-DD HH24:MI:SS'),100,348,'Y','N','LBR','N','01a29edf-1e12-7b97-9ca1-94c31af1f0e4','N')
;

-- Dec 22, 2026, 2:49:12 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801172,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_LineTax_ID','Tributo do Item da Declaração de Importação','Tributo calculado na declaração para o item','Tributo do Item da Declaração de Importação','LBR','01a29edf-1fc1-7915-a27a-4997868ec7b2')
;

-- Dec 22, 2026, 2:49:12 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803169,0.0,'Tributo do Item da Declaração de Importação','Tributo calculado na declaração para o item',800137,'LBR_DI_LineTax_ID',22,'Y','N','Y','N','N','N',13,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,801172,'N','N','LBR','N','01a29edf-2178-7dbd-8ca8-77bc75dd3f72','N')
;

-- Dec 22, 2026, 2:49:13 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801173,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:12','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_LineTax_UU','LBR_DI_LineTax_UU','LBR_DI_LineTax_UU','LBR','01a29edf-234c-7c38-af28-e0b19d189a5d')
;

-- Dec 22, 2026, 2:49:13 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803170,0.0,'LBR_DI_LineTax_UU',800137,'LBR_DI_LineTax_UU',36,'N','N','N','N','N','N',200231,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:13','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:13','YYYY-MM-DD HH24:MI:SS'),100,801173,'Y','N','LBR','N','01a29edf-24de-73b0-a1d6-c314bda18cca','N')
;

-- Dec 22, 2026, 2:49:14 PM BRT
INSERT INTO AD_TableIndex (AD_Client_ID,AD_Org_ID,AD_TableIndex_ID,AD_TableIndex_UU,Created,CreatedBy,EntityType,IsActive,Name,Updated,UpdatedBy,AD_Table_ID,IsCreateConstraint,IsUnique,Processing,IsKey) VALUES (0,0,800236,'01a29edf-268a-740d-b18f-3ddad39ddead',TO_TIMESTAMP('2026-12-22 14:49:13','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','LBR_DI_LineTax_UU_idx',TO_TIMESTAMP('2026-12-22 14:49:13','YYYY-MM-DD HH24:MI:SS'),100,800137,'Y','Y','N','N')
;

-- Dec 22, 2026, 2:49:14 PM BRT
INSERT INTO AD_IndexColumn (AD_Client_ID,AD_Org_ID,AD_IndexColumn_ID,AD_IndexColumn_UU,Created,CreatedBy,EntityType,IsActive,Updated,UpdatedBy,AD_Column_ID,AD_TableIndex_ID,SeqNo) VALUES (0,0,800298,'01a29edf-2814-7efb-9d71-afc8089dee94',TO_TIMESTAMP('2026-12-22 14:49:14','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y',TO_TIMESTAMP('2026-12-22 14:49:14','YYYY-MM-DD HH24:MI:SS'),100,803170,800236,10)
;

-- Dec 22, 2026, 2:49:15 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803171,0,'Item da Declaração de Importação','Item da DUIMP ou da DI',800137,'LBR_DI_Line_ID',10,'N','Y','Y','N','N',0,'N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:14','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:14','YYYY-MM-DD HH24:MI:SS'),100,801170,'N','N','LBR','N','N','N','Y','01a29edf-2b1a-715e-9718-435413122146','Y',0,'N','N','C','N','N',10)
;

-- Dec 22, 2026, 2:49:16 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803172,0,'Tributo da Importação','Tributo calculado na declaração de importação',800137,'LBR_DI_TaxType',30,'N','N','Y','N','Y',1,'N',17,800141,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:15','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:15','YYYY-MM-DD HH24:MI:SS'),100,801167,'Y','N','LBR','N','N','N','Y','01a29edf-3027-713f-a85f-f3109d39f587','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:17 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803173,0,'Tax Base Amount','Defines the Tax Base Amount',800137,'LBR_TaxBaseAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:16','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:16','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '09b2d97b-f6ac-4335-be17-c4539fcbad05'),'Y','N','LBR','N','N','N','Y','01a29edf-3289-7fe5-b234-56550adaf185','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:17 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803174,0,'Tax Rate','Indicates the Tax Rate',800137,'LBR_TaxRate',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:17','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = 'ab447a14-62a0-4946-8f68-5b8a73308ca5'),'Y','N','LBR','N','N','N','Y','01a29edf-34e4-7a92-8a65-b1ec982e9c3f','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:18 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803175,0,'Valor Devido','Valor devido do tributo, em reais',800137,'LBR_DueAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:18','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:18','YYYY-MM-DD HH24:MI:SS'),100,801168,'Y','N','LBR','N','N','N','Y','01a29edf-3772-74c0-85c3-7dce012f1e68','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:19 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803176,0,'Suspenso',800137,'LBR_SuspendedAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:18','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:18','YYYY-MM-DD HH24:MI:SS'),100,801008,'Y','N','LBR','N','N','N','Y','01a29edf-39aa-78aa-820b-397540e984c1','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:19 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803177,0,'Valor a Recolher','Valor a recolher do tributo, em reais',800137,'LBR_PayableAmt',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:19','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:19','YYYY-MM-DD HH24:MI:SS'),100,801169,'Y','N','LBR','N','N','N','Y','01a29edf-3c5e-73f4-aa48-cf0ecca5ffba','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:20 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803178,0,'CST IBS / CBS',800137,'LBR_CST_IBSCBS_ID',10,'N','N','N','N','N',0,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:20','YYYY-MM-DD HH24:MI:SS'),100,800486,'Y','N','LBR','N','N','N','Y','01a29edf-3efe-7a61-924f-489d1dba01cf','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:21 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,AD_Val_Rule_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803179,0,'ClassTrib IBS / CBS',800137,800015,'LBR_ClassTrib_IBSCBS_ID',10,'N','N','N','N','N',0,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:20','YYYY-MM-DD HH24:MI:SS'),100,800503,'Y','N','LBR','N','N','N','Y','01a29edf-4168-7918-87f0-12bbf107e1a4','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADClient_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803162
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADOrg_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803163
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='CreatedBy_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803165
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRClassTribIBSCBS_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803179
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRCSTIBSCBS_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803178
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET IsUpdateable='N', FKConstraintName='LBRDILine_LBRDILineTax', FKConstraintType='C',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803171
;

-- Dec 22, 2026, 2:49:21 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='UpdatedBy_LBRDILineTax', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803167
;

-- Dec 22, 2026, 2:49:21 PM BRT
CREATE TABLE LBR_DI_LineTax (AD_Client_ID NUMERIC(10) NOT NULL, AD_Org_ID NUMERIC(10) NOT NULL, Created TIMESTAMP NOT NULL, CreatedBy NUMERIC(10) NOT NULL, IsActive CHAR(1) DEFAULT 'Y' CHECK (IsActive IN ('Y','N')) NOT NULL, LBR_ClassTrib_IBSCBS_ID NUMERIC(10) DEFAULT NULL , LBR_CST_IBSCBS_ID NUMERIC(10) DEFAULT NULL , LBR_DI_Line_ID NUMERIC(10) NOT NULL, LBR_DI_LineTax_ID NUMERIC(10) NOT NULL, LBR_DI_LineTax_UU UUID DEFAULT NULL , LBR_DI_TaxType VARCHAR(30) NOT NULL, LBR_DueAmt NUMERIC DEFAULT NULL , LBR_PayableAmt NUMERIC DEFAULT NULL , LBR_SuspendedAmt NUMERIC DEFAULT NULL , LBR_TaxBaseAmt NUMERIC DEFAULT NULL , LBR_TaxRate NUMERIC DEFAULT NULL , Updated TIMESTAMP NOT NULL, UpdatedBy NUMERIC(10) NOT NULL, CONSTRAINT LBR_DI_LineTax_Key PRIMARY KEY (LBR_DI_LineTax_ID), CONSTRAINT LBR_DI_LineTax_UU_idx UNIQUE (LBR_DI_LineTax_UU))
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT ADClient_LBRDILineTax FOREIGN KEY (AD_Client_ID) REFERENCES ad_client(ad_client_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT ADOrg_LBRDILineTax FOREIGN KEY (AD_Org_ID) REFERENCES ad_org(ad_org_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT CreatedBy_LBRDILineTax FOREIGN KEY (CreatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT LBRClassTribIBSCBS_LBRDILineTax FOREIGN KEY (LBR_ClassTrib_IBSCBS_ID) REFERENCES lbr_classtrib_ibscbs(lbr_classtrib_ibscbs_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT LBRCSTIBSCBS_LBRDILineTax FOREIGN KEY (LBR_CST_IBSCBS_ID) REFERENCES lbr_cst_ibscbs(lbr_cst_ibscbs_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT LBRDILine_LBRDILineTax FOREIGN KEY (LBR_DI_Line_ID) REFERENCES lbr_di_line(lbr_di_line_id) ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:21 PM BRT
ALTER TABLE LBR_DI_LineTax ADD CONSTRAINT UpdatedBy_LBRDILineTax FOREIGN KEY (UpdatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:22 PM BRT
INSERT INTO AD_Table (AD_Table_ID,Name,Description,TableName,AccessLevel,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSecurityEnabled,IsDeleteable,IsHighVolume,IsView,EntityType,IsChangeLog,ReplicationType,AD_Table_UU,Processing) VALUES (800138,'Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização','LBR_PUCOMEXConfig','3',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:21','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','N','LBR','Y','L','01a29edf-456b-7c4c-90fe-0ae12bac9ec9','N')
;

-- Dec 22, 2026, 2:49:22 PM BRT
INSERT INTO AD_Sequence (Name,CurrentNext,IsAudited,StartNewYear,Description,IsActive,IsTableID,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,AD_Sequence_ID,IsAutoSequence,StartNo,IncrementNo,CurrentNextSys,AD_Sequence_UU) VALUES ('LBR_PUCOMEXConfig',1000000,'N','N','Table LBR_PUCOMEXConfig','Y','Y',0,0,TO_TIMESTAMP('2026-12-22 14:49:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:22','YYYY-MM-DD HH24:MI:SS'),100,800793,'Y',1000000,1,200000,'01a29edf-4705-7c96-9c33-cbe923973c44')
;

-- Dec 22, 2026, 2:49:23 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,ReadOnlyLogic,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803180,0.0,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800138,'AD_Client_ID','@#AD_Client_ID@',10,'N','N','Y','N','N','N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:22','YYYY-MM-DD HH24:MI:SS'),100,102,'N','N','1=1','LBR','N','01a29edf-48c3-7ff4-9387-669488f680bc','N')
;

-- Dec 22, 2026, 2:49:23 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803181,0.0,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800138,'AD_Org_ID','@AD_Org_ID@',10,'N','N','Y','N','N','N',19,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,113,'N','N','LBR','N','01a29edf-4a59-7b1f-a79c-d27ab98555b4','N')
;

-- Dec 22, 2026, 2:49:23 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803182,0.0,'Created','Date this record was created','The Created field indicates the date that this record was created.',800138,'Created',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,245,'N','N','LBR','N','01a29edf-4be4-7f1d-9c0e-07b10c255cd4','N')
;

-- Dec 22, 2026, 2:49:24 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803183,0.0,'Created By','User who created this records','The Created By field indicates the user who created this record.',800138,'CreatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:23','YYYY-MM-DD HH24:MI:SS'),100,246,'N','N','LBR','N','01a29edf-4dac-7ca6-80f1-ad5dc104bd47','N')
;

-- Dec 22, 2026, 2:49:24 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803184,0.0,'Updated','Date this record was updated','The Updated field indicates the date that this record was updated.',800138,'Updated',7,'N','N','Y','N','N','N',16,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:24','YYYY-MM-DD HH24:MI:SS'),100,607,'N','N','LBR','N','01a29edf-4f69-7432-adc8-00d4bc42e426','N')
;

-- Dec 22, 2026, 2:49:25 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803185,0.0,'Updated By','User who updated this records','The Updated By field indicates the user who updated this record.',800138,'UpdatedBy',10,'N','N','Y','N','N','N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:24','YYYY-MM-DD HH24:MI:SS'),100,608,'N','N','LBR','N','01a29edf-511b-73eb-8742-fd3197b60755','N')
;

-- Dec 22, 2026, 2:49:25 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803186,0.0,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800138,'IsActive','Y',1,'N','N','Y','N','N','N',20,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:25','YYYY-MM-DD HH24:MI:SS'),100,348,'Y','N','LBR','N','01a29edf-52d1-7dc2-9b08-3dad82139d2c','N')
;

-- Dec 22, 2026, 2:49:26 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801174,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:25','YYYY-MM-DD HH24:MI:SS'),100,'LBR_PUCOMEXConfig_ID','Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização','Configuração do Portal Único (PUCOMEX)','LBR','01a29edf-5492-7875-8855-e231728a0954')
;

-- Dec 22, 2026, 2:49:26 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803187,0.0,'Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização',800138,'LBR_PUCOMEXConfig_ID',22,'Y','N','Y','N','N','N',13,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,801174,'N','N','LBR','N','01a29edf-5636-7021-a2b9-dc8833fe28b9','N')
;

-- Dec 22, 2026, 2:49:26 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801175,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,'LBR_PUCOMEXConfig_UU','LBR_PUCOMEXConfig_UU','LBR_PUCOMEXConfig_UU','LBR','01a29edf-57db-77de-aa52-359021f43059')
;

-- Dec 22, 2026, 2:49:27 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsAlwaysUpdateable,AD_Column_UU,IsToolbarButton) VALUES (803188,0.0,'LBR_PUCOMEXConfig_UU',800138,'LBR_PUCOMEXConfig_UU',36,'N','N','N','N','N','N',200231,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:26','YYYY-MM-DD HH24:MI:SS'),100,801175,'Y','N','LBR','N','01a29edf-598b-731a-9da5-13ece5cd544b','N')
;

-- Dec 22, 2026, 2:49:27 PM BRT
INSERT INTO AD_TableIndex (AD_Client_ID,AD_Org_ID,AD_TableIndex_ID,AD_TableIndex_UU,Created,CreatedBy,EntityType,IsActive,Name,Updated,UpdatedBy,AD_Table_ID,IsCreateConstraint,IsUnique,Processing,IsKey) VALUES (0,0,800237,'01a29edf-5b7e-7057-a0a3-87d3cb714f5b',TO_TIMESTAMP('2026-12-22 14:49:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','LBR_PUCOMEXConfig_UU_idx',TO_TIMESTAMP('2026-12-22 14:49:27','YYYY-MM-DD HH24:MI:SS'),100,800138,'Y','Y','N','N')
;

-- Dec 22, 2026, 2:49:28 PM BRT
INSERT INTO AD_IndexColumn (AD_Client_ID,AD_Org_ID,AD_IndexColumn_ID,AD_IndexColumn_UU,Created,CreatedBy,EntityType,IsActive,Updated,UpdatedBy,AD_Column_ID,AD_TableIndex_ID,SeqNo) VALUES (0,0,800299,'01a29edf-5d04-7174-ade0-7bef94bec95c',TO_TIMESTAMP('2026-12-22 14:49:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y',TO_TIMESTAMP('2026-12-22 14:49:27','YYYY-MM-DD HH24:MI:SS'),100,803188,800237,10)
;

-- Dec 22, 2026, 2:49:28 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803189,0,'Sefaz NF-e Environment',800138,'LBR_NFeEnv','2',1,'N','N','Y','N','Y',1,'N',17,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '492806a9-e053-4007-a07e-c611ceeab964'),0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:28','YYYY-MM-DD HH24:MI:SS'),100,(SELECT AD_Element_ID FROM AD_Element WHERE AD_Element_UU = '66862c66-9bdb-497e-a406-14231e9a9145'),'Y','N','LBR','N','N','N','Y','01a29edf-5fb6-759e-aef5-4fc1e60713ec','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:29 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803190,0,'Client ID',800138,'LBR_ClientID',255,'N','N','Y','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:29','YYYY-MM-DD HH24:MI:SS'),100,800978,'Y','N','LBR','N','N','N','Y','01a29edf-6209-7978-b1fb-dda40ad3d559','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:30 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803191,0,'Client Secret',800138,'LBR_ClientSecret',500,'N','N','Y','N','N',0,'N',10,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:29','YYYY-MM-DD HH24:MI:SS'),100,800979,'Y','N','LBR','N','N','N','N','01a29edf-643b-7919-97cd-ce40f91bfd07','Y',0,'N','Y','N','N','N',10)
;

-- Dec 22, 2026, 2:49:30 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADClient_LBRPUCOMEXConfig', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803180
;

-- Dec 22, 2026, 2:49:30 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='ADOrg_LBRPUCOMEXConfig', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803181
;

-- Dec 22, 2026, 2:49:30 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='CreatedBy_LBRPUCOMEXConfig', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803183
;

-- Dec 22, 2026, 2:49:30 PM BRT
UPDATE AD_Column SET IsAllowCopy='N', FKConstraintName='UpdatedBy_LBRPUCOMEXConfig', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803185
;

-- Dec 22, 2026, 2:49:30 PM BRT
CREATE TABLE LBR_PUCOMEXConfig (AD_Client_ID NUMERIC(10) NOT NULL, AD_Org_ID NUMERIC(10) NOT NULL, Created TIMESTAMP NOT NULL, CreatedBy NUMERIC(10) NOT NULL, IsActive CHAR(1) DEFAULT 'Y' CHECK (IsActive IN ('Y','N')) NOT NULL, LBR_ClientID VARCHAR(255) NOT NULL, LBR_ClientSecret VARCHAR(500) NOT NULL, LBR_NFeEnv CHAR(1) DEFAULT '2' NOT NULL, LBR_PUCOMEXConfig_ID NUMERIC(10) NOT NULL, LBR_PUCOMEXConfig_UU UUID DEFAULT NULL , Updated TIMESTAMP NOT NULL, UpdatedBy NUMERIC(10) NOT NULL, CONSTRAINT LBR_PUCOMEXConfig_Key PRIMARY KEY (LBR_PUCOMEXConfig_ID), CONSTRAINT LBR_PUCOMEXConfig_UU_idx UNIQUE (LBR_PUCOMEXConfig_UU))
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_PUCOMEXConfig ADD CONSTRAINT ADClient_LBRPUCOMEXConfig FOREIGN KEY (AD_Client_ID) REFERENCES ad_client(ad_client_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_PUCOMEXConfig ADD CONSTRAINT ADOrg_LBRPUCOMEXConfig FOREIGN KEY (AD_Org_ID) REFERENCES ad_org(ad_org_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_PUCOMEXConfig ADD CONSTRAINT CreatedBy_LBRPUCOMEXConfig FOREIGN KEY (CreatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_PUCOMEXConfig ADD CONSTRAINT UpdatedBy_LBRPUCOMEXConfig FOREIGN KEY (UpdatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:30 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803192,0,'Item da Declaração de Importação','Item da DUIMP ou da DI',(SELECT AD_Table_ID FROM AD_Table WHERE AD_Table_UU = '8a2bd6d9-cdca-4d8e-a8d5-0cc10cb33288'),'LBR_DI_Line_ID',10,'N','N','N','N','N',0,'N',30,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),100,801170,'Y','N','LBR','N','N','N','Y','01a29edf-67a6-72d8-9b1d-9c1aa3fb5dca','Y',0,'N','N','N','N','N',10)
;

-- Dec 22, 2026, 2:49:30 PM BRT
UPDATE AD_Column SET FKConstraintName='LBRDILine_LBRNotaFiscalLine', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-22 14:49:30','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803192
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_NotaFiscalLine ADD COLUMN LBR_DI_Line_ID NUMERIC(10) DEFAULT NULL 
;

-- Dec 22, 2026, 2:49:30 PM BRT
ALTER TABLE LBR_NotaFiscalLine ADD CONSTRAINT LBRDILine_LBRNotaFiscalLine FOREIGN KEY (LBR_DI_Line_ID) REFERENCES lbr_di_line(lbr_di_line_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 22, 2026, 2:49:57 PM BRT
INSERT INTO AD_Tab (AD_Tab_ID,Name,AD_Window_ID,SeqNo,IsSingleRow,AD_Table_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,HasTree,IsInfoTab,IsTranslationTab,IsReadOnly,OrderByClause,Processing,ImportFields,TabLevel,IsSortTab,EntityType,IsInsertRecord,IsAdvancedTab,AD_Tab_UU,TreeDisplayedOn,IsLookupOnlySelection,IsAllowAdvancedLookup,MaxQueryRecords) VALUES (800145,'Item',800000,12,'Y',800136,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:56','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:56','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','N','LBR_DI_Line.Line','N','N',1,'N','LBR','Y','N','01a29edf-cddb-7e4a-9b45-5c33481c6a22','B','N','Y',0)
;

-- Dec 22, 2026, 2:49:57 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803156,'Item da Declaração de Importação','Item da DUIMP ou da DI',800145,803139,'N',22,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:57','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:57','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-d134-796e-af2a-77ea93eff703','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:49:58 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803157,'LBR_DI_Line_UU',800145,803140,'N',36,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:58','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-d35e-7b45-aa0c-7e5f16b6afb4','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:49:59 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803158,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800145,803132,'Y',10,10,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:58','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:58','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29edf-d578-7f12-b6e5-f6a806958790','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:49:59 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsAllowCopy,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803159,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800145,803133,'Y',10,20,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:59','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-d76c-738e-bd9e-dd6181962643','Y','Y',10,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:00 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803160,'Import Declaration (DI)','Identifies an Import Declaration (DI)','The DI is a document used in a product/service import.',800145,803141,'Y',10,30,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:49:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:49:59','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29edf-d94b-748f-9d35-cf44985ee116','Y',20,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:00 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803161,'Line No','Unique line for this document','Indicates the unique line for a document.  It will also control the display order of the lines within a document.',800145,803142,'Y',10,40,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:00','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-db92-70f7-b158-9043bf0825d4','Y',30,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:01 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803162,'Número da Adição','Número da adição a que o item pertence na declaração de importação',800145,803143,'Y',10,50,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:00','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:00','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-de4e-73c3-aa97-ec0388eb815d','Y',40,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:01 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803163,'Product','Product, Service, Item','Identifies an item which is either purchased or sold in this organization.',800145,803144,'Y',10,60,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:01','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:01','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-e008-799c-90f5-b6ebcac717ea','Y',50,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:02 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803164,'NCM','NCM stands for Nomenclatura Comum do MERCOSUL',800145,803148,'Y',10,70,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:01','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:01','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-e202-7b03-9652-8626ac018b94','Y',60,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:02 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803165,'Description','Optional short description of the record','A description is limited to 255 characters.',800145,803145,'Y',60,80,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:02','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:02','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-e3bd-7e0e-9d45-f35149ac5f55','Y',70,1,5,3,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:03 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803166,'Código no Catálogo de Produtos','Código do produto no Catálogo de Produtos do Portal Único',800145,803146,'Y',10,90,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:02','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:02','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-e646-7542-b7ea-78586a11ad9d','Y',80,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:03 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803167,'Versão no Catálogo de Produtos','Versão do produto no Catálogo de Produtos do Portal Único',800145,803147,'Y',7,100,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:03','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-e846-7750-8aeb-7db5c6149eff','Y',90,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:04 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803168,'Business Partner (Exporter)','Identifies a Business Partner','A Business Partner is anyone with whom you transact.  This can include Vendor, Customer, Employee or Salesperson',800145,803149,'Y',10,110,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:03','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:03','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-eb0b-7141-b526-74ffd23a0d08','Y',100,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:05 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803169,'Business Partner (Manufacturer)','Identifies a Business Partner','A Business Partner is anyone with whom you transact.  This can include Vendor, Customer, Employee or Salesperson',800145,803150,'Y',10,120,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:04','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:04','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-ed4c-7bc6-b392-c67444eb0f8e','Y',110,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:05 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803170,'Quantity','Quantity','The Quantity indicates the number of a specific product or item for this document.',800145,803152,'Y',22,130,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:05','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-ef1f-75bd-a8e6-c172992afa14','Y',120,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:06 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803171,'UOM','Unit of Measure','The UOM defines a unique non monetary Unit of Measure',800145,803151,'Y',10,140,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:05','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:05','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-f168-70fc-b88a-15c5c4e10af7','Y',130,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:06 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803172,'Currency','The Currency for this record','Indicates the Currency to be used when processing or reporting on this record',800145,803154,'Y',10,150,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:06','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-f327-7fb8-92c4-fc718aa80659','Y',140,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:07 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803173,'Unit Price','Actual Price ','The Actual or Unit Price indicates the Price for a product in source currency.',800145,803155,'Y',22,160,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:06','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-f4be-7694-a6d1-35001fe339c2','Y',150,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:07 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803174,'Net Weight','Net Weight of a product','The Net Weight indicates the net weight  of the product in the Weight UOM of the Client',800145,803153,'Y',22,170,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-f686-7743-9c91-b1ab64756fe3','Y',160,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:07 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803175,'Valor no Local de Embarque','Valor da mercadoria no local de embarque (VMLE), em reais',800145,803156,'Y',22,180,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-f856-7299-8d83-a95f8c75259e','Y',170,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:08 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803176,'Freight Amount','Freight Amount ','The Freight Amount indicates the amount charged for Freight in the document currency.',800145,803157,'Y',22,190,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:07','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-fa04-765f-b2e8-a292121ce6f1','Y',180,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:08 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803177,'Insured Amount',800145,803158,'Y',22,200,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-fbc3-72bc-8409-28795b9b0eb2','Y',190,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:09 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803178,'Valor Aduaneiro','Valor aduaneiro da mercadoria, em reais: base de cálculo do Imposto de Importação',800145,803159,'Y',22,210,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-fd7d-7d80-9036-a46247e9dc0b','Y',200,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:09 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803179,'Siscomex Amount',800145,803160,'Y',22,220,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:09','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29edf-ff53-79cb-942a-2b9d490335c0','Y',210,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:10 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803180,'AFRMM Amount',800145,803161,'Y',22,230,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:09','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-011c-7854-b967-a120bd637815','Y',220,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:10 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803181,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800145,803138,'Y',1,240,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:10','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-02de-7ee6-89f0-16f4272a29e8','Y',230,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:21 PM BRT
INSERT INTO AD_Tab (AD_Tab_ID,Name,AD_Window_ID,SeqNo,IsSingleRow,AD_Table_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,HasTree,IsInfoTab,IsTranslationTab,IsReadOnly,Processing,ImportFields,TabLevel,IsSortTab,EntityType,IsInsertRecord,IsAdvancedTab,AD_Tab_UU,TreeDisplayedOn,IsLookupOnlySelection,IsAllowAdvancedLookup,MaxQueryRecords) VALUES (800146,'Tributo do Item',800000,14,'Y',800137,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:21','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','N','N','N',2,'N','LBR','Y','N','01a29ee0-2f09-7750-88fb-d46b23420f04','B','N','Y',0)
;

-- Dec 22, 2026, 2:50:22 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803182,'Tributo do Item da Declaração de Importação','Tributo calculado na declaração para o item',800146,803169,'N',22,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:22','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3161-73ab-b009-0cd41191ac78','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:23 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803183,'LBR_DI_LineTax_UU',800146,803170,'N',36,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:22','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3337-717d-918d-cc40e4b83414','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:23 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803184,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800146,803162,'Y',10,10,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:23','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-34fa-7620-b086-65ed709b460c','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:23 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsAllowCopy,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803185,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800146,803163,'Y',10,20,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:23','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-36f6-70bd-bf16-bf17342f854a','Y','Y',10,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:24 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803186,'Item da Declaração de Importação','Item da DUIMP ou da DI',800146,803171,'Y',10,30,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-38b5-7432-b901-41543b8e4f00','Y',20,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:24 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803187,'Tributo da Importação','Tributo calculado na declaração de importação',800146,803172,'Y',30,40,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3a5a-77b2-90e3-4d04b9bad0e6','Y',30,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:25 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803188,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800146,803168,'Y',1,50,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:24','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3c41-7962-adb6-cdf5bebf6976','Y',40,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:25 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803189,'CST IBS / CBS',800146,803178,'Y','@LBR_DI_TaxType@=CBS | @LBR_DI_TaxType@=IBS_ESTADUAL | @LBR_DI_TaxType@=IBS_MUNICIPAL',10,60,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:25','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3e2b-7023-8b14-e12774ec650f','Y',50,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:26 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803190,'ClassTrib IBS / CBS',800146,803179,'Y','@LBR_DI_TaxType@=CBS | @LBR_DI_TaxType@=IBS_ESTADUAL | @LBR_DI_TaxType@=IBS_MUNICIPAL',10,70,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:25','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:25','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-3fe8-7bd8-b935-b9dea5e8b35a','Y',60,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:26 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803191,'Tax Base Amount','Defines the Tax Base Amount',800146,803173,'Y',22,80,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:26','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-41f6-7a4c-9986-48f102381c29','Y',70,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:27 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803192,'Tax Rate','Indicates the Tax Rate',800146,803174,'Y',22,90,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:26','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-4430-7914-b471-569fd89e1665','Y',80,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:27 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803193,'Valor Devido','Valor devido do tributo, em reais',800146,803175,'Y',22,100,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:27','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-467e-78ef-9a01-4cd74fe91546','Y',90,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:28 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803194,'Suspenso',800146,803176,'Y',22,110,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:28','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-488b-798a-8e89-7aa7db1f891a','Y',100,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:29 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803195,'Valor a Recolher','Valor a recolher do tributo, em reais',800146,803177,'Y',22,120,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:28','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-4b0d-7627-ad49-2304b222f63e','Y',110,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:30 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803196,'Tipo de Declaração','Tipo da declaração de importação: DUIMP ou DI',800000,803128,'Y',5,160,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:29','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-4fd0-74fc-a62c-ba5cff698e5b','Y',160,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:31 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803197,'Unidade da RFB','Código da unidade da Receita Federal responsável pelo despacho aduaneiro',800000,803131,'Y',7,170,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:30','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-5260-75c3-8ca2-ecc70cf18ff8','Y',170,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:31 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803198,'Situação da DUIMP','Situação da DUIMP informada pelo Portal Único',800000,803130,'Y',60,180,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:31','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-555f-7152-a860-ce472b2185e2','Y',180,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:32 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803199,'Versão da DUIMP','Versão vigente da DUIMP no Portal Único no momento da importação',800000,803129,'Y',4,190,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:31','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-56f7-746f-9861-49f01ad7923b','Y',190,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:32 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803200,'Item da Declaração de Importação','Item da DUIMP ou da DI',(SELECT AD_Tab_ID FROM AD_Tab WHERE AD_Tab_UU = '45514aab-c915-4a91-ad67-97605e2ffdb3'),803192,'Y','@LBR_DI_Line_ID:0@>0',10,120,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:32','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-596f-771a-9b34-35c9ae45776f','Y',120,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:33 PM BRT
INSERT INTO AD_Window (AD_Window_ID,Name,Description,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,WindowType,Processing,EntityType,IsSOTrx,IsDefault,WinHeight,WinWidth,IsBetaFunctionality,AD_Window_UU) VALUES (800052,'Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:32','YYYY-MM-DD HH24:MI:SS'),100,'M','N','LBR','N','N',0,0,'N','01a29ee0-5b69-79de-ae25-61637a448cf8')
;

-- Dec 22, 2026, 2:50:34 PM BRT
INSERT INTO AD_Tab (AD_Tab_ID,Name,AD_Window_ID,SeqNo,IsSingleRow,AD_Table_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,HasTree,IsInfoTab,IsTranslationTab,IsReadOnly,Processing,ImportFields,TabLevel,IsSortTab,EntityType,IsInsertRecord,IsAdvancedTab,AD_Tab_UU,TreeDisplayedOn,IsLookupOnlySelection,IsAllowAdvancedLookup,MaxQueryRecords) VALUES (800147,'Configuração do Portal Único (PUCOMEX)',800052,10,'Y',800138,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:33','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','N','N','N',0,'N','LBR','Y','N','01a29ee0-5e19-7c07-840b-cc895aef974b','B','N','Y',0)
;

-- Dec 22, 2026, 2:50:34 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803201,'Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização',800147,803187,'N',22,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:34','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-609f-7561-89ee-360c2039edc6','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:35 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803202,'LBR_PUCOMEXConfig_UU',800147,803188,'N',36,0,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:34','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-62a1-744c-89d0-e920864df450','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:35 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803203,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800147,803180,'Y',10,10,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:35','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a29ee0-6490-7f0d-b55c-b212464146a9','N',0,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:36 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsAllowCopy,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803204,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800147,803181,'Y',10,20,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:35','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-66a3-72a2-9c5a-ede9a52e4d64','Y','Y',10,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:36 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803205,'Sefaz NF-e Environment',800147,803189,'Y',1,30,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:36','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-6891-70c9-8743-892e8bd067db','Y',20,1,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:37 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803206,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800147,803186,'Y',1,40,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:36','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-6a94-7468-a388-f4797bc63488','Y',30,4,2,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:37 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803207,'Client ID',800147,803190,'Y',60,50,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:37','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-6c92-788a-a97c-d66ed61cbdf4','Y',40,1,5,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:38 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803208,'Client Secret',800147,803191,'Y',60,60,0,'N','N','N','Y',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:37','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a29ee0-6e91-71a3-a408-ff0291daafcd','Y',50,1,5,1,'N','N','N','N','N')
;

-- Dec 22, 2026, 2:50:38 PM BRT
UPDATE AD_Table SET AD_Window_ID=800000,Updated=TO_TIMESTAMP('2026-12-22 14:50:38','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Table_ID=800136
;

-- Dec 22, 2026, 2:50:38 PM BRT
UPDATE AD_Table SET AD_Window_ID=800000,Updated=TO_TIMESTAMP('2026-12-22 14:50:38','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Table_ID=800137
;

-- Dec 22, 2026, 2:50:38 PM BRT
UPDATE AD_Table SET AD_Window_ID=800052,Updated=TO_TIMESTAMP('2026-12-22 14:50:38','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Table_ID=800138
;

-- Dec 22, 2026, 2:50:39 PM BRT
INSERT INTO AD_Process (AD_Process_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,IsReport,Value,IsDirectPrint,Classname,AccessLevel,EntityType,Statistic_Count,Statistic_Seconds,IsBetaFunctionality,ShowHelp,CopyFromProcess,AD_Process_UU,AllowMultipleExecution) VALUES (800121,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:38','YYYY-MM-DD HH24:MI:SS'),100,'Importar DUIMP','Importa a DUIMP pela API do Portal Único Siscomex','N','LBR_DI_Import','N','org.idempierelbr.nfe.process.ImportDUIMP','3','LBR',0,0,'N','Y','N','01a29ee0-7239-7d0f-bd98-b4772cda8a75','P')
;

-- Dec 22, 2026, 2:50:39 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,AD_Process_ID,SeqNo,AD_Reference_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800179,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:39','YYYY-MM-DD HH24:MI:SS'),100,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800121,10,18,'N',10,'Y','@AD_Org_ID@','AD_Org_ID','Y','LBR',113,'01a29ee0-7493-7c60-a837-fe2560b89cc1','N','N','D','N')
;

-- Dec 22, 2026, 2:50:40 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800180,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:39','YYYY-MM-DD HH24:MI:SS'),100,'Número da DUIMP',800121,20,10,'N',15,'Y','@LBR_DI_No@','LBR_DI_No','N','LBR',800002,'01a29ee0-7705-7f5d-bc6f-9d4b75cb787a','N','N','D','N')
;

-- Dec 22, 2026, 2:50:40 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,AD_Val_Rule_ID,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800181,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:40','YYYY-MM-DD HH24:MI:SS'),100,'UF do Desembaraço',800121,30,18,157,'N',(SELECT AD_Val_Rule_ID FROM AD_Val_Rule WHERE AD_Val_Rule_UU = 'a22f6a1d-701c-4f58-871a-047e5154f02c'),10,'Y','@C_Region_ID@','C_Region_ID','N','LBR',209,'01a29ee0-7924-7788-b828-67563255db0e','N','N','D','N')
;

-- Dec 22, 2026, 2:50:41 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,AD_Val_Rule_ID,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800182,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:41','YYYY-MM-DD HH24:MI:SS'),100,'Local do Desembaraço',800121,40,30,(SELECT AD_Reference_ID FROM AD_Reference WHERE AD_Reference_UU = '8ec2c866-a1d6-4139-94ff-98087a5331ab'),'N',52045,10,'Y','@C_City_ID@','C_City_ID','N','LBR',1830,'01a29ee0-7b71-73be-afd7-f47a021afad5','N','N','D','N')
;

-- Dec 22, 2026, 2:50:42 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,AD_Process_ID,SeqNo,AD_Reference_ID,AD_Reference_Value_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800183,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:41','YYYY-MM-DD HH24:MI:SS'),100,'Transportation Type','Type of transportation','Indicates the type of transportation used in an Import Declaration (DI)',800121,50,17,800000,'N',2,'Y','@LBR_DI_TranspType@','LBR_DI_TranspType','Y','LBR',800006,'01a29ee0-7d6b-7c2c-b041-0f5de52db8bd','N','N','D','N')
;

-- Dec 22, 2026, 2:50:42 PM BRT
INSERT INTO AD_Process (AD_Process_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,IsReport,Value,IsDirectPrint,Classname,AccessLevel,EntityType,Statistic_Count,Statistic_Seconds,IsBetaFunctionality,ShowHelp,CopyFromProcess,AD_Process_UU,AllowMultipleExecution) VALUES (800122,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:42','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:42','YYYY-MM-DD HH24:MI:SS'),100,'Gerar NF-e de Importação','Gera, em rascunho, a NF-e de entrada com os valores da declaração de importação','N','LBR_DI_GenerateNF','N','org.idempierelbr.nfe.process.GenerateNFFromDI','3','LBR',0,0,'N','Y','N','01a29ee0-7f5f-78c7-8886-186b8b826375','P')
;

-- Dec 22, 2026, 2:50:43 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,AD_Process_ID,SeqNo,AD_Reference_ID,IsRange,AD_Val_Rule_ID,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800184,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:42','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:42','YYYY-MM-DD HH24:MI:SS'),100,'Document Type','Document type or rules','The Document Type determines document sequence and processing rules',800122,10,19,'N',(SELECT AD_Val_Rule_ID FROM AD_Val_Rule WHERE AD_Val_Rule_UU = 'c3326579-9cca-4199-b1e5-6af7edb98865'),10,'Y','-1','C_DocType_ID','Y','LBR',196,'01a29ee0-816c-73a8-8d7b-6e0438988e67','N','N','D','N')
;

-- Dec 22, 2026, 2:50:43 PM BRT
INSERT INTO AD_Process_Para (AD_Process_Para_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,AD_Process_ID,SeqNo,AD_Reference_ID,IsRange,FieldLength,IsMandatory,DefaultValue,ColumnName,IsCentrallyMaintained,EntityType,AD_Element_ID,AD_Process_Para_UU,IsEncrypted,IsAutocomplete,DateRangeOption,IsShowNegateButton) VALUES (800185,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:43','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:43','YYYY-MM-DD HH24:MI:SS'),100,'Document Date','Date of the Document','The Document Date indicates the date the document was generated.  It may or may not be the same as the accounting date.',800122,20,15,'N',7,'Y','@#Date@','DateDoc','Y','LBR',265,'01a29ee0-8363-721f-834d-1241f4f75ccb','N','N','D','N')
;

-- Dec 22, 2026, 2:50:47 PM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,"action",AD_Window_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,IsSOTrx,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800096,'Configuração do Portal Único (PUCOMEX)','Credenciais da API do Portal Único Siscomex por organização','W',800052,0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:46','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','LBR','Y','01a29ee0-915e-79cf-932e-9bee647f2b49')
;

-- Dec 22, 2026, 2:50:47 PM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', statement_timestamp(), 100, statement_timestamp(), 100,t.AD_Tree_ID, 800096, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800096)
;

-- Dec 22, 2026, 2:50:47 PM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000000, SeqNo=10,Updated=TO_TIMESTAMP('2026-12-22 14:50:47','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800096
;

-- Dec 22, 2026, 2:50:48 PM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,"action",AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,AD_Process_ID,IsSOTrx,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800097,'Importar DUIMP','Importa a DUIMP pela API do Portal Único Siscomex','P',0,0,'Y',TO_TIMESTAMP('2026-12-22 14:50:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-22 14:50:47','YYYY-MM-DD HH24:MI:SS'),100,'N',800121,'N','N','LBR','Y','01a29ee0-9510-7e03-920e-4882756dea6b')
;

-- Dec 22, 2026, 2:50:48 PM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', statement_timestamp(), 100, statement_timestamp(), 100,t.AD_Tree_ID, 800097, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800097)
;

-- Dec 22, 2026, 2:50:48 PM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000016, SeqNo=32,Updated=TO_TIMESTAMP('2026-12-22 14:50:48','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800097
;

-- Dec 22, 2026, 2:50:48 PM BRT
INSERT INTO AD_ToolBarButton (AD_Client_ID,AD_Org_ID,Created,CreatedBy,ComponentName,IsActive,AD_ToolBarButton_ID,Name,Updated,UpdatedBy,IsCustomization,KeyStroke_KeyCode,KeyStroke_Modifiers,AD_ToolBarButton_UU,"action",AD_Tab_ID,AD_Process_ID,SeqNo,IsAdvancedButton,IsAddSeparator,EntityType,IsShowMore) VALUES (0,0,TO_TIMESTAMP('2026-12-22 14:50:48','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_Import','Y',800014,'LBR_DI_Import',TO_TIMESTAMP('2026-12-22 14:50:48','YYYY-MM-DD HH24:MI:SS'),100,'N',0,0,'01a29ee0-975f-702d-9b20-e1632f02da2d','W',800000,800121,10,'N','N','LBR','N')
;

-- Dec 22, 2026, 2:50:49 PM BRT
INSERT INTO AD_ToolBarButton (AD_Client_ID,AD_Org_ID,Created,CreatedBy,ComponentName,IsActive,AD_ToolBarButton_ID,Name,Updated,UpdatedBy,IsCustomization,KeyStroke_KeyCode,KeyStroke_Modifiers,AD_ToolBarButton_UU,"action",AD_Tab_ID,AD_Process_ID,SeqNo,IsAdvancedButton,IsAddSeparator,EntityType,IsShowMore) VALUES (0,0,TO_TIMESTAMP('2026-12-22 14:50:48','YYYY-MM-DD HH24:MI:SS'),100,'LBR_DI_GenerateNF','Y',800015,'LBR_DI_GenerateNF',TO_TIMESTAMP('2026-12-22 14:50:48','YYYY-MM-DD HH24:MI:SS'),100,'N',0,0,'01a29ee0-9932-7360-a3eb-454d9df587e1','W',800000,800122,20,'N','N','LBR','N')
;

