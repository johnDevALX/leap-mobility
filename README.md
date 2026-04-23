# Leap Mobility Payment Notification Pipeline

This service receives customer payment notifications, pushes them to Kafka, and processes them asynchronously with idempotency protection before updating customer outstanding balance.

## API Endpoint

- Method: `POST`
- Path: `/api/v1/payments`
- Response: `202 Accepted`

Sample request body:

```json
{
  "transaction_amount": 50000,
  "customer_id": "0000011111",
  "transaction_date": "2023-11-07 14:54:46",
  "transaction_reference": "HW292S10L7U7SN2925100"
}
```

Sample response body:

```json
{
  "transactionReference": "HW292S10L7U7SN2925100",
  "status": "QUEUED"
}
```

## Processing Flow

1. API receives notification and validates required fields.
2. API publishes a `CustomerPaymentMessage` to Kafka (keyed by `transaction_reference`).
3. Kafka consumer reads the message and starts a DB transaction.
4. Consumer checks `payment_records` by `transaction_reference` with row lock.
5. If record exists in final state (`APPLIED` or `FAILED`), consumer logs warning and exits.
6. Otherwise, consumer processes payment:
   - create/refresh record as `PROCESSING`
   - lock customer account
   - apply payment to outstanding balance
   - mark record `APPLIED` (or `FAILED` when account is missing)

## Idempotency Rule

- Idempotency key: `transaction_reference` (unique in `payment_records`).
- Duplicate notifications with a final-state reference are ignored safely.

## Local Configuration

Main properties in `src/main/resources/application.yaml`:

- `app.payment-topic`
- `spring.kafka.bootstrap-servers`
- `spring.kafka.consumer.group-id`
- `spring.datasource.*`

## Brief: Approach and Reasons

I used an async API-to-Kafka-to-consumer design so the API can accept traffic quickly and avoid blocking on DB updates. Idempotency is centered on `transaction_reference` with final-state checks, so duplicates do not double-debit outstanding balance. Row-level locking is used on payment and account records to keep updates correct under concurrent processing. This keeps the implementation lightweight, precise, and production-aligned for high notification rates.
