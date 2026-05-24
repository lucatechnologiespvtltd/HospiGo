CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS analytics_daily_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    metric_date DATE NOT NULL,
    hospital_id UUID,
    doctor_id UUID,
    appointments_total BIGINT NOT NULL DEFAULT 0,
    appointments_completed BIGINT NOT NULL DEFAULT 0,
    appointments_cancelled BIGINT NOT NULL DEFAULT 0,
    revenue_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (metric_date, hospital_id, doctor_id)
);
