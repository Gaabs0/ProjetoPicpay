package org.example.infra.adapter.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean("notificationRestClient")
    public RestClient notificationRestClient(
            @Value("${picpay.notification.base-url}") String baseUrl,
            @Value("${picpay.notification.connect-timeout-ms:2000}") long connectTimeoutMs,
            @Value("${picpay.notification.read-timeout-ms:3000}") long readTimeoutMs) {

        var requestFactory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}