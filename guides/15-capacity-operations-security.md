# Guide 15: Event Capacity, Operations, and Security

> **Format:** written, offline-first guide. **Current code:** core semantics tests and an embedded Kafka test run locally. **Not implemented by this guide:** broker cluster sizing, monitoring backend, ACLs, TLS certificates, secret store, cloud IAM, dashboards, alerts, or production runbooks.

## Outcome

Estimate the capacity and operating signals of an event path. Protect event data, broker access, and replay capabilities without confusing a test configuration with a production security model.

## 15.1 Capacity starts with a traffic model

For each topic/queue/workflow estimate input events per second, average and p99 payload bytes, peak multiplier, retention duration, replication/storage overhead where relevant, number of independent consumer groups, consumer processing time, and per-key skew. Then calculate a range, not one magic number.

```text
storage ~= ingress bytes/second * retention seconds * replication factor
consumer capacity ~= active partitions * sustainable records/second per partition worker
lag growth ~= ingress rate - successful consume rate
```

Partition count supports parallelism but has metadata, file, replication, rebalance, and operational costs. More partitions cannot parallelize one hot key. Consumer count beyond assigned partitions does not add throughput. A slow downstream database can make a fast broker lag regardless of consumer CPU.

## 15.2 Signals and runbook decisions

| Signal | Interpretation question | First safe action |
|---|---|---|
| Consumer lag by partition/age | Is ingress growing, consumer slower, or one key hot? | Identify partitions/key skew and downstream latency before scaling |
| Rebalance rate/duration | Are deploys, poll timeouts, or instability churning assignments? | Stabilize consumers and bound processing; avoid blind restarts |
| Produce/consume error rate | Auth, quota, serialization, broker, or dependency issue? | Classify and protect traffic; preserve evidence |
| Retry/DLT depth and age | Transient incident or permanent data/schema issue? | Pause unsafe replay; triage owner/cause |
| Under-replicated/unavailable partitions | Durability/availability risk | Follow broker/operator incident procedure; avoid unsafe leader/data actions |
| Disk/retention pressure | Mis-sized retention, backlog, or compaction issue? | Protect durability and evaluate retention with replay requirements |

Alert on user/business impact and sustained trend, not every individual retry. Include topic/consumer group/partition but control label cardinality and do not attach full payloads to metrics.

## 15.3 Security and data policy

- Authenticate producers/consumers and authorize least-privilege topic/queue operations. Separate read, write, admin, and replay roles.
- Encrypt in transit and protect storage according to platform policy. Certificate/key rotation must be planned and tested in the target environment.
- Keep credentials in an approved secret mechanism, not code, YAML committed to Git, DLT payloads, or logs. This guide provides no values.
- Classify payload fields. Minimize PII, redact/transform when necessary, define retention/deletion/legal requirements, and restrict who can replay/export data.
- Audit administrative actions: ACL changes, topic/queue creation, retention changes, consumer offset resets, DLT access, and replay authorization.
- Validate schema/deserialization defensively; enforce size limits and quotas to reduce resource exhaustion.

Security has delivery implications. A consumer without authorization should not retry forever. A DLT/replay path must not become a backdoor around normal authorization and audit controls.

## 15.4 Deployment and incident preparation

Before a consumer deployment, know its compatibility with retained schemas, group behavior, maximum processing time, idempotency state, rollback method, and lag/error success criteria. During an incident, pause only when it preserves the business invariant; a global pause may increase expiry/backlog risk. Document offset-reset/replay authority because changing offsets changes what business work may be repeated.

Future integration lab: construct load, hot-key, broker unavailable, ACL-denied, expired credential, DLT, and rolling-consumer scenarios in an approved local/ephemeral environment. The existing embedded test is intentionally narrower.

## Interview checkpoint

**Question:** How do you scale a Kafka consumer safely?

**Answer:** I begin with ingress, processing time, per-partition lag, key skew, and downstream capacity. I add partitions and consumers only when the ordering key and retention/operations cost permit it; consumers beyond partitions do not help, and one hot key remains serial. I preserve idempotency for rebalance/redelivery, deploy with bounded in-flight work, watch lag/error/rebalance metrics, and enforce least-privilege access. Scaling is not just raising consumer count.

## Practice and review

Estimate a workflow at 500 events/s average, 2 KiB average payload, 4x peak, seven-day retention, three replicas, and 20 ms average consumer work. State assumptions, storage range, partition/consumer reasoning, lag alert, DLT policy, secret boundary, and the measurement that would revise your estimate.
