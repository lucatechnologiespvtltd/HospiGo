package com.hospigo.appointment.api;

import com.hospigo.appointment.domain.DoctorSlot;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SlotResponse(
        UUID slotId,
        UUID doctorId,
        UUID hospitalId,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        int availableCapacity
) {
    public static SlotResponse from(DoctorSlot slot) {
        return new SlotResponse(
                slot.getId(),
                slot.getDoctorId(),
                slot.getHospitalId(),
                slot.getStartsAt(),
                slot.getEndsAt(),
                slot.availableCapacity()
        );
    }
}
