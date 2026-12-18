-- Simples Nacional - IBS/CBS do optante (NT 2026.005)
SELECT register_migration_script('202612181136_SimplesNacionalIBSCBS.sql') FROM dual;

-- Dec 18, 2026, 11:36:17 AM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800137,'LBR_cAtivSN','Código de atividade do Simples Nacional na NF-e/NFC-e (NT 2026.005, I17d)','L',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:17','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a28995-1291-7c22-8285-14dfc6f70966','N')
;

-- Dec 18, 2026, 11:36:27 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800588,'Revenda ou venda de industrializados - Anexo I','Revenda de mercadorias, venda de mercadorias industrializadas pelo contribuinte - Anexo I',800137,'01',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:26','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:26','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-3701-77c7-a336-3431a5f668f8')
;

-- Dec 18, 2026, 11:36:27 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800589,'Demais bens materiais, sem ICMS - Anexo I','Operações com os demais bens materiais, sem incidência de ICMS - Anexo I',800137,'02',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-3909-7b62-b019-8528ab2592b3')
;

-- Dec 18, 2026, 11:36:28 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800590,'Industrializados com incentivo na ZFM - Anexo II','Venda de mercadorias industrializadas pelo contribuinte, com industrialização incentivada na Zona Franca de Manaus - Anexo II',800137,'03',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:27','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:27','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-3af3-779c-93ef-4d4e44b271e4')
;

-- Dec 18, 2026, 11:36:28 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,Description,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800591,'Demais bens com incentivo na ZFM, sem ICMS - Anexo II','Operações com os demais bens materiais, com industrialização incentivada na Zona Franca de Manaus, sem incidência de ICMS - Anexo II',800137,'04',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-3cb0-7cf8-9f9f-358f5901d69d')
;

-- Dec 18, 2026, 11:36:29 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800592,'Operações não tributáveis',800137,'90',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:28','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:28','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-3eed-7acf-b07f-8fbab7c02476')
;

-- Dec 18, 2026, 11:36:29 AM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800138,'LBR_tpRBSN','Tipo de receita bruta do Simples Nacional da classificação tributária (NT 2026.005, tpRBSN)','L',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a28995-40f4-7043-be9b-40fc7d82a607','N')
;

-- Dec 18, 2026, 11:36:30 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800593,'Não é receita bruta',800138,'0',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:29','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:29','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-4357-7f7f-8a40-0b2cb3a2103a')
;

-- Dec 18, 2026, 11:36:30 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800594,'Receita bruta - interna',800138,'1',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:30','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:30','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-4548-71aa-8140-082071b3a892')
;

-- Dec 18, 2026, 11:36:31 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800595,'Receita bruta - interna sem cálculo de IBS e CBS',800138,'2',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-474b-7a29-b0ca-78181845d974')
;

-- Dec 18, 2026, 11:36:31 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800596,'Receita bruta - exportação direta',800138,'3',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:31','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:31','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-491e-71f7-bdbe-6b3e912d6122')
;

-- Dec 18, 2026, 11:36:32 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800597,'Receita bruta - exportação indireta',800138,'4',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:32','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-4b49-78f3-8588-651198029a8f')
;

-- Dec 18, 2026, 11:36:32 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800598,'Receita bruta - mercado interno e exportação',800138,'5',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:32','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:32','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-4d0e-7b20-879a-a4f1d455c034')
;

-- Dec 18, 2026, 11:36:33 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800599,'Fornecimento incompatível com SN',800138,'9',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-4ef9-731b-af84-d2c992fd6f1b')
;

