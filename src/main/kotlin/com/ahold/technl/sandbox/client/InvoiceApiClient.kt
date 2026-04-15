package com.ahold.technl.sandbox.client

import com.ahold.technl.sandbox.model.InvoiceRequest
import com.ahold.technl.sandbox.model.InvoiceResponse

interface InvoiceApiClient {
    fun issueInvoice(invoiceRequest: InvoiceRequest): InvoiceResponse
}
