package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.InvoiceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InvoiceMapperImpl.class)
class InvoiceMapperTest {

    private static final String VEHICLE_ID = "vehicle-123";
    private static final String ADDRESS = "Hellingbaan";
    private static final Instant STARTED_AT = Instant.parse("2024-06-01T10:00:00Z");

    @Autowired
    private InvoiceMapper invoiceMapper;

    @Test
    void entityToInvoiceRequest_shouldMapIdAndAddress() {
        UUID id = UUID.randomUUID();
        DeliveryEntity entity = DeliveryEntity.builder()
                .id(id)
                .vehicleId(VEHICLE_ID)
                .address(ADDRESS)
                .startedAt(STARTED_AT)
                .finishedAt(null)
                .status(DeliveryStatus.IN_PROGRESS)
                .build();

        InvoiceRequest request = invoiceMapper.entityToInvoiceRequest(entity);

        assertThat(request).isNotNull();
        assertThat(request.deliveryId()).isEqualTo(id.toString());
        assertThat(request.address()).isEqualTo(ADDRESS);
    }

    @Test
    void entitiesToInvoiceRequests_shouldMapAllEntities() {
        DeliveryEntity first = DeliveryEntity.builder()
                .id(UUID.randomUUID())
                .vehicleId(VEHICLE_ID)
                .address("Address 1")
                .startedAt(STARTED_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();
        DeliveryEntity second = DeliveryEntity.builder()
                .id(UUID.randomUUID())
                .vehicleId(VEHICLE_ID)
                .address("Address 2")
                .startedAt(STARTED_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        List<InvoiceRequest> requests = invoiceMapper.entitiesToInvoiceRequests(List.of(first, second));

        assertThat(requests).hasSize(2);
        assertThat(requests.get(0).deliveryId()).isEqualTo(first.getId().toString());
        assertThat(requests.get(0).address()).isEqualTo("Address 1");
        assertThat(requests.get(1).deliveryId()).isEqualTo(second.getId().toString());
        assertThat(requests.get(1).address()).isEqualTo("Address 2");
    }
}
