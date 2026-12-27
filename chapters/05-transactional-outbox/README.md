# Chapter 05: Transactional Outbox

The outbox entity is implemented in Learning 07 order-service. This chapter connects it to the event-system delivery model.

```text
order row + outbox row commit together
-> relay reads pending outbox
-> publish to Kafka
-> mark published
```

A successful broker send followed by failed mark-published causes a repeat. That is expected at-least-once publication; consumer inbox makes the business effect idempotent.

## Break/fix

Publish Kafka before order transaction commit. Simulate rollback after send and explain an event referencing nonexistent business state.
