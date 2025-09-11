package com.co.bancolombia.sqs;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.*;
import software.amazon.awssdk.services.sns.SnsAsyncClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.time.Duration;

@Log4j2
public class SqsToSnsService {

    private final SqsAsyncClient sqsClient;
    private final SnsAsyncClient snsClient;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String queueUrl;
    private final String topicArn;

    public SqsToSnsService(SqsAsyncClient sqsClient, SnsAsyncClient snsClient,
                           @Value("${aws.queueUrl}") String queueUrl,
                           @Value("${aws.snsTopicArn}") String topicArn) {
        this.sqsClient = sqsClient;
        this.snsClient = snsClient;
        this.queueUrl = queueUrl;
        this.topicArn = topicArn;
    }

    @PostConstruct
    public void start() {
        log.info("Servicio SqsToSnsService iniciado, escuchando mensajes de SQS...");
        Flux.interval(Duration.ofSeconds(5))
                .flatMap(tick -> pollMessages())
                .flatMap(this::processMessage)
                .onErrorContinue((err, obj) -> log.error("Error procesando mensaje: {}", err.getMessage()))
                .subscribe();
    }

    private Flux<Message> pollMessages() {
        ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(5)
                .waitTimeSeconds(5)
                .build();

        return Mono.fromFuture(() -> sqsClient.receiveMessage(request))
                .flatMapMany(resp -> Flux.fromIterable(resp.messages()));
    }

    private Mono<Void> processMessage(Message message) {
        return Mono.fromCallable(() -> {
                    Map outerMap = mapper.readValue(message.body(), Map.class);
                    String innerMessage = String.valueOf(outerMap.get("Message"));
                    Map body = mapper.readValue(innerMessage, Map.class);
                    return body;
                })
                .publishOn(Schedulers.boundedElastic())
                .flatMap(body -> {
                    String solicitudId = String.valueOf(body.get("solicitudId"));
                    String estado = String.valueOf(body.get("estado"));
                    String email = String.valueOf(body.get("email"));

                    String content = String.format("Solicitud %s fue %s", solicitudId, estado);

                    PublishRequest publishRequest = PublishRequest.builder()
                            .topicArn(topicArn)
                            .subject("Notificación de solicitud")
                            .message(content)
                            .build();

                    return Mono.fromFuture(() -> snsClient.publish(publishRequest))
                            .doOnSuccess(resp ->
                                    log.info("Correo publicado en SNS para: {}", email))
                            .then(deleteMessage(message));
                })
                .doOnError(e -> log.error(" Error en processMessage: {}", e.getMessage()))
                .then();
    }

    private Mono<Void> deleteMessage(Message message) {
        DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                .queueUrl(queueUrl)
                .receiptHandle(message.receiptHandle())
                .build();

        return Mono.fromFuture(() -> sqsClient.deleteMessage(deleteRequest))
                .doOnSuccess(resp -> log.warn("Mensaje eliminado de SQS"))
                .then();
    }
}
