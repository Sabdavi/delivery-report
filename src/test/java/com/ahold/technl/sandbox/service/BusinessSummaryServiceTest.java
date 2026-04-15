package com.ahold.technl.sandbox.service;

import com.ahold.technl.sandbox.model.BusinessSummaryResponse;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.service.impl.BusinessSummaryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusinessSummaryServiceTest {

    private static final ZoneId AMSTERDAM = ZoneId.of("Europe/Amsterdam");

    @Mock
    DeliveryRepository deliveryRepository;


    BusinessSummaryService businessSummaryService;

    @BeforeEach
    void setup() {
        businessSummaryService = new BusinessSummaryServiceImpl(deliveryRepository, "Europe/Amsterdam");
    }

    @Test
    void generateBusinessSummary_withNoDeliveries_shouldReturnEmpty() {
        when(deliveryRepository.findStartedAtByStatusAndStartedAtBetween(
                eq(DeliveryStatus.IN_PROGRESS), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of());

        assertThatThrownBy(()->businessSummaryService.generateBusinessSummary());
    }

    @Test
    void generateBusinessSummary_withSingleDelivery_shouldReturn1DeliveryAndZeroAverage() {
        when(deliveryRepository.findStartedAtByStatusAndStartedAtBetween(
                eq(DeliveryStatus.IN_PROGRESS), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(yesterdayAt(10, 0)));

        BusinessSummaryResponse result = businessSummaryService.generateBusinessSummary();

        assertThat(result).isNotNull();
        assertThat(result.deliveries()).isEqualTo(1);
        assertThat(result.averageMinutesBetweenDeliveryStart()).isEqualTo(0);
    }

    @Test
    void generateBusinessSummary_withThreeDeliveries_shouldReturn240MinutesAverage() {
        Instant t1 = yesterdayAt(1, 0);
        Instant t2 = yesterdayAt(3, 0);
        Instant t3 = yesterdayAt(9, 0);

        when(deliveryRepository.findStartedAtByStatusAndStartedAtBetween(
                eq(DeliveryStatus.IN_PROGRESS), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(t1, t2, t3));

        BusinessSummaryResponse result = businessSummaryService.generateBusinessSummary();

        assertThat(result).isNotNull();
        assertThat(result.deliveries()).isEqualTo(3);
        assertThat(result.averageMinutesBetweenDeliveryStart()).isEqualTo(240);
    }

    @Test
    void generateBusinessSummary_withTwoDeliveries_shouldReturnExactGap() {
        Instant t1 = yesterdayAt(8, 0);
        Instant t2 = yesterdayAt(10, 30);

        when(deliveryRepository.findStartedAtByStatusAndStartedAtBetween(
                eq(DeliveryStatus.IN_PROGRESS), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(t1, t2));

        BusinessSummaryResponse result = businessSummaryService.generateBusinessSummary();

        assertThat(result).isNotNull();
        assertThat(result.deliveries()).isEqualTo(2);
        assertThat(result.averageMinutesBetweenDeliveryStart()).isEqualTo(150);
    }

    @Test
    void generateBusinessSummary_withEquallySpacedDeliveries_shouldReturnConstantInterval() {
        Instant t1 = yesterdayAt(6, 0);
        Instant t2 = yesterdayAt(8, 0);
        Instant t3 = yesterdayAt(10, 0);
        Instant t4 = yesterdayAt(12, 0);

        when(deliveryRepository.findStartedAtByStatusAndStartedAtBetween(
                eq(DeliveryStatus.IN_PROGRESS), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(t1, t2, t3, t4));

        BusinessSummaryResponse result = businessSummaryService.generateBusinessSummary();

        assertThat(result).isNotNull();
        assertThat(result.deliveries()).isEqualTo(4);
        assertThat(result.averageMinutesBetweenDeliveryStart()).isEqualTo(120);
    }

    private Instant yesterdayAt(int hour, int minute) {
        LocalDate yesterday = LocalDate.now(AMSTERDAM).minusDays(1);
        return yesterday.atTime(hour, minute).atZone(AMSTERDAM).toInstant();
    }
}