-- Dec 18, 2026, 11:36:33 AM BRT
INSERT INTO AD_Reference (AD_Reference_ID,Name,Description,ValidationType,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,IsOrderByValue,AD_Reference_UU,ShowInactive) VALUES (800139,'LBR_SNAnexo','Anexo da LC 123/2006 da alíquota efetiva do Simples Nacional','L',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR','Y','01a28995-50c9-721d-938c-1888597f651a','N')
;

-- Dec 18, 2026, 11:36:34 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800600,'Anexo I',800139,'I',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:33','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-52ad-7721-961a-ba7b4d9e89a1')
;

-- Dec 18, 2026, 11:36:34 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800601,'Anexo II',800139,'II',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:34','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-5463-7b02-ba3b-bff11a221c0c')
;

-- Dec 18, 2026, 11:36:35 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800602,'Anexo III',800139,'III',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:34','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:34','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-5679-7464-b760-0b28fb36e6ea')
;

-- Dec 18, 2026, 11:36:35 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800603,'Anexo IV',800139,'IV',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:35','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-585d-7509-aa92-0ce8d76b3a23')
;

-- Dec 18, 2026, 11:36:36 AM BRT
INSERT INTO AD_Ref_List (AD_Ref_List_ID,Name,AD_Reference_ID,Value,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,EntityType,AD_Ref_List_UU) VALUES (800604,'Anexo V',800139,'V',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:35','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:35','YYYY-MM-DD HH24:MI:SS'),100,'LBR','01a28995-5a14-79e6-a668-54c8a25b0be8')
;

-- Dec 18, 2026, 11:36:36 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801149,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR_cAtivSN','Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.','Código de Atividade do Simples Nacional','LBR','01a28995-5be5-7b61-8c26-24b66106370d')
;

-- Dec 18, 2026, 11:36:37 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801150,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:36','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:36','YYYY-MM-DD HH24:MI:SS'),100,'LBR_tpRBSN','Tipo de Receita Bruta do Simples Nacional','Tipo de receita bruta do Simples Nacional da classificação tributária (NT 2026.005, tpRBSN). Define se a receita do item é tributada pelo IBS e pela CBS do Simples.','Tipo de Receita Bruta do Simples Nacional','LBR','01a28995-5dba-7c44-9ca7-7a46873b24dc')
;

-- Dec 18, 2026, 11:36:37 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801151,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR_SNAnexo','Anexo do Simples Nacional','Anexo da LC 123/2006 a que se refere a alíquota efetiva.','Anexo do Simples Nacional','LBR','01a28995-5fb7-7ed2-9b5a-862d4d4b1322')
;

-- Dec 18, 2026, 11:36:38 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801152,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:37','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:37','YYYY-MM-DD HH24:MI:SS'),100,'LBR_IBSSN_TaxRate','Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.','Alíquota Efetiva do IBS (Simples)','LBR','01a28995-619b-7712-ad93-b6b4069aef51')
;

-- Dec 18, 2026, 11:36:38 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801153,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR_CBSSN_TaxRate','Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.','Alíquota Efetiva da CBS (Simples)','LBR','01a28995-6349-75e2-8e01-f8a46578e197')
;

-- Dec 18, 2026, 11:36:39 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801154,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:38','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:38','YYYY-MM-DD HH24:MI:SS'),100,'LBR_IBSSN_TaxAmt','Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).','Valor do IBS (Simples)','LBR','01a28995-6514-7a47-a8c6-db64c620887f')
;

-- Dec 18, 2026, 11:36:39 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801155,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:39','YYYY-MM-DD HH24:MI:SS'),100,'LBR_CBSSN_TaxAmt','Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).','Valor da CBS (Simples)','LBR','01a28995-66eb-7631-813e-97d7186042f3')
;

