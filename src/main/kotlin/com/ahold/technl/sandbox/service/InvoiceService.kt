package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.model.IssueInvoiceRequest
import com.ahold.technl.sandbox.model.IssueInvoiceResponse

interface InvoiceService {
    fun issueInvoice(request: IssueInvoiceRequest): IssueInvoiceResponse
}
