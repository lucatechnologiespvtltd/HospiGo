package com.hospigo.appointment.domain;

import com.hospigo.common.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "appointments")
public class Appointment extends AuditableEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "hospital_id", nullable = false)
    private UUID hospitalId;

    @Column(name = "slot_id", nullable = false)
    private UUID slotId;

    @Column(name = "appointment_number", nullable = false, unique = true)
    private String appointmentNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppointmentStatus status;

    @Column(name = "reason")
    private String reason;

    @Column(name = "consultation_notes")
    private String consultationNotes;

    @Column(name = "queue_number")
    private Integer queueNumber;

    @Column(name = "fee_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "payment_id")
    private UUID paymentId;

    protected Appointment() {
    }

    private Appointment(
            UUID id,
            UUID patientId,
            UUID doctorId,
            UUID hospitalId,
            UUID slotId,
            String appointmentNumber,
            String reason,
            BigDecimal feeAmount,
            String currency,
            String idempotencyKey
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.patientId = Objects.requireNonNull(patientId, "patientId");
        this.doctorId = Objects.requireNonNull(doctorId, "doctorId");
        this.hospitalId = Objects.requireNonNull(hospitalId, "hospitalId");
        this.slotId = Objects.requireNonNull(slotId, "slotId");
        this.appointmentNumber = Objects.requireNonNull(appointmentNumber, "appointmentNumber");
        this.reason = reason;
        this.feeAmount = Objects.requireNonNull(feeAmount, "feeAmount");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        this.status = AppointmentStatus.PENDING;
    }

    public static Appointment pending(
            UUID patientId,
            UUID doctorId,
            UUID hospitalId,
            UUID slotId,
            String appointmentNumber,
            String reason,
            BigDecimal feeAmount,
            String currency,
            String idempotencyKey
    ) {
        return new Appointment(
                UUID.randomUUID(),
                patientId,
                doctorId,
                hospitalId,
                slotId,
                appointmentNumber,
                reason,
                feeAmount,
                currency,
                idempotencyKey
        );
    }

    public void confirm(UUID paymentId) {
        if (status != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Only pending appointments can be confirmed");
        }
        this.paymentId = Objects.requireNonNull(paymentId, "paymentId");
        this.status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == AppointmentStatus.COMPLETED || status == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment cannot be cancelled from status " + status);
        }
        this.status = AppointmentStatus.CANCELLED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public UUID getSlotId() {
        return slotId;
    }

    public String getAppointmentNumber() {
        return appointmentNumber;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Integer getQueueNumber() {
        return queueNumber;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public UUID getPaymentId() {
        return paymentId;
    }
}
