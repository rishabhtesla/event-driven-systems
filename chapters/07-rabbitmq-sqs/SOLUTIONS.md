# Solution Notes

Direct exchange routes exact keys; topic matches patterns; fanout broadcasts. Use bounded prefetch so one consumer does not reserve unbounded work. Use SQS FIFO only when group ordering/deduplication constraints justify its throughput trade-offs.
