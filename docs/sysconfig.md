# SysConfig do iDempiereLBR

Referência das configurações de sistema (janela **Configurador do Sistema** / tabela `AD_SysConfig`) próprias do iDempiereLBR.

## Como ler esta página

- **Padrão**: valor usado quando **não existe** registro correspondente em `AD_SysConfig` para o Cliente/Organização em uso. Onde está escrito *(no seed)*, o registro **já vem instalado** com aquele valor e, portanto, é ele que vale até ser alterado.
- **Nível**: nível em que a configuração é efetivamente lida pelo código. *Organização* significa que o LBR consulta Cliente **e** Organização (dá para ter valores diferentes por filial); *Cliente* significa que o valor é lido apenas no nível do Cliente, mesmo que o registro esteja marcado como Organização.
- **Y/N**: além de `Y`/`N`, o iDempiere aceita `true`/`false`. Valor vazio equivale a "não configurado" (usa o padrão).
- **Inteiro**: valor não numérico é ignorado (usa o padrão e grava erro no log). Atenção: `0` é um valor válido — **não** cai no padrão.

Alterações em `AD_SysConfig` são lidas em cache; reinicie o servidor ou use **Reset Cache** se o novo valor não surtir efeito.

## Parceiro de Negócios

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_USE_UNIFIED_BP` | Y/N | `N` *(no seed)* | Cliente | Cadastro unificado de filiais em um único Parceiro de Negócios |
| `LBR_UNIQUE_BP_PER_CLIENT` | Y/N | `Y` | Cliente | Escopo da verificação de CNPJ/CPF duplicado |
| `LBR_SKIP_IE_VALIDATION` | Y/N | `N` | Cliente | Dispensa a validação do dígito verificador da Inscrição Estadual |

**`LBR_USE_UNIFIED_BP`** — Com `N` (padrão), cada filial é um Parceiro de Negócios próprio, com CNPJ e IE no cadastro do Parceiro. Com `Y`, a matriz e as filiais ficam no mesmo Parceiro e o CNPJ/IE de cada uma é informado na aba **Localização**; nesse modo o LBR grava no Parceiro apenas a raiz do CNPJ (8 dígitos + `000000`), marca o Tipo de IE do Parceiro como *Isento* e passa a ler CNPJ e IE da Localização na emissão da NF-e. A verificação de duplicidade também muda: compara a raiz de 8 dígitos em vez do CNPJ inteiro. O valor é publicado no contexto (`#LBR_USE_UNIFIED_BP`) no login.

> Se o registro for **apagado** da tabela, o comportamento fica inconsistente: dois pontos do código (leitura de CNPJ e de IE para a NF-e) assumem `Y` como padrão, enquanto todos os demais assumem `N`. Mantenha o registro existente e apenas troque o valor.

**`LBR_UNIQUE_BP_PER_CLIENT`** — Com `Y` (padrão), o mesmo CNPJ/CPF não pode se repetir em nenhum Parceiro do Cliente. Com `N`, a unicidade passa a ser verificada dentro da Organização, ou seja, Organizações diferentes podem cadastrar o mesmo CNPJ/CPF.

**`LBR_SKIP_IE_VALIDATION`** — Com `Y`, a IE informada é aceita como está (apenas desformatada), sem passar pelo algoritmo de validação da UF. Útil para cadastros legados ou UFs cujo cálculo padrão rejeita inscrições válidas.