-- Dec 18, 2026, 11:36:40 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,PrintName,EntityType,AD_Element_UU) VALUES (801156,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:39','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:39','YYYY-MM-DD HH24:MI:SS'),100,'LBR_SNRate_ID','Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.','Alíquota Efetiva do Simples Nacional','LBR','01a28995-68bc-7c51-9dbc-9e3bb43d28ed')
;

-- Dec 18, 2026, 11:36:40 AM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,PrintName,EntityType,AD_Element_UU) VALUES (801157,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:40','YYYY-MM-DD HH24:MI:SS'),100,'LBR_SNRate_UU','LBR_SNRate_UU','LBR_SNRate_UU','LBR','01a28995-6a86-799d-9431-ef73dc5b6add')
;

-- Dec 18, 2026, 11:36:41 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803107,0,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',208,'LBR_cAtivSN',2,'N','N','N','N','N',0,'N',17,800137,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:40','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:40','YYYY-MM-DD HH24:MI:SS'),100,801149,'Y','N','LBR','N','N','N','Y','01a28995-6dd2-7944-983c-9a68eab4f2c8','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:41 AM BRT
ALTER TABLE M_Product ADD COLUMN LBR_cAtivSN VARCHAR(2) DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:42 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803108,0,'Tipo de Receita Bruta do Simples Nacional','Tipo de receita bruta do Simples Nacional da classificação tributária (NT 2026.005, tpRBSN). Define se a receita do item é tributada pelo IBS e pela CBS do Simples.',800066,'LBR_tpRBSN',1,'N','N','N','N','N',0,'N',17,800138,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:41','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:41','YYYY-MM-DD HH24:MI:SS'),100,801150,'Y','N','LBR','N','N','N','Y','01a28995-71f6-75a4-a637-8195aedd5761','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:42 AM BRT
ALTER TABLE LBR_ClassTrib_IBSCBS ADD COLUMN LBR_tpRBSN CHAR(1) DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:43 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803109,0,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',800065,'LBR_cAtivSN',2,'N','N','N','N','N',0,'N',17,800137,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:42','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:42','YYYY-MM-DD HH24:MI:SS'),100,801149,'Y','N','LBR','N','N','N','Y','01a28995-74d3-7716-a06d-ca073289af97','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:43 AM BRT
ALTER TABLE LBR_DocLine_IBSCBS ADD COLUMN LBR_cAtivSN VARCHAR(2) DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:43 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803110,0,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800065,'LBR_IBSSN_TaxRate',22,'N','N','N','N','N',0,'N',22,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:43','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:43','YYYY-MM-DD HH24:MI:SS'),100,801152,'Y','N','LBR','N','N','N','Y','01a28995-7745-7018-8485-1185ac41c274','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:43 AM BRT
ALTER TABLE LBR_DocLine_IBSCBS ADD COLUMN LBR_IBSSN_TaxRate NUMERIC DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:44 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803111,0,'Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).',800065,'LBR_IBSSN_TaxAmt',10,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:43','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:43','YYYY-MM-DD HH24:MI:SS'),100,801154,'Y','N','LBR','N','N','N','Y','01a28995-7a01-722b-9198-f285f4436f90','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:44 AM BRT
ALTER TABLE LBR_DocLine_IBSCBS ADD COLUMN LBR_IBSSN_TaxAmt NUMERIC DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:45 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803112,0,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800065,'LBR_CBSSN_TaxRate',22,'N','N','N','N','N',0,'N',22,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:44','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:44','YYYY-MM-DD HH24:MI:SS'),100,801153,'Y','N','LBR','N','N','N','Y','01a28995-7cb1-750a-b79f-dd9550870feb','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:45 AM BRT
ALTER TABLE LBR_DocLine_IBSCBS ADD COLUMN LBR_CBSSN_TaxRate NUMERIC DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:45 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803113,0,'Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).',800065,'LBR_CBSSN_TaxAmt',10,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:45','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:45','YYYY-MM-DD HH24:MI:SS'),100,801155,'Y','N','LBR','N','N','N','Y','01a28995-7f58-751e-9c03-6870199e13af','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:45 AM BRT
ALTER TABLE LBR_DocLine_IBSCBS ADD COLUMN LBR_CBSSN_TaxAmt NUMERIC DEFAULT NULL 
;

-- Dec 18, 2026, 11:36:46 AM BRT
INSERT INTO AD_Table (AD_Table_ID,Name,Description,Help,TableName,LoadSeq,AccessLevel,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSecurityEnabled,IsDeleteable,IsHighVolume,IsView,EntityType,ImportTable,IsChangeLog,ReplicationType,CopyColumnsFromTable,IsCentrallyMaintained,AD_Table_UU,Processing,DatabaseViewDrop,CopyComponentsFromView,CreateWindowFromTable,IsShowInDrillOptions,IsPartition,CreatePartition) VALUES (800135,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.','Informe, para cada mês, as alíquotas efetivas do IBS e da CBS do anexo, como saem na Tabela de Alíquotas Efetivas do Simples Nacional do PGDAS-D. Elas dependem da receita bruta dos últimos 12 meses e mudam todo mês. A Nota Fiscal do optante usa a alíquota vigente na data do documento.','LBR_SNRate',0,'3',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:45','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:45','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','N','N','LBR','N','Y','L','N','Y','01a28995-8199-719b-993c-2513b5d5cf8f','N','N','N','N','N','N','N')
;

