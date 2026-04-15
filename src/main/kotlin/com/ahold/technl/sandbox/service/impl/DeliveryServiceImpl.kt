package com.ahold.technl.sandbox.service.impl

import com.ahold.technl.sandbox.extension.toEntity
import com.ahold.technl.sandbox.extension.toResponse
import com.ahold.technl.sandbox.model.DeliveryRequest
import com.ahold.technl.sandbox.model.DeliveryResponse
import com.ahold.technl.sandbox.model.DeliveryStatus
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.DeliveryService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class DeliveryServiceImpl(
    private val deliveryRepository: DeliveryRepository
) : DeliveryService {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun createDelivery(request: DeliveryRequest): DeliveryResponse {
        validateDeliveryRequest(request)
        val entity = request.toEntity()
        val saved = deliveryRepository.save(entity)
        return saved.toResponse()
    }

    private fun validateDeliveryRequest(request: DeliveryRequest) {
        when {
            request.status == DeliveryStatus.IN_PROGRESS && request.finishedAt != null ->
                throw IllegalArgumentException("finishedAt must be null when status is IN_PROGRESS")

            request.status == DeliveryStatus.DELIVERED && request.finishedAt == null ->
                throw IllegalArgumentException("finishedAt must be provided when status is DELIVERED")

            request.finishedAt != null && !request.finishedAt.isAfter(request.startedAt) ->
                throw IllegalArgumentException("finishedAt must be after startedAt")
        }
    }
}
