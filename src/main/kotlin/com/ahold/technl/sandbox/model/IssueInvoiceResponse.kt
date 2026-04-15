package com.ahold.technl.sandbox.model

import com.fasterxml.jackson.annotation.JsonValue

data class IssueInvoiceResponse(
    @JsonValue
    val invoiceElements: List<InvoiceElement>
)
