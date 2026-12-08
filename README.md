# Desafio Fluxo de Caixa

Solução para controle de lançamentos financeiros e consolidação diária de saldos.

Autor = Allan Bessa.
Data = 12/2026.
Versão = v2. 

## Arquitetura proposta

Arquitetura baseada em serviços independentes, com persistência segregada e comunicação assíncrona orientada a eventos, utilizando serviços gerenciados da AWS.

Arquitetura C4
![Arquitetura C4](docs/diagrams/images/c4-containers.svg)

Arquitetura de Implantação
![Arquitetura de Implantação](docs/diagrams/images/deployment.svg)

## Documentação

| Documento | Conteúdo |
|---|---|
| [Requisitos](docs/requisitos.md) | Requisitos, premissas, priorização e riscos. |
| [HLD](docs/hld.md) | Arquitetura-alvo, capacidades, domínios, integração, segurança, observabilidade e custos. |
| [ADRs](docs/adr/decisoes-arquiteturais.md) | Decisões arquiteturais, alternativas e trade-offs. |
| [API de Lançamentos](docs/contratos/lancamentos.openapi.yaml) | Contrato REST de lançamentos financeiros. |
| [API de Consolidação](docs/contratos/consolidacao.openapi.yaml) | Contrato REST de consulta do saldo diário. |
| [Evento Financeiro](docs/contratos/lancamento-registrado.v1.json) | Exemplo do evento de lançamento registrado. |

## Diagramas

| Diagrama | Visualização | Arquivo-fonte |
|---|---|---|
| C4 - Contexto | [SVG](docs/diagrams/images/c4-context.svg) | [DSL](docs/diagrams/workspace.dsl) |
| C4 - Containers | [SVG](docs/diagrams/images/c4-containers.svg) | [DSL](docs/diagrams/workspace.dsl) |
| Sequência | [SVG](docs/diagrams/images/sequencia.svg) | [Markdown](docs/diagrams/sequencia.md) |
| Infraestrutura AWS | [SVG](docs/diagrams/images/deployment.svg) | [Draw.io](docs/diagrams/deployment.drawio) |

## Estratégia de validação

| Cenário | Resultado esperado | Requisito |
|---|---|---|
| Indisponibilidade do consolidado | Lançamentos permanecem operacionais. | RNF01 |
| Carga de 50 req/s no consolidado | Taxa de falhas de até 5%. | RNF02, RNF03 |
| Repetição de requisição ou evento | Ausência de duplicidade financeira. | RNF04 |
| Consulta ao consolidado | Tempo de resposta P95 de até 500 ms. | RNF05 |
| Registro de lançamento | Consolidação em até 5 segundos em condições normais. | RNF06 |
| Acesso sem autorização | Requisição rejeitada. | RNF07 |
| Falha no processamento | Geração de alertas operacionais. | RNF08 |
| Restabelecimento dos serviços | Recuperação dos eventos pendentes. | RNF09 |

## Escopo da entrega

A entrega contempla a proposta arquitetural e uma implementação
funcional dos principais serviços, permitindo a validação local
das regras de negócio, da integração assíncrona, da resiliência
e do desempenho da solução.

A interface web foi disponibilizada como recurso complementar
para facilitar a avaliação das funcionalidades implementadas.

## Tecnologias utilizadas

| Componente | Tecnologia |
|---|---|
| Backend | Java 21 e Spring Boot |
| Persistência | PostgreSQL 17 e Spring Data JPA |
| Versionamento do banco de dados | Flyway |
| Mensageria | ElasticMQ, compatível com Amazon SQS |
| Frontend | React e TypeScript |
| Servidor web | Nginx |
| Testes automatizados | JUnit e Mockito |
| Testes de desempenho | Grafana k6 |
| Containerização | Docker e Docker Compose |
| Contratos REST | OpenAPI |

## Execução local

### Pré-requisitos

- Git.
- Docker com Docker Compose.
- Conexão com a internet para obtenção das imagens e dependências.

Não é necessária a instalação local de Java, Maven, Node.js ou npm.

### Inicialização

```bash
git clone https://github.com/allanbessa/verx-bc-cash-flow-challenge.git
cd verx-bc-cash-flow-challenge
docker compose up --build -d
```

Verificar os containers:

```bash
docker compose ps
```

A solução é composta por seis containers:
dois microsserviços, dois bancos de dados independentes,
um serviço de mensageria e uma interface web.

Aguardar a inicialização das aplicações antes de acessar
os serviços.

### Endereços

| Componente | Endereço |
|---|---|
| Interface web | http://localhost:8080 |
| API de lançamentos | http://localhost:8081/lancamentos |
| API de consolidação | http://localhost:8082/consolidacao/2026-12-06 |
| Health check de lançamentos | http://localhost:8081/actuator/health |
| Health check de consolidação | http://localhost:8082/actuator/health |
| Console de mensageria | http://localhost:9325 |

### Encerramento

```bash
docker compose down
```

Os dados são preservados nos volumes do Docker.

## Regras de negócio

- Os lançamentos possuem tipo crédito ou débito e valor positivo.
- O saldo diário corresponde à diferença entre os créditos
  e os débitos da data consultada.
- Correções são realizadas mediante lançamentos compensatórios,
  preservando o histórico original.
