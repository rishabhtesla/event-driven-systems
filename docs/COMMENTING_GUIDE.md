# Commenting Guide

Comments explain delivery guarantees and failure windows.

Good:

```java
// The key selects a partition. Equal order IDs preserve partition order, but
// different orders can be processed in parallel and have no global ordering.
```

Avoid comments that merely say `// publish message` before a publish call.
