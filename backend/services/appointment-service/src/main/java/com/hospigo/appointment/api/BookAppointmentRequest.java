package com.hospigo.appointment.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record BookAppointmentRequest(
        @NotNull UUID patientId,
        @NotNull UUID doctorId,
        @NotNull UUID hospitalId,
        @NotNull UUID slotId,
        @Size(max = 1000) String reason,
        @NotNull @DecimalMin("0.00") BigDecimal feeAmount,
        @NotBlank @Size(min = 3, max = 3) String currency
) {
}
