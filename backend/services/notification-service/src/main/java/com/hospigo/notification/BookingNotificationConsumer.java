package com.hospigo.notification;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingNotificationConsumer {
    private final NotificationOrchestrator notificationOrchestrator;

    public BookingNotificationConsumer(NotificationOrchestrator notificationOrchestrator) {
        this.notificationOrchestrator = notificationOrchestrator;
    }

    @KafkaListener(
            topics = "${hospigo.notification.topics.appointment-booked:appointment.booked.v1}",
            groupId = "${spring.application.name}",
            containerFactory = "appointmentBookedListenerFactory"
    )
    public void onAppointmentBooked(AppointmentBookedEvent event) {
        notificationOrchestrator.sendBookingConfirmation(event);
    }
}
