package com.hospigo.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(NotificationOrchestrator.class);

    public void sendBookingConfirmation(AppointmentBookedEvent event) {
        log.info(
                "Queueing booking confirmation notifications appointmentId={} patientId={} doctorId={} hospitalId={}",
                event.appointmentId(),
                event.patientId(),
                event.doctorId(),
                event.hospitalId()
        );
    }
}
