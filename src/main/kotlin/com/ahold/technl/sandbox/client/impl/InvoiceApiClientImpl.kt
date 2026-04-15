package com.ahold.technl.sandbox.client.impl

import com.ahold.technl.sandbox.client.InvoiceApiClient
import com.ahold.technl.sandbox.model.InvoiceRequest
import com.ahold.technl.sandbox.model.InvoiceResponse
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Recover
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient

@Service
class InvoiceApiClientImpl(
    private val restClient: RestClient
) : InvoiceApiClient {

    @Retryable(
        retryFor = [ResourceAccessException::class, HttpServerErrorException::class],
        maxAttemptsExpression = "\${retry.maxAttempts}",
        backoff = Backoff(delayExpression = "\${retry.maxDelay}")
    )
    override fun issueInvoice(invoiceRequest: InvoiceRequest): InvoiceResponse {
        return restClient.post()
            .uri("/v1/invoices")
            .body(invoiceRequest)
            .retrieve()
            .body(InvoiceResponse::class.java)!!
    }

    @Recover
    fun recover(ex: Exception, request: InvoiceRequest): InvoiceResponse {
        throw IllegalStateException("Invoice call failed after retries for deliveryId=${request.deliveryId}", ex)
    }
}
