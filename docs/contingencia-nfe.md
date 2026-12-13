# Contingência da NF-e e da NFC-e

Quando a SEFAZ autorizadora fica fora do ar, a nota pode ser emitida em
contingência. O LBR trata as formas de emissão em vigor:

| tpEmis | Forma | Modelo | A nota é autorizada por | DANFE antes da autorização? |
|---|---|---|---|---|
| 6 | SVC-AN (SEFAZ Virtual do Ambiente Nacional) | 55 | SVC-AN | Não |
| 7 | SVC-RS (SEFAZ Virtual do RS) | 55 | SVC-RS | Não |
| 4 | EPEC (Evento Prévio de Emissão em Contingência) | 55 | SEFAZ de origem, depois | Sim, com o EPEC registrado |
| 5 | FS-DA (Formulário de Segurança para Impressão de DANFE) | 55 | SEFAZ de origem, depois | Sim |
| 9 | Off-line | 65 | SEFAZ de origem, depois | Sim |

FS-IA (2) e SCAN (3) não existem mais, e a janela não aceita essas formas.

## Qual SVC atende cada UF

Cada UF só pode usar o SVC que a atende:

- **SVC-RS**: AM, BA, GO, MA, MS, MT, PE e PR;
- **SVC-AN**: as outras 19 UFs (AC, AL, AP, CE, DF, ES, MG, PA, PB, PI, RJ, RN,
  RO, RR, RS, SC, SE, SP e TO).

O LBR usa a UF do endereço da organização. O SVC é ativado pela própria SEFAZ
de origem: antes de emitir, confira com **Consultar Status da SEFAZ** se ele
está em operação.

## Ativar e encerrar a contingência

A janela **Contingência da NF-e** fica em *Gestão Fiscal e Tributária* e guarda
um registro por período, por organização e modelo:

- **Modelo**: 55 (NF-e) ou 65 (NFC-e);
- **Forma de Emissão**: as do quadro acima, conforme o modelo;
- **Data de Entrada em Contingência** e **Justificativa** (de 15 a 256
  caracteres): vão para o XML (`dhCont` e `xJust`);
- **Data de Saída da Contingência**: vazia enquanto a contingência durar.

Não pode haver dois períodos sobrepostos para a mesma organização e modelo.
Para sair da contingência, informe a data de saída. O registro fica como
histórico.

Ao preparar a Nota Fiscal, o LBR preenche a forma de emissão, a entrada e a
justificativa com o período ativo naquele momento. Sem período ativo, a nota
sai em emissão normal. Esses campos ficam somente leitura na nota.

A SEFAZ rejeita a entrada em contingência feita mais de 30 dias antes da
emissão (Rejeição 569), e o LBR avisa antes. Se a contingência durar mais que
isso, encerre o período e abra outro.

## Consultar Status da SEFAZ

O processo **Consultar Status da SEFAZ** consulta o serviço de status da SEFAZ
da UF da organização e, na NF-e, o do SVC que atende a UF. Ele mostra o código
e o motivo de cada retorno e, quando a SEFAZ informa, a previsão de volta:

- 107: serviço em operação;
- 108: paralisado momentaneamente;
- 109: paralisado sem previsão;
- 113: SVC em processo de desativação;
- 114: SVC desabilitado pela SEFAZ de origem.

## Como emitir em cada forma

### SVC-AN e SVC-RS

A nota segue o fluxo normal: o lote é enviado ao SVC, que autoriza a nota, e o
DANFE é impresso depois da autorização.

Enquanto o período de SVC estiver ativo, o **cancelamento** da nota autorizada
no SVC também vai ao SVC. A **Carta de Correção** e a **inutilização** não são
aceitas pelo SVC. Faça as duas na SEFAZ de origem, quando ela voltar. Depois da
saída da contingência, o cancelamento vai à SEFAZ de origem.

### EPEC

1. Complete a nota. Com `LBR_SEFAZ_LOT_ON_COMPLETE` = `Y` (o padrão), o LBR
   cria o lote da nota e um lote na janela **Evento de Nota Fiscal** com o
   evento EPEC. Com `N`, crie os dois à mão.
2. Envie o lote do evento. O EPEC vai ao Ambiente Nacional, que não depende da
   SEFAZ de origem.
3. Com o EPEC registrado (retorno 136), imprima o DANFE. Ele sai com a
   expressão do EPEC e o protocolo do EPEC no lugar do protocolo de autorização.
4. Quando a SEFAZ de origem voltar, envie o lote da nota. A chave de acesso é a
   mesma do EPEC.

A nota deve chegar à SEFAZ de origem em até **168 horas** do registro do EPEC.
Enquanto houver nota com EPEC fora do prazo, o Ambiente Nacional recusa novos
EPEC (Rejeição 142). O LBR mostra no retorno as chaves das notas pendentes.

### FS-DA

1. Complete a nota e imprima o DANFE **em formulário de segurança**, em pelo
   menos duas vias. O DANFE sai com a expressão "DANFE em Contingência -
   impresso em decorrência de problemas técnicos" e, no lugar do protocolo, o
   código de barras **Dados da NF-e** (cUF do destinatário, forma de emissão,
   CNPJ/CPF, valor, destaque de ICMS próprio e ST, dia da emissão e dígito).
2. Quando a SEFAZ de origem voltar, envie o lote da nota, com a mesma chave de
   acesso.

### NFC-e off-line

1. Complete a nota e imprima o DANFE NFC-e. Ele sai com "EMITIDA EM
   CONTINGÊNCIA / Pendente de autorização", sem protocolo, e com o QR Code da
   contingência off-line, que leva o dia da emissão, o valor e o DigestValue da
   nota.
2. Envie o lote até o fim do **primeiro dia útil** seguinte à emissão.

O Manual do DANFE NFC-e pede uma segunda via, a "Via do Estabelecimento",
guardada até a autorização. A UF pode dispensá-la, e o manual aceita no lugar
dela a guarda do XML, que fica anexado à nota. O LBR não imprime a segunda via
com essa identificação.

## A nota impressa fica presa à contingência

No EPEC, no FS-DA e na NFC-e off-line, o DANFE já entregue leva a chave de
acesso, e a chave leva a forma de emissão. Por isso a nota que já teve o XML
gerado nessas formas mantém a forma de emissão, a chave de acesso (inclusive o
código numérico `cNF`) e a entrada em contingência, mesmo que seja reativada e
completada de novo ou que o período já tenha terminado. No EPEC, isso vale
depois que o evento é registrado.

Nas formas de SVC, a nota não autorizada volta à emissão normal ao ser
preparada depois da saída da contingência.

## Endereços dos serviços

A migração da contingência cadastra em **NF-e Web Service** os endereços do
SVC-AN e do SVC-RS (autorização, retorno, status e eventos), em produção e
homologação. O EPEC usa o serviço de eventos do Ambiente Nacional, o mesmo da
Manifestação do Destinatário.
