package com.ahold.technl.sandbox.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;

@Builder
public record DeliveryResponse(
        @NotBlank
        String id,
        @NotBlank
        String vehicleId,
        @NotBlank
        String address,
        @NotNull
        Instant startedAt,
        Instant finishedAt,
        @NotNull
        DeliveryStatus status
) {
}
