package com.ahold.technl.sandbox.client

import com.ahold.technl.sandbox.client.impl.InvoiceApiClientImpl
import com.ahold.technl.sandbox.model.InvoiceRequest
import com.ahold.technl.sandbox.model.InvoiceResponse
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.mockito.Answers
import org.mockito.kotlin.clearInvocations
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.retry.annotation.EnableRetry
import org.springframework.test.context.TestPropertySource
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient

@SpringBootTest(classes = [InvoiceApiClientImplRetryTest.RetryTestConfig::class])
@TestPropertySource(properties = [
    "retry.maxAttempts=3",
    "retry.maxDelay=1"
])
class InvoiceApiClientImplRetryTest {

    @Autowired
    lateinit var invoiceApiClient: InvoiceApiClient

    @MockBean(answer = Answers.RETURNS_DEEP_STUBS)
    lateinit var restClient: RestClient

    @Test
    fun `issueInvoice with transient failures should retry and succeed`() {
        val request = InvoiceRequest("7167fc04-0625-49fc-98a9-8785a4a32b60", "Example street 15A")
        val expected = InvoiceResponse("e891827f-487f-4884-a8c3-77316212b81b", true)

        whenever(
            restClient.post()
                .uri("/v1/invoices")
                .body(request)
                .retrieve()
                .body(InvoiceResponse::class.java)
        )
            .thenThrow(ResourceAccessException("timeout-1"))
            .thenThrow(ResourceAccessException("timeout-2"))
            .thenReturn(expected)

        clearInvocations(restClient)

        val actual = invoiceApiClient.issueInvoice(request)

        assertThat(actual).isEqualTo(expected)
        verify(restClient, times(3)).post()
    }

    @Test
    fun `issueInvoice when all retries fail should invoke recover and throw`() {
        val request = InvoiceRequest("7167fc04-0625-49fc-98a9-8785a4a32b60", "Example street 15A")

        whenever(
            restClient.post()
                .uri("/v1/invoices")
                .body(request)
                .retrieve()
                .body(InvoiceResponse::class.java)
        )
            .thenThrow(ResourceAccessException("timeout"))

        clearInvocations(restClient)

        assertThatThrownBy { invoiceApiClient.issueInvoice(request) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("Invoice call failed after retries")
            .hasMessageContaining(request.deliveryId)

        verify(restClient, times(3)).post()
    }

    @Configuration
    @EnableRetry
    class RetryTestConfig {
        @Bean
        fun invoiceApiClient(restClient: RestClient): InvoiceApiClient =
            InvoiceApiClientImpl(restClient)
    }
}
