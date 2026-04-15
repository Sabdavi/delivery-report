package com.ahold.technl.sandbox.model

import java.time.Instant

data class DeliveryResponse(
    val id: String,
    val vehicleId: String,
    val address: String,
    val startedAt: Instant,
    val finishedAt: Instant?,
    val status: DeliveryStatus
)
