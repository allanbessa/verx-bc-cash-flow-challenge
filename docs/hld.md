# Arquitetura de Soluções - HLD

## 1. Capacidades de negócio

```mermaid
flowchart TD
    A["Gestão do fluxo de caixa"]
    A --> B["Gestão de lançamentos"]
    A --> C["Consolidação financeira"]
    A --> D["Consulta financeira"]

    B --> B1["Registrar"]
    B --> B2["Consultar"]
    B --> B3["Retificar"]

    C --> C1["Apurar créditos"]
    C --> C2["Apurar débitos"]
    C --> C3["Calcular saldo"]

    D --> D1["Consultar saldo"]
    D --> D2["Acompanhar fluxo de caixa"]

    classDef principal fill:#17365d,color:#fff,stroke:#17365d
    classDef capacidade fill:#245985,color:#fff,stroke:#245985
    classDef atividade fill:#e8eef5,color:#17365d,stroke:#a8bcd0

    class A principal
    class B,C,D capacidade
    class B1,B2,B3,C1,C2,C3,D1,D2 atividade
```

| Capacidade | Objetivo | Requisitos |
|---|---|---|
| Gestão de lançamentos | Controlar os registros de créditos e débitos. | RF01, RF02, RF03 |
| Consolidação financeira | Apurar as movimentações e o saldo diário. | RF04 |
| Consulta financeira | Disponibilizar a posição financeira consolidada ao comerciante. | RF05 |

## 2. Domínios funcionais

```mermaid
flowchart TB
    A["Gestão do fluxo de caixa"]

    A --- B["Lançamentos financeiros"]
    A --- C["Consolidação financeira"]

    B --- B1["Registro e consulta"]
    B --- B2["Retificação"]
    B --- B3["Integridade do histórico"]

    C --- C1["Apuração de movimentações"]
    C --- C2["Cálculo do saldo"]
    C --- C3["Consulta do consolidado"]

    classDef principal fill:#17365d,color:#fff,stroke:#17365d
    classDef domínio fill:#245985,color:#fff,stroke:#245985
    classDef responsabilidade fill:#e8eef5,color:#17365d,stroke:#a8bcd0

    class A principal
    class B,C domínio
    class B1,B2,B3,C1,C2,C3 responsabilidade
```

| Domínio | Responsabilidade | Requisitos |
|---|---|---|
| Lançamentos financeiros | Registro, consulta e retificação das movimentações, preservando o histórico financeiro. | RF01, RF02, RF03 |
| Consolidação financeira | Apuração das movimentações e disponibilização do saldo diário consolidado. | RF04, RF05 |

A separação dos domínios considera a necessidade de manter o registro de lançamentos operacional, independentemente da disponibilidade do consolidado (RNF01).

## 3. Arquitetura-Alvo (To-Be)

### 3.1. Avaliação das alternativas

| Alternativa | Benefícios | Limitações |
|---|---|---|
| Monólito tradicional | Simplicidade e menor custo operacional. | Maior compartilhamento de recursos e falhas. |
| Monólito modular | Separação lógica das responsabilidades. | Implantação conjunta e menor isolamento de falhas. |
| Microsserviços | Independência operacional e de escalabilidade. | Maior complexidade de integração e operação. |

### 3.2. Arquitetura proposta

Com ênfase nos requisitos RNF01 (Resiliência), RNF02 (Escalabilidade) e RNF03 (Confiabilidade), sugere-se uma arquitetura composta por dois serviços independentes, com persistência segregada e comunicação assíncrona orientada a eventos (EDA).

A separação permite dimensionar os serviços de forma independente, uma vez que o volume de consultas ao consolidado pode ser diferente do de lançamentos, como também, reduz o impacto a falhas. As movimentações não dependem da disponibilidade do serviço de consolidação.

Entretanto, essa arquitetura tem uma complexidade maior face à monolítica, devido a necessidade de assegurar a entrega dos eventos, a consistência entre bases de dados distintas e o monitoramento do processamento distribuído entre os serviços.

