# Arquitetura de Soluções - HLD

## 1. Capacidades de negócio

O comerciante precisa registrar suas movimentações e acompanhar a posição financeira ao longo dos dias. Identifiquei três capacidades para atender a essa necessidade: gestão dos lançamentos, consolidação e consulta financeira.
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

As três capacidades podem ser atendidas por dois domínios. O primeiro é responsável pelo histórico dos lançamentos; o segundo, pela apuração e consulta do saldo. Não vejo necessidade de um domínio exclusivo para consulta financeira neste cenário.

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
| Monólito tradicional | Implantação e operação mais simples. | Maior compartilhamento de recursos e impacto de falhas. |
| Monólito modular | Separação lógica das responsabilidades. | Implantação conjunta e menor isolamento de falhas. |
| Microsserviços | Implantação e dimensionamento independentes. | Mais esforço de integração e operação. |

### 3.2. Arquitetura proposta

O ponto determinante para a escolha da arquitetura não foi o pico de 50 requisições por segundo. Esse volume, por si só, não justificaria uma arquitetura distribuída. O que pesou na decisão foi a necessidade de continuar registrando lançamentos mesmo quando o consolidado estiver indisponível (RNF01).

Os dois serviços independentes foram estabelecidos, cada um com sua base de dados, integrados por eventos (EDA). Dessa forma, a capacidade de cada serviço pode ser ajustada conforme sua demanda, sem que seja necessário escalar toda a aplicação (RNF02 e RNF03).

Em contrapartida, teremos que lidar com a entrega dos eventos, a diferença temporária entre as bases e o monitoramento de uma aplicação distribuída. São responsabilidades que seriam mais simples em um monólito.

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

A arquitetura será implantada na AWS, na região de São Paulo (sa-east-1) com serviços gerenciados, distribuição dos recursos entre duas zonas de disponibilidade.

Visão de implantação e componentes tecnológicos: [Diagrama de Deployment](diagrams/images/deployment.svg).

## 4. Integração entre serviços

### 4.1. Comunicação assíncrona

O serviço de lançamentos não precisa aguardar a atualização do saldo para confirmar uma operação. A comunicação com o consolidado ocorrerá por meio de uma fila Amazon SQS Standard.

Caso o consolidado fique indisponível, os eventos pendentes poderão ser processados após o seu retorno. Durante esse intervalo, o comerciante poderá continuar registrando movimentações, mas o saldo apresentado poderá estar desatualizado (RNF01 e RNF09).

### 4.2. Confiabilidade na publicação de eventos

Existe um risco entre a gravação do lançamento e a publicação do evento. Se o lançamento for confirmado e o evento não for publicado, o saldo consolidado ficará incorreto até que a situação seja tratada.

Portanto, o Transactional Outbox foi adotado. O lançamento e o evento correspondente são gravados na mesma transação. Um publicador do serviço de lançamentos lê os eventos pendentes e os envia à fila. Se a publicação falhar, o evento permanece na Outbox para nova tentativa.

A solução exige uma tabela adicional e um processo de publicação, mas evita depender da disponibilidade da mensageria no momento da gravação do lançamento (RNF04).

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

A duplicidade pode ocorrer tanto na API de lançamentos quanto no consumo dos eventos. Por exemplo, uma requisição pode ser repetida após um timeout, mesmo que o lançamento já tenha sido registrado. Para esse caso, será utilizada uma chave de idempotência.

No consolidado, o controle será feito pelo identificador único do evento. A atualização do saldo e o registro desse identificador ocorrerão na mesma transação. Se o evento chegar novamente, não deverá produzir um novo efeito financeiro.

Essa abordagem contribui para o atendimento do RNF04 (Integridade) e para a mitigação dos riscos R03 (Duplicidade Registros) e R05 (Divergência Lançamentos).

### 4.4. Consistência eventual

Como não há movimentação efetiva de dinheiro neste cenário, considera-se aceitável uma pequena diferença de tempo entre o registro de um lançamento e a sua consolidação. A proposta inicial é de até 5 segundos em condições normais de operação (RNF06).

O relatório deverá informar a data e hora da última atualização. Se houver indisponibilidade, o saldo será atualizado à medida que os eventos pendentes forem processados após a recuperação do serviço.

### 4.5. Retentativas e reprocessamento

Nem toda falha de processamento requer intervenção manual. Para erros transitórios, serão feitas novas tentativas com intervalos progressivos (backoff). Isso evita insistir continuamente em um serviço que está com problemas.

