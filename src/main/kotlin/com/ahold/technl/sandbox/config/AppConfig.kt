package com.ahold.technl.sandbox.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Configuration
class AppConfig {

    @Bean
    fun createRestClient(
        @Value("\${invoice-service.url}") invoiceServiceUrl: String,
        @Value("\${invoice-service.connect-timeout-ms}") connectTimeoutMs: Int,
        @Value("\${invoice-service.read-timeout-ms}") readTimeoutMs: Int
    ): RestClient {
        val requestFactory = SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(connectTimeoutMs)
            setReadTimeout(readTimeoutMs)
        }
        return RestClient.builder()
            .baseUrl(invoiceServiceUrl)
            .requestFactory(requestFactory)
            .build()
    }

    @Bean(name = ["invoiceExecutorService"], destroyMethod = "shutdown")
    fun invoiceExecutorService(
        @Value("\${invoice.executor.pool-size:10}") poolSize: Int
    ): ExecutorService = Executors.newFixedThreadPool(poolSize)
}
