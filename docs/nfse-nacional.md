# NFS-e nacional — emissão regular

## Configuração

Aplique as migrações do LBR, inclusive `202612290923_ImprimirDANFENFSeNacional.sql`,
e atualize os bundles de base e NFS-e juntos. Selecione o modelo nacional
(`04`) na configuração usada pelo tipo de documento.

No serviço da NFS-e, configure a URL base e a versão (`VersionNo`) para
o ambiente do documento. Versão vazia mantém o leiaute 1.01. Para 1.02,
informe `1.02`. Não acrescente a rota `/nfse` nem o caminho da documentação
à URL. O plugin usa o cadastro do
serviço para gerar, transmitir, consultar e cancelar. Mantenha uma configuração
separada para cada versão se precisar consultar documentos antigos. O ambiente
vem do tipo de documento. Para testes, use exclusivamente homologação.

| Ambiente | Versão | URL base |
|---|---|---|
| Homologação | `1.02` | `https://sefin.producaorestrita.nfse.gov.br/API/SefinNacional` |
| Produção | `1.01` | `https://sefin.nfse.gov.br/SefinNacional` |
| Produção | `1.02` | `https://sefin.nfse.gov.br/v2` |

As URLs foram deduzidas dos links do Swagger no manual da API do Emissor
Público 1.3 (itens 1.5 e 1.6). Em produção, o plugin recusa a versão que não
corresponde à URL. Em homologação não há essa trava, porque o manual publica
um endereço só.

Confira as [configurações de regime do prestador](sysconfig.md#nfs-e--padrão-nacional).

## Consulta e impressão

O botão **Imprimir DANFE** aparece em toda NFS-e nacional completada:

- **Sem chave**: consulta a Sefin pela DPS, sem retransmitir. Use quando o envio
  ficou sem resposta.
- **Com chave**: pergunta se deve consultar a situação antes de gerar o PDF.
- **Cancelada ou substituída**: gera o DANFSe com a marca d'água da situação.

## Preenchimento da nota

Antes de completar a NFS-e, confira os campos abaixo.

| Campo | Como preencher |
|---|---|
| Destinatário do serviço | Selecione **Próprio tomador** quando o tomador também for o destinatário. A versão 1.02 exige essa informação mesmo sem o grupo IBS/CBS. Na 1.01 ela integra o grupo. A emissão para outro destinatário ainda está bloqueada. |
| Uso ou consumo pessoal | Indique **Sim** ou **Não** de acordo com a operação quando declarar IBS/CBS. |
| Indicador da operação IBS/CBS | Escolha o código de seis posições de acordo com a natureza e o local do fornecimento. Na 1.02, deixe vazio se a CST vedar o grupo de tributação, conforme E0859 e E0860. Na 1.01, use um código também previsto no Anexo C. |

A lista de operações usa os 28 códigos marcados para NFS-e no Anexo VII
1.03.00. A NBS sozinha não determina o código. O Anexo VIII apresenta
correlações para orientar a escolha. Códigos exclusivos do Anexo C antigo
não estão na lista. Se a operação não estiver representada, não escolha um
código aproximado.

A DPS lê a CST e a classificação tributária dos detalhes de IBS/CBS da nota.
Verifique a definição de impostos e a competência antes da emissão. O plugin
não recalcula os tributos. Para a versão 1.02, a implementação exige os
detalhes de IBS/CBS de prestador não optante pelo Simples como precaução.
Essa restrição pode bloquear operações dispensadas. A ausência do grupo nos
demais casos não comprova dispensa fiscal. Verifique o enquadramento da
operação e os prazos aplicáveis.

## Limites e validação

- A emissão cobre a finalidade regular (`finNFSe=0`). Na versão 1.02,
  a finalidade fica em `infDPS`. Na versão 1.01, fica em `infDPS/IBSCBS`.
  Os XSDs utilizados não aceitam as finalidades de crédito ou débito.
- Não use este fluxo para operações que exigem grupos especiais, como
  diferimento, tributação regular adicional, imóveis ou compras governamentais.
  O plugin verifica parte das incompatibilidades, sem reproduzir todas as
  regras de negócio da Sefin.
- O plugin valida a DPS e o pedido de cancelamento antes da assinatura.
  Para a série da DPS 1.01, o validador ajusta somente em memória a expressão
  regular com âncoras que o JAXP interpreta literalmente. A validação local
  não confirma a autorização pela Sefin.

## Referências oficiais

- [Portal Nacional da NFS-e — documentação de produção e Anexos I e C](https://www.gov.br/nfse/pt-br/biblioteca/documentacao-tecnica/documentacao-atual)
- [Manual dos Municípios, API do Emissor Público 1.3 — endereços da Sefin](https://www.gov.br/nfse/pt-br/biblioteca/documentacao-tecnica/documentacao-atual/manual-municipios-emissor-publico-api-adn-snnfs-e-v1-3-20261214.pdf/@@display-file/file)
- [XSD 1.02 de 08/12/2026](https://www.gov.br/nfse/pt-br/biblioteca/documentacao-tecnica/documentacao-atual/esquemas-xsd-v1.02-20261208.zip/@@download/file)
- [Anexo VII — indicador da operação](https://www.gov.br/nfse/pt-br/biblioteca/documentacao-tecnica/rtc/anexovii-indop_ibscbs_v1-03-00-nt009.xlsx/@@download/file)
- [Anexo VIII — correlação](https://www.gov.br/nfse/pt-br/biblioteca/documentacao-tecnica/rtc/anexo_viii-tabela-correlacao-v01-02-00-20261026.xlsx/@@download/file)
