package com.ahold.technl.sandbox.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class AppConfig {

    @Bean
    RestClient createRestClient(
            @Value("${invoice-service.url}") String invoiceServiceUrl,
            @Value("${invoice-service.connect-timeout-ms}") int connectTimeoutMs,
            @Value("${invoice-service.read-timeout-ms}") int readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeoutMs);
        requestFactory.setReadTimeout(readTimeoutMs);
        return RestClient.builder()
                .baseUrl(invoiceServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean(name = "invoiceExecutorService", destroyMethod = "shutdown")
    ExecutorService invoiceExecutorService(
            @Value("${invoice.executor.pool-size:10}") int poolSize
    ) {
        return Executors.newFixedThreadPool(poolSize);
    }
}
