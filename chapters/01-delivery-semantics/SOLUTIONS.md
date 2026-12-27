# Solution Notes

At-least-once means apply business effect before durable acknowledgement/inbox state. A crash after effect but before ack creates duplicate delivery, so the effect must be idempotent.
