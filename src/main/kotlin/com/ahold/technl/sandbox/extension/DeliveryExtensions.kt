package com.ahold.technl.sandbox.extension

import com.ahold.technl.sandbox.entity.DeliveryEntity
import com.ahold.technl.sandbox.model.DeliveryRequest
import com.ahold.technl.sandbox.model.DeliveryResponse
import com.ahold.technl.sandbox.model.InvoiceRequest

fun DeliveryRequest.toEntity() = DeliveryEntity(
    vehicleId = requireNotNull(vehicleId) { "vehicleId must not be null" },
    address = requireNotNull(address) { "address must not be null" },
    startedAt = requireNotNull(startedAt) { "startedAt must not be null" },
    finishedAt = finishedAt,
    status = requireNotNull(status) { "status must not be null" }
)

fun DeliveryEntity.toResponse() = DeliveryResponse(
    id = id.toString(),
    vehicleId = vehicleId,
    address = address,
    startedAt = startedAt,
    finishedAt = finishedAt,
    status = status
)

fun DeliveryEntity.toInvoiceRequest() = InvoiceRequest(
    deliveryId = id.toString(),
    address = address
)