-- Dec 18, 2026, 11:36:46 AM BRT
INSERT INTO AD_Sequence (Name,CurrentNext,IsAudited,StartNewYear,Description,IsActive,IsTableID,AD_Client_ID,AD_Org_ID,Created,CreatedBy,Updated,UpdatedBy,AD_Sequence_ID,IsAutoSequence,StartNo,IncrementNo,CurrentNextSys,AD_Sequence_UU) VALUES ('LBR_SNRate',1000000,'N','N','Table LBR_SNRate','Y','Y',0,0,TO_TIMESTAMP('2026-12-18 11:36:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:46','YYYY-MM-DD HH24:MI:SS'),100,800790,'Y',1000000,1,200000,'01a28995-835f-7aa0-b89b-86d90736d4f1')
;

-- Dec 18, 2026, 11:36:47 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803114,0,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800135,'AD_Client_ID','@#AD_Client_ID@',10,'N','N','Y','N','N',0,'N',30,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:47','YYYY-MM-DD HH24:MI:SS'),100,102,'N','N','LBR','N','N','N','Y','01a28995-85c6-7013-9622-52fcf15394ae','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:48 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803115,0,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800135,'AD_Org_ID','@AD_Org_ID@',10,'N','N','Y','N','N',0,'N',19,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:47','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:47','YYYY-MM-DD HH24:MI:SS'),100,113,'N','N','LBR','N','N','N','Y','01a28995-8888-73d7-89a8-794aef546c07','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:48 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803116,0,'Created','Date this record was created','The Created field indicates the date that this record was created.',800135,'Created',7,'N','N','Y','N','N',0,'N',16,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:48','YYYY-MM-DD HH24:MI:SS'),100,245,'N','N','LBR','N','N','N','Y','01a28995-8aed-7137-b90c-d098977f79d0','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:49 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803117,0,'Created By','User who created this records','The Created By field indicates the user who created this record.',800135,'CreatedBy',10,'N','N','Y','N','N',0,'N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:48','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:48','YYYY-MM-DD HH24:MI:SS'),100,246,'N','N','LBR','N','N','N','Y','01a28995-8d6c-714b-b140-c21ba0c0c786','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:50 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803118,0,'Updated','Date this record was updated','The Updated field indicates the date that this record was updated.',800135,'Updated',7,'N','N','Y','N','N',0,'N',16,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:49','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:49','YYYY-MM-DD HH24:MI:SS'),100,607,'N','N','LBR','N','N','N','Y','01a28995-8fcd-7a7c-a99d-71dfe30b3730','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:50 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803119,0,'Updated By','User who updated this records','The Updated By field indicates the user who updated this record.',800135,'UpdatedBy',10,'N','N','Y','N','N',0,'N',30,110,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:50','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:50','YYYY-MM-DD HH24:MI:SS'),100,608,'N','N','LBR','N','N','N','Y','01a28995-9224-713e-ab46-238b4bf6e68a','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:51 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803120,0,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800135,'IsActive','Y',1,'N','N','Y','N','N',0,'N',20,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:50','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:50','YYYY-MM-DD HH24:MI:SS'),100,348,'Y','N','LBR','N','N','N','Y','01a28995-94d6-79f7-bf73-bc0e0432d278','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:51 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803121,0,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.',800135,'LBR_SNRate_ID',22,'Y','N','Y','N','N',0,'N',13,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:51','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:51','YYYY-MM-DD HH24:MI:SS'),100,801156,'N','N','LBR','N','N','N','Y','01a28995-9719-7053-bc17-5fbad7949e8f','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:52 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803122,0,'LBR_SNRate_UU',800135,'LBR_SNRate_UU',36,'N','N','N','N','N',0,'N',200231,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:52','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:52','YYYY-MM-DD HH24:MI:SS'),100,801157,'Y','N','LBR','N','N','N','Y','01a28995-9a9f-7dfc-b53f-b27c9baaab59','N',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:53 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,DefaultValue,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Reference_Value_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803123,0,'Anexo do Simples Nacional','Anexo da LC 123/2006 a que se refere a alíquota efetiva.',800135,'LBR_SNAnexo','I',3,'N','N','Y','N','Y',1,'N',17,800139,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:53','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:53','YYYY-MM-DD HH24:MI:SS'),100,801151,'Y','Y','LBR','N','N','N','Y','01a28995-9d10-7dac-b7aa-28e863049df2','Y',10,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:53 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803124,0,'Valid from','Valid from including this date (first day)','The Valid From date indicates the first day of a date range',800135,'ValidFrom',7,'N','N','Y','N','Y',2,'N',15,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:53','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:53','YYYY-MM-DD HH24:MI:SS'),100,617,'Y','Y','LBR','N','N','N','Y','01a28995-9f3f-7b29-b85d-738c7e1217ea','Y',20,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:54 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803125,0,'Valid to','Valid to including this date (last day)','The Valid To date indicates the last day of a date range',800135,'ValidTo',7,'N','N','Y','N','N',0,'N',15,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:54','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:54','YYYY-MM-DD HH24:MI:SS'),100,618,'Y','N','LBR','N','N','N','Y','01a28995-a165-776f-9109-2974a18ce7b7','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:55 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803126,0,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800135,'LBR_IBSSN_TaxRate',22,'N','N','N','N','N',0,'N',22,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:54','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:54','YYYY-MM-DD HH24:MI:SS'),100,801152,'Y','N','LBR','N','N','N','Y','01a28995-a385-7b1a-ab44-1ad9709e791b','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:55 AM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803127,0,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800135,'LBR_CBSSN_TaxRate',22,'N','N','Y','N','N',0,'N',22,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:36:55','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:36:55','YYYY-MM-DD HH24:MI:SS'),100,801153,'Y','N','LBR','N','N','N','Y','01a28995-a5a7-7805-b563-1a83ed057bda','Y',0,'N','N','N','N','N',10)
;

