package com.ahold.technl.sandbox.model;

import jakarta.validation.constraints.NotBlank;

public record InvoiceElement(@NotBlank String deliveryId,
                             @NotBlank String invoiceId) {
}
