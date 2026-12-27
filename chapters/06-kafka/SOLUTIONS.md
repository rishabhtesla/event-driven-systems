# Solution Notes

Use aggregate ID as key for per-aggregate ordering. Consumer group scale cannot exceed partition count. Manual offset commit must happen after durable local effect/inbox record. Kafka producer idempotence solves one producer retry class, not all end-to-end duplication.
