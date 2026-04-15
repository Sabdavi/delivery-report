package com.ahold.technl.sandbox.service.impl;

import com.ahold.technl.sandbox.exception.NoBusinessSummaryExistException;
import com.ahold.technl.sandbox.model.BusinessSummaryResponse;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.service.BusinessSummaryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class BusinessSummaryServiceImpl implements BusinessSummaryService {

    private final DeliveryRepository deliveryRepository;
    private final ZoneId businessTimezone;

    public BusinessSummaryServiceImpl(
            DeliveryRepository deliveryRepository,
            @Value("${business-summary.timezone}") String timezone) {
        this.deliveryRepository = deliveryRepository;
        this.businessTimezone = ZoneId.of(timezone);
    }

    @Override
    @Transactional(readOnly = true)
    public BusinessSummaryResponse generateBusinessSummary() {

        List<Instant> deliveries = findYesterdayDeliveriesStartTime();
        if (deliveries.isEmpty()) {
            throw new NoBusinessSummaryExistException("No deliveries exist in yesterday time window or No business summary available for yesterday");
        }
        if (deliveries.size() == 1) {
            return new BusinessSummaryResponse(1, 0);
        }

        return constructBusinessSummaryResponse(deliveries);
    }

    private BusinessSummaryResponse constructBusinessSummaryResponse(List<Instant> startTimes) {
        long averageMinutes = findAverageTime(startTimes);
        return new BusinessSummaryResponse(startTimes.size(), averageMinutes);
    }

    private long findAverageTime(List<Instant> startTimes) {
        long totalMinutes = 0L;
        for (int i = 1; i < startTimes.size(); i++) {
            totalMinutes += Duration.between(startTimes.get(i - 1), startTimes.get(i)).toMinutes();
        }
        return totalMinutes / (startTimes.size() - 1);
    }

    private List<Instant> findYesterdayDeliveriesStartTime() {
        ZonedDateTime startOfToday = LocalDate.now(businessTimezone).atStartOfDay(businessTimezone);
        ZonedDateTime startOfYesterday = startOfToday.minusDays(1);
        ZonedDateTime endOfYesterday = startOfToday.minusNanos(1);

        Instant from = startOfYesterday.toInstant();
        Instant to = endOfYesterday.toInstant();

        return deliveryRepository.findStartedAtByStatusAndStartedAtBetween(DeliveryStatus.IN_PROGRESS, from, to);
    }
}
