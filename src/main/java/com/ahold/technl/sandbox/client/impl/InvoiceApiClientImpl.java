package com.ahold.technl.sandbox.client.impl;

import com.ahold.technl.sandbox.model.InvoiceRequest;
import com.ahold.technl.sandbox.model.InvoiceResponse;
import com.ahold.technl.sandbox.client.InvoiceApiClient;
import lombok.AllArgsConstructor;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@AllArgsConstructor
@Service
public class InvoiceApiClientImpl implements InvoiceApiClient {

    private final RestClient restClient;

    @Retryable(retryFor = { org.springframework.web.client.ResourceAccessException.class,
            org.springframework.web.client.HttpServerErrorException.class },
            maxAttemptsExpression = "${retry.maxAttempts}",
            backoff = @Backoff(delayExpression = "${retry.maxDelay}"))
    public InvoiceResponse issueInvoice(InvoiceRequest invoiceRequest) {
        return restClient.post()
                .uri("/v1/invoices")
                .body(invoiceRequest)
                .retrieve()
                .body(InvoiceResponse.class);
    }

    @Recover
    public InvoiceResponse recover(Exception ex, InvoiceRequest request) {
        throw new IllegalStateException("Invoice call failed after retries for deliveryId=" + request.deliveryId(), ex);
    }
}
