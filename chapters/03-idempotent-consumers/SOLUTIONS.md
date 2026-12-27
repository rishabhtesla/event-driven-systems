# Solution Notes

Use a unique database key and insert inbox row in the same transaction as the local effect. On duplicate-key violation, roll back/no-op and acknowledge safely. Retention must exceed possible replay and retry window.
