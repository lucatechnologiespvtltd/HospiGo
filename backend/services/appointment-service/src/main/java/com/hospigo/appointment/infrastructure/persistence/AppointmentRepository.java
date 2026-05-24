package com.hospigo.appointment.infrastructure.persistence;

import com.hospigo.appointment.domain.Appointment;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    @Query("""
            select a from Appointment a
            where a.id = :appointmentId
              and a.deletedAt is null
            """)
    Optional<Appointment> findActiveById(@Param("appointmentId") UUID appointmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select a from Appointment a
            where a.id = :appointmentId
              and a.deletedAt is null
            """)
    Optional<Appointment> findActiveByIdForUpdate(@Param("appointmentId") UUID appointmentId);

    @Query("""
            select a from Appointment a
            where a.patientId = :patientId
              and a.idempotencyKey = :idempotencyKey
              and a.deletedAt is null
            """)
    Optional<Appointment> findActiveByPatientAndIdempotencyKey(
            @Param("patientId") UUID patientId,
            @Param("idempotencyKey") String idempotencyKey
    );
}
