# HospiGo Event Contracts

HospiGo uses Kafka for cross-service workflows. REST calls own the synchronous command boundary; Kafka events fan out notifications, analytics, payment lifecycle updates, and read-model refreshes.

## Topic Strategy

| Topic | Producer | Consumers | Retry Topic | DLQ |
| --- | --- | --- | --- | --- |
| `appointment.booked.v1` | Appointment Service | Payment, Notification, Analytics | `appointment.booked.v1.retry` | `appointment.booked.v1.dlq` |
| `appointment.cancelled.v1` | Appointment Service | Payment, Notification, Analytics | `appointment.cancelled.v1.retry` | `appointment.cancelled.v1.dlq` |
| `payment.succeeded.v1` | Payment Service | Appointment, Notification, Analytics | `payment.succeeded.v1.retry` | `payment.succeeded.v1.dlq` |
| `payment.failed.v1` | Payment Service | Appointment, Notification, Analytics | `payment.failed.v1.retry` | `payment.failed.v1.dlq` |
| `review.submitted.v1` | Review Service | Analytics, Moderation | `review.submitted.v1.retry` | `review.submitted.v1.dlq` |
| `file.uploaded.v1` | File Service | User, Hospital, Doctor | `file.uploaded.v1.retry` | `file.uploaded.v1.dlq` |

## Delivery Rules

- Events include `eventId`, `eventType`, `occurredAt`, aggregate identifiers, and a versioned payload.
- Consumers are idempotent by `eventId`.
- Retry handlers use bounded fixed backoff for transient provider or database errors.
- Poison events are written to a DLQ with the original topic, partition, offset, and exception metadata.
- Operational alerts trigger on DLQ depth and consumer lag.

## Appointment Booked V1

```json
{
  "eventId": "bb6c4590-7d39-4274-b624-c7b595812762",
  "eventType": "appointment.booked.v1",
  "occurredAt": "2026-05-24T11:30:00Z",
  "appointmentId": "c9939587-9016-405e-aefe-38e821a1425d",
  "appointmentNumber": "HG-20260524-AB12CD34",
  "patientId": "0fd2e73c-95f2-41ec-9f59-8df228d87e6a",
  "doctorId": "b1889a4f-16c8-4af7-8ffd-45e79d770ea4",
  "hospitalId": "181bfedb-0d33-45ee-ae87-e9ab18530ef0",
  "slotId": "f6ffc458-8e89-401a-83cb-1968cfcc224c",
  "startsAt": "2026-05-25T10:00:00+05:30",
  "endsAt": "2026-05-25T10:15:00+05:30",
  "feeAmount": 600.00,
  "currency": "INR"
}
```
