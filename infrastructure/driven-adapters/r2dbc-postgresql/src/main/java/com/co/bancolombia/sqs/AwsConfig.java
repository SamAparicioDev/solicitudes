package com.co.bancolombia.sqs;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsAsyncClient;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

@Configuration
public class AwsConfig {

    @Bean
    public SqsAsyncClient sqsAsyncClient(
            @Value("${aws.accessKeyId}") String accessKeyId,
            @Value("${aws.secretAccessKey}") String secretKey,
            @Value("${aws.region}") String region
    ) {
        return SqsAsyncClient.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretKey)
                ))
                .build();
    }
    @Bean
    public SnsAsyncClient snsAsyncClient(
            @Value("${aws.accessKeyId}") String accessKeyId,
            @Value("${aws.secretAccessKey}") String secretKey,
            @Value("${aws.region}") String region
    ) {
        return SnsAsyncClient.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretKey)
                ))
                .build();
    }
    @Bean
    public SqsToSnsService sqsToSnsService(SqsAsyncClient sqsClient, SnsAsyncClient snsClient,
                                           @Value("${aws.queueUrl}") String queueUrl,
                                           @Value("${aws.snsTopicArn}") String topicArn){
        return new SqsToSnsService(sqsClient, snsClient, queueUrl, topicArn);
    }


}
