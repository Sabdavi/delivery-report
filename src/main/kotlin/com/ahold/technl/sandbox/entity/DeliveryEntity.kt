package com.ahold.technl.sandbox.entity

import com.ahold.technl.sandbox.model.DeliveryStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "delivery")
class DeliveryEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(nullable = false)
    var vehicleId: String = "",

    @Column(nullable = false)
    var address: String = "",

    @Column(nullable = false)
    var startedAt: Instant = Instant.EPOCH,

    var finishedAt: Instant? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: DeliveryStatus = DeliveryStatus.IN_PROGRESS
)
