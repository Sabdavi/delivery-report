package com.ahold.technl.sandbox.entity;

import com.ahold.technl.sandbox.model.DeliveryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@Entity
@Table(name = "delivery")
public class DeliveryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String vehicleId;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant finishedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    public DeliveryEntity(UUID id,
                          String vehicleId,
                          String address,
                          Instant startedAt,
                          Instant finishedAt,
                          DeliveryStatus status) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.address = address;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.status = status;
    }
}
