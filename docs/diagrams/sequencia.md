# Registro e consolidação de lançamentos

```mermaid
sequenceDiagram
    actor U as Comerciante
    participant L as Serviço de lançamentos
    participant BL as Base de lançamentos
    participant P as Publicador Outbox
    participant Q as Amazon SQS
    participant C as Serviço de consolidação
    participant BC as Base do consolidado

    U->>L: Registrar lançamento
    L->>BL: Persistir lançamento e evento
    Note over L,BL: Transação única
    BL-->>L: Commit
    L-->>U: Lançamento confirmado

    P->>BL: Consultar Outbox
    P->>Q: Publicar evento
    Q-->>P: Confirmação
    P->>BL: Marcar evento como publicado

    alt Consolidado disponível
        C->>Q: Consumir evento
        C->>BC: Atualizar saldo e registrar evento
        BC-->>C: Commit
        C->>Q: Confirmar processamento
    else Consolidado indisponível
        Note over Q,C: Evento permanece pendente
        Note over U,L: Lançamentos continuam disponíveis
        Note over Q,C: Processamento retomado após recuperação
    end

    opt Reentrega de evento já processado
        C->>Q: Consumir evento
        C->>BC: Verificar identificador
        BC-->>C: Evento já processado
        C->>Q: Confirmar sem alterar o saldo
    end
```

O fluxo demonstra a independência operacional dos serviços, a publicação confiável dos eventos e o controle de duplicidade no processamento (RNF01, RNF04 e RNF09).
