package com.ahold.technl.sandbox.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record InvoiceResponse(@JsonProperty("id") @NotBlank String invoiceId, boolean sent) {
}