```mermaid
block-beta
    columns 5

    space:2 U["Comerciante"] space:2

    space:5

    L["Serviço de lançamentos"] space M["Mensageria"] space C["Serviço de consolidação"]

    space:5

    BL[("Base de lançamentos")] space:3 BC[("Base do consolidado")]

    U -- "Lançamentos" --> L
    U -- "Consultas" --> C

    L -- "Publicação assíncrona" --> M
    M -- "Eventos" --> C

    L --> BL
    C --> BC

    style U fill:#17365d,color:#fff,stroke:#17365d
    style L fill:#245985,color:#fff,stroke:#245985
    style C fill:#245985,color:#fff,stroke:#245985
    style M fill:#a16b20,color:#fff,stroke:#a16b20
    style BL fill:#e8eef5,color:#17365d,stroke:#a8bcd0
    style BC fill:#e8eef5,color:#17365d,stroke:#a8bcd0
```

A arquitetura será implantada na AWS, na região de São Paulo (sa-east-1), utilizando serviços gerenciados, com distribuição dos recursos entre duas zonas de disponibilidade.

A visão de implantação e os componentes tecnológicos estão representados no [Diagrama de Deployment](diagrams/images/deployment.svg).

## 4. Integração entre serviços

### 4.1. Comunicação assíncrona

A comunicação entre os serviços será assíncrona por meio de mensageria a fim de evitar que os lançamentos dependam da disponibilidade do consolidado (RNF01).

Em caso de indisponibilidade do consolidado, os eventos pendentes deverão ser preservados para processamento após o restabelecimento do serviço (RNF09).

Nesse sentido, poderão existir inconsistências eventuais por conta da diferença temporária entre os lançamentos registrados e o saldo consolidado.

### 4.2. Confiabilidade na publicação de eventos

A fim de evitar divergências entre a gravação de um lançamento e a publicação do respectivo evento, será adotado o padrão Transactional Outbox.

O lançamento e o evento serão persistidos na mesma transação. Um processo independente será responsável pela publicação dos eventos pendentes na mensageria.

Em caso de falha na publicação, o evento permanecerá armazenado para uma nova tentativa.

A adoção desse padrão contribui para o atendimento dos requisitos RNF01 (Resiliência), RNF04 (Integridade) e RNF09 (Recuperabilidade), tendo como contrapartida a necessidade de manter uma tabela de eventos e um processo responsável pela publicação.

```mermaid
%%{init: {"flowchart": {"curve": "stepBefore", "nodeSpacing": 50, "rankSpacing": 50}}}%%

flowchart TD
    L["Serviço de lançamentos"]

    subgraph DB["Base de lançamentos"]
        subgraph TX["Transação única"]
            T1[("Lançamentos")]
            T2[("Outbox")]
        end
    end

    P["Publicador de eventos"]
    M["Mensageria"]
    C["Serviço de consolidação"]

    L --> T1
    L --> T2
    T2 -->|Leitura de eventos pendentes| P
    P -->|Publicação| M
    M -->|Eventos| C

    classDef servico fill:#245985,color:#fff,stroke:#245985
    classDef dados fill:#e8eef5,color:#17365d,stroke:#a8bcd0
    classDef integracao fill:#a16b20,color:#fff,stroke:#a16b20

    class L,P,C servico
    class T1,T2 dados
    class M integracao

    style DB fill:transparent,stroke:#8492a6
    style TX fill:transparent,stroke:#26866b,stroke-dasharray:5 3
```

### 4.3. Idempotência

No cenário de repetição de requisições e reentrega de eventos, serão adotados mecanismos de idempotência nos dois serviços.

No serviço de lançamentos, será utilizada uma chave de idempotência para identificar requisições repetidas e evitar registros financeiros duplicados.

