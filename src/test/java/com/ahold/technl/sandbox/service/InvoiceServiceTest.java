package com.ahold.technl.sandbox.service;

import com.ahold.technl.sandbox.client.InvoiceApiClient;
import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.mapper.InvoiceMapper;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.InvoiceElement;
import com.ahold.technl.sandbox.model.InvoiceRequest;
import com.ahold.technl.sandbox.model.InvoiceResponse;
import com.ahold.technl.sandbox.model.IssueInvoiceRequest;
import com.ahold.technl.sandbox.model.IssueInvoiceResponse;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.service.impl.InvoiceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InvoiceServiceTest {

    private static final String VEHICLE_ID = "vehicle-123";
    private static final String ADDRESS = "Hellingbaan";
    private static final Instant START_AT = Instant.now();
    private static final Instant FINISH_AT = START_AT.plus(Duration.ofHours(1));

    @Mock
    InvoiceApiClient invoiceApiClient;

    @Mock
    InvoiceMapper invoiceMapper;

    @Mock
    DeliveryRepository deliveryRepository;

    InvoiceService invoiceService;

    @BeforeEach
    void setup() {
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        invoiceService = new InvoiceServiceImpl(invoiceMapper, invoiceApiClient, deliveryRepository, executorService);
    }

    @Test
    void issueInvoice_withHealthyInvoiceServer_shouldReturnResponse() {
        UUID deliveryId1 = UUID.randomUUID();
        UUID deliveryId2 = UUID.randomUUID();

        DeliveryEntity deliveredEntity1 = DeliveryEntity.builder()
                .id(deliveryId1)
                .vehicleId(VEHICLE_ID)
                .address(ADDRESS)
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();
        DeliveryEntity deliveredEntity2 = DeliveryEntity.builder()
                .id(deliveryId2)
                .vehicleId(VEHICLE_ID)
                .address("Noord")
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        IssueInvoiceRequest request = new IssueInvoiceRequest(List.of(deliveryId1.toString(), deliveryId2.toString()));
        InvoiceRequest invoiceRequest1 = new InvoiceRequest(deliveryId1.toString(), "Hellingbaan");
        InvoiceRequest invoiceRequest2 = new InvoiceRequest(deliveryId2.toString(), "Noord");
        List<InvoiceRequest> mappedInvoiceRequests = List.of(invoiceRequest1, invoiceRequest2);

        String invoiceId1 = UUID.randomUUID().toString();
        InvoiceResponse invoiceResponse1 = new InvoiceResponse(invoiceId1, true);

        String invoiceId2 = UUID.randomUUID().toString();
        InvoiceResponse invoiceResponse2 = new InvoiceResponse(invoiceId2, true);

        when(deliveryRepository.findByIdAndStatus(deliveryId1, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity1));
        when(deliveryRepository.findByIdAndStatus(deliveryId2, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity2));
        when(invoiceMapper.entitiesToInvoiceRequests(argThat(list -> list.size() == 2 && list.contains(deliveredEntity1) && list.contains(deliveredEntity2))))
                .thenReturn(mappedInvoiceRequests);
        when(invoiceApiClient.issueInvoice(invoiceRequest1)).thenReturn(invoiceResponse1);
        when(invoiceApiClient.issueInvoice(invoiceRequest2)).thenReturn(invoiceResponse2);

        IssueInvoiceResponse invoiceResponse = invoiceService.issueInvoice(request);

        assertThat(invoiceResponse.invoiceElements()).hasSize(2);
        assertThat(invoiceResponse.invoiceElements())
                .extracting(InvoiceElement::deliveryId, InvoiceElement::invoiceId)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(deliveryId1.toString(), invoiceId1),
                        org.assertj.core.groups.Tuple.tuple(deliveryId2.toString(), invoiceId2)
                );

        verify(invoiceApiClient).issueInvoice(invoiceRequest1);
        verify(invoiceApiClient).issueInvoice(invoiceRequest2);
    }

    @Test
    void issueInvoice_withHealthyInvoiceServer_shouldReturnResponseAndExecuteRequestsInparallel() {
        UUID deliveryId1 = UUID.randomUUID();
        UUID deliveryId2 = UUID.randomUUID();

        DeliveryEntity deliveredEntity1 = DeliveryEntity.builder()
                .id(deliveryId1)
                .vehicleId(VEHICLE_ID)
                .address("Hellingbaan")
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();
        DeliveryEntity deliveredEntity2 = DeliveryEntity.builder()
                .id(deliveryId2)
                .vehicleId(VEHICLE_ID)
                .address("Noord")
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        IssueInvoiceRequest request = new IssueInvoiceRequest(List.of(deliveryId1.toString(), deliveryId2.toString()));
        InvoiceRequest invoiceRequest1 = new InvoiceRequest(deliveryId1.toString(), "Hellingbaan");
        InvoiceRequest invoiceRequest2 = new InvoiceRequest(deliveryId2.toString(), "Noord");
        List<InvoiceRequest> mappedInvoiceRequests = List.of(invoiceRequest1, invoiceRequest2);

        String invoiceId1 = UUID.randomUUID().toString();
        InvoiceResponse invoiceResponse1 = new InvoiceResponse(invoiceId1, true);

        String invoiceId2 = UUID.randomUUID().toString();
        InvoiceResponse invoiceResponse2 = new InvoiceResponse(invoiceId2, true);

        when(deliveryRepository.findByIdAndStatus(deliveryId1, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity1));
        when(deliveryRepository.findByIdAndStatus(deliveryId2, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity2));
        when(invoiceMapper.entitiesToInvoiceRequests(any())).thenReturn(mappedInvoiceRequests);
        when(invoiceApiClient.issueInvoice(invoiceRequest1)).thenAnswer(invocation -> {
            Thread.sleep(1000);
            return invoiceResponse1;
        });
        when(invoiceApiClient.issueInvoice(invoiceRequest2)).thenAnswer(invocation -> {
            Thread.sleep(1000);
            return invoiceResponse2;
        });

        long start = System.currentTimeMillis();
        invoiceService.issueInvoice(request);
        long elapsed = System.currentTimeMillis() - start;
        assertThat(elapsed).isLessThan(2000);

        verify(invoiceApiClient).issueInvoice(invoiceRequest1);
        verify(invoiceApiClient).issueInvoice(invoiceRequest2);
    }

    @Test
    void issueInvoice_withEmptyInput_shouldThrowAndNotCallApiClient() {
        IssueInvoiceRequest request = new IssueInvoiceRequest(List.of());

        assertThrows(IllegalArgumentException.class, () -> invoiceService.issueInvoice(request));

        verify(invoiceApiClient, never()).issueInvoice(any());
        verify(invoiceMapper, never()).entitiesToInvoiceRequests(any());
    }

    @Test
    void issueInvoice_whenOneCallFails_shouldReturnOnlySuccessfulResponses() {
        UUID deliveryId1 = UUID.randomUUID();
        UUID deliveryId2 = UUID.randomUUID();

        DeliveryEntity deliveredEntity1 = DeliveryEntity.builder()
                .id(deliveryId1)
                .vehicleId(VEHICLE_ID)
                .address("Hellingbaan")
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();
        DeliveryEntity deliveredEntity2 = DeliveryEntity.builder()
                .id(deliveryId2)
                .vehicleId(VEHICLE_ID)
                .address("Noord")
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        IssueInvoiceRequest request = new IssueInvoiceRequest(List.of(deliveryId1.toString(), deliveryId2.toString()));
        InvoiceRequest invoiceRequest1 = new InvoiceRequest(deliveryId1.toString(), "Hellingbaan");
        InvoiceRequest invoiceRequest2 = new InvoiceRequest(deliveryId2.toString(), "Noord");
        List<InvoiceRequest> mappedInvoiceRequests = List.of(invoiceRequest1, invoiceRequest2);

        InvoiceResponse invoiceResponse1 = new InvoiceResponse(UUID.randomUUID().toString(), true);

        when(deliveryRepository.findByIdAndStatus(deliveryId1, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity1));
        when(deliveryRepository.findByIdAndStatus(deliveryId2, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity2));
        when(invoiceMapper.entitiesToInvoiceRequests(any())).thenReturn(mappedInvoiceRequests);
        when(invoiceApiClient.issueInvoice(invoiceRequest1)).thenReturn(invoiceResponse1);
        when(invoiceApiClient.issueInvoice(invoiceRequest2)).thenThrow(new IllegalStateException("downstream failed"));

        IssueInvoiceResponse invoiceResponse = invoiceService.issueInvoice(request);

        assertThat(invoiceResponse.invoiceElements()).hasSize(1);
        assertThat(invoiceResponse.invoiceElements()).extracting(InvoiceElement::deliveryId)
                .containsExactly(deliveryId1.toString());
        verify(invoiceApiClient).issueInvoice(invoiceRequest1);
        verify(invoiceApiClient).issueInvoice(invoiceRequest2);
    }

    @Test
    public void issueInvoice_withDeliveredAndNonDeliveredIds_shouldInvoiceOnlyDeliveredOnes() {
        UUID deliveredId = UUID.randomUUID();
        UUID inProgressId = UUID.randomUUID();

        DeliveryEntity deliveredEntity = DeliveryEntity.builder()
                .id(deliveredId)
                .vehicleId(VEHICLE_ID)
                .address(ADDRESS)
                .startedAt(START_AT)
                .finishedAt(FINISH_AT)
                .status(DeliveryStatus.DELIVERED)
                .build();

        IssueInvoiceRequest issueInvoiceRequest = new IssueInvoiceRequest(List.of(deliveredId.toString(), inProgressId.toString()));

        List<InvoiceRequest> mappedInvoiceRequests = List.of(new InvoiceRequest(deliveredId.toString(), ADDRESS));
        InvoiceResponse invoiceResponse = new InvoiceResponse(UUID.randomUUID().toString(), true);

        when(deliveryRepository.findByIdAndStatus(deliveredId, DeliveryStatus.DELIVERED)).thenReturn(Optional.of(deliveredEntity));
        when(deliveryRepository.findByIdAndStatus(inProgressId, DeliveryStatus.DELIVERED)).thenReturn(Optional.empty());
        when(invoiceMapper.entitiesToInvoiceRequests(argThat(list -> list.size() == 1 && list.getFirst() == deliveredEntity)))
                .thenReturn(mappedInvoiceRequests);
        when(invoiceApiClient.issueInvoice(mappedInvoiceRequests.getFirst())).thenReturn(invoiceResponse);

        IssueInvoiceResponse response = invoiceService.issueInvoice(issueInvoiceRequest);

        assertThat(response.invoiceElements()).hasSize(1);
        InvoiceElement invoiceElement = response.invoiceElements().getFirst();
        assertThat(invoiceElement.deliveryId()).isEqualTo(deliveredId.toString());
        assertThat(invoiceElement.invoiceId()).isEqualTo(invoiceResponse.invoiceId());

        verify(deliveryRepository).findByIdAndStatus(deliveredId, DeliveryStatus.DELIVERED);
        verify(deliveryRepository).findByIdAndStatus(inProgressId, DeliveryStatus.DELIVERED);
        verify(invoiceMapper).entitiesToInvoiceRequests(argThat(list -> list.size() == 1 && list.getFirst() == deliveredEntity));
        verify(invoiceApiClient).issueInvoice(mappedInvoiceRequests.getFirst());
    }

    @Test
    public void issueInvoice_withNoInvoiceableDeliveries_shouldThrowException() {
        UUID missingId = UUID.randomUUID();
        IssueInvoiceRequest issueInvoiceRequest = new IssueInvoiceRequest(List.of(missingId.toString()));

        when(deliveryRepository.findByIdAndStatus(missingId, DeliveryStatus.DELIVERED)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> invoiceService.issueInvoice(issueInvoiceRequest));
    }

    @Test
    public void issueInvoice_withInvalidUuid_shouldThrowAndSkipInvoiceCalls() {
        IssueInvoiceRequest issueInvoiceRequest = new IssueInvoiceRequest(List.of("not-a-uuid"));

        assertThrows(IllegalArgumentException.class, () -> invoiceService.issueInvoice(issueInvoiceRequest));

        verify(invoiceMapper, never()).entitiesToInvoiceRequests(any());
        verify(invoiceApiClient, never()).issueInvoice(any());
    }
}
