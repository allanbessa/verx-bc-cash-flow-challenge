# Levantamento e Refinamento de Requisitos

## 1. Contexto e objetivo
Definir uma arquitetura que atenda a necessidade de controle de fluxo de caixa a fim de permitir os registros de crédito e débito, além de uma consulta do saldo diário consolidado

Deve-se considerar a escalabilidade, segurança, resiliência e integridade das informações financeiras, garantindo a independência operacional do serviço de lançamentos em relação ao serviço de consolidação.

## 2. Escopo da solução
- Registro de lançamentos de crédito e débito.
- Consulta de lançamentos financeiros.
- Consolidação diária das movimentações.
- Consulta do saldo diário consolidado.
- Tratamento de falhas de integração entre os serviços.

## 3. Premissas
A fim de delimitar o escopo, até pela ausência de maiores detalhes no documento, foram adotadas as seguintes premissas:
- Solução atenderá a um único comerciante.
- Os lançamentos representam registros financeiros, sem movimentações em dinheiro.
- Solução deverá ser desenvolvida sem sistemas legados.

## 4. Requisitos funcionais

| ID | Requisito | Descrição |
|---|---|---|
| RF01 | Registrar lançamento | Registrar créditos e débitos. |
| RF02 | Consultar lançamentos | Consultar movimentações por período. |
| RF03 | Corrigir lançamento | Preservar o histórico financeiro. |
| RF04 | Consolidar movimentações | Apurar os valores diariamente. |
| RF05 | Consultar consolidado | Consultar o saldo diário. |

## 5. Requisitos não funcionais

| ID | Categoria | Descrição |
|---|---|---|
| RNF01 | Resiliência | Garantir a continuidade do serviço de lançamentos em caso de indisponibilidade do consolidado. |
| RNF02 | Escalabilidade | Suportar 50 requisições por segundo no serviço de consolidado em períodos de pico. |
| RNF03 | Confiabilidade | Admitir no máximo 5% de falhas nas requisições ao consolidado durante o pico. |
| RNF04 | Integridade | Não admitir perda ou duplicidade de lançamentos financeiros confirmados nos cenários de falha previstos. |
| RNF05 | Desempenho | Garantir tempo de resposta de até 500 ms no percentil 95 (P95), em condições normais de operação. |
| RNF06 | Consistência | Atualizar o consolidado em até 5 segundos após o registro do lançamento, em condições normais de operação. |
| RNF07 | Segurança | Garantir autenticação, autorização e criptografia dos dados em trânsito e em repouso. |
| RNF08 | Observabilidade | Disponibilizar métricas, logs, rastreamento e alertas operacionais. |
| RNF09 | Recuperabilidade | Permitir a recuperação dos serviços e o reprocessamento de informações pendentes após falhas. |

Os requisitos RNF01 a RNF03 foram extraídos do desafio. Os demais foram identificados durante o refinamento arquitetural e estão sujeitos à validação do cliente/negócio.

## 6. Priorização dos requisitos

A priorização (método MoSCoW) considera a criticidade para o negócio, a integridade das informações financeiras e os requisitos estabelecidos no desafio.

| Prioridade | Requisitos | Justificativa |
|---|---|---|
| Must Have | RF01, RF04, RF05, RNF01, RNF02, RNF03, RNF04, RNF07, RNF09 | Essenciais para o funcionamento, segurança, integridade e continuidade da solução. |
| Should Have | RF02, RF03, RNF05, RNF06, RNF08 | Complementam a solução, melhorando a experiência de uso e a eficiência operacional. |
| Could Have | Exportação de relatórios e integração com sistemas externos. | Possíveis evoluções da solução. |
| Won't Have | Processamento de pagamentos e integração bancária. | Fora do escopo atual. |

## 7. Riscos e estratégias de mitigação

| ID | Risco | Probabilidade | Impacto | Mitigação |
|---|---|---|---|---|
| R01 | Indisponibilidade do serviço de consolidação | Média | Alto | Desacoplamento entre os serviços e processamento assíncrono. |
| R02 | Perda de registros financeiros | Baixa | Crítico | Persistência transacional, mecanismos de recuperação e backup. |
| R03 | Duplicidade de lançamentos ou processamento | Média | Alto | Controle de idempotência. |
| R04 | Sobrecarga durante períodos de pico | Média | Alto | Escalabilidade horizontal e testes de capacidade. |
| R05 | Divergência entre lançamentos e saldo consolidado | Média | Alto | Monitoramento de inconsistências e mecanismos de reprocessamento. |
| R06 | Exposição ou acesso indevido a dados | Média | Alto | Controle de acesso, criptografia e auditoria. |
| R07 | Complexidade arquitetural desproporcional ao negócio | Média | Médio | Adoção de padrões e tecnologias compatíveis com os requisitos. |

A classificação dos riscos é preliminar e deverá ser reavaliada conforme a evolução da arquitetura.