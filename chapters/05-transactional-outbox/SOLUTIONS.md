# Solution Notes

The relay claims rows with a transaction/lease, publishes using event ID as message metadata, then marks published. A crash after publish must allow retry. Consumers, not the relay, provide final business deduplication.