No serviço de consolidação, cada evento terá um identificador único. O registro do evento processado e a atualização do saldo ocorrerão na mesma transação, evitando que uma nova entrega altere o saldo novamente.

Essa abordagem contribui para o atendimento do RNF04 (Integridade) e para a mitigação dos riscos R03 (Duplicidade Registros) e R05 (Divergência Lançamentos).

### 4.4. Consistência eventual

A comunicação assíncrona entre os serviços admite uma diferença temporária entre os lançamentos registrados e o saldo consolidado.

Considerando que a solução tem como finalidade o controle financeiro, sem movimentação efetiva de dinheiro, entende-se que essa defasagem pode ser aceitável para o negócio.

Adota-se como meta inicial um intervalo de até 5 segundos para atualização do consolidado em condições normais de operação (RNF06).

Para evitar interpretações incorretas do saldo, o relatório deverá apresentar a data e hora da última atualização do consolidado.

Em situações de indisponibilidade, a atualização ocorrerá após a recuperação do serviço e o processamento dos eventos pendentes.

### 4.5. Retentativas e reprocessamento

Falhas transitórias no processamento dos eventos serão tratadas por meio de retentativas automáticas, com intervalos progressivos entre as tentativas (backoff), evitando sobrecarregar os serviços durante uma falha.

Eventos com falhas persistentes serão encaminhados para uma Dead Letter Queue (DLQ), permitindo a análise da causa e posterior reprocessamento.

O reprocessamento deverá respeitar os controles de idempotência, evitando duplicidade de informações financeiras.

Essa abordagem atende aos requisitos RNF04 (Integridade) e RNF09 (Recuperabilidade) e contribui para a mitigação dos riscos R03 (Duplicidade Registros) e R05 (Divergência Lançamentos).

```mermaid
%%{init: {"flowchart": {"curve": "stepBefore", "nodeSpacing": 35, "rankSpacing": 35}}}%%

flowchart TB
    A["Receber evento"]
    B["Processar evento"]

    D["Confirmar<br/>processamento"]
    E["Retentar<br/>com backoff"]
    F["Dead Letter Queue"]
    G["Analisar e<br/>reprocessar"]

    A --> B

    B -->|Sucesso| D
    B -->|Falha recuperável| E
    B -->|Falha persistente| F

    F --> G

    classDef servico fill:#245985,color:#fff,stroke:#245985
    classDef fila fill:#a16b20,color:#fff,stroke:#a16b20
    classDef sucesso fill:#267568,color:#fff,stroke:#267568

    class A,B,E,G servico
    class F fila
    class D sucesso
```

## 5. Segurança e proteção de dados

### 5.1. Identidade e controle de acesso

### 5.1. Identidade e controle de acesso

A autenticação será centralizada pelo Amazon Cognito (User Pool), utilizando OpenID Connect (OIDC) e OAuth 2.0 para autorização de acesso às APIs.

O frontend utilizará o token de acesso JWT nas requisições ao Amazon API Gateway (Regional REST API), responsável pela validação dos tokens por meio do JWT Authorizer.

As permissões deverão respeitar o princípio do menor privilégio, restringindo o acesso de usuários e serviços às operações necessárias.

### 5.2. Segurança das integrações

### 5.2. Segurança das integrações

A proteção dos endpoints públicos será realizada por meio do AWS WAF, utilizando uma Web ACL regional compartilhada entre o Amazon Cognito e o Amazon API Gateway.

A escolha da REST API considera a integração nativa com o AWS WAF, apesar do maior custo em relação à HTTP API.

O acesso aos serviços será realizado por meio do VPC Link V2, integrado a um Application Load Balancer interno, evitando a exposição direta das aplicações à internet.

