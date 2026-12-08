package com.cashflow.consolidacao.messaging;

import com.cashflow.consolidacao.model.EventoLancamentoRegistrado;
import com.cashflow.consolidacao.service.ConsolidacaoService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.core.exception.SdkException;

import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * Consome eventos financeiros da fila SQS e encaminha
 * seu processamento para a consolidação.
 */
@Component
public class SqsConsumer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(SqsConsumer.class);

    private final SqsClient sqsClient;
    private final JsonMapper jsonMapper;
    private final ConsolidacaoService service;
    private final String queueName;
    private final int batchSize;
    private final int waitTimeSeconds;

    private String queueUrl;

    public SqsConsumer(
            SqsClient sqsClient,
            JsonMapper jsonMapper,
            ConsolidacaoService service,
            @Value("${aws.sqs.queue-name}") String queueName,
            @Value("${sqs.batch-size}") int batchSize,
            @Value("${sqs.wait-time-seconds}") int waitTimeSeconds) {

        this.sqsClient = sqsClient;
        this.jsonMapper = jsonMapper;
        this.service = service;
        this.queueName = queueName;
        this.batchSize = batchSize;
        this.waitTimeSeconds = waitTimeSeconds;
    }

    /**
     * Consulta periodicamente a fila e processa
     * as mensagens disponíveis.
     */
    @Scheduled(fixedDelayString = "${sqs.poll-interval-ms}")
    public void consumir() {

        try {

            List<Message> mensagens = sqsClient.receiveMessage(request -> request
                            .queueUrl(obterUrlFila())
                            .maxNumberOfMessages(batchSize)
                            .waitTimeSeconds(waitTimeSeconds))
                    .messages();

            for (Message mensagem : mensagens) {
                processarMensagem(mensagem);
            }

        } catch (SdkException ex) {

            LOGGER.warn("Falha na consulta de mensagens SQS", ex);
        }
    }

    /**
     * Processa uma mensagem e solicita sua exclusão da fila
     * somente após a confirmação da transação no banco.
     *
     * @param mensagem mensagem recebida do SQS
     */
    private void processarMensagem(Message mensagem) {

        try {

            EventoLancamentoRegistrado evento =
                    jsonMapper.readValue(
                            mensagem.body(),
                            EventoLancamentoRegistrado.class
                    );

            service.processar(evento);

            sqsClient.deleteMessage(request -> request
                    .queueUrl(obterUrlFila())
                    .receiptHandle(mensagem.receiptHandle()));

            LOGGER.info("Evento {} processado", evento.idEvento());

        } catch (RuntimeException ex) {

            LOGGER.error(
                    "Falha no processamento da mensagem {}",
                    mensagem.messageId(),
                    ex
            );
        }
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