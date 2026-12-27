# Solution Notes

Use stable aggregate ID as key when order of one aggregate matters. Avoid using high-cardinality random IDs when they are not the business ordering key. Scaling partitions changes routing for new records; design consumers around per-key, not global, order.
