package com.ahold.technl.sandbox.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;

@Builder
public record DeliveryRequest(
        @NotBlank(message = "vehicleId is required")
        String vehicleId,
        @NotBlank(message = "address is required")
        String address,
        @NotNull(message = "startedAt is required")
        Instant startedAt,
        Instant finishedAt,
        @NotNull(message = "status is required")
        DeliveryStatus status
) {
}
