package com.ahold.technl.sandbox.repository

import com.ahold.technl.sandbox.entity.DeliveryEntity
import com.ahold.technl.sandbox.model.DeliveryStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface DeliveryRepository : JpaRepository<DeliveryEntity, UUID> {

    fun findByIdAndStatus(id: UUID, status: DeliveryStatus): DeliveryEntity?

    fun findAllByIdInAndStatus(ids: List<UUID>, status: DeliveryStatus): List<DeliveryEntity>

    @Query("""
        select d.startedAt
        from DeliveryEntity d
        where d.startedAt between :from and :to
        order by d.startedAt asc
    """)
    fun findStartedAtByStartedAtBetween(
        @Param("from") from: Instant,
        @Param("to") to: Instant
    ): List<Instant>
}
