package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.model.DeliveryRequest
import com.ahold.technl.sandbox.model.DeliveryResponse

interface DeliveryService {
    fun createDelivery(request: DeliveryRequest): DeliveryResponse
}
