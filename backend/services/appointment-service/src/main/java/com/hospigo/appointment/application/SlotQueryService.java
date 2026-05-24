package com.hospigo.appointment.application;

import com.hospigo.appointment.api.SlotResponse;
import com.hospigo.appointment.domain.SlotStatus;
import com.hospigo.appointment.infrastructure.persistence.DoctorSlotRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlotQueryService {
    private final DoctorSlotRepository slotRepository;
    private final ZoneId defaultZoneId;

    public SlotQueryService(
            DoctorSlotRepository slotRepository,
            @Value("${hospigo.appointment.default-zone-id:Asia/Kolkata}") String defaultZoneId
    ) {
        this.slotRepository = slotRepository;
        this.defaultZoneId = ZoneId.of(defaultZoneId);
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> availableSlots(UUID doctorId, UUID hospitalId, LocalDate date) {
        OffsetDateTime from = date.atStartOfDay(defaultZoneId).toOffsetDateTime();
        OffsetDateTime to = date.plusDays(1).atStartOfDay(defaultZoneId).toOffsetDateTime();
        return slotRepository.findSlots(doctorId, hospitalId, from, to, SlotStatus.AVAILABLE)
                .stream()
                .filter(slot -> slot.availableCapacity() > 0)
                .map(SlotResponse::from)
                .toList();
    }
}
