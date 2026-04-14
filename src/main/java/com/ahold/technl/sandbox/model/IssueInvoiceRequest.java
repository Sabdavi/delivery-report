package com.ahold.technl.sandbox.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record IssueInvoiceRequest(
        @NotEmpty(message = "deliveryIds must not be empty")
        List<@NotBlank String> deliveryIds) {
}
