package com.ahold.technl.sandbox.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant

data class DeliveryRequest(
    @field:NotBlank(message = "vehicleId is required")
    val vehicleId: String? = null,

    @field:NotBlank(message = "address is required")
    val address: String? = null,

    @field:NotNull(message = "startedAt is required")
    val startedAt: Instant? = null,

    val finishedAt: Instant? = null,

    @field:NotNull(message = "status is required")
    val status: DeliveryStatus? = null
)
