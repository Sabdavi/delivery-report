package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.model.DeliveryRequest;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface DeliveryMapper {

    DeliveryEntity requestToEntity(DeliveryRequest request);

    @Mapping(target = "id", source = "id")
    DeliveryResponse entityToResponse(DeliveryEntity entity);

    default String map(UUID id) {
        return id == null ? null : id.toString();
    }
}

