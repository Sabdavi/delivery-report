package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.model.DeliveryRequest;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = DeliveryMapperImpl.class)
class DeliveryMapperTest {

    private static final String VEHICLE_ID = "vehicle-123";
    private static final String ADDRESS = "Hellingbaan";
    private static final Instant STARTED_AT = Instant.parse("2024-06-01T10:00:00Z");
    private static final Instant FINISHED_AT = STARTED_AT.plus(Duration.ofHours(1));

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Test
    void requestToEntity_shouldMapAllFields() {
        DeliveryRequest request = new DeliveryRequest(
                VEHICLE_ID,
                ADDRESS,
                STARTED_AT,
                FINISHED_AT,
                DeliveryStatus.DELIVERED
        );

        DeliveryEntity entity = deliveryMapper.requestToEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull();
        assertThat(entity.getVehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(entity.getAddress()).isEqualTo(ADDRESS);
        assertThat(entity.getStartedAt()).isEqualTo(STARTED_AT);
        assertThat(entity.getFinishedAt()).isEqualTo(FINISHED_AT);
        assertThat(entity.getStatus()).isEqualTo(DeliveryStatus.DELIVERED);
    }

    @Test
    void entityToResponse_shouldMapAllFieldsAndConvertIdToString() {
        UUID id = UUID.randomUUID();
        DeliveryEntity entity = DeliveryEntity.builder()
                .id(id)
                .vehicleId(VEHICLE_ID)
                .address(ADDRESS)
                .startedAt(STARTED_AT)
                .finishedAt(FINISHED_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        DeliveryResponse response = deliveryMapper.entityToResponse(entity);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id.toString());
        assertThat(response.vehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(response.address()).isEqualTo(ADDRESS);
        assertThat(response.startedAt()).isEqualTo(STARTED_AT);
        assertThat(response.finishedAt()).isEqualTo(FINISHED_AT);
        assertThat(response.status()).isEqualTo(DeliveryStatus.DELIVERED);
    }

    @Test
    void entityToResponse_shouldKeepNullFinishedAt() {
        DeliveryEntity entity = DeliveryEntity.builder()
                .id(UUID.randomUUID())
                .vehicleId(VEHICLE_ID)
                .address(ADDRESS)
                .startedAt(STARTED_AT)
                .finishedAt(null)
                .status(DeliveryStatus.IN_PROGRESS)
                .build();

        DeliveryResponse response = deliveryMapper.entityToResponse(entity);

        assertThat(response.finishedAt()).isNull();
        assertThat(response.status()).isEqualTo(DeliveryStatus.IN_PROGRESS);
    }
}
