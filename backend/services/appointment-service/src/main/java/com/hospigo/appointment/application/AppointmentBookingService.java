package com.hospigo.appointment.application;

import com.hospigo.appointment.api.AppointmentResponse;
import com.hospigo.appointment.api.BookAppointmentRequest;
import com.hospigo.appointment.domain.Appointment;
import com.hospigo.appointment.domain.DoctorSlot;
import com.hospigo.appointment.domain.SlotUnavailableException;
import com.hospigo.appointment.infrastructure.event.AppointmentBookedEvent;
import com.hospigo.appointment.infrastructure.persistence.AppointmentRepository;
import com.hospigo.appointment.infrastructure.persistence.DoctorSlotRepository;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentBookingService {
    private final DoctorSlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentNumberGenerator appointmentNumberGenerator;
    private final RedisSlotLockService redisSlotLockService;
    private final AppointmentEventPublisher eventPublisher;

    public AppointmentBookingService(
            DoctorSlotRepository slotRepository,
            AppointmentRepository appointmentRepository,
            AppointmentNumberGenerator appointmentNumberGenerator,
            RedisSlotLockService redisSlotLockService,
            AppointmentEventPublisher eventPublisher
    ) {
        this.slotRepository = slotRepository;
        this.appointmentRepository = appointmentRepository;
        this.appointmentNumberGenerator = appointmentNumberGenerator;
        this.redisSlotLockService = redisSlotLockService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AppointmentResponse book(String idempotencyKey, BookAppointmentRequest request) {
        String normalizedIdempotencyKey = normalizeIdempotencyKey(idempotencyKey);

        var existing = appointmentRepository.findActiveByPatientAndIdempotencyKey(
                request.patientId(),
                normalizedIdempotencyKey
        );
        if (existing.isPresent()) {
            DoctorSlot slot = slotRepository.findById(existing.get().getSlotId())
                    .orElseThrow(() -> new AppointmentNotFoundException(existing.get().getId()));
            return AppointmentResponse.from(existing.get(), slot);
        }

        String lockToken = redisSlotLockService.acquire(request.slotId())
                .orElseThrow(() -> new BookingConflictException("Slot is being booked by another patient"));

        try {
            DoctorSlot slot = slotRepository.findByIdForUpdate(request.slotId())
                    .orElseThrow(() -> new BookingConflictException("Slot does not exist or is unavailable"));

            if (!slot.belongsTo(request.doctorId(), request.hospitalId())) {
                throw new BookingConflictException("Slot does not belong to the requested doctor and hospital");
            }

            slot.reserveOne();

            Appointment appointment = Appointment.pending(
                    request.patientId(),
                    request.doctorId(),
                    request.hospitalId(),
                    request.slotId(),
                    appointmentNumberGenerator.next(),
                    request.reason(),
                    request.feeAmount(),
                    request.currency().toUpperCase(),
                    normalizedIdempotencyKey
            );
            Appointment saved = appointmentRepository.save(appointment);
            eventPublisher.publishAfterCommit(AppointmentBookedEvent.from(saved, slot));
            return AppointmentResponse.from(saved, slot);
        } catch (DataIntegrityViolationException ex) {
            throw new BookingConflictException("Appointment booking conflicted with an existing request");
        } catch (SlotUnavailableException ex) {
            throw new BookingConflictException(ex.getMessage());
        } finally {
            redisSlotLockService.release(request.slotId(), lockToken);
        }
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findActiveById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        DoctorSlot slot = slotRepository.findById(appointment.getSlotId())
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        return AppointmentResponse.from(appointment, slot);
    }

    @Transactional
    public AppointmentResponse cancel(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findActiveByIdForUpdate(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        DoctorSlot slot = slotRepository.findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));

        appointment.cancel();
        slot.releaseOne();
        return AppointmentResponse.from(appointment, slot);
    }

    private String normalizeIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BookingConflictException("Idempotency-Key header is required");
        }
        String normalized = idempotencyKey.trim();
        if (normalized.length() < 12 || normalized.length() > 128) {
            throw new BookingConflictException("Idempotency-Key must be between 12 and 128 characters");
        }
        return normalized;
    }
}
