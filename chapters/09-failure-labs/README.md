# Chapter 09: Failure Labs

Use failure labs to test exact windows:

```text
DB commit -> broker publish -> broker acknowledgement -> consumer DB commit -> offset acknowledgement
```

Ask what happens if a process stops between every pair of steps. The answer should identify durable records, retry behavior, duplicates, DLT or reconciliation.

Implemented tests cover duplicate delivery, retry/DLT model, key ordering, idempotent business effects and embedded Kafka ordering. Future Docker/Testcontainers labs will inject real broker outage, consumer restart and retry-topic failures.