## Impostos

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_ICMS_REGIME` | `TN` ou `SN` | `TN` *(no seed)* | Organização | Regime de tributação da empresa (Normal ou Simples Nacional) |
| `LBR_USE_ICMS_MATRIX` | Y/N | `Y` *(no seed)* | Cliente | Aplica a Matriz de ICMS no cálculo de impostos |
| `LBR_USE_ISS_MATRIX` | Y/N | `Y` *(no seed)* | Cliente | Aplica a Matriz de ISS no cálculo de impostos |
| `LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED` | Y/N | `N` | Organização | Usa a Categoria do Produto como descrição fiscal do item |
| `LBR_ICMS_BASE_INCLUDES_IBSCBS` | Y/N | `N` | Organização | A partir de 01/03/2027, inclui o IBS e a CBS na base do ICMS próprio |

**`LBR_ICMS_REGIME`** — `TN` = Regime Normal, `SN` = Simples Nacional. Define onde a CST/CSOSN é gravada nos detalhes da linha (`LBR_ICMS_TaxStatusTN` ou `LBR_ICMS_TaxStatusSN`) e o CRT enviado no XML da NF-e: `TN` → `3` (Regime Normal), `SN` → `1` (Simples Nacional). Qualquer outro valor resulta em CRT em branco no XML.

**`LBR_USE_ICMS_MATRIX` / `LBR_USE_ISS_MATRIX`** — Com `N`, a consulta à matriz correspondente devolve vazio e as alíquotas cadastradas em **Matriz de ICMS** (origem × destino) ou **Matriz de ISS** (região/cidade/produto) deixam de ser consideradas — o cálculo passa a depender apenas da configuração de impostos do produto/parceiro.

**`LBR_PRODUCT_FISCAL_NAME_SIMPLIFIED`** — Com `Y`, a descrição do item que vai para o documento fiscal (e daí para o XML) passa a ser o nome da **Categoria do Produto** em vez do nome do produto. Usado por quem precisa de descrição genérica no documento. Na Nota Fiscal, vale só na de emissão própria.

**`LBR_ICMS_BASE_INCLUDES_IBSCBS`** — A LC 214/2025 só tira o ICMS da base do IBS e da CBS; não diz se o IBS e a CBS entram na base do ICMS. Alguns Fiscos estaduais exigem a inclusão a partir de 2027 (SP, por exemplo, na Resposta à Consulta 32.303/2025). Com `Y`, nos documentos de 01/03/2027 em diante emitidos no regime regular (até 28/02/2027 o destaque é só teste e fica fora do total e da base), o IBS (UF e município) e a CBS da linha entram na base do ICMS próprio. A conta fica circular, porque o ICMS sai da base do IBS e da CBS: o LBR recalcula a linha até os valores pararem de mudar. ST, DIFAL e importação continuam sem o IBS e a CBS na base. Com `N` (padrão), a base do ICMS fica como antes. O valor é lido pela organização do documento: ligue só nas organizações das UFs que exigem a inclusão.

## NF-e — emissão

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_SEFAZ_LOT_ON_COMPLETE` | Y/N | `Y` | Organização | Cria o Lote de NF-e automaticamente ao completar a Nota Fiscal |
| `LBR_SEFAZ_LOT_SYNC` | Y/N | `Y` | Organização | Define se o lote criado é síncrono ou assíncrono |
| `LBR_TIMEZONE` | Texto `±HH:mm` | `-03:00` | Organização | Fuso horário gravado nas datas/horas do XML |
| `LBR_DAYLIGHT_SAVING` | Y/N | `N` | Organização | Ajuste de horário de verão sobre o fuso configurado |
| `LBR_NFe_CreateISSQNLines` | Y/N | `Y` | Organização | Inclui (ou não) produtos do tipo Serviço na Nota Fiscal gerada |
| `LBR_NFE_HOMOLOG_REAL_DEST` | Y/N | `N` | Organização | Mantém os dados fiscais reais do destinatário no ambiente de homologação |

**`LBR_SEFAZ_LOT_ON_COMPLETE`** — Vale apenas para documentos emitidos pela própria empresa. Com `N`, completar a Nota Fiscal não cria lote algum: o envio à SEFAZ precisa ser feito criando o Lote de NF-e manualmente.

**`LBR_SEFAZ_LOT_SYNC`** — Preenche o tipo de processamento do lote criado no passo acima: `Y` → síncrono (`S`), `N` → assíncrono (`A`).

**`LBR_TIMEZONE`** — Formato `-03:00` (5 ou 6 caracteres). Valor com tamanho fora dessa faixa é descartado com erro no log e o padrão `-03:00` é usado. Valor de 5 caracteres sem sinal recebe `+` automaticamente (`03:00` → `+03:00`).

