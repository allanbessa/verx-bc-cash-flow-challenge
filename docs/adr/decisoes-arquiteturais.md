# Architecture Decision Records (ADRs)

## ADR-001 - Estilo arquitetural

**Status:** Aceito para a arquitetura proposta.

**Contexto:** O serviço de lançamentos deverá permanecer
operacional mesmo durante a indisponibilidade do consolidado.

**Alternativas:**
- Monólito tradicional.
- Monólito modular.
- Microsserviços.

**Decisão:** Adotar dois serviços independentes, permitindo o isolamento de falhas e o dimensionamento de recursos conforme a demanda de cada serviço.

**Trade-offs:** Maior complexidade operacional e de integração em comparação com uma arquitetura monolítica.

**Requisitos relacionados:** RNF01, RNF02 e RNF03.

---

## ADR-002 - Integração assíncrona

**Status:** Aceito para a arquitetura proposta.

**Contexto:** Evitar que a confirmação de um lançamento dependa da disponibilidade do consolidado.

**Alternativas:**
- Comunicação síncrona via REST.
- Processamento periódico em lote (batch).
- Comunicação assíncrona orientada a eventos (EDA).

**Decisão:** Adotar comunicação assíncrona por mensageria, permitindo o processamento posterior dos eventos em caso de indisponibilidade do consolidado.

**Trade-offs:** Consistência eventual, necessidade de monitoramento das filas e tratamento de eventos pendentes.

**Requisitos relacionados:** RNF01, RNF06 e RNF09.

---

## ADR-003 - Persistência e integridade dos dados

**Status:** Aceito para a arquitetura proposta.

**Contexto:** Preservar o histórico financeiro e evitar perdas, duplicidades e divergências na consolidação.

**Alternativas:**
- Base de dados compartilhada entre os serviços.
- Persistência segregada com Event Sourcing.
- Persistência segregada com registro transacional e Transactional Outbox.

**Decisão:** Adotar bases de dados independentes, utilizando persistência transacional, Transactional Outbox e controles de idempotência.

As retificações serão realizadas por lançamentos compensatórios, preservando o histórico original.

Não será adotado Event Sourcing, pois a manutenção do histórico dos lançamentos atende à necessidade apresentada, sem introduzir a complexidade adicional desse padrão.

**Trade-offs:** Necessidade de sincronização entre bases, controle de eventos processados e mecanismos de conciliação.

**Requisitos relacionados:** RF03, RNF04, RNF06 e RNF09.

---

## ADR-004 - Escolhas tecnológicas

**Status:** Aceito para a arquitetura proposta.

**Contexto:** Selecionar tecnologias compatíveis com os requisitos de disponibilidade, segurança e desempenho, considerando também o custo e o esforço operacional.

| Tecnologia escolhida | Alternativas consideradas | Justificativa |
|---|---|---|
| AWS - São Paulo | Azure, GCP, On-premises | Referência de infraestrutura com serviços gerenciados e região no Brasil. |
| ECS + Fargate | EC2, EKS, Lambda | Execução de containers sem gerenciamento direto de servidores ou clusters Kubernetes. |
| RDS PostgreSQL Multi-AZ | MySQL, DynamoDB | Modelo relacional adequado aos registros financeiros, suporte a transações ACID e redundância entre zonas de disponibilidade. |
| SQS Standard + DLQ | RabbitMQ, Kafka, SQS FIFO | Mensageria gerenciada, compatível com entrega at-least-once e consumidores idempotentes. |
| API Gateway Regional REST API | HTTP API, exposição direta | Controle de acesso, limitação de requisições e integração nativa com AWS WAF. |
| VPC Link V2 + ALB interno | NLB, ALB público | Integração privada e balanceamento de carga, sem exposição direta dos serviços à internet. |
| AWS WAF + Web ACL regional | Web ACLs segregadas, ausência de WAF | Proteção do Cognito e do API Gateway com política compartilhada, reduzindo custos e esforço administrativo. |
| Cognito | Keycloak | Gerenciamento de identidade sem necessidade de infraestrutura própria, com suporte a OAuth 2.0 e OIDC. |
| CloudWatch | Prometheus + Grafana | Integração com a infraestrutura AWS e menor esforço operacional. |
| KMS + Secrets Manager | HashiCorp Vault | Gerenciamento centralizado de chaves criptográficas e credenciais. |
| Amazon ECR | Docker Hub, Harbor | Armazenamento privado das imagens dos containers e integração nativa com ECS. |

**Trade-offs:** Dependência de serviços do provedor (vendor lock-in), custos recorrentes de infraestrutura e necessidade de conhecimento especializado em AWS.

A adoção da REST API apresenta um custo superior ao da HTTP API, compensado pela integração nativa com AWS WAF.

O compartilhamento de uma única Web ACL reduz custos e esforço administrativo, porém exige compatibilidade das regras de segurança entre os recursos protegidos.

**Requisitos relacionados:** RNF01, RNF02, RNF03, RNF04, RNF05, RNF07, RNF08 e RNF09.

---

**Documentos relacionados:**

- [Levantamento de requisitos](../requisitos.md)
- [Arquitetura-alvo - HLD](../hld.md)
