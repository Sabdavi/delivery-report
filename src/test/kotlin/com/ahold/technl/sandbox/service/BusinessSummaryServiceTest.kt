package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.exception.NoBusinessSummaryExistException
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.impl.BusinessSummaryServiceImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@ExtendWith(MockitoExtension::class)
class BusinessSummaryServiceTest {

    companion object {
        private val AMSTERDAM = ZoneId.of("Europe/Amsterdam")
    }

    @Mock
    lateinit var deliveryRepository: DeliveryRepository

    lateinit var businessSummaryService: BusinessSummaryService

    @BeforeEach
    fun setup() {
        businessSummaryService = BusinessSummaryServiceImpl(deliveryRepository, "Europe/Amsterdam")
    }

    @Test
    fun `generateBusinessSummary with no deliveries should throw`() {
        whenever(
            deliveryRepository.findStartedAtByStartedAtBetween(any(), any())
        ).thenReturn(emptyList())

        assertThatThrownBy { businessSummaryService.generateBusinessSummary() }
            .isInstanceOf(NoBusinessSummaryExistException::class.java)
    }

    @Test
    fun `generateBusinessSummary with single delivery should return 1 delivery and zero average`() {
        whenever(
            deliveryRepository.findStartedAtByStartedAtBetween(any(), any())
        ).thenReturn(listOf(yesterdayAt(10, 0)))

        val result = businessSummaryService.generateBusinessSummary()

        assertThat(result).isNotNull
        assertThat(result.deliveries).isEqualTo(1)
        assertThat(result.averageMinutesBetweenDeliveryStart).isEqualTo(0)
    }

    @Test
    fun `generateBusinessSummary with three deliveries should return 240 minutes average`() {
        val t1 = yesterdayAt(1, 0)
        val t2 = yesterdayAt(3, 0)
        val t3 = yesterdayAt(9, 0)

        whenever(
            deliveryRepository.findStartedAtByStartedAtBetween(any(), any())
        ).thenReturn(listOf(t1, t2, t3))

        val result = businessSummaryService.generateBusinessSummary()

        assertThat(result).isNotNull
        assertThat(result.deliveries).isEqualTo(3)
        assertThat(result.averageMinutesBetweenDeliveryStart).isEqualTo(240)
    }

    @Test
    fun `generateBusinessSummary with two deliveries should return exact gap`() {
        val t1 = yesterdayAt(8, 0)
        val t2 = yesterdayAt(10, 30)

        whenever(
            deliveryRepository.findStartedAtByStartedAtBetween(any(), any())
        ).thenReturn(listOf(t1, t2))

        val result = businessSummaryService.generateBusinessSummary()

        assertThat(result).isNotNull
        assertThat(result.deliveries).isEqualTo(2)
        assertThat(result.averageMinutesBetweenDeliveryStart).isEqualTo(150)
    }

    @Test
    fun `generateBusinessSummary with equally spaced deliveries should return constant interval`() {
        val t1 = yesterdayAt(6, 0)
        val t2 = yesterdayAt(8, 0)
        val t3 = yesterdayAt(10, 0)
        val t4 = yesterdayAt(12, 0)

        whenever(
            deliveryRepository.findStartedAtByStartedAtBetween(any(), any())
        ).thenReturn(listOf(t1, t2, t3, t4))

        val result = businessSummaryService.generateBusinessSummary()

        assertThat(result).isNotNull
        assertThat(result.deliveries).isEqualTo(4)
        assertThat(result.averageMinutesBetweenDeliveryStart).isEqualTo(120)
    }

    private fun yesterdayAt(hour: Int, minute: Int): Instant {
        val yesterday = LocalDate.now(AMSTERDAM).minusDays(1)
        return yesterday.atTime(hour, minute).atZone(AMSTERDAM).toInstant()
    }
}
