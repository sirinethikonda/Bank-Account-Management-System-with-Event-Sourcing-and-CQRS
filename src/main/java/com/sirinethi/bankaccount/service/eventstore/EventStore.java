package com.sirinethi.bankaccount.service.eventstore;

import com.sirinethi.bankaccount.model.events.types.BaseEvent;
import com.sirinethi.bankaccount.model.snapshots.SnapshotEntity;

import java.util.List;
import java.util.Optional;

public interface EventStore {
    void saveEvents(String aggregateId, String aggregateType, int expectedVersion, List<BaseEvent> events);
    List<BaseEvent> getEvents(String aggregateId);
    List<BaseEvent> getEventsAfter(String aggregateId, int eventNumber);

    void saveSnapshot(SnapshotEntity snapshot);
    Optional<SnapshotEntity> getLatestSnapshot(String aggregateId);
}
