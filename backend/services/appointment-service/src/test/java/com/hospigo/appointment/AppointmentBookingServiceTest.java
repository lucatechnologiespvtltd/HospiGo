package com.hospigo.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hospigo.appointment.api.BookAppointmentRequest;
import com.hospigo.appointment.application.AppointmentBookingService;
import com.hospigo.appointment.application.AppointmentEventPublisher;
import com.hospigo.appointment.application.AppointmentNumberGenerator;
import com.hospigo.appointment.application.BookingConflictException;
import com.hospigo.appointment.application.RedisSlotLockService;
import com.hospigo.appointment.domain.Appointment;
import com.hospigo.appointment.domain.DoctorSlot;
import com.hospigo.appointment.domain.SlotStatus;
import com.hospigo.appointment.infrastructure.event.AppointmentBookedEvent;
import com.hospigo.appointment.infrastructure.persistence.AppointmentRepository;
import com.hospigo.appointment.infrastructure.persistence.DoctorSlotRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentBookingServiceTest {
    private static final String IDEMPOTENCY_KEY = "mobile-checkout-123";

    @Mock
    private DoctorSlotRepository slotRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private RedisSlotLockService redisSlotLockService;

    @Mock
    private AppointmentEventPublisher eventPublisher;

    private AppointmentBookingService service;

    @BeforeEach
    void setUp() {
        service = new AppointmentBookingService(
                slotRepository,
                appointmentRepository,
                new AppointmentNumberGenerator(),
                redisSlotLockService,
                eventPublisher
        );
    }

    @Test
    void booksAppointmentWhenRedisAndDatabaseLocksSucceed() {
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        UUID hospitalId = UUID.randomUUID();
        DoctorSlot slot = new DoctorSlot(
                UUID.randomUUID(),
                doctorId,
                hospitalId,
                OffsetDateTime.now().plusDays(1),
                OffsetDateTime.now().plusDays(1).plusMinutes(15),
                1
        );
        BookAppointmentRequest request = new BookAppointmentRequest(
                patientId,
                doctorId,
                hospitalId,
                slot.getId(),
                "Fever",
                new BigDecimal("600.00"),
                "INR"
        );

        when(appointmentRepository.findActiveByPatientAndIdempotencyKey(patientId, IDEMPOTENCY_KEY))
                .thenReturn(Optional.empty());
        when(redisSlotLockService.acquire(slot.getId())).thenReturn(Optional.of("lock-token"));
        when(slotRepository.findByIdForUpdate(slot.getId())).thenReturn(Optional.of(slot));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.book(IDEMPOTENCY_KEY, request);

        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.patientId()).isEqualTo(patientId);
        assertThat(slot.getBookedCount()).isEqualTo(1);
        assertThat(slot.getStatus()).isEqualTo(SlotStatus.FULL);
        verify(redisSlotLockService).release(slot.getId(), "lock-token");

        ArgumentCaptor<AppointmentBookedEvent> event = ArgumentCaptor.forClass(AppointmentBookedEvent.class);
        verify(eventPublisher).publishAfterCommit(event.capture());
        assertThat(event.getValue().appointmentId()).isEqualTo(response.id());
    }

    @Test
    void rejectsBookingWhenRedisLockIsAlreadyHeld() {
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        UUID hospitalId = UUID.randomUUID();
        UUID slotId = UUID.randomUUID();
        BookAppointmentRequest request = new BookAppointmentRequest(
                patientId,
                doctorId,
                hospitalId,
                slotId,
                null,
                new BigDecimal("500.00"),
                "INR"
        );

        when(appointmentRepository.findActiveByPatientAndIdempotencyKey(patientId, IDEMPOTENCY_KEY))
                .thenReturn(Optional.empty());
        when(redisSlotLockService.acquire(slotId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.book(IDEMPOTENCY_KEY, request))
                .isInstanceOf(BookingConflictException.class)
                .hasMessageContaining("being booked");
    }
}