Caso o limite de tentativas seja excedido, a mensagem será encaminhada à Dead Letter Queue (DLQ). A causa da falha deverá ser analisada antes do reprocessamento, mantendo os controles de idempotência.

O objetivo é recuperar o processamento sem perder registros nem contabilizar uma movimentação duas vezes (RNF04 e RNF09; riscos R03 e R05).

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

O Amazon Cognito (User Pool) será o provedor de identidade, com OIDC para autenticação e OAuth 2.0 para autorização. Após a autenticação, o frontend utiliza o token de acesso JWT nas chamadas ao API Gateway (Regional REST API), que valida o token por meio do JWT Authorizer.

Tanto os usuários quanto os serviços terão apenas as permissões necessárias às suas responsabilidades, seguindo o princípio do menor privilégio.

### 5.2. Segurança das integrações

Os pontos de entrada públicos são o Cognito e o API Gateway. Para protegê-los, optei por uma Web ACL regional do AWS WAF, associada ao User Pool e ao estágio da REST API. A escolha de REST API, em vez de HTTP API, está relacionada à integração direta com o WAF.

Neste cenário, uma única Web ACL reduz o custo e o trabalho de administração. Porém, uma regra inadequada pode afetar tanto o login quanto o acesso às APIs. As regras precisam ser compatíveis com ambos e testadas antes de serem ativadas em produção.

O API Gateway acessa as aplicações por meio do VPC Link V2 e de um ALB interno. As aplicações e as bases ficam em sub-redes privadas, com Security Groups segregados. O acesso à mensageria também é restrito por permissões de serviço. As credenciais de um serviço não devem permitir acesso à base do outro.

As comunicações utilizarão TLS 1.2 ou superior. O API Gateway também será utilizado para limitar requisições, enquanto as aplicações validarão os dados recebidos.

### 5.3. Proteção dos dados

Além da criptografia em trânsito, os dados das bases, backups e mensagens persistidas deverão ser criptografados em repouso (AES-256 ou equivalente).

O AWS KMS gerencia as chaves criptográficas e o Secrets Manager as credenciais e os segredos das aplicações. O acesso a esses recursos será segregado, com políticas de menor privilégio e rotação.

### 5.4. Privacidade e LGPD

Como a finalidade é o controle financeiro, não há motivo para coletar dados pessoais além dos necessários a essa atividade. Os prazos de retenção ainda precisam ser definidos conforme a finalidade do tratamento e as obrigações legais aplicáveis.

Os logs não deverão expor informações pessoais, tokens ou credenciais. A auditoria deverá permitir rastrear os acessos e as operações sobre os lançamentos. Solicitações de exclusão ou anonimização deverão ser tratadas sem descumprir as obrigações legais de retenção.

Os controles da seção 5 estão relacionados ao RNF07 e ao risco R06.

## 6. Escalabilidade e resiliência

A proposta inicial é executar cada serviço no Amazon ECS com AWS Fargate, com duas tasks distribuídas entre duas zonas de disponibilidade. As imagens dos containers ficarão em repositórios privados do Amazon ECR.

O ALB distribuirá as requisições entre as tasks disponíveis. Cada serviço poderá escalar horizontalmente conforme sua carga, evitando que a demanda de consultas ao consolidado determine o dimensionamento dos lançamentos. As bases Amazon RDS PostgreSQL são independentes, ambas com configuração Multi-AZ. A rede terá sub-redes privadas para as aplicações e os bancos, Security Groups segregados e saída controlada via NAT Gateways.

No consolidado, a consulta deverá utilizar o saldo já apurado e índices por data, em vez de recalcular as movimentações a cada requisição. Também será necessário prever backups e testar periodicamente a restauração dos dados.

A redundância entre zonas reduz o impacto de falhas locais, mas não cobre a indisponibilidade de toda a região. As duas tasks por serviço são um ponto de partida, não uma capacidade comprovada. A validação deverá considerar o pico de 50 requisições por segundo e o limite de 5% de falhas do desafio, além das metas de latência e dos cenários de recuperação (RNF01 a RNF05 e RNF09, conforme aplicável).

## 7. Monitoramento e observabilidade

Além de saber se as APIs estão disponíveis, é importante identificar se o saldo está sendo atualizado. Uma API de consulta pode responder normalmente mesmo com eventos acumulados na Outbox ou na fila.

O Amazon CloudWatch centralizará logs, métricas, dashboards e alertas, incluindo os bloqueios do WAF e os erros do API Gateway. Os serviços deverão emitir logs estruturados e informações de rastreamento distribuído, usando identificadores de correlação para acompanhar os lançamentos durante o processamento.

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