package com.cse5234.orderprocessing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;

@Configuration
public class AwsConfig {

    /**
     * Region and credentials come from the Lambda environment (AWS_REGION and the execution
     * role). Set AWS_USE_DUALSTACK_ENDPOINT=true when the VPC reaches AWS over IPv6 only.
     */
    @Bean(destroyMethod = "close")
    public EventBridgeClient eventBridgeClient() {
        return EventBridgeClient.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();
    }
}
