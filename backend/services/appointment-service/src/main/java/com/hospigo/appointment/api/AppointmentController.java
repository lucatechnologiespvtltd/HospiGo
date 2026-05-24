package com.hospigo.appointment.api;

import com.hospigo.appointment.application.AppointmentBookingService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private final AppointmentBookingService bookingService;

    public AppointmentController(AppointmentBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "Book an appointment using Redis locking and database transaction protection")
    @PostMapping("/bookings")
    public ResponseEntity<AppointmentResponse> book(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody BookAppointmentRequest request
    ) {
        AppointmentResponse response = bookingService.book(idempotencyKey, request);
        return ResponseEntity
                .created(URI.create("/api/v1/appointments/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get appointment details")
    @GetMapping("/{appointmentId}")
    public AppointmentResponse get(@PathVariable UUID appointmentId) {
        return bookingService.findById(appointmentId);
    }

    @Operation(summary = "Cancel an appointment and release slot capacity")
    @PatchMapping("/{appointmentId}/cancel")
    public AppointmentResponse cancel(@PathVariable UUID appointmentId) {
        return bookingService.cancel(appointmentId);
    }
}
