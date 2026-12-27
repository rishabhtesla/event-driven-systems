package com.rishabh.events.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Deterministic in-memory model of partition routing. It teaches the contract
 * that equal keys route to one partition; it is not a Kafka replacement.
 */
public final class PartitionedEventLog {
    private final List<List<EventEnvelope>> partitions;

    public PartitionedEventLog(int partitionCount) {
        if (partitionCount < 1) {
            throw new IllegalArgumentException("partitionCount must be positive");
        }
        partitions = new ArrayList<>(partitionCount);
        for (int index = 0; index < partitionCount; index++) {
            partitions.add(new ArrayList<>());
        }
    }

    public EventPosition publish(EventEnvelope event) {
        Objects.requireNonNull(event);
        int partition = Math.floorMod(event.key().hashCode(), partitions.size());
        List<EventEnvelope> events = partitions.get(partition);
        long offset = events.size();
        events.add(event);
        return new EventPosition(partition, offset);
    }

    public List<EventEnvelope> readPartition(int partition) {
        return List.copyOf(partitions.get(partition));
    }

    public record EventPosition(int partition, long offset) { }
}
