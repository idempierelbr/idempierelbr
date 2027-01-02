-- Form Devolucao da NF-e (LBR)
SELECT register_migration_script('202701021306_FormDevolucaoNFe.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- Jan 2, 2027, 1:06:22 PM BRT
INSERT INTO AD_Form (AD_Form_ID,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,Name,Description,Help,Classname,AccessLevel,EntityType,IsBetaFunctionality,AD_Form_UU) VALUES (800005,0,0,'Y',TO_TIMESTAMP('2027-01-02 13:06:22','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2027-01-02 13:06:22','YYYY-MM-DD HH24:MI:SS'),100,'Devolução','Devolução de compra ou de venda a partir da NF-e ou NFC-e de origem','Devolve mercadoria comprada ou vendida com os valores e os tributos da nota de origem. Localize a nota pelo número, pela chave, pelo pedido ou pelo parceiro, ou informe só os produtos: o sistema sugere a última compra com saldo para devolver. Gera a autorização de devolução, a remessa ou o recebimento, a fatura de crédito e a Nota Fiscal.','org.idempierelbr.nfe.apps.form.WDevolucao','1','LBR','N','01a2d726-ef52-70d4-998a-6985a99affd5')
;

-- Jan 2, 2027, 1:06:24 PM BRT
INSERT INTO AD_Menu (AD_Menu_ID,Name,Description,Action,AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy,IsSummary,IsSOTrx,AD_Form_ID,IsReadOnly,EntityType,IsCentrallyMaintained,AD_Menu_UU) VALUES (800107,'Devolução','Devolução de compra ou de venda a partir da NF-e ou NFC-e de origem','X',0,0,'Y',TO_TIMESTAMP('2027-01-02 13:06:24','YYYY-MM-DD HH24:MI:SS'),100,TO_TIMESTAMP('2027-01-02 13:06:24','YYYY-MM-DD HH24:MI:SS'),100,'N','Y',800005,'N','LBR','Y','01a2d726-f7b2-7f4f-880d-507fcb815edd')
;

-- Jan 2, 2027, 1:06:24 PM BRT
INSERT INTO AD_TreeNodeMM (AD_Client_ID,AD_Org_ID, IsActive,Created,CreatedBy,Updated,UpdatedBy, AD_Tree_ID, Node_ID, Parent_ID, SeqNo, AD_TreeNodeMM_UU) SELECT t.AD_Client_ID, 0, 'Y', getDate(), 100, getDate(), 100,t.AD_Tree_ID, 800107, 0, 999, Generate_UUID() FROM AD_Tree t WHERE t.AD_Client_ID=0 AND t.IsActive='Y' AND t.IsAllNodes='Y' AND t.TreeType='MM' AND NOT EXISTS (SELECT * FROM AD_TreeNodeMM e WHERE e.AD_Tree_ID=t.AD_Tree_ID AND Node_ID=800107)
;

-- Jan 2, 2027, 1:06:25 PM BRT
UPDATE AD_TreeNodeMM SET Parent_ID=1000016, SeqNo=24,Updated=TO_TIMESTAMP('2027-01-02 13:06:25','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_Tree_ID=10 AND Node_ID=800107
;

