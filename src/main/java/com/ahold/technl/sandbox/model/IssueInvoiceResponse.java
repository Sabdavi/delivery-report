package com.ahold.technl.sandbox.model;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IssueInvoiceResponse(
        @NotNull
        @JsonValue
        List<InvoiceElement> invoiceElements)
       {
}
