# Levantamento e Refinamento de Requisitos

## 1. Contexto e objetivo

Definir uma arquitetura para o controle do fluxo de caixa de um comerciante a fim de permitir o registro de créditos e débitos, além da consulta do saldo diário consolidado.

## 2. Escopo da solução

- Registro e consulta de lançamentos de crédito e débito.
- Correção de lançamentos financeiros.
- Consolidação diária das movimentações.
- Consulta do saldo diário consolidado.
- Tratamento de falhas na integração entre os serviços.

## 3. Premissas

Considerando as informações disponíveis no desafio,
foram adotadas as seguintes premissas:

- Atendimento a um único comerciante.
- Lançamentos destinados ao controle financeiro, sem movimentação efetiva de dinheiro.
- Cenário sem integração ou migração de sistemas legados.

## 4. Requisitos funcionais

| ID | Requisito | Descrição |
|---|---|---|
| RF01 | Registrar lançamento | Registrar créditos e débitos. |
| RF02 | Consultar lançamentos | Consultar movimentações por período. |
| RF03 | Retificar lançamento | Permitir a correção de registros incorretos sem perder o histórico. |
| RF04 | Consolidar movimentações | Apurar os créditos, débitos e saldo diário. |
| RF05 | Consultar consolidado | Consultar o saldo consolidado por data. |

## 5. Requisitos não funcionais

| ID | Categoria | Descrição |
|---|---|---|
| RNF01\* | Resiliência | Manter o serviço de lançamentos operacional durante a indisponibilidade do consolidado. |
| RNF02\* | Escalabilidade | Suportar 50 requisições por segundo no consolidado em períodos de pico. |
| RNF03\* | Confiabilidade | Admitir no máximo 5% de falhas nas requisições ao consolidado durante o pico. |
| RNF04 | Integridade | Evitar a perda ou duplicidade de registros financeiros confirmados nos cenários de falha considerados. |
| RNF05 | Desempenho | Adotar como meta inicial um tempo de resposta P95 de até 500 ms para consultas. |
| RNF06 | Consistência | Adotar como meta inicial um intervalo de até 5 segundos entre o lançamento e sua consolidação, em condições normais de operação. |
| RNF07 | Segurança | Controlar o acesso aos serviços e proteger os dados em trânsito e em repouso. |
| RNF08 | Observabilidade | Monitorar a disponibilidade, o desempenho e as falhas dos serviços. |
| RNF09 | Recuperabilidade | Recuperar o processamento das informações pendentes após uma falha. |

\*Requisitos não funcionais provenientes do desafio. Os demais resultam do refinamento da solução. 

## 6. Priorização dos requisitos

Por meio do método MoSCoW:

| Prioridade | Requisitos | Justificativa |
|---|---|---|
| Must Have | RF01, RF04, RF05, RNF01, RNF02, RNF03, RNF04, RNF07, RNF08, RNF09 | Atender ao objetivo principal do desafio, mantendo a integridade, segurança e continuidade dos serviços. |
| Should Have | RF02, RF03, RNF05, RNF06 | Facilitar o controle financeiro e a operação dos serviços. |
| Could Have | Exportação de relatórios | Possível evolução conforme necessidade do comerciante. |
| Won't Have | Processamento de pagamentos e integração bancária | Não fazem parte do problema de negócio apresentado. |

## 7. Riscos e estratégias de mitigação

| ID | Risco | Probabilidade\* | Impacto\* | Mitigação |
|---|---|---|---|---|
| R01 | Falha no consolidado afetar o serviço de lançamentos | Média | Alto | Eliminar a dependência operacional entre os serviços. |
| R02 | Perda de registros financeiros confirmados | Média | Crítico | Garantir a persistência dos registros antes de confirmar o lançamento. |
| R03 | Duplicidade de registros ou processamento | Média | Alto | Identificar operações repetidas e impedir efeitos financeiros duplicados. |
| R04 | Sobrecarga do consolidado em períodos de pico | Média | Alto | Dimensionar o serviço e validar sua capacidade de atendimento. |
| R05 | Divergência entre lançamentos e saldo consolidado | Média | Alto | Prever mecanismos de identificação, correção e reprocessamento. |
| R06 | Acesso indevido aos dados financeiros | Média | Alto | Restringir o acesso e proteger as informações armazenadas e trafegadas. |
| R07 | Complexidade excessiva da solução | Média | Médio | Avaliar o custo e a necessidade de cada componente arquitetural. |

\*Avaliações qualitativas devido à ausência de dados históricos.