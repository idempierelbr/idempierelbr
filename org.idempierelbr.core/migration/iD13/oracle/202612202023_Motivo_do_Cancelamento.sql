-- /home/andre/tmp01
SELECT register_migration_script('202612202023_Motivo_do_Cancelamento.sql') FROM dual;

SET SQLBLANKLINES ON
SET DEFINE OFF

-- 20 de dez. de 2026 20:23:29 BRT
UPDATE AD_SysConfig SET Description='informa o Regime Especial de Tributação do prestador do serviço. Valores Aceito: 0 – Nenhum, 1- Ato Cooperado , 2 - Estimativa, 3 - Microempresa Municipal, 4 – Notário ou Registrador. 5 – Profissional Autônomo',Updated=TO_TIMESTAMP('2026-12-20 20:23:29','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_SysConfig_ID=800022
;

-- 20 de dez. de 2026 20:45:58 BRT
UPDATE AD_SysConfig SET Description=NULL,Updated=TO_TIMESTAMP('2026-12-20 20:45:58','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_SysConfig_ID=800023
;

-- 20 de dez. de 2026 20:47:12 BRT
UPDATE AD_SysConfig SET Description='indica o regime de apuração tributária pelo siimples nacional. 1 - Regime de apuração dos tribuos fed. e municipal pelo SN, 2 -  Regime de apuração dos tributos fed, pelo SN e o ISSQN pela NFS-e , 3-00Regime de apuração dos tributos fed. e muni. NFS-e',Updated=TO_TIMESTAMP('2026-12-20 20:47:12','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_SysConfig_ID=800023
;

-- 20 de dez. de 2026 20:51:52 BRT
UPDATE AD_SysConfig SET Name='LBR_NFSE_NAC_REGESPTRIB ', Description='informa o Regime Especial de Tributação do prestador do serviço. Valores Aceito: 0 – Nenhum, 1- Ato Cooperado , 2 - Estimativa, 3 - Microempresa Municipal, 4 – Notário ou Registrador. 5 – Profissional Autônomo',Updated=TO_TIMESTAMP('2026-12-20 20:51:52','YYYY-MM-DD HH24:MI:SS'),UpdatedBy=100 WHERE AD_SysConfig_ID=800022
;

