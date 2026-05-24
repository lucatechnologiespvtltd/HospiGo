package com.hospigo.appointment.infrastructure.persistence;

import com.hospigo.appointment.domain.DoctorSlot;
import com.hospigo.appointment.domain.SlotStatus;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorSlotRepository extends JpaRepository<DoctorSlot, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorSlot s where s.id = :slotId and s.deletedAt is null")
    Optional<DoctorSlot> findByIdForUpdate(@Param("slotId") UUID slotId);

    @Query("""
            select s from DoctorSlot s
            where s.doctorId = :doctorId
              and s.hospitalId = :hospitalId
              and s.startsAt >= :from
              and s.startsAt < :to
              and s.status = :status
              and s.deletedAt is null
            order by s.startsAt asc
            """)
    List<DoctorSlot> findSlots(
            @Param("doctorId") UUID doctorId,
            @Param("hospitalId") UUID hospitalId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to,
            @Param("status") SlotStatus status
    );
}
