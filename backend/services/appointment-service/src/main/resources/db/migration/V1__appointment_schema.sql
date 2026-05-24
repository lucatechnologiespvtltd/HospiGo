CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS doctor_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL,
    hospital_id UUID NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    capacity INTEGER NOT NULL DEFAULT 1,
    booked_count INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT doctor_slots_capacity_ck CHECK (capacity > 0 AND booked_count >= 0 AND booked_count <= capacity),
    CONSTRAINT doctor_slots_window_ck CHECK (ends_at > starts_at),
    UNIQUE (doctor_id, hospital_id, starts_at, ends_at)
);

CREATE TABLE IF NOT EXISTS appointments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    hospital_id UUID NOT NULL,
    slot_id UUID NOT NULL REFERENCES doctor_slots(id),
    appointment_number VARCHAR(40) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    reason TEXT,
    consultation_notes TEXT,
    queue_number INTEGER,
    fee_amount NUMERIC(12, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    idempotency_key VARCHAR(128) NOT NULL,
    payment_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT appointments_status_ck CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW', 'EXPIRED'))
);

CREATE UNIQUE INDEX IF NOT EXISTS appointments_idempotency_active_ux
    ON appointments (patient_id, idempotency_key)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS appointments_patient_created_idx ON appointments (patient_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS appointments_doctor_slot_idx ON appointments (doctor_id, slot_id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS doctor_slots_lookup_idx ON doctor_slots (hospital_id, doctor_id, starts_at) WHERE deleted_at IS NULL;
