package com.ahold.technl.sandbox.model

import java.time.Instant

data class ErrorMessage(
    val message: String,
    val timestamp: Instant
)
