package com.hospigo.appointment.domain;

import com.hospigo.common.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "doctor_slots")
public class DoctorSlot extends AuditableEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "hospital_id", nullable = false)
    private UUID hospitalId;

    @Column(name = "starts_at", nullable = false)
    private OffsetDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private OffsetDateTime endsAt;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "booked_count", nullable = false)
    private int bookedCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SlotStatus status;

    protected DoctorSlot() {
    }

    public DoctorSlot(UUID id, UUID doctorId, UUID hospitalId, OffsetDateTime startsAt, OffsetDateTime endsAt, int capacity) {
        this.id = Objects.requireNonNull(id, "id");
        this.doctorId = Objects.requireNonNull(doctorId, "doctorId");
        this.hospitalId = Objects.requireNonNull(hospitalId, "hospitalId");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt");
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Slot end time must be after start time");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("Slot capacity must be at least 1");
        }
        this.capacity = capacity;
        this.bookedCount = 0;
        this.status = SlotStatus.AVAILABLE;
    }

    public void reserveOne() {
        if (getDeletedAt() != null || status != SlotStatus.AVAILABLE || bookedCount >= capacity) {
            throw new SlotUnavailableException("Slot is no longer available");
        }
        bookedCount++;
        if (bookedCount == capacity) {
            status = SlotStatus.FULL;
        }
    }

    public void releaseOne() {
        if (bookedCount == 0) {
            return;
        }
        bookedCount--;
        if (status == SlotStatus.FULL && bookedCount < capacity) {
            status = SlotStatus.AVAILABLE;
        }
    }

    public boolean belongsTo(UUID doctorId, UUID hospitalId) {
        return this.doctorId.equals(doctorId) && this.hospitalId.equals(hospitalId);
    }

    public int availableCapacity() {
        return capacity - bookedCount;
    }

    public UUID getId() {
        return id;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public OffsetDateTime getEndsAt() {
        return endsAt;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public SlotStatus getStatus() {
        return status;
    }
}
