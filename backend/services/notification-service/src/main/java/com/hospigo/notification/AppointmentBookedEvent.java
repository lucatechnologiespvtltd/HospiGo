package com.hospigo.notification;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentBookedEvent(
        UUID eventId,
        String eventType,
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
) {
}
