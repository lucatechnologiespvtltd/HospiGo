package com.hospigo.appointment.infrastructure.event;

import com.hospigo.appointment.domain.Appointment;
import com.hospigo.appointment.domain.DoctorSlot;
import com.hospigo.common.domain.DomainEvent;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentBookedEvent(
        UUID eventId,
        OffsetDateTime occurredAt,
        UUID appointmentId,
        String appointmentNumber,
        UUID patientId,
        UUID doctorId,
        UUID hospitalId,
        UUID slotId,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        BigDecimal feeAmount,
        String currency
) implements DomainEvent {
    public static AppointmentBookedEvent from(Appointment appointment, DoctorSlot slot) {
        return new AppointmentBookedEvent(
                UUID.randomUUID(),
                OffsetDateTime.now(),
                appointment.getId(),
                appointment.getAppointmentNumber(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getHospitalId(),
                appointment.getSlotId(),
                slot.getStartsAt(),
                slot.getEndsAt(),
                appointment.getFeeAmount(),
                appointment.getCurrency()
        );
    }

    @Override
    public String eventType() {
        return "appointment.booked.v1";
    }
}