| Controle | Aplicação |
|---|---|
| TLS 1.2 ou superior | Criptografia das comunicações entre os componentes. |
| AWS WAF | Proteção contra requisições maliciosas e acessos abusivos. |
| API Gateway | Controle de acesso às APIs e limitação de requisições. |
| VPC Link V2 | Integração privada entre o API Gateway e o balanceador interno. |
| Segmentação de rede | Sub-redes privadas e Security Groups segregados. |
| Credenciais segregadas | Cada serviço terá credenciais e permissões próprias. |
| Validação de entrada | Validar os dados recebidos pelas APIs. |

A utilização de uma única Web ACL reduz o custo e simplifica a administração das regras de segurança. Em contrapartida, as regras deverão ser compatíveis com os dois serviços protegidos e validadas antes da aplicação em produção.

### 5.3. Proteção dos dados

### 5.3. Proteção dos dados

As bases de dados, backups e mensagens persistidas deverão ser criptografados em repouso, utilizando AES-256 ou mecanismo equivalente.

O AWS KMS será utilizado para o gerenciamento das chaves criptográficas e o AWS Secrets Manager para o gerenciamento das credenciais e segredos das aplicações.

O acesso às chaves e credenciais deverá respeitar políticas de menor privilégio, segregação e rotação.

### 5.4. Privacidade e LGPD

Considerando a finalidade da solução, deverão ser coletados apenas os dados pessoais necessários ao controle financeiro.

| Medida | Objetivo |
|---|---|
| Minimização de dados | Evitar a coleta desnecessária de informações pessoais. |
| Retenção de dados | Definir prazos conforme a finalidade e as obrigações legais aplicáveis. |
| Proteção dos logs | Evitar a exposição de dados pessoais, tokens e credenciais. |
| Auditoria | Rastrear acessos e operações sobre os registros financeiros. |
| Exclusão ou anonimização | Atender às solicitações dos titulares, respeitando as obrigações legais de retenção. |

As medidas propostas contribuem para o atendimento do RNF07 (Segurança) e para a mitigação do risco R06 (Acesso indevido Dados).

## 6. Escalabilidade e resiliência

| Estratégia | Justificativa | Requisitos |
|---|---|---|
| Escalabilidade horizontal | Aumentar a capacidade de cada serviço conforme sua demanda, sem dimensionar toda a solução. | RNF02, RNF03 |
| Balanceamento de carga | Distribuir as requisições entre as instâncias disponíveis. | RNF02, RNF03, RNF05 |
| Redundância | Distribuir instâncias e recursos entre zonas de disponibilidade, reduzindo pontos únicos de falha. | RNF01, RNF09 |
| Isolamento de recursos | Evitar que a sobrecarga do consolidado comprometa o serviço de lançamentos. | RNF01 |
| Otimização de consultas | Utilizar saldos previamente consolidados e índices por data, evitando cálculos a cada requisição. | RNF02, RNF05 |
| Backup e recuperação | Prever mecanismos de restauração dos dados e validar periodicamente sua recuperação. | RNF04, RNF09 |

O dimensionamento deverá ser validado por testes de carga, considerando o pico de 50 requisições por segundo e o limite de 5% de falhas estabelecido no desafio.

Os serviços serão executados em containers por meio do Amazon ECS com AWS Fargate, inicialmente com duas tasks por serviço, distribuídas entre duas zonas de disponibilidade.

As imagens dos containers serão armazenadas em repositórios privados no Amazon ECR.

A persistência será realizada em dois bancos Amazon RDS PostgreSQL independentes, com configuração Multi-AZ.

A infraestrutura utilizará sub-redes privadas para as aplicações e bancos de dados, Security Groups segregados e saída controlada por meio de NAT Gateways.

## 7. Monitoramento e observabilidade

O monitoramento deverá permitir a identificação de falhas, problemas de desempenho e divergências no processamento dos lançamentos.

