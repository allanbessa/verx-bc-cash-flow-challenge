package com.cashflow.lancamentos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;
import java.time.Duration;

/**
 * Configura o cliente de mensageria SQS de acordo
 * com o ambiente de execução da aplicação.
 */
@Configuration
public class SqsConfig {

    /**
     * Configura a comunicação com o ElasticMQ no ambiente local.
     *
     * @param region região simulada da AWS
     * @param endpoint endereço do ElasticMQ
     * @param accessKey chave de acesso fictícia
     * @param secretKey chave secreta fictícia
     * @param apiCallTimeout tempo limite da chamada à API
     * @param apiCallAttemptTimeout tempo limite de cada tentativa
     * @return cliente SQS configurado para o ambiente local
     */
    @Bean
    @Profile("local")
    public SqsClient sqsClientLocal(
            @Value("${aws.sqs.region}") String region,
            @Value("${aws.sqs.endpoint}") String endpoint,
            @Value("${aws.sqs.access-key}") String accessKey,
            @Value("${aws.sqs.secret-key}") String secretKey,
            @Value("${aws.sqs.api-call-timeout-seconds}") long apiCallTimeout,
            @Value("${aws.sqs.api-call-attempt-timeout-seconds}") long apiCallAttemptTimeout) {

        return SqsClient.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey)
                        )
                )
                .overrideConfiguration(config -> config
                        .apiCallTimeout(Duration.ofSeconds(apiCallTimeout))
                        .apiCallAttemptTimeout(Duration.ofSeconds(apiCallAttemptTimeout)))
                .build();
    }

    /**
     * Configura a comunicação com o Amazon SQS utilizando
     * o mecanismo padrão de obtenção de credenciais da AWS.
     *
     * @param region região da AWS
     * @param apiCallTimeout tempo limite da chamada à API
     * @param apiCallAttemptTimeout tempo limite de cada tentativa
     * @return cliente SQS configurado para produção
     */
    @Bean
    @Profile("prod")
    public SqsClient sqsClientProd(
            @Value("${aws.sqs.region}") String region,
            @Value("${aws.sqs.api-call-timeout-seconds}") long apiCallTimeout,
            @Value("${aws.sqs.api-call-attempt-timeout-seconds}") long apiCallAttemptTimeout) {

        return SqsClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(config -> config
                        .apiCallTimeout(Duration.ofSeconds(apiCallTimeout))
                        .apiCallAttemptTimeout(Duration.ofSeconds(apiCallAttemptTimeout)))
                .build();
    }
}