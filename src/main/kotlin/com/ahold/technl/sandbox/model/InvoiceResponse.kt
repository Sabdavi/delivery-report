package com.ahold.technl.sandbox.model

import com.fasterxml.jackson.annotation.JsonProperty

data class InvoiceResponse(
    @JsonProperty("id")
    val invoiceId: String,
    val sent: Boolean
)
