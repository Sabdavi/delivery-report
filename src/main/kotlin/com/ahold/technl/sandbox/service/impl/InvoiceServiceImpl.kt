package com.ahold.technl.sandbox.service.impl

import com.ahold.technl.sandbox.client.InvoiceApiClient
import com.ahold.technl.sandbox.extension.toInvoiceRequest
import com.ahold.technl.sandbox.model.DeliveryStatus
import com.ahold.technl.sandbox.model.InvoiceElement
import com.ahold.technl.sandbox.model.InvoiceRequest
import com.ahold.technl.sandbox.model.InvoiceResponse
import com.ahold.technl.sandbox.model.IssueInvoiceRequest
import com.ahold.technl.sandbox.model.IssueInvoiceResponse
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.InvoiceService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService

@Service
class InvoiceServiceImpl(
    private val invoiceApiClient: InvoiceApiClient,
    private val deliveryRepository: DeliveryRepository,
    private val executorService: ExecutorService
) : InvoiceService {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun issueInvoice(request: IssueInvoiceRequest): IssueInvoiceResponse {
        val ids = request.deliveryIds.map { UUID.fromString(it) }
        val invoiceableDeliveries = deliveryRepository.findAllByIdInAndStatus(ids, DeliveryStatus.DELIVERED)

        require(invoiceableDeliveries.isNotEmpty()) { "There isn't any invoice to issue" }

        val invoiceRequests = invoiceableDeliveries.map { it.toInvoiceRequest() }
        val invoiceResponses = issueInvoiceRequests(invoiceRequests)

        val invoiceElements = invoiceResponses.map { (deliveryId, response) ->
            InvoiceElement(deliveryId, response.invoiceId)
        }
        return IssueInvoiceResponse(invoiceElements)
    }

    private fun issueInvoiceRequests(invoiceRequests: List<InvoiceRequest>): Map<String, InvoiceResponse> {
        val futures = invoiceRequests.associate { request ->
            request.deliveryId to executorService.submit<InvoiceResponse> { invoiceApiClient.issueInvoice(request) }
        }

        val results = mutableMapOf<String, InvoiceResponse>()
        for ((deliveryId, future) in futures) {
            try {
                results[deliveryId] = future.get()
            } catch (e: InterruptedException) {
                log.error("Invoice processing interrupted for deliveryId={}", deliveryId, e)
                Thread.currentThread().interrupt()
                throw RuntimeException(e)
            } catch (e: ExecutionException) {
                val cause = e.cause ?: e
                log.warn("Invoice processing failed for deliveryId={}: {}", deliveryId, cause.message, cause)
            }
        }
        return results
    }
}
