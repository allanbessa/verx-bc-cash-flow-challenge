# Desafio Fluxo de Caixa

Solução para controle de lançamentos financeiros e consolidação diária de saldos.

Autor = Allan Bessa.
Data = 12/2026.
Versão = v1. 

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

## Diagramas

| Diagrama | Visualização | Arquivo-fonte |
|---|---|---|
| C4 - Contexto | [SVG](docs/diagrams/images/c4-context.svg) | [DSL](docs/diagrams/workspace.dsl) |
| C4 - Containers | [SVG](docs/diagrams/images/c4-containers.svg) | [DSL](docs/diagrams/workspace.dsl) |
| Sequência | [Markdown](docs/diagrams/images/sequencia.svg) | [Markdown](docs/diagrams/sequencia.md) |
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

Este repositório contempla a proposta arquitetural. Os cenários de validação representam testes propostos, não executados.