# Guide 12: Event Schema Evolution and Compatibility

> **Format:** written, offline-first guide. **Current code:** an envelope contains type and schema version, and the course discusses a version-one event. **Not implemented by this guide:** a schema registry, Avro/Protobuf tooling, compatibility service, generated clients, or broker-connected contract gate.

## Outcome

Treat events as long-lived public contracts. Decide compatibility direction, deployment order, defaults, and validation before producers and consumers independently evolve.

## 12.1 Start with a contract envelope

Keep transport metadata and business payload distinct. An envelope commonly has event ID, event type, schema version, occurrence time, producer, correlation/causation IDs, partition key, and payload. Do not overload the event ID as order key or put confidential data in metadata merely because it is easy to route.

The schema version should identify how to decode/interpret the payload. It cannot rescue a semantic change that keeps the same fields but changes currency units, timezone meaning, authorization rule, or lifecycle state.

## 12.2 Classify changes before approving them

| Change | Typical compatibility | Questions before release |
|---|---|---|
| Add optional field with documented default | Often backward compatible | Do old consumers ignore it? Do new consumers tolerate absence? |
| Add enum value | Often risky | Do consumers reject unknown values or assume an exhaustive switch? |
| Rename field | Breaking unless both forms are supported | How long will dual-write/read remain? |
| Remove required field | Breaking | Can a new event type/version coexist during migration? |
| Change numeric/string/type/unit | Breaking or semantic break | Can old values be unambiguously interpreted? |
| Change event meaning | New event even if JSON shape is identical | What business fact is now asserted? |

Choose a policy such as backward, forward, full, or no compatibility based on deployment order. A producer can deploy before consumers only if consumers handle the producer's new shape. A consumer can deploy first only if it handles currently emitted shapes.

## 12.3 Versioning and rollout plan

1. Write examples for old and proposed payloads with null/default/unknown-enum cases.
2. Identify every known consumer, replay tool, analytics pipeline, and DLT handler.
3. Decide additive evolution, dual publishing, or a new event type/version.
4. Deploy tolerant consumers before producers if the compatibility direction requires it.
5. Monitor decode/validation/unknown-field errors and version distribution.
6. Retire the old form only after retention/replay and consumer support windows are understood.

Do not rewrite historical log records to make them match a new model. Consumers must be able to understand retained/replayed history or the organization needs a documented migration/rebuild strategy.

## 12.4 Future controls and tests

A future schema registry can enforce a declared compatibility mode, but it is not a substitute for semantic review. Contract tests should serialize producer fixtures and deserialize with consumer versions in both rollout directions. Include unknown fields, missing fields, nulls, enum extensions, precision, and event-type/version routing in the matrix.

| Producer | Consumer | Expected result |
|---|---|---|
| old | old | Current behavior |
| new additive | old tolerant | Ignores new optional field safely |
| old | new | Applies documented default/optional behavior |
| new breaking | old | Rejected/quarantined by planned route, never silently misread |

## 12.5 DLT and replay implications

A DLT needs original event type/version, headers, raw/canonical payload according to security policy, failure reason, consumer version, and attempt/time metadata. A replay worker must validate that the current consumer can handle the historical version before returning it to a normal path. Schema evolution and replay are one design problem.

## Interview checkpoint

**Question:** How would you add a required field to an event consumed by several services?

**Answer:** I first determine whether the new data is truly required for all existing consumers. If it is not, I add it as optional with a documented default and deploy consumers that tolerate absence before producers emit it. If the meaning or type is breaking, I use a new event version/type or a controlled dual-publish transition. I test old/new combinations, monitor decode/version distribution, and preserve replay compatibility. A registry can enforce shape policy but does not decide semantic safety.

## Practice and review

Propose adding `currency` to an `OrderCreated` event that previously assumed one currency. Write old/new examples, compatibility matrix, rollout order, failure/DLT behavior, and replay policy. Explain why changing an implicit default can be a semantic break even when deserialization succeeds.
