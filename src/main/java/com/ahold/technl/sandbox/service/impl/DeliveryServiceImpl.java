package com.ahold.technl.sandbox.service.impl;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.mapper.DeliveryMapper;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.DeliveryRequest;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import com.ahold.technl.sandbox.service.DeliveryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@AllArgsConstructor
@Service
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryMapper deliveryMapper;

    @Override
    public DeliveryResponse createDelivery(DeliveryRequest request) {
        validateDeliveryRequest(request);
        var deliveryEntity = deliveryMapper.requestToEntity(request);
        DeliveryEntity savedDelivery = deliveryRepository.save(deliveryEntity);
        return deliveryMapper.entityToResponse(savedDelivery);
    }

    private void validateDeliveryRequest(DeliveryRequest request) {
        if (request.status().equals(DeliveryStatus.IN_PROGRESS) && request.finishedAt() != null) {
            throw new IllegalArgumentException("finishedAt must be null when status is IN_PROGRESS");
        }
        if (request.status().equals(DeliveryStatus.DELIVERED) && request.finishedAt() == null) {
            throw new IllegalArgumentException("finishedAt must be provided when status is DELIVERED");
        }
        if (request.finishedAt() != null && !request.finishedAt().isAfter(request.startedAt())) {
            throw new IllegalArgumentException("finishedAt must be after startedAt");
        }
    }
}
