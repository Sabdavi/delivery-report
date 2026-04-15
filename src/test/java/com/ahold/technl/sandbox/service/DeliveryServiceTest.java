package com.ahold.technl.sandbox.service;


import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.mapper.DeliveryMapper;
import com.ahold.technl.sandbox.mapper.InvoiceMapper;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.DeliveryRequest;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.service.impl.DeliveryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DeliveryServiceTest {
    
    public static final String VEHICLE_ID = "vehicle-123";
    public static final String ADDRESS = "Hellingbaan";
    public static final Instant START_AT = Instant.now();
    public static final Instant FINISH_AT = START_AT.plus(Duration.ofHours(1));

    @Mock
    DeliveryRepository deliveryRepository;

    @Mock
    DeliveryMapper deliveryMapper;

    DeliveryServiceImpl deliveryService;
    @BeforeEach
    void setup() {
        deliveryService = new DeliveryServiceImpl(deliveryRepository, deliveryMapper);
    }

    @Test
    public void createDelivery_withInProgressStatusAndNotNullFinishAt_shouldThrowException() {
        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, Instant.now(), START_AT, DeliveryStatus.IN_PROGRESS);
        assertThrows(IllegalArgumentException.class, () -> deliveryService.createDelivery(request));
    }

    @Test
    public void createDelivery_withDeliveredStatusAndNullFinishAt_shouldThrowException() {
        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, null, DeliveryStatus.DELIVERED);
        assertThrows(IllegalArgumentException.class, () -> deliveryService.createDelivery(request));
    }

    @Test
    public void createDelivery_withFinishedAtBeforeStartedAt_shouldThrowException() {
        Instant startedAt = Instant.now();
        Instant finishedAtBeforeStart = startedAt.minus(Duration.ofHours(1));
        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, startedAt, finishedAtBeforeStart, DeliveryStatus.DELIVERED);
        assertThrows(IllegalArgumentException.class, () -> deliveryService.createDelivery(request));
    }

    @Test
    public void createDelivery_withFinishedAtEqualToStartedAt_shouldThrowException() {
        Instant sameTime = Instant.now();
        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, sameTime, sameTime, DeliveryStatus.DELIVERED);
        assertThrows(IllegalArgumentException.class, () -> deliveryService.createDelivery(request));
    }

    @Test
    public void createDelivery_withValidInProgressRequest_shouldSaveDeliveryAndReturnResponse() {

        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT,null, DeliveryStatus.IN_PROGRESS);
        DeliveryEntity mappedEntity = DeliveryEntity.builder()
                .vehicleId(request.vehicleId())
                .address(request.address())
                .startedAt(request.startedAt())
                .finishedAt(request.finishedAt())
                .status(request.status())
                .build();
        UUID id = UUID.randomUUID();
        DeliveryEntity savedEntity = DeliveryEntity.builder()
                .id(id)
                .vehicleId(request.vehicleId())
                .address(request.address())
                .startedAt(request.startedAt())
                .finishedAt(request.finishedAt())
                .status(request.status())
                .build();
        DeliveryResponse expectedResponse = new DeliveryResponse(
                id.toString(),
                request.vehicleId(),
                request.address(),
                request.startedAt(),
                request.finishedAt(),
                request.status()
        );

        when(deliveryMapper.requestToEntity(request)).thenReturn(mappedEntity);
        when(deliveryRepository.save(any(DeliveryEntity.class))).thenReturn(savedEntity);
        when(deliveryMapper.entityToResponse(savedEntity)).thenReturn(expectedResponse);

        DeliveryResponse delivery = deliveryService.createDelivery(request);
        assertThat(delivery.id()).isEqualTo(id.toString());
        assertThat(delivery.address()).isEqualTo(ADDRESS);
        assertThat(delivery.vehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(delivery.status()).isEqualTo( DeliveryStatus.IN_PROGRESS);
        assertThat(delivery.startedAt()).isEqualTo(START_AT);

        ArgumentCaptor<DeliveryEntity> captor = ArgumentCaptor.forClass(DeliveryEntity.class);
        verify(deliveryMapper).requestToEntity(request);
        verify(deliveryRepository).save(captor.capture());
        verify(deliveryMapper).entityToResponse(savedEntity);
        DeliveryEntity savedArg = captor.getValue();

        assertThat(savedArg.getVehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(savedArg.getAddress()).isEqualTo(ADDRESS);
        assertThat(savedArg.getStartedAt()).isEqualTo(START_AT);
        assertThat(savedArg.getStatus()).isEqualTo(DeliveryStatus.IN_PROGRESS);
        assertThat(savedArg.getFinishedAt()).isNull();
    }

    @Test
    public void createDelivery_withValidDeliveredRequest_shouldSaveDeliveryAndReturnResponse() {

        DeliveryRequest request = new DeliveryRequest(VEHICLE_ID, ADDRESS, START_AT, FINISH_AT, DeliveryStatus.DELIVERED);
        DeliveryEntity mappedEntity = DeliveryEntity.builder()
                .vehicleId(request.vehicleId())
                .address(request.address())
                .startedAt(request.startedAt())
                .finishedAt(request.finishedAt())
                .status(request.status())
                .build();
        UUID id = UUID.randomUUID();
        DeliveryEntity savedEntity = DeliveryEntity.builder()
                .id(id)
                .vehicleId(request.vehicleId())
                .address(request.address())
                .startedAt(request.startedAt())
                .finishedAt(request.finishedAt())
                .status(request.status())
                .build();
        DeliveryResponse expectedResponse = new DeliveryResponse(
                id.toString(),
                request.vehicleId(),
                request.address(),
                request.startedAt(),
                request.finishedAt(),
                request.status()
        );

        when(deliveryMapper.requestToEntity(request)).thenReturn(mappedEntity);
        when(deliveryRepository.save(any(DeliveryEntity.class))).thenReturn(savedEntity);
        when(deliveryMapper.entityToResponse(savedEntity)).thenReturn(expectedResponse);

        DeliveryResponse delivery = deliveryService.createDelivery(request);
        assertThat(delivery.id()).isEqualTo(id.toString());
        assertThat(delivery.address()).isEqualTo(ADDRESS);
        assertThat(delivery.vehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(delivery.status()).isEqualTo( DeliveryStatus.DELIVERED);
        assertThat(delivery.startedAt()).isEqualTo(START_AT);
        assertThat(delivery.finishedAt()).isEqualTo(FINISH_AT);

        ArgumentCaptor<DeliveryEntity> captor = ArgumentCaptor.forClass(DeliveryEntity.class);
        verify(deliveryMapper).requestToEntity(request);
        verify(deliveryRepository).save(captor.capture());
        verify(deliveryMapper).entityToResponse(savedEntity);
        DeliveryEntity savedArg = captor.getValue();

        assertThat(savedArg.getVehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(savedArg.getAddress()).isEqualTo(ADDRESS);
        assertThat(savedArg.getStartedAt()).isEqualTo(START_AT);
        assertThat(savedArg.getStatus()).isEqualTo(DeliveryStatus.DELIVERED);
        assertThat(savedArg.getFinishedAt()).isEqualTo(FINISH_AT);
    }
}
