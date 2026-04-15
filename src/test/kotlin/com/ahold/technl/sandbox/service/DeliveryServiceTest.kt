package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.entity.DeliveryEntity
import com.ahold.technl.sandbox.model.DeliveryRequest
import com.ahold.technl.sandbox.model.DeliveryStatus
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.impl.DeliveryServiceImpl
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.capture
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Duration
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class DeliveryServiceTest {

    companion object {
        private const val VEHICLE_ID = "vehicle-123"
        private const val ADDRESS = "Hellingbaan"
        private val START_AT: Instant = Instant.now()
        private val FINISH_AT: Instant = START_AT.plus(Duration.ofHours(1))
    }

    @Mock
    lateinit var deliveryRepository: DeliveryRepository

    lateinit var deliveryService: DeliveryService

    @BeforeEach
    fun setup() {
        deliveryService = DeliveryServiceImpl(deliveryRepository)
    }

    @Test
    fun `createDelivery with IN_PROGRESS status and finishedAt should throw exception`() {
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, FINISH_AT, DeliveryStatus.IN_PROGRESS)

        assertThrows<IllegalArgumentException> { deliveryService.createDelivery(request) }
    }

    @Test
    fun `createDelivery with DELIVERED status and no finishedAt should throw exception`() {
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, null, DeliveryStatus.DELIVERED)

        assertThrows<IllegalArgumentException> { deliveryService.createDelivery(request) }
    }

    @Test
    fun `createDelivery with finishedAt before startedAt should throw exception`() {
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, START_AT.minusSeconds(60), DeliveryStatus.DELIVERED)

        assertThrows<IllegalArgumentException> { deliveryService.createDelivery(request) }
    }

    @Test
    fun `createDelivery with finishedAt equal to startedAt should throw exception`() {
        val sameTime = Instant.now()
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, sameTime, sameTime, DeliveryStatus.DELIVERED)

        assertThrows<IllegalArgumentException> { deliveryService.createDelivery(request) }
    }

    @Test
    fun `createDelivery with valid IN_PROGRESS request should save and return response`() {
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, null, DeliveryStatus.IN_PROGRESS)
        val id = UUID.randomUUID()
        val savedEntity = DeliveryEntity(
            id = id,
            vehicleId = request.vehicleId!!,
            address = request.address!!,
            startedAt = request.startedAt!!,
            finishedAt = request.finishedAt,
            status = request.status!!
        )

        whenever(deliveryRepository.save(any<DeliveryEntity>())).thenReturn(savedEntity)

        val response = deliveryService.createDelivery(request)

        assertThat(response.id).isEqualTo(id.toString())
        assertThat(response.vehicleId).isEqualTo(VEHICLE_ID)
        assertThat(response.address).isEqualTo(ADDRESS)
        assertThat(response.startedAt).isEqualTo(START_AT)
        assertThat(response.status).isEqualTo(DeliveryStatus.IN_PROGRESS)
        assertThat(response.finishedAt).isNull()

        val captor = ArgumentCaptor.forClass(DeliveryEntity::class.java)
        verify(deliveryRepository).save(capture(captor))
        val savedArg = captor.value

        assertThat(savedArg.vehicleId).isEqualTo(VEHICLE_ID)
        assertThat(savedArg.address).isEqualTo(ADDRESS)
        assertThat(savedArg.startedAt).isEqualTo(START_AT)
        assertThat(savedArg.status).isEqualTo(DeliveryStatus.IN_PROGRESS)
        assertThat(savedArg.finishedAt).isNull()
    }

    @Test
    fun `createDelivery with valid DELIVERED request should save and return response`() {
        val request = DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, FINISH_AT, DeliveryStatus.DELIVERED)
        val id = UUID.randomUUID()
        val savedEntity = DeliveryEntity(
            id = id,
            vehicleId = request.vehicleId!!,
            address = request.address!!,
            startedAt = request.startedAt!!,
            finishedAt = request.finishedAt,
            status = request.status!!
        )

        whenever(deliveryRepository.save(any<DeliveryEntity>())).thenReturn(savedEntity)

        val response = deliveryService.createDelivery(request)

        assertThat(response.id).isEqualTo(id.toString())
        assertThat(response.vehicleId).isEqualTo(VEHICLE_ID)
        assertThat(response.address).isEqualTo(ADDRESS)
        assertThat(response.startedAt).isEqualTo(START_AT)
        assertThat(response.status).isEqualTo(DeliveryStatus.DELIVERED)
        assertThat(response.finishedAt).isEqualTo(FINISH_AT)

        val captor = ArgumentCaptor.forClass(DeliveryEntity::class.java)
        verify(deliveryRepository).save(capture(captor))
        val savedArg = captor.value

        assertThat(savedArg.vehicleId).isEqualTo(VEHICLE_ID)
        assertThat(savedArg.address).isEqualTo(ADDRESS)
        assertThat(savedArg.startedAt).isEqualTo(START_AT)
        assertThat(savedArg.status).isEqualTo(DeliveryStatus.DELIVERED)
        assertThat(savedArg.finishedAt).isEqualTo(FINISH_AT)
    }
}
