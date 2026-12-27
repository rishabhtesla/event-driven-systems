# Solution Notes

Retry bounded transient failures such as a dependency timeout. Send malformed schema/validation failures to DLT immediately. Replay must be explicit, auditable and idempotent; never automatically loop DLT back to the original topic forever.