- A compensação utiliza o mesmo valor e data do lançamento
  original, invertendo seu tipo.
- Operações repetidas com a mesma chave de idempotência
  e os mesmos dados não geram novos lançamentos.
- A consolidação é assíncrona e possui consistência eventual.

## Validação funcional

Acessar a interface web em http://localhost:8080.

Selecionar uma data sem lançamentos anteriores e utilizar
a mesma data durante todo o cenário.

| Operação | Resultado esperado |
|---|---|
| Registrar crédito de R$ 1.000,00 | Crédito registrado |
| Registrar débito de R$ 300,00 | Débito registrado |
| Consultar o saldo diário | R$ 700,00 |
| Compensar o débito | Novo crédito de R$ 300,00 |
| Consultar novamente o saldo | R$ 1.000,00 |

A atualização do saldo deve ser realizada após o processamento
assíncrono dos eventos.

### Validação de resiliência

Interromper o serviço de consolidação:

```bash
docker compose stop consolidacao
```

Registrar um crédito de R$ 200,00 pela interface web,
utilizando a mesma data do cenário anterior.

O serviço de lançamentos deve permanecer operacional,
mesmo com a consolidação indisponível.

Restabelecer o serviço:

```bash
docker compose start consolidacao
```

Após o processamento do evento pendente, atualizar
o saldo pela interface.

Resultado esperado: R$ 1.200,00.

### Validação de indisponibilidade da mensageria

Interromper a mensageria:

```bash
docker compose stop elasticmq
```

Registrar um novo lançamento.

O lançamento deve ser persistido juntamente com seu evento
na Outbox transacional.

Restabelecer a mensageria:

```bash
docker compose start elasticmq
```

O evento pendente deverá ser publicado e posteriormente
processado pelo serviço de consolidação.

## Testes automatizados

Foram implementados testes unitários com JUnit e Mockito,
além de testes de inicialização do contexto Spring Boot.

| Microsserviço | Testes | Falhas | Erros |
|---|---:|---:|---:|
| Lançamentos | 5 | 0 | 0 |
| Consolidação | 5 | 0 | 0 |
| Total | 10 | 0 | 0 |

Os testes abrangem registro, idempotência, compensação,
consolidação, tratamento de eventos duplicados e inválidos,
além da inicialização das aplicações.

Para execução dos testes pelo Maven Wrapper, é necessário
Java 21 e a infraestrutura local em execução.

## Teste de desempenho

O teste foi realizado com Grafana k6, utilizando uma taxa
constante de 50 requisições por segundo durante 60 segundos.

### Resultados obtidos em 08/12/2026

| Indicador | Meta | Resultado |
|---|---:|---:|
| Requisições por segundo | 50 | 50,01 |
| Total de requisições | Aproximadamente 3.000 | 3.001 |
| Taxa de falhas | Até 5% | 0% |
| Latência P95 | Até 500 ms | 12,38 ms |
| Latência média | - | 9,05 ms |
| Latência máxima | - | 33,39 ms |
| Iterações descartadas | 0 | 0 |

Todos os critérios configurados no teste foram atendidos.

### Reprodução do teste

Com a solução em execução, executar o comando abaixo
na raiz do projeto, utilizando o CMD do Windows:

```cmd
docker run --rm --network verx-bc-cash-flow-challenge_default -e BASE_URL=http://consolidacao:8082 -v "%cd%\tests\load:/scripts:ro" grafana/k6:1.0.0 run /scripts/consolidacao.js
```

O nome da rede considera o diretório padrão criado pelo
git clone. Caso seja utilizado outro nome de projeto,
consultar a rede correspondente com docker network ls.

Script: [consolidacao.js](tests/load/consolidacao.js).

## Evidências de validação

| Cenário | Requisito | Resultado |
|---|---|---|
| Indisponibilidade da consolidação | RNF01 | Validado |
| Carga de 50 requisições por segundo | RNF02 | Validado localmente |
| Taxa máxima de falhas de 5% | RNF03 | Validado localmente |
| Reenvio de operações e tratamento de eventos duplicados | RNF04 | Validado parcialmente |
| Latência P95 de até 500 ms | RNF05 | Validado localmente |
| Consolidação em até 5 segundos | RNF06 | Não mensurado formalmente |
| Segurança da arquitetura-alvo | RNF07 | Prevista na arquitetura AWS |
| Observabilidade | RNF08 | Implementação local parcial |
| Recuperação de eventos pendentes | RNF09 | Validado nos cenários executados |

## Limitações e considerações

A implementação local representa uma prova de conceito da arquitetura proposta, não um ambiente produtivo.

- O ElasticMQ substitui o Amazon SQS para permitir a execução local.
- A infraestrutura AWS está documentada, mas não foi provisionada.
- Controles de autenticação, autorização, criptografia e monitoramento não foram implementados integralmente no ambiente local.
- A consulta de lançamentos disponibiliza a listagem completa, sem filtros por período ou paginação.
- O teste de carga considera consultas repetidas de uma mesma data, sem geração simultânea de novos lançamentos.
- Os testes unitários com dependências simuladas não comprovam o comportamento transacional sob concorrência.
- Os resultados de desempenho representam o ambiente local e não se garante o mesmo em produção.