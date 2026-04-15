package com.ahold.technl.sandbox.repository;

import com.ahold.technl.sandbox.entity.DeliveryEntity;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryRepository extends JpaRepository<DeliveryEntity, UUID> {
    Optional<DeliveryEntity> findByIdAndStatus(UUID id, DeliveryStatus status);

    @Query("""
    select d.startedAt
    from DeliveryEntity d
    where d.status = :status
      and d.startedAt between :from and :to
    order by d.startedAt asc
""")
    List<Instant> findStartedAtByStatusAndStartedAtBetween(
            @Param("status") DeliveryStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

}