| Indicador | Meta ou condição de alerta |
|---|---|
| Disponibilidade dos serviços | Alerta em caso de indisponibilidade. |
| Taxa de requisições ao consolidado | Monitoramento do pico de 50 req/s. |
| Taxa de falhas no consolidado | Alerta ao atingir 5% durante o pico. |
| Latência das consultas (P95) | Superior a 500 ms. |
| Atraso na consolidação | Superior a 5 segundos em operação normal. |
| Eventos pendentes na Outbox | Crescimento contínuo ou atraso na publicação. |
| Mensagens pendentes na mensageria | Crescimento contínuo da fila. |
| Mensagens na DLQ | Presença de eventos não processados. |
| Consumo de recursos | Saturação de CPU, memória ou conexões. |

O Amazon CloudWatch será utilizado para centralização dos logs, métricas, dashboards e alertas operacionais, incluindo o acompanhamento das requisições bloqueadas pelo AWS WAF e dos erros registrados no API Gateway.

Os serviços deverão disponibilizar logs estruturados, métricas e rastreamento distribuído, utilizando identificadores de correlação para acompanhar o processamento dos lançamentos.

Essa estratégia atende ao RNF08 (Observabilidade) e auxilia na verificação dos demais requisitos não funcionais.

## 8. Estimativa de custos

Para fins de estimativa, considera-se a infraestrutura AWS na região de São Paulo (sa-east-1), utilizando serviços gerenciados.

Premissas de dimensionamento:

- Ambiente de produção operando 24x7 (730 horas/mês).
- Duas zonas de disponibilidade.
- Duas tasks Fargate por serviço.
- 0,5 vCPU e 1 GB de memória por task.
- Dois bancos PostgreSQL independentes (Multi-AZ).
- 20 GB de armazenamento por banco.
- Cenário inicial de 1 milhão de requisições às APIs por mês.
- Até 100 mil requisições adicionais de autenticação por mês.
- Uma Web ACL regional com 5 a 10 regras ou grupos de regras.
- Entre 10 e 20 GB de imagens de containers no ECR.
- Baixo volume de usuários, dentro da franquia gratuita
  aplicável ao Amazon Cognito.

| Recurso | Tecnologia | Custo mensal (USD) |
|---|---|---:|
| Processamento | ECS + Fargate | 124 |
| Persistência | RDS PostgreSQL (db.t4g.small) | 220 - 240 |
| Mensageria | SQS + DLQ | 2 - 8 |
| Exposição das APIs | API Gateway Regional REST API | 4,25 |
| Balanceamento | Application Load Balancer | 30 - 45 |
| Rede | NAT Gateway (2 unidades) | 145 - 160 |
| Identidade | Amazon Cognito | 0 |
| Observabilidade | Amazon CloudWatch | 20 - 40 |
| Segurança | KMS + Secrets Manager | 5 - 15 |
| Proteção das aplicações | AWS WAF + Web ACL | 11 - 16 |
| Registro de containers | Amazon ECR | 1 - 2 |
| Transferência de dados e custos complementares | AWS | 5 - 20 |
| **Total estimado (aproximado)** | | **567 - 675** |

Não estão previstos custos adicionais de licenciamento de software proprietário.

Os valores são referenciais, considerando preços sob demanda e premissas de dimensionamento de dezembro de 2026, sem impostos, descontos contratuais ou custos de suporte.

Não foram considerados custos de hospedagem do frontend ou funcionalidades premium de segurança.

O dimensionamento deverá ser validado por testes de capacidade e revisto conforme o volume real de utilização.

Referências:

- https://calculator.aws/
- https://aws.amazon.com/api-gateway/pricing/
- https://aws.amazon.com/waf/pricing/
- https://aws.amazon.com/ecr/pricing/

## 9. Considerações operacionais e evolução

A arquitetura exigirá acompanhamento de eventos pendentes, tratamento de falhas e conciliação entre os lançamentos e o saldo consolidado pelas áreas responsáveis.

Não foi considerada uma arquitetura de transição, uma vez que o desafio não apresenta um cenário de migração ou substituição de sistemas legados (greenfield).

Como evolução, poderá ser considerado o atendimento a múltiplos comerciantes e a integração com outros sistemas financeiros.