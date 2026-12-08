package com.cashflow.lancamentos.model;

/**
 * Define os estados de publicação dos eventos financeiros
 * armazenados na Outbox.
 */
public enum StatusOutbox {

    // Aguardando a primeira tentativa de publicação.
    PENDENTE,

    // Publicação confirmada pela mensageria.
    PUBLICADO,

    // Quando a última tentativa de publicação falhou, aguardando uma nova tentativa.
    FALHA
}