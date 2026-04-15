package com.ahold.technl.sandbox.model;

import jakarta.validation.constraints.NotBlank;

public record InvoiceRequest(@NotBlank String deliveryId,
                             @NotBlank String address) {
}
