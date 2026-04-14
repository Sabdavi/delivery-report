package com.ahold.technl.sandbox;

import com.ahold.technl.sandbox.model.InvoiceRequest;
import com.ahold.technl.sandbox.model.InvoiceResponse;
import com.ahold.technl.sandbox.client.InvoiceApiClient;
import com.ahold.technl.sandbox.client.impl.InvoiceApiClientImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = InvoiceApiClientImplRetryTest.RetryTestConfig.class)
@TestPropertySource(properties = {
        "retry.maxAttempts=3",
        "retry.maxDelay=1"
})
class InvoiceApiClientImplRetryTest {

    @Autowired
    private InvoiceApiClient invoiceApiClient;

    @MockBean(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient restClient;

    @Test
    void issueInvoice_withTransientFailures_shouldRetryAndSucceed() {
        InvoiceRequest request = new InvoiceRequest("7167fc04-0625-49fc-98a9-8785a4a32b60", "Example street 15A");
        InvoiceResponse expected = new InvoiceResponse("e891827f-487f-4884-a8c3-77316212b81b", true);

        when(restClient.post()
                .uri("/v1/invoices")
                .body(request)
                .retrieve()
                .body(InvoiceResponse.class))
                .thenThrow(new ResourceAccessException("timeout-1"))
                .thenThrow(new ResourceAccessException("timeout-2"))
                .thenReturn(expected);

        clearInvocations(restClient);

        InvoiceResponse actual = invoiceApiClient.issueInvoice(request);

        assertThat(actual).isEqualTo(expected);
        verify(restClient, times(3)).post();
    }

    @Test
    void issueInvoice_whenAllRetriesFail_shouldInvokeRecoverAndThrow() {
        InvoiceRequest request = new InvoiceRequest("7167fc04-0625-49fc-98a9-8785a4a32b60", "Example street 15A");

        when(restClient.post()
                .uri("/v1/invoices")
                .body(request)
                .retrieve()
                .body(InvoiceResponse.class))
                .thenThrow(new ResourceAccessException("timeout"));

        clearInvocations(restClient);

        assertThatThrownBy(() -> invoiceApiClient.issueInvoice(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invoice call failed after retries")
                .hasMessageContaining(request.deliveryId());

        verify(restClient, times(3)).post();
    }

    @Configuration
    @EnableRetry
    static class RetryTestConfig {
        @Bean
        InvoiceApiClient invoiceApiClient(RestClient restClient) {
            return new InvoiceApiClientImpl(restClient);
        }
    }
}

