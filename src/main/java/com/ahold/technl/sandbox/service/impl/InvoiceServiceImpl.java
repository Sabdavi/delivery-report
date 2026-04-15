package com.ahold.technl.sandbox.service.impl;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.mapper.InvoiceMapper;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.InvoiceElement;
import com.ahold.technl.sandbox.model.InvoiceRequest;
import com.ahold.technl.sandbox.model.InvoiceResponse;
import com.ahold.technl.sandbox.model.IssueInvoiceRequest;
import com.ahold.technl.sandbox.model.IssueInvoiceResponse;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.client.InvoiceApiClient;
import com.ahold.technl.sandbox.service.InvoiceService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@Slf4j
@AllArgsConstructor
@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceMapper invoiceMapper;
    private final InvoiceApiClient invoiceApiClient;
    private final DeliveryRepository deliveryRepository;
    private final ExecutorService executorService;


    @Override
    public IssueInvoiceResponse issueInvoice(IssueInvoiceRequest request) {
        List<DeliveryEntity> invocableDeliveries = findInvoiceableDeliveries(request.deliveryIds());
        validateInvoiceableDeliveries(invocableDeliveries);
        Map<String, InvoiceResponse> invoiceResponses = issueInvoiceRequest(invoiceMapper.entitiesToInvoiceRequests(invocableDeliveries));
        return constructResponse(invoiceResponses);

    }

    private void validateInvoiceableDeliveries(List<DeliveryEntity> invocableDeliveries) {
        if(invocableDeliveries.isEmpty()) {
            throw new IllegalArgumentException("There isn't any invoice to issue");
        }
    }

    private IssueInvoiceResponse constructResponse(Map<String, InvoiceResponse> invoiceResponses) {
        List<InvoiceElement> invoiceElements = invoiceResponses.entrySet()
                .stream()
                .map(entry -> new InvoiceElement(entry.getKey(), entry.getValue().invoiceId()))
                .toList();
        return new IssueInvoiceResponse(invoiceElements);
    }

    private List<DeliveryEntity> findInvoiceableDeliveries(List<String> deliveryIds) {
        return deliveryIds.stream()
                .map(UUID::fromString)
                .map(this::findInvoiceableDelivery)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<DeliveryEntity> findInvoiceableDelivery(UUID deliveryId) {
        return deliveryRepository.findByIdAndStatus(deliveryId, DeliveryStatus.DELIVERED);
    }


    private Map<String, InvoiceResponse> issueInvoiceRequest(List<InvoiceRequest> invoiceRequests) {
        Map<String, InvoiceResponse> results = new HashMap<>();
        Map<String, Future<InvoiceResponse>> invoiceFutures = new HashMap<>();

        for (InvoiceRequest request : invoiceRequests) {
            Future<InvoiceResponse> invoiceResponseFuture = executorService.submit(() -> issueSingleInvoice(request));
            invoiceFutures.put(request.deliveryId(), invoiceResponseFuture);
        }

        for(Map.Entry<String, Future<InvoiceResponse>> futureEntry : invoiceFutures.entrySet()) {
            try {
                results.put(futureEntry.getKey(), futureEntry.getValue().get());
            } catch (InterruptedException e) {
                log.error("Invoice processing interrupted for deliveryId={}", futureEntry.getKey(), e);
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                log.warn("Invoice processing failed for deliveryId={}: {}", futureEntry.getKey(), cause.getMessage(), cause);
            }
        }
        return results;
    }

    private InvoiceResponse issueSingleInvoice(InvoiceRequest request) {
        return invoiceApiClient.issueInvoice(request);
    }
}
