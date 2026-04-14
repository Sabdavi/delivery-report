package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.model.InvoiceRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "deliveryId", source = "id")
    @Mapping(target = "address", source = "address")
    InvoiceRequest entityToInvoiceRequest(DeliveryEntity entity);

    List<InvoiceRequest> entitiesToInvoiceRequests(List<DeliveryEntity> entities);


    default String map(UUID id) {
        return id == null ? null : id.toString();
    }
}

