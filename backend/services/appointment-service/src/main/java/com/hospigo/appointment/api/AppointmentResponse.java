package com.hospigo.appointment.api;

import com.hospigo.appointment.domain.Appointment;
import com.hospigo.appointment.domain.DoctorSlot;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        String appointmentNumber,
        String status,
        UUID patientId,
        UUID doctorId,
        UUID hospitalId,
        UUID slotId,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        BigDecimal feeAmount,
        String currency
) {
    public static AppointmentResponse from(Appointment appointment, DoctorSlot slot) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getAppointmentNumber(),
                appointment.getStatus().name(),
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
}
