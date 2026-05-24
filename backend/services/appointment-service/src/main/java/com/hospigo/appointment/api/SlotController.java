package com.hospigo.appointment.api;

import com.hospigo.appointment.application.SlotQueryService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
public class SlotController {
    private final SlotQueryService slotQueryService;

    public SlotController(SlotQueryService slotQueryService) {
        this.slotQueryService = slotQueryService;
    }

    @Operation(summary = "List available appointment slots for a doctor and hospital")
    @GetMapping("/slots")
    public List<SlotResponse> slots(
            @RequestParam UUID doctorId,
            @RequestParam UUID hospitalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return slotQueryService.availableSlots(doctorId, hospitalId, date);
    }
}
