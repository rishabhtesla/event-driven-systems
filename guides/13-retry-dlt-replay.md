# Guide 13: Retry, Dead-Letter, and Replay Operations

> **Format:** written, offline-first guide. **Current code:** a deterministic `DeliveryEngine` models bounded retry and a dead-letter record. **Not implemented by this guide:** broker retry topics/queues, delayed delivery, DLT consumer, operational replay tool, or broker outage injection.

## Outcome

Classify failures before retrying. Create a bounded path from normal consumption to retry, quarantine, correction, and controlled replay without creating a duplicate storm or silently losing a business fact.

## 13.1 Retry only a failure that can change

| Class | Examples | Normal handling |
|---|---|---|
| Transient dependency | Short database/network saturation, temporary downstream 5xx | Bounded retry with backoff/jitter and capacity protection |
| Concurrency | Optimistic conflict, temporary lock contention | Retry only if operation/idempotency/order permits |
| Permanent validation | Missing required data, invalid state | Quarantine/DLT immediately with reason |
| Unsupported schema | Future major version or failed decode | Quarantine and coordinate producer/consumer rollout |
| Poison data/code bug | Deterministic handler exception | DLT, alert, fix, then controlled replay |
| Authorization/policy | Consumer not permitted or data classification violation | Stop/escalate; retries do not grant permission |

Retries amplify traffic during outages. Bound attempt count, total elapsed time, batch/in-flight work, and downstream concurrency. Add jitter to avoid synchronized retry waves.

## 13.2 Preserve order deliberately

If events for one aggregate must be processed in order, a failed record at offset N blocks or complicates N+1. Choices include pausing that partition, using a per-key sequencing/retry design, or accepting reordered handling only if the domain can detect stale versions. Sending N to a retry topic may permit N+1 to proceed; that is not automatically safe.

State the business choice. "We use retry topics" is insufficient until it specifies delay, partition/key behavior, attempt metadata, and handling of following records.

## 13.3 DLT is a quarantine with ownership

A dead-letter record should retain enough safe evidence to diagnose and replay:

- Original topic/queue, partition/offset where applicable, key, event ID, type/version, and correlation metadata.
- Attempt count, first/last failure timestamps, consumer/version, and classified reason.
- Payload/reference subject to PII, retention, and encryption policy. Do not expose secrets or raw sensitive payloads casually.
- Owner/team, alert threshold, ticket/incident link, and terminal resolution.

A DLT is not a success queue, trash can, or automatic loop back to the original topic. Its depth/age should be visible and bounded by a response objective.

## 13.4 Replay safely

Before replay, answer: Is the original schema supported? Is the business effect idempotent? Does it need a corrected payload/new event rather than replay? Could replay overload downstream systems? Who authorizes it? What audit record proves what happened?

```text
select bounded, approved DLT set
-> validate schema/policy and target consumer readiness
-> replay with preserved identity + replay metadata
-> monitor duplicate/error/lag signals
-> record outcome; do not erase source evidence prematurely
```

Prefer a separate controlled replay path/topic or tool over manually copying production messages without provenance. Rate limit and stage replay. Preserve the original event ID so inbox/idempotency logic behaves predictably.

## 13.5 Test matrix for future labs

| Test window | Expected outcome |
|---|---|
| Consumer fails before durable effect | Retry occurs; no business mutation |
| Consumer fails after durable effect before ack | Redelivery; inbox makes effect harmless |
| Bad schema | No retry storm; DLT has version/reason metadata |
| Dependency outage | Backoff/bounds protect dependency and lag is visible |
| Replay after fix | Only selected records return; audit/idempotency behaves as designed |
| Following same-key event | Ordering policy is explicit and verified |

## Interview checkpoint

**Question:** How do you handle a poison event without losing it?

**Answer:** I classify it as non-retryable after validation or bounded attempts, then write it to a DLT with original identity, schema, safe payload/reference, reason, attempts, and ownership metadata. I alert on DLT age/depth and investigate producer, schema, or consumer cause. Replay is authorized, bounded, audited, schema-validated, and idempotent; I never automatically loop the message forever or treat the DLT as successful processing.

## Practice and review

Design retry behavior for `InventoryReserved` when its database is temporarily unavailable, its payload is invalid, and its schema version is unsupported. For each, state delay, terminal path, ordering effect, metrics, owner, and replay rule.
