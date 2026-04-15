package com.ahold.technl.sandbox.service.impl

import com.ahold.technl.sandbox.exception.NoBusinessSummaryExistException
import com.ahold.technl.sandbox.model.BusinessSummaryResponse
import com.ahold.technl.sandbox.repository.DeliveryRepository
import com.ahold.technl.sandbox.service.BusinessSummaryService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Service
class BusinessSummaryServiceImpl(
    private val deliveryRepository: DeliveryRepository,
    @Value("\${business-summary.timezone}") timezone: String
) : BusinessSummaryService {

    private val businessTimezone: ZoneId = ZoneId.of(timezone)

    @Transactional(readOnly = true)
    override fun generateBusinessSummary(): BusinessSummaryResponse {
        val deliveries = findYesterdayDeliveriesStartTime()

        if (deliveries.isEmpty()) {
            throw NoBusinessSummaryExistException(
                "No deliveries exist in yesterday time window or No business summary available for yesterday"
            )
        }
        if (deliveries.size == 1) {
            return BusinessSummaryResponse(deliveries = 1, averageMinutesBetweenDeliveryStart = 0)
        }

        val averageMinutes = deliveries.zipWithNext { a, b -> Duration.between(a, b).toMinutes() }.average().toLong()
        return BusinessSummaryResponse(deliveries = deliveries.size.toLong(), averageMinutesBetweenDeliveryStart = averageMinutes)
    }

    private fun findYesterdayDeliveriesStartTime(): List<Instant> {
        val startOfToday = LocalDate.now(businessTimezone).atStartOfDay(businessTimezone)
        val startOfYesterday = startOfToday.minusDays(1)
        val endOfYesterday = startOfToday.minusNanos(1)

        return deliveryRepository.findStartedAtByStartedAtBetween(
            startOfYesterday.toInstant(),
            endOfYesterday.toInstant()
        )
    }
}