-- Dec 18, 2026, 11:36:56 AM BRT
UPDATE AD_Column SET FKConstraintName='ADClient_LBRSNRate', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-18 11:36:56','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803114
;

-- Dec 18, 2026, 11:36:56 AM BRT
UPDATE AD_Column SET FKConstraintName='ADOrg_LBRSNRate', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-18 11:36:56','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803115
;

-- Dec 18, 2026, 11:36:56 AM BRT
UPDATE AD_Column SET FKConstraintName='CreatedBy_LBRSNRate', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-18 11:36:56','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803117
;

-- Dec 18, 2026, 11:36:56 AM BRT
UPDATE AD_Column SET FKConstraintName='UpdatedBy_LBRSNRate', FKConstraintType='N',Updated=TO_TIMESTAMP('2026-12-18 11:36:56','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Column_ID=803119
;

-- Dec 18, 2026, 11:36:56 AM BRT
CREATE TABLE LBR_SNRate (AD_Client_ID NUMERIC(10) NOT NULL, AD_Org_ID NUMERIC(10) NOT NULL, Created TIMESTAMP NOT NULL, CreatedBy NUMERIC(10) NOT NULL, IsActive CHAR(1) DEFAULT 'Y' CHECK (IsActive IN ('Y','N')) NOT NULL, LBR_CBSSN_TaxRate NUMERIC NOT NULL, LBR_IBSSN_TaxRate NUMERIC DEFAULT NULL , LBR_SNAnexo VARCHAR(3) DEFAULT 'I' NOT NULL, LBR_SNRate_ID NUMERIC(10) NOT NULL, LBR_SNRate_UU UUID DEFAULT NULL , Updated TIMESTAMP NOT NULL, UpdatedBy NUMERIC(10) NOT NULL, ValidFrom TIMESTAMP NOT NULL, ValidTo TIMESTAMP NOT NULL, CONSTRAINT LBR_SNRate_Key PRIMARY KEY (LBR_SNRate_ID), CONSTRAINT LBR_SNRate_UU_idx UNIQUE (LBR_SNRate_UU))
;

-- Dec 18, 2026, 11:36:56 AM BRT
ALTER TABLE LBR_SNRate ADD CONSTRAINT ADClient_LBRSNRate FOREIGN KEY (AD_Client_ID) REFERENCES ad_client(ad_client_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 18, 2026, 11:36:56 AM BRT
ALTER TABLE LBR_SNRate ADD CONSTRAINT ADOrg_LBRSNRate FOREIGN KEY (AD_Org_ID) REFERENCES ad_org(ad_org_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 18, 2026, 11:36:56 AM BRT
ALTER TABLE LBR_SNRate ADD CONSTRAINT CreatedBy_LBRSNRate FOREIGN KEY (CreatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 18, 2026, 11:36:56 AM BRT
ALTER TABLE LBR_SNRate ADD CONSTRAINT UpdatedBy_LBRSNRate FOREIGN KEY (UpdatedBy) REFERENCES ad_user(ad_user_id) DEFERRABLE INITIALLY DEFERRED
;

-- Dec 18, 2026, 11:37:06 AM BRT
INSERT INTO AD_Window (AD_Window_ID,Name,Description,Help,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,WindowType,Processing,EntityType,IsSOTrx,IsDefault,WinHeight,WinWidth,IsBetaFunctionality,AD_Window_UU) VALUES (800051,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.','Informe, para cada mês, as alíquotas efetivas do IBS e da CBS do anexo, como saem na Tabela de Alíquotas Efetivas do Simples Nacional do PGDAS-D. Elas dependem da receita bruta dos últimos 12 meses e mudam todo mês. A Nota Fiscal do optante usa a alíquota vigente na data do documento.',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:06','YYYY-MM-DD HH24:MI:SS'),100,'M','N','LBR','Y','N',0,0,'N','01a28995-d0c3-780b-b876-aa1fc8ed1e31')
;

-- Dec 18, 2026, 11:37:07 AM BRT
INSERT INTO AD_Tab (AD_Tab_ID,Name,Description,AD_Window_ID,SeqNo,IsSingleRow,AD_Table_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,HasTree,IsInfoTab,IsTranslationTab,IsReadOnly,Processing,ImportFields,TabLevel,IsSortTab,EntityType,IsInsertRecord,IsAdvancedTab,AD_Tab_UU,TreeDisplayedOn,IsLookupOnlySelection,IsAllowAdvancedLookup,MaxQueryRecords) VALUES (800144,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.',800051,10,'N',800135,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:06','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:06','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','N','N','N',0,'N','LBR','Y','N','01a28995-d37c-71de-966d-3c46df0adc2f','B','N','Y',0)
;

-- Dec 18, 2026, 11:37:08 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803124,'Tenant','Tenant for this installation.','A Tenant is a company or a legal entity. You cannot share data between Tenants.',800144,803114,'Y',10,10,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:07','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:07','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-d620-78af-b2e2-57bb9f7de745','N',2)
;

-- Dec 18, 2026, 11:37:08 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsAllowCopy,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan) VALUES (803125,'Organization','Organizational entity within tenant','An organization is a unit of your tenant or legal entity - examples are store, department. You can share data between organizations.',800144,803115,'Y',10,20,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-d7bb-7417-9bd3-fcfacb84c5c0','Y','Y',10,4,2)
;

-- Dec 18, 2026, 11:37:08 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803126,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.',800144,803121,'N',22,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-d93e-73d8-a459-67d35a2bffd3','N',2)
;

-- Dec 18, 2026, 11:37:09 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,ColumnSpan) VALUES (803127,'LBR_SNRate_UU',800144,803122,'N',36,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:08','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-dabb-70a5-80a0-f9d1b7511e3e','N',2)
;

-- Dec 18, 2026, 11:37:09 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803128,'Anexo do Simples Nacional','Anexo da LC 123/2006 a que se refere a alíquota efetiva.',800144,803123,'Y',3,30,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-dc47-7537-8040-a3580b4ef515','Y',20,2)
;

-- Dec 18, 2026, 11:37:09 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803129,'Valid from','Valid from including this date (first day)','The Valid From date indicates the first day of a date range',800144,803124,'Y',7,40,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-ddc7-7c0c-b385-149959a56298','Y',30,2)
;

-- Dec 18, 2026, 11:37:10 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803130,'Valid to','Valid to including this date (last day)','The Valid To date indicates the last day of a date range',800144,803125,'Y',7,50,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:09','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-df5f-789c-9c66-5af09169a8d5','Y',40,2)
;

-- Dec 18, 2026, 11:37:10 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803131,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800144,803126,'Y',22,60,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:10','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-e0d0-7053-a542-4be27a1805f6','Y',50,2)
;

-- Dec 18, 2026, 11:37:11 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,ColumnSpan) VALUES (803132,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800144,803127,'Y',22,70,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:10','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:10','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-e289-72f1-bc12-330b9c265a36','Y',60,2)
;

-- Dec 18, 2026, 11:37:11 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan) VALUES (803133,'Active','The record is active in the system','There are two methods of making records unavailable in the system: One is to delete the record, the other is to de-activate the record. A de-activated record is not available for selection, but available for reports.
There are two reasons for de-activating and not deleting records:
(1) The system requires the record for audit purposes.
(2) The record is referenced by other records. E.g., you cannot delete a Business Partner, if there are invoices for this partner record existing. You de-activate the Business Partner and prevent that this record is used for future entries.',800144,803120,'Y',1,80,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:11','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:11','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-e413-7064-8e12-d6ce67600617','Y',70,2,2)
;

-- Dec 18, 2026, 11:37:12 AM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,"action",AD_Window_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,IsSOTrx,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800095,'Alíquota Efetiva do Simples Nacional','Alíquotas efetivas do IBS e da CBS do Simples Nacional por organização, anexo e período, conforme o PGDAS-D.','W',800051,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:11','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:11','YYYY-MM-DD HH24:MI:SS'),100,'N','N','N','LBR','Y','01a28995-e644-7d3f-902e-6cb1b48e9e2d')
;

-- Dec 18, 2026, 11:37:12 AM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', statement_timestamp(), 100, statement_timestamp(), 100,t.AD_Tree_ID, 800095, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800095)
;

-- Dec 18, 2026, 11:37:12 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803134,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',180,803107,'Y',2,342,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:12','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:12','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-e8d5-7d89-b8cb-6b069f9f61c7','Y',342,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:13 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803135,'Tipo de Receita Bruta do Simples Nacional','Tipo de receita bruta do Simples Nacional da classificação tributária (NT 2026.005, tpRBSN). Define se a receita do item é tributada pelo IBS e pela CBS do Simples.',800063,803108,'Y',1,330,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:12','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:12','YYYY-MM-DD HH24:MI:SS'),100,'N','Y','LBR','01a28995-eafe-79ff-8c28-e40ba7fac6f9','Y',330,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:13 AM BRT
INSERT INTO AD_FieldGroup (AD_FieldGroup_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,EntityType,FieldGroupType,IsCollapsedByDefault,AD_FieldGroup_UU) VALUES (800033,0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:13','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:13','YYYY-MM-DD HH24:MI:SS'),100,'Simples Nacional','LBR','C','N','01a28995-ecdb-793b-81f4-bf7e7064c0cf')
;

-- Dec 18, 2026, 11:37:14 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,AD_FieldGroup_ID,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803136,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',800064,803109,'Y','@LBR_cAtivSN@!''''',2,360,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:13','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:13','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y',800033,'LBR','01a28995-eefc-7445-9446-b7dc782eacb0','Y',360,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:14 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803137,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800064,803110,'Y','@LBR_cAtivSN@!''''',10,370,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:14','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:14','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-f131-75b6-b8c3-98f0c3c75955','Y',370,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:15 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803138,'Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).',800064,803111,'Y','@LBR_cAtivSN@!''''',10,380,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:15','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:15','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-f353-776e-b813-0043c467157c','Y',380,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:16 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803139,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800064,803112,'Y','@LBR_cAtivSN@!''''',10,390,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:15','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:15','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-f655-71b5-8cf3-b033515156b0','Y',390,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:16 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803140,'Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).',800064,803113,'Y','@LBR_cAtivSN@!''''',10,400,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:16','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:16','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-f842-7199-a570-1d8e92176aaf','Y',400,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:17 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,AD_FieldGroup_ID,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803141,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',800065,803109,'Y','@LBR_cAtivSN@!''''',2,360,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:16','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:16','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y',800033,'LBR','01a28995-fa52-768e-be4c-a612f40f4bb1','Y',360,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:17 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803142,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800065,803110,'Y','@LBR_cAtivSN@!''''',10,370,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:17','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-fc3a-7787-ae09-8c094ab060fc','Y',370,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:18 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803143,'Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).',800065,803111,'Y','@LBR_cAtivSN@!''''',10,380,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:17','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:17','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28995-fe26-75d6-abe2-21088b375c2a','Y',380,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:18 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803144,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800065,803112,'Y','@LBR_cAtivSN@!''''',10,390,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:18','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:18','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-003a-7464-b14c-a693a9511e54','Y',390,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:19 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803145,'Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).',800065,803113,'Y','@LBR_cAtivSN@!''''',10,400,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:18','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:18','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-0263-7326-909d-840329dbf957','Y',400,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:19 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,AD_FieldGroup_ID,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803146,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',800068,803109,'Y','@LBR_cAtivSN@!''''',2,360,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:19','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:19','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y',800033,'LBR','01a28996-0453-731e-9a36-09e4984d20cf','Y',360,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:20 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803147,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800068,803110,'Y','@LBR_cAtivSN@!''''',10,370,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:19','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:19','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-062b-7a0d-8027-42d1a332b7b7','Y',370,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:20 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803148,'Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).',800068,803111,'Y','@LBR_cAtivSN@!''''',10,380,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:20','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-0828-7ec6-8c07-2a25ac50792c','Y',380,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:21 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803149,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800068,803112,'Y','@LBR_cAtivSN@!''''',10,390,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:20','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:20','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-0a1e-7ac4-b61c-6587b213d9d5','Y',390,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:21 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803150,'Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).',800068,803113,'Y','@LBR_cAtivSN@!''''',10,400,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:21','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-0c10-79d1-bf14-6c3cd8d30082','Y',400,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:22 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,AD_FieldGroup_ID,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803151,'Código de Atividade do Simples Nacional','Código de atividade do Simples Nacional do item (NT 2026.005, campo cAtivSN), usado no cálculo do IBS e da CBS do optante.',800070,803109,'Y','@LBR_cAtivSN@!''''',2,360,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:21','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:21','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y',800033,'LBR','01a28996-0e05-785a-86ba-f0448a1683a7','Y',360,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:22 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803152,'Alíquota Efetiva do IBS (Simples)','Alíquota efetiva do IBS para o optante do Simples Nacional (pIBSSN), em percentual.',800070,803110,'Y','@LBR_cAtivSN@!''''',10,370,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:22','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-1015-7722-b6dc-8b76670d7d5f','Y',370,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:23 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803153,'Valor do IBS (Simples)','Valor do IBS do optante do Simples Nacional (vIBSSN).',800070,803111,'Y','@LBR_cAtivSN@!''''',10,380,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:22','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-1217-72d9-9886-1fee5a7587ab','Y',380,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:23 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803154,'Alíquota Efetiva da CBS (Simples)','Alíquota efetiva da CBS para o optante do Simples Nacional (pCBSSN), em percentual.',800070,803112,'Y','@LBR_cAtivSN@!''''',10,390,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:23','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-1404-7594-bb76-1e318cb0b7ef','Y',390,1,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:24 AM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLogic,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803155,'Valor da CBS (Simples)','Valor da CBS do optante do Simples Nacional (vCBSSN).',800070,803113,'Y','@LBR_cAtivSN@!''''',10,400,0,'Y','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-18 11:37:23','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-18 11:37:23','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y','LBR','01a28996-1612-7faf-9329-e3f68ddaa519','Y',400,4,2,1,'N','N','N','N','N')
;

-- Dec 18, 2026, 11:37:24 AM BRT
UPDATE AD_Field SET IsSameLine='Y',Updated=TO_TIMESTAMP('2026-12-18 11:37:24','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803125
;

-- Dec 18, 2026, 11:37:24 AM BRT
UPDATE AD_Field SET IsSameLine='Y', XPosition=4,Updated=TO_TIMESTAMP('2026-12-18 11:37:24','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803130
;

-- Dec 18, 2026, 11:37:25 AM BRT
UPDATE AD_Field SET IsSameLine='Y', XPosition=4,Updated=TO_TIMESTAMP('2026-12-18 11:37:25','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Field_ID=803132
;

-- Dec 18, 2026, 11:37:25 AM BRT
UPDATE AD_Table SET AD_Window_ID=800051,Updated=TO_TIMESTAMP('2026-12-18 11:37:25','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Table_ID=800135
;

-- Dec 18, 2026, 11:37:25 AM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000004, SeqNo=13,Updated=TO_TIMESTAMP('2026-12-18 11:37:25','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800095
;