**`LBR_DAYLIGHT_SAVING`** — Com `Y`, subtrai uma hora do fuso configurado. Mantido para os períodos em que houve horário de verão no Brasil.

**`LBR_NFe_CreateISSQNLines`** — Com `N`, produtos do tipo *Serviço* são ignorados ao gerar a Nota Fiscal a partir do documento de origem (Pedido, Fatura, Remessa ou RMA). Indicado para quem emite os serviços separadamente em NFS-e.

**`LBR_NFE_HOMOLOG_REAL_DEST`** — Só tem efeito no ambiente de homologação. Com `N` (padrão), o destinatário vai no XML com o CNPJ fixo `99999999000191`, sem IE, como não contribuinte (`indIEDest=9`) e com a operação marcada como consumidor final. Com `Y`, o destinatário vai como iria em produção: CPF/CNPJ, IE, indicador de IE e indicador de consumidor final reais. Use `Y` nas UFs que validam o destinatário no cadastro também em homologação, como a SEFAZ-MS. Ela rejeita o CNPJ fixo com **cStat 181** (*"CNPJ do destinatário não cadastrado na Receita Federal"*) e, com o CNPJ real de um contribuinte, rejeita a falta da IE com **cStat 232** (*"IE do destinatário não informada"*). Nos dois casos, o nome do destinatário é trocado por *"NF-E EMITIDA EM AMBIENTE DE HOMOLOGACAO - SEM VALOR FISCAL"*.

## NF-e e NFC-e — cancelamento

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_NFE_CANCEL` | `N`, `P` ou `Y` | `N` | Organização | Permite ou bloqueia o cancelamento de NF-e e NFC-e |

**`LBR_NFE_CANCEL`** — A LC 214/2025, art. 341-G, XVII (incluído pela LC 227/2026), prevê multa de **66%** do tributo de referência para quem cancela o documento fiscal depois do fato gerador e de **33%** para quem cancela depois do prazo. O sistema não sabe com segurança se a mercadoria já saiu, por isso o padrão é bloquear. Se ela saiu, o caminho é a NF-e de devolução ou, em caso de recusa na entrega, a NF-e de crédito.

- `N` (padrão): ninguém cancela. Um valor desconhecido também bloqueia.
- `P`: só dentro do prazo, a contar da autorização de uso: 24 horas na NF-e (Ajuste SINIEF 07/2005, cláusula décima segunda) e 30 minutos na NFC-e (Ajuste SINIEF 19/2016, cláusula décima quinta). A UF pode ter prazo menor. A hora vem do lote que autorizou a nota; sem lote, conta da emissão.
- `Y`: sempre permite.

Com `P` ou `Y`, a janela de eventos mostra um aviso sobre a multa ao salvar o cancelamento, antes do envio.

A regra é conferida ao gravar a linha do evento e de novo ao enviar o lote. Vale também para processos e plugins que cancelam pelas classes do LBR (`MLBRNotaFiscalEventLine` e `NFeEventUtil`), mas neles o aviso não aparece, só o bloqueio. O MDF-e e a carta de correção não são afetados; a NFS-e tem a própria trava (`LBR_NFSE_CANCEL`).

> Para cancelar uma nota com o bloqueio ligado (por exemplo, a mercadoria não saiu, ou a nota foi substituída por outra emitida em contingência), o administrador cria o registro na Empresa ou na Organização com `P` ou `Y` e volta para `N` depois.

## NF-e — Responsável Técnico

Grupo ZD (`infRespTec`) da NF-e e da NFC-e, definido na NT 2018.005: identifica a empresa responsável pelo sistema emissor. A obrigatoriedade é de cada UF; a SEFAZ-MS, por exemplo, rejeita a nota sem o grupo com **cStat 972** (*"Obrigatoria as informacoes do responsavel tecnico"*). Nenhuma vem no seed: sem `LBR_RESPTEC_CNPJ`, o grupo não é gerado.

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_RESPTEC_CNPJ` | CNPJ (com ou sem máscara) | *(vazio)* | Organização | CNPJ do responsável técnico; liga a geração do grupo |
| `LBR_RESPTEC_CONTACT` | Texto (2 a 60 caracteres) | *(vazio)* | Organização | Nome da pessoa de contato (`xContato`) |
| `LBR_RESPTEC_EMAIL` | Texto (6 a 60 caracteres) | *(vazio)* | Organização | E-mail de contato |
| `LBR_RESPTEC_PHONE` | Telefone (6 a 14 dígitos) | *(vazio)* | Organização | Telefone de contato, com DDD |
| `LBR_RESPTEC_IDCSRT` | 2 dígitos (`01`, `02`…) | *(vazio)* | Organização | Identificador do CSRT fornecido pela SEFAZ |
| `LBR_RESPTEC_CSRT` | Texto | *(vazio)* | Organização | Código de Segurança do Responsável Técnico (CSRT) |

