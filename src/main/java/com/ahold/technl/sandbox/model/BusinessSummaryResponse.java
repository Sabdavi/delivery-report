package com.ahold.technl.sandbox.model;

import lombok.Builder;

@Builder
public record BusinessSummaryResponse(long deliveries, long averageMinutesBetweenDeliveryStart) {
}
