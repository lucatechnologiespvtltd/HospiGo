package com.hospigo.appointment.application;

import com.hospigo.appointment.infrastructure.event.AppointmentBookedEvent;

public interface AppointmentEventPublisher {
    void publishAfterCommit(AppointmentBookedEvent event);
}
