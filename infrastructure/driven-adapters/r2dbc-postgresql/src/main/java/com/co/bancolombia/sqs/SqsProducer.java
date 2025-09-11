package com.co.bancolombia.sqs;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
@RequiredArgsConstructor
@Log4j2
public class SqsProducer {

    private final SqsAsyncClient sqsAsyncClient;

    public Mono<Void> sendMessage(String body){
        String queueUrl = "https://sqs.us-east-2.amazonaws.com/486638851688/Crediya-Mensajeria";
        SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(body)
                .build();

        return Mono.fromFuture(()-> sqsAsyncClient.sendMessage(sendMsgRequest))
                .doOnSuccess(resp -> log.info("Message sent with ID: {}", resp.messageId()))
                .then();
    }
}
