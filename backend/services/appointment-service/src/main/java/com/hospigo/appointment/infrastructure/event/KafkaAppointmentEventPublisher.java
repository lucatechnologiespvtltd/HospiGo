package com.hospigo.appointment.infrastructure.event;

import com.hospigo.appointment.application.AppointmentEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class KafkaAppointmentEventPublisher implements AppointmentEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String appointmentBookedTopic;

    public KafkaAppointmentEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${hospigo.appointment.topics.appointment-booked:appointment.booked.v1}") String appointmentBookedTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.appointmentBookedTopic = appointmentBookedTopic;
    }

    @Override
    public void publishAfterCommit(AppointmentBookedEvent event) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            publish(event);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publish(event);
            }
        });
    }

    private void publish(AppointmentBookedEvent event) {
        kafkaTemplate.send(appointmentBookedTopic, event.appointmentId().toString(), event);
    }
}
