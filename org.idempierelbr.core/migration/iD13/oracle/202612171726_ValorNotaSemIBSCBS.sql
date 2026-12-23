-- Valor da nota sem IBS/CBS/IS (vNF)
SELECT register_migration_script('202612171726_ValorNotaSemIBSCBS.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Dec 17, 2026, 5:27:00 PM BRT
INSERT INTO AD_Element (AD_Element_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,ColumnName,Name,Description,Help,PrintName,EntityType,AD_Element_UU) VALUES (801148,0,0,'Y',TO_TIMESTAMP('2026-12-17 17:26:59','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-17 17:26:59','YYYY-MM-DD HH24:MI:SS'),100,'LBR_vNF','Valor da Nota (vNF)','Valor total da nota informado no vNF da NF-e: o total sem o IBS, a CBS e o IS somados por fora. Até 2026, é igual ao total da nota.','A partir de 2027, no regime regular do IBS e da CBS, o total da nota inclui o IBS, a CBS e o IS, que são tributos por fora, e vai no vNFTot. O vNF continua sem eles (NT 2025.002-RTC, regras W16-10 e W60-10; NT 2026.008).','Valor da Nota (vNF)','LBR','01a285af-cbd6-76b7-890f-fec038046f77')
;

-- Dec 17, 2026, 5:27:46 PM BRT
INSERT INTO AD_Column (AD_Column_ID,Version,Name,Description,Help,AD_Table_ID,ColumnName,FieldLength,IsKey,IsParent,IsMandatory,IsTranslated,IsIdentifier,SeqNo,IsEncrypted,AD_Reference_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,AD_Element_ID,IsUpdateable,IsSelectionColumn,EntityType,IsSyncDatabase,IsAlwaysUpdateable,IsAutocomplete,IsAllowLogging,AD_Column_UU,IsAllowCopy,SeqNoSelection,IsToolbarButton,IsSecure,FKConstraintType,IsHtml,IsPartitionKey,SeqNoPartition) VALUES (803106,0,'Valor da Nota (vNF)','Valor total da nota informado no vNF da NF-e: o total sem o IBS, a CBS e o IS somados por fora. Até 2026, é igual ao total da nota.','A partir de 2027, no regime regular do IBS e da CBS, o total da nota inclui o IBS, a CBS e o IS, que são tributos por fora, e vai no vNFTot. O vNF continua sem eles (NT 2025.002-RTC, regras W16-10 e W60-10; NT 2026.008).',(SELECT AD_Table_ID FROM AD_Table WHERE AD_Table_UU = '4199f411-1ed8-4e67-9efc-1b1cd0af19c1'),'LBR_vNF',22,'N','N','N','N','N',0,'N',12,0,0,'Y',TO_TIMESTAMP('2026-12-17 17:27:45','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-17 17:27:45','YYYY-MM-DD HH24:MI:SS'),100,801148,'Y','N','LBR','N','N','N','Y','01a285b0-7dd1-72f3-b037-708b4df5b264','N',0,'N','N','N','N','N',10)
;

-- Dec 17, 2026, 5:27:46 PM BRT
ALTER TABLE LBR_NotaFiscal ADD LBR_vNF NUMBER DEFAULT NULL 
;

-- Dec 17, 2026, 5:27:46 PM BRT
INSERT INTO AD_Field (AD_Field_ID,Name,Description,Help,AD_Tab_ID,AD_Column_ID,IsDisplayed,DisplayLength,SeqNo,SortNo,IsSameLine,IsHeading,IsFieldOnly,IsEncrypted,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsReadOnly,IsCentrallyMaintained,AD_FieldGroup_ID,EntityType,AD_Field_UU,IsDisplayedGrid,SeqNoGrid,XPosition,ColumnSpan,NumLines,IsQuickEntry,IsDefaultFocus,IsAdvancedField,IsQuickForm,IsHtml) VALUES (803123,'Valor da Nota (vNF)','Valor total da nota informado no vNF da NF-e: o total sem o IBS, a CBS e o IS somados por fora. Até 2026, é igual ao total da nota.','A partir de 2027, no regime regular do IBS e da CBS, o total da nota inclui o IBS, a CBS e o IS, que são tributos por fora, e vai no vNFTot. O vNF continua sem eles (NT 2025.002-RTC, regras W16-10 e W60-10; NT 2026.008).',(SELECT AD_Tab_ID FROM AD_Tab WHERE AD_Tab_UU = 'e6553657-d315-48db-b056-492ee6a484ef'),803106,'Y',22,505,0,'N','N','N','N',0,0,'Y',TO_TIMESTAMP('2026-12-17 17:27:46','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2026-12-17 17:27:46','YYYY-MM-DD HH24:MI:SS'),100,'Y','Y',101,'LBR','01a285b0-8170-73bd-9d8e-30dff2790fb6','N',530,1,2,1,'N','N','N','N','N')
;

