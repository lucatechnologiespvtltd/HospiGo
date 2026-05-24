package com.hospigo.common.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface DomainEvent {
    UUID eventId();

    OffsetDateTime occurredAt();

    String eventType();
}
