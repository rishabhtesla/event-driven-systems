# Solution Notes

In each lab, name the durable source of truth and expected retry. Consumer restart causes duplicate delivery, so inbox protects effect. Producer restart can repeat outbox publish, so event ID protects consumer. Malformed data should not loop indefinitely.
