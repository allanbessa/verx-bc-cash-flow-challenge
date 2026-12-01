workspace "Cash Flow Challenge" "Arquitetura-alvo para controle do fluxo de caixa." {
    model {
        comerciante = person "Comerciante" "Registra movimentações e consulta o saldo diário."
        identidade = softwareSystem "Provedor de identidade" "Autenticação e emissão de tokens." {
            tags "Externo"
        }

        fluxo = softwareSystem "Controle de fluxo de caixa" "Registro de créditos e débitos e consolidação diária." {
            lancamentos = container "Serviço de lançamentos" "Registra, consulta e retifica lançamentos. Inclui o publicador da Outbox." "API REST / ECS Fargate"
            consolidado = container "Serviço de consolidação" "Consome eventos, atualiza os saldos e disponibiliza consultas." "API REST / ECS Fargate"
            baseLancamentos = container "Base de lançamentos" "Histórico financeiro, chaves de idempotência e Outbox." "Amazon RDS PostgreSQL" {
                tags "Dados"
            }
            baseConsolidado = container "Base do consolidado" "Saldos diários e identificadores dos eventos processados." "Amazon RDS PostgreSQL" {
                tags "Dados"
            }
            fila = container "Fila de lançamentos" "Eventos financeiros pendentes de processamento." "Amazon SQS Standard" {
                tags "Fila"
            }
            dlq = container "Dead Letter Queue" "Eventos que excederam o limite de tentativas, aguardando análise e reprocessamento." "Amazon SQS DLQ" {
                tags "Fila"
            }
        }

        comerciante -> fluxo "Registra movimentações e consulta saldos"
        comerciante -> identidade "Autentica-se" "OIDC / HTTPS"
        fluxo -> identidade "Valida tokens com as chaves públicas do provedor" "OIDC / JWKS"

        comerciante -> lancamentos "Registra, consulta e retifica lançamentos" "REST / HTTPS via API Gateway"
        comerciante -> consolidado "Consulta saldo diário" "REST / HTTPS via API Gateway"
        lancamentos -> identidade "Obtém chaves públicas para validação de tokens" "HTTPS / JWKS"
        consolidado -> identidade "Obtém chaves públicas para validação de tokens" "HTTPS / JWKS"
        lancamentos -> baseLancamentos "Persiste lançamentos e Outbox na mesma transação" "SQL / TLS"
        consolidado -> baseConsolidado "Atualiza e consulta saldos; controla duplicidades" "SQL / TLS"
        lancamentos -> fila "Publica eventos da Outbox" "HTTPS / SQS API"
        consolidado -> fila "Consome e confirma eventos" "HTTPS / SQS API"
        fila -> dlq "Redireciona eventos após o limite de tentativas" "Redrive policy"
    }

    views {
        systemContext fluxo "C1-Contexto" {
            include *
            autolayout lr
            title "C1 - Contexto do sistema"
        }
        container fluxo "C2-Containers" {
            include *
            autolayout tb
            title "C2 - Containers"
        }
        styles {
            element "Element" {
                background #245985
                color #ffffff
                stroke #245985
            }
            element "Person" {
                shape Person
                background #17365d
                stroke #17365d
            }
            element "Software System" {
                background #17365d
                stroke #17365d
            }
            element "Externo" {
                background #64748b
                stroke #64748b
            }
            element "Dados" {
                shape Cylinder
                background #e8eef5
                color #17365d
                stroke #a8bcd0
            }
            element "Fila" {
                background #a16b20
                color #ffffff
                stroke #a16b20
            }
            relationship "Relationship" {
                color #8492a6
                thickness 2
                routing Orthogonal
            }
        }
    }
}