**`LBR_RESPTEC_CNPJ`** — Com o CNPJ preenchido, contato, e-mail e telefone passam a ser obrigatórios: se algum faltar ou estiver fora do tamanho do leiaute, a geração do XML falha com a SysConfig a corrigir na mensagem. Máscaras do CNPJ e do telefone são removidas automaticamente.

**`LBR_RESPTEC_IDCSRT` / `LBR_RESPTEC_CSRT`** — Opcionais, mas devem ser informadas juntas. Só são necessárias nas UFs que exigem o CSRT; nesse caso o LBR envia o `idCSRT` e o `hashCSRT` (SHA-1 em Base64 do CSRT concatenado com a chave de acesso). Como o CSRT é emitido por UF, configure-o por Organização quando houver filiais em UFs diferentes.

## NF-e — importação de XML e DF-e

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_DFE_MAX_PAGES_PER_RUN` | Inteiro (≥ 1) | `20` | Organização | Teto de páginas lidas da distribuição de DF-e por execução |
| `LBR_DFE_BLOCK_MINUTES` | Inteiro (minutos) | `60` | Organização | Espera imposta localmente entre consultas à distribuição |
| `LBR_DFE_MAX_DOCS_PER_BATCH` | Inteiro (≥ 1) | `50` | Cliente | Teto de DF-e carregados de uma vez na tela de importação |
| `LBR_DFE_MATCH_BY_PRODUCT_VALUE` | Y/N | `N` | Cliente | Liga o de-para de produto por código do emitente + NCM |
| `LBR_PRODUCTPO_WHEN_GEN_NF_FROM_XML` | Y/N | `Y` | Cliente | Grava o vínculo Produto × Fornecedor a cada conciliação |
| `LBR_CREATE_NF_LBR_TAXLINES_FROM_XML` | Y/N | `N` | Organização | Cria registros de imposto do LBR a partir dos impostos do XML |
| `LBR_READONLYDELIVERYDATE_WHEN_GEN_NF_FROM_XML` | Y/N | `N` *(no seed)* | Organização | Bloqueia a edição da Data de Entrada na importação |

**`LBR_DFE_MAX_PAGES_PER_RUN`** — Cada página traz até 50 documentos da distribuição (DistDFe). Valores menores encurtam a execução; o processo continua de onde parou na próxima vez, pelo NSU.

**`LBR_DFE_BLOCK_MINUTES`** — Após a SEFAZ responder *nenhum documento localizado* (cStat 137) ou *fim da fila* (cStat 138), o LBR bloqueia novas consultas por esse tempo, que é a janela que a própria SEFAZ impõe. Valor menor que 1 é ignorado (volta a 60).

> Reduzir este valor aumenta o risco de bloqueio do CNPJ por **consumo indevido** (cStat 656) — que é imposto pela SEFAZ e dura uma hora. Só altere sabendo disso.

**`LBR_DFE_MAX_DOCS_PER_BATCH`** — Limita quantos DF-e são trazidos de uma vez para o formulário de importação quando nenhum filtro foi digitado. Com filtro preenchido, não há limite.

**`LBR_DFE_MATCH_BY_PRODUCT_VALUE`** — Liga o último nível da cascata de de-para de produtos: casar `M_Product.Value` com o `cProd` do emitente quando o NCM também for igual. Desligado por padrão porque o código do produto no cadastro do emitente não tem relação garantida com o do nosso cadastro; ligue apenas se essa convenção valer para seus fornecedores.

**`LBR_PRODUCTPO_WHEN_GEN_NF_FROM_XML`** — Com `Y` (padrão), toda conciliação feita à mão vira um registro **Compras** do produto (`M_Product_PO`), com o código e o GTIN do fornecedor, de modo que a próxima importação daquele fornecedor resolva o item sozinha. Com `N`, a mesma pendência volta a cada importação.

**`LBR_CREATE_NF_LBR_TAXLINES_FROM_XML`** — Com `Y`, além dos detalhes por linha, a importação cria os registros de imposto do LBR (`LBR_Tax`/`LBR_TaxLine`) com os valores do XML. Falhas aqui não abortam a importação — ficam registradas no log.

**`LBR_READONLYDELIVERYDATE_WHEN_GEN_NF_FROM_XML`** — Com `Y`, o campo **Data de Entrada** fica somente leitura na tela de geração da Nota Fiscal a partir do XML, fixado na data corrente.

## Boleto e CNAB

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_BOLETO_MOVIMENTO_ID_ON_COMPLETE` | Inteiro (`LBR_Cob_Movimento_ID`) | `0` *(no seed)* | Organização | Movimento criado ao completar um boleto |
| `LBR_CNAB_CREATE_NOTICE` | Y/N | `Y` *(no seed)* | Organização | Gera Aviso ao usuário na geração/retorno de arquivo CNAB |
| `LBR_CNAB_CEF_TIPOREMESSA` | Texto (até 20 caracteres) | `REMESSA-PRODUCAO` | Organização | Conteúdo do campo "uso da empresa" no header da remessa da Caixa |
| `LBR_CNAB_AUTO_DEBIT_NOTE` | Y/N | `N` | Organização | Gera Nota de Débito automática de juros/multa no retorno CNAB |
| `LBR_CNAB_DEBIT_NOTE_DOCTYPE_ID` | Inteiro (`C_DocType_ID`) | `0` | Organização | Tipo de Documento da Nota de Débito gerada |

**`LBR_BOLETO_MOVIMENTO_ID_ON_COMPLETE`** — ID do registro de **Movimento de Cobrança** criado quando um boleto é completado. Quando a configuração não existe, o LBR usa o movimento `01 - Entrada de Títulos`.

> O registro vem no seed com valor `0`, e `0` é um valor válido (não cai no padrão). Nesse estado, completar um boleto sem movimento falha com *"Could not create intial movement"*. Informe o `LBR_Cob_Movimento_ID` desejado ou desative/remova o registro para voltar ao `01 - Entrada de Títulos`.

**`LBR_CNAB_CREATE_NOTICE`** — Com `Y` (padrão), o usuário que gerou a remessa recebe um Aviso com o arquivo e o log do processo anexados; no retorno, recebe um Aviso identificando banco e convênio processados.

**`LBR_CNAB_CEF_TIPOREMESSA`** — Texto gravado no campo de uso exclusivo da empresa (posições 193-212) do header do arquivo de remessa da Caixa Econômica Federal. Use `REMESSA-TESTE` durante a homologação com o banco e `REMESSA-PRODUCAO` em produção. Só afeta o módulo da Caixa.

**`LBR_CNAB_AUTO_DEBIT_NOTE`** — Com `Y`, ao processar o retorno CNAB o LBR gera, completa e envia à SEFAZ uma NF-e de Débito para cada liquidação que tenha juros/multa, vinculando-a ao movimento do boleto (a mesma nota não é gerada duas vezes). Cada nota roda em transação isolada: falhas ficam no log e nunca desfazem os pagamentos do retorno.

**`LBR_CNAB_DEBIT_NOTE_DOCTYPE_ID`** — Tipo de Documento usado nessa Nota de Débito. Em `0` (padrão), a nota herda o Tipo de Documento da NF-e de venda original — ou seja, sai na série da venda e sem a configuração fiscal (CFOP) própria de nota de débito. Configure um Tipo de Documento específico se precisar dessa separação.

## Apuração de IBS/CBS (Fisco)

Parâmetros da integração com as APIs de apuração da CBS da Receita Federal (bundle `org.idempierelbr.rtc`). Nenhum vem no seed: sem registro, vale o padrão. Valor zero ou negativo também volta ao padrão, exceto no `LBR_RTC_FISCO_OPEN_WAIT_SECONDS`, em que zero desliga.

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_RTC_FISCO_MAX_OPEN_PER_DAY` | Inteiro (≥ 1) | `4` | Cliente | Teto de solicitações abertas por dia, por configuração e serviço |
| `LBR_RTC_FISCO_POLL_MINUTES` | Inteiro (minutos) | `15` | Cliente | Intervalo mínimo entre consultas de uma mesma solicitação à Receita |
| `LBR_RTC_FISCO_HTTP_TIMEOUT_SECONDS` | Inteiro (segundos) | `60` | Cliente | Tempo limite de conexão e de resposta das chamadas à Receita |
| `LBR_RTC_FISCO_DOWNLOAD_MAX_MB` | Inteiro (MB) | `50` | Cliente | Tamanho máximo do arquivo baixado da URL assinada |
| `LBR_RTC_FISCO_WINDOW_WARN_DAYS` | Inteiro (dias) | `6` | Cliente | Dias sem importação a partir dos quais a abertura avisa sobre a janela incremental |
| `LBR_RTC_FISCO_OPEN_WAIT_SECONDS` | Inteiro (segundos, ≥ 0) | `30` | Cliente | Maior estimativa da Receita que a abertura espera para já baixar e importar; `0` desliga |

**`LBR_RTC_FISCO_MAX_OPEN_PER_DAY`** — A Receita aceita 4 aberturas por dia no endpoint de cada serviço. O LBR conta as solicitações do dia (horário de Brasília) para a mesma configuração e o mesmo serviço — inclusive as recusadas, porque não há como saber quais a Receita descontou — e recusa abrir além do teto. Só faz sentido **diminuir**: aumentar não aumenta o limite da Receita.

**`LBR_RTC_FISCO_POLL_MINUTES`** — O processo *Consultar e Importar Solicitação* não volta a perguntar por uma solicitação (o link de download e, sem arquivo, a situação) antes de passar esse intervalo desde a consulta anterior (com um minuto de tolerância, para o agendador que roda no mesmo intervalo não pular uma volta). A primeira consulta espera só o tempo estimado pela própria Receita (`tEASegundos`). Rodando o processo à mão sobre uma solicitação específica, o intervalo é ignorado.

**`LBR_RTC_FISCO_HTTP_TIMEOUT_SECONDS`** — Vale para o token, a abertura, a consulta de situação e o download.

**`LBR_RTC_FISCO_DOWNLOAD_MAX_MB`** — Protege o servidor de um arquivo anormalmente grande. Se um arquivo legítimo for recusado, a mensagem do processo diz para aumentar este valor; a URL assinada continua valendo por 48 horas.

**`LBR_RTC_FISCO_WINDOW_WARN_DAYS`** — A Receita devolve só o que mudou desde a consulta anterior, limitado aos últimos 8 dias; passar disso perde as alterações mais antigas em definitivo. A abertura avisa quando a última importação do serviço tem esse número de dias ou mais, e avisa com mais ênfase a partir de 8.

**`LBR_RTC_FISCO_OPEN_WAIT_SECONDS`** — Depois de abrir, o processo *Abrir Solicitação ao Fisco* espera a estimativa da Receita (`tEASegundos`, mais 2 segundos de folga; 5 segundos quando ela não informa) e já baixa e importa, como o *Consultar e Importar Solicitação* faria. Se a estimativa passar deste valor, a solicitação fica para a consulta posterior. Com `0`, a abertura só abre. A Receita tem estimado 1 segundo, e o tíquete deixa de existir em menos de um dia: deixar para depois é o que costuma perder o arquivo.

## NFS-e — padrão nacional

Todas são lidas no nível da **Organização** (Cliente e Organização), por isso cada filial pode ter valores diferentes. Servem ao plugin `org.idempierelbr.nfs.nacional`.

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_NFSE_NAC_OPSIMPNAC` | `AUTO`, `1`, `2` ou `3` | `AUTO` | Organização | Situação do prestador perante o Simples Nacional (`opSimpNac`) |
| `LBR_NFSE_NAC_REGAPTRIBSN` | `1`, `2` ou `3` | `1` | Organização | Regime de apuração dos tributos para ME/EPP (`regApTribSN`) |
| `LBR_NFSE_NAC_REGESPTRIB` | `0` a `6` ou `9` | `0` | Organização | Regime especial de tributação (`regEspTrib`) |

**`LBR_NFSE_NAC_OPSIMPNAC`** — Com `AUTO` ou valor vazio, o LBR usa `LBR_ICMS_REGIME` para preencher a DPS. O regime `SN` gera `3` (ME/EPP) e os demais geram `1` (não optante). Para MEI, informe `2` explicitamente. Os valores `1`, `2` e `3` prevalecem sobre o regime de ICMS. O XML recebe somente o código numérico. Qualquer outra opção impede a geração da DPS.

**`LBR_NFSE_NAC_REGAPTRIBSN`** — Só é lido quando a situação do prestador é `3` (ME/EPP). `1` = tributos federais e municipal apurados pelo Simples Nacional; `2` = federais pelo SN e ISSQN fora do SN; `3` = federais e municipal fora do SN. Valor fora dessa faixa impede a geração da DPS.

**`LBR_NFSE_NAC_REGESPTRIB`** — `0` = nenhum, `1` = ato cooperado (cooperativa), `2` = estimativa, `3` = microempresa municipal, `4` = notário ou registrador, `5` = profissional autônomo, `6` = sociedade de profissionais, `9` = outros. Valor fora de `0` a `6` ou `9` impede a geração da DPS.

## NFS-e — cancelamento

| SysConfig | Valores | Padrão | Nível | Para que serve |
|---|---|---|---|---|
| `LBR_NFSE_CANCEL` | `N` ou `Y` | `N` | Organização | Permite ou bloqueia o cancelamento de NFS-e |

**`LBR_NFSE_CANCEL`** — A multa da LC 214/2025, art. 341-G, XVII, é a mesma da NF-e: **66%** do tributo de referência para quem cancela depois do fato gerador e **33%** fora do prazo. O sistema não sabe com segurança se o serviço já foi prestado, por isso o padrão é bloquear.

- `N` (padrão): ninguém cancela. Um valor desconhecido também bloqueia.
- `Y`: permite. Na tela, o processo avisa da multa e pede confirmação antes de enviar; sem resposta em 90 segundos, não cancela.

Não há a opção `P` da `LBR_NFE_CANCEL`, porque o prazo de cancelamento da NFS-e é de cada município.

A regra é conferida no processo **Cancelar NFS-e** e vale para todos os modelos: o nacional e os municipais, inclusive os de plugins que implementam `INFSe`. A **substituição** da NFS-e não é afetada.

## SysConfig do core usadas pelo LBR

Não são próprias do LBR, mas alteram o comportamento de telas do LBR:

| SysConfig | Valores | Padrão | Para que serve |
|---|---|---|---|
| `ADDRESS_VALIDATION` | Texto (códigos de país separados por `;`) | *(vazio)* | Para os países listados, o diálogo de Localização do LBR exibe o seletor de validação de endereço. Vazio ou ausente: o seletor não aparece |
