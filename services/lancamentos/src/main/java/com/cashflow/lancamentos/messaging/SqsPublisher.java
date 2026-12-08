package com.cashflow.lancamentos.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Publica eventos financeiros na fila SQS,
 * independentemente do ambiente de execução.
 */
@Component
public class SqsPublisher {

    private final SqsClient sqsClient;
    private final String queueName;

    private volatile String queueUrl;

    public SqsPublisher(
            SqsClient sqsClient,
            @Value("${aws.sqs.queue-name}") String queueName) {

        this.sqsClient = sqsClient;
        this.queueName = queueName;
    }

    /**
     * Publica mensagem na fila de eventos financeiros.
     *
     * @param payload conteúdo da mensagem em formato JSON
     */
    public void publicar(String payload) {

        sqsClient.sendMessage(request -> request
                .queueUrl(obterUrlFila())
                .messageBody(payload));
    }

    /**
     * Obtém e armazena o endereço da fila,
     * evitando consultas repetidas à mensageria.
     *
     * @return endereço da fila SQS
     */
    private String obterUrlFila() {

        if (queueUrl == null) {

            queueUrl = sqsClient.getQueueUrl(request -> request
                            .queueName(queueName))
                    .queueUrl();
        }

        return queueUrl;
    }
}