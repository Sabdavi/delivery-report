package com.ahold.technl.sandbox.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class IssueInvoiceRequest(
    @field:NotEmpty(message = "deliveryIds must not be empty")
    val deliveryIds: List<@NotBlank String>
)
