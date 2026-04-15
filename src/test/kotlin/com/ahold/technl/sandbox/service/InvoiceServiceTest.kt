package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.client.InvoiceApiClient
import com.ahold.technl.sandbox.entity.DeliveryEntity
import com.ahold.technl.sandbox.model.DeliveryStatus
import com.ahold.technl.sandbox.model.InvoiceRequest
import com.ahold.technl.sandbox.model.InvoiceResponse
import com.ahold.technl.sandbox.model.IssueInvoiceRequest
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.impl.InvoiceServiceImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.groups.Tuple
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@ExtendWith(MockitoExtension::class)
class InvoiceServiceTest {

    companion object {
        private const val VEHICLE_ID = "vehicle-123"
        private const val ADDRESS = "Hellingbaan"
        private val START_AT: Instant = Instant.now()
        private val FINISH_AT: Instant = START_AT.plus(Duration.ofHours(1))
    }

    @Mock
    lateinit var invoiceApiClient: InvoiceApiClient

    @Mock
    lateinit var deliveryRepository: DeliveryRepository

    lateinit var executorService: ExecutorService
    lateinit var invoiceService: InvoiceService

    @BeforeEach
    fun setup() {
        executorService = Executors.newFixedThreadPool(10)
        invoiceService = InvoiceServiceImpl(invoiceApiClient, deliveryRepository, executorService)
    }

    @AfterEach
    fun tearDown() {
        executorService.shutdown()
    }

    @Test
    fun `issueInvoice with healthy invoice server should return response`() {
        val deliveryId1 = UUID.randomUUID()
        val deliveryId2 = UUID.randomUUID()

        val entity1 = DeliveryEntity(deliveryId1, VEHICLE_ID, ADDRESS, START_AT, FINISH_AT, DeliveryStatus.DELIVERED)
        val entity2 = DeliveryEntity(deliveryId2, VEHICLE_ID, "Noord", START_AT, FINISH_AT, DeliveryStatus.DELIVERED)

        val invoiceId1 = UUID.randomUUID().toString()
        val invoiceId2 = UUID.randomUUID().toString()

        whenever(deliveryRepository.findAllByIdInAndStatus(listOf(deliveryId1, deliveryId2), DeliveryStatus.DELIVERED))
            .thenReturn(listOf(entity1, entity2))
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId1.toString(), ADDRESS)))
            .thenReturn(InvoiceResponse(invoiceId1, true))
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId2.toString(), "Noord")))
            .thenReturn(InvoiceResponse(invoiceId2, true))

        val request = IssueInvoiceRequest(listOf(deliveryId1.toString(), deliveryId2.toString()))
        val response = invoiceService.issueInvoice(request)

        assertThat(response.invoiceElements).hasSize(2)
        assertThat(response.invoiceElements)
            .extracting("deliveryId", "invoiceId")
            .containsExactlyInAnyOrder(
                Tuple.tuple(deliveryId1.toString(), invoiceId1),
                Tuple.tuple(deliveryId2.toString(), invoiceId2)
            )

        verify(invoiceApiClient).issueInvoice(InvoiceRequest(deliveryId1.toString(), ADDRESS))
        verify(invoiceApiClient).issueInvoice(InvoiceRequest(deliveryId2.toString(), "Noord"))
    }

    @Test
    fun `issueInvoice should execute requests in parallel`() {
        val deliveryId1 = UUID.randomUUID()
        val deliveryId2 = UUID.randomUUID()

        val entity1 = DeliveryEntity(deliveryId1, VEHICLE_ID, "Hellingbaan", START_AT, FINISH_AT, DeliveryStatus.DELIVERED)
        val entity2 = DeliveryEntity(deliveryId2, VEHICLE_ID, "Noord", START_AT, FINISH_AT, DeliveryStatus.DELIVERED)

        val invoiceId1 = UUID.randomUUID().toString()
        val invoiceId2 = UUID.randomUUID().toString()

        whenever(deliveryRepository.findAllByIdInAndStatus(listOf(deliveryId1, deliveryId2), DeliveryStatus.DELIVERED))
            .thenReturn(listOf(entity1, entity2))
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId1.toString(), "Hellingbaan")))
            .thenAnswer {
                Thread.sleep(1000)
                InvoiceResponse(invoiceId1, true)
            }
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId2.toString(), "Noord")))
            .thenAnswer {
                Thread.sleep(1000)
                InvoiceResponse(invoiceId2, true)
            }

        val request = IssueInvoiceRequest(listOf(deliveryId1.toString(), deliveryId2.toString()))

        val start = System.currentTimeMillis()
        invoiceService.issueInvoice(request)
        val elapsed = System.currentTimeMillis() - start

        assertThat(elapsed).isLessThan(2000)

        verify(invoiceApiClient).issueInvoice(InvoiceRequest(deliveryId1.toString(), "Hellingbaan"))
        verify(invoiceApiClient).issueInvoice(InvoiceRequest(deliveryId2.toString(), "Noord"))
    }

    @Test
    fun `issueInvoice with empty input should throw and not call api client`() {
        val request = IssueInvoiceRequest(emptyList())

        assertThrows<IllegalArgumentException> { invoiceService.issueInvoice(request) }

        verify(invoiceApiClient, never()).issueInvoice(any())
    }

    @Test
    fun `issueInvoice when one call fails should return only successful responses`() {
        val deliveryId1 = UUID.randomUUID()
        val deliveryId2 = UUID.randomUUID()

        val entity1 = DeliveryEntity(deliveryId1, VEHICLE_ID, "Hellingbaan", START_AT, FINISH_AT, DeliveryStatus.DELIVERED)
        val entity2 = DeliveryEntity(deliveryId2, VEHICLE_ID, "Noord", START_AT, FINISH_AT, DeliveryStatus.DELIVERED)

        val invoiceId1 = UUID.randomUUID().toString()

        whenever(deliveryRepository.findAllByIdInAndStatus(listOf(deliveryId1, deliveryId2), DeliveryStatus.DELIVERED))
            .thenReturn(listOf(entity1, entity2))
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId1.toString(), "Hellingbaan")))
            .thenReturn(InvoiceResponse(invoiceId1, true))
        whenever(invoiceApiClient.issueInvoice(InvoiceRequest(deliveryId2.toString(), "Noord")))
            .thenThrow(IllegalStateException("downstream failed"))

        val request = IssueInvoiceRequest(listOf(deliveryId1.toString(), deliveryId2.toString()))
        val response = invoiceService.issueInvoice(request)

        assertThat(response.invoiceElements).hasSize(1)
        assertThat(response.invoiceElements[0].deliveryId).isEqualTo(deliveryId1.toString())
        assertThat(response.invoiceElements[0].invoiceId).isEqualTo(invoiceId1)
    }

    @Test
    fun `issueInvoice with non-delivered status should throw`() {
        val deliveryId = UUID.randomUUID()
        whenever(deliveryRepository.findAllByIdInAndStatus(listOf(deliveryId), DeliveryStatus.DELIVERED))
            .thenReturn(emptyList())

        val request = IssueInvoiceRequest(listOf(deliveryId.toString()))

        assertThrows<IllegalArgumentException> { invoiceService.issueInvoice(request) }
    }

    @Test
    fun `issueInvoice with invalid UUID should throw`() {
        val request = IssueInvoiceRequest(listOf("not-a-uuid"))

        assertThrows<IllegalArgumentException> { invoiceService.issueInvoice(request) }

        verify(invoiceApiClient, never()).issueInvoice(any())
    }
}
