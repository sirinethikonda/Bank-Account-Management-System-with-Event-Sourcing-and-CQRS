package com.sirinethi.bankaccount.service.eventstore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sirinethi.bankaccount.model.events.EventEntity;
import com.sirinethi.bankaccount.model.events.types.*;
import com.sirinethi.bankaccount.model.snapshots.SnapshotEntity;
import com.sirinethi.bankaccount.repository.EventRepository;
import com.sirinethi.bankaccount.repository.SnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JpaEventStore implements EventStore {

    private final EventRepository eventRepository;
    private final SnapshotRepository snapshotRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void saveEvents(String aggregateId, String aggregateType, int expectedVersion, List<BaseEvent> events) {
        int version = expectedVersion;

        List<EventEntity> eventEntities = new ArrayList<>();
        for (BaseEvent event : events) {
            version++;
            event.setVersion(version);
            event.setId(UUID.randomUUID());
            event.setTimestamp(ZonedDateTime.now());

            EventEntity eventEntity = EventEntity.builder()
                    .eventId(event.getId())
                    .aggregateId(aggregateId)
                    .aggregateType(aggregateType)
                    .eventType(event.getClass().getSimpleName())
                    .eventData(serialize(event))
                    .eventNumber(version)
                    .timestamp(event.getTimestamp())
                    .version(1)
                    .build();

            eventEntities.add(eventEntity);
        }

        eventRepository.saveAll(eventEntities);
    }

    @Override
    public List<BaseEvent> getEvents(String aggregateId) {
        return eventRepository.findByAggregateIdOrderByEventNumberAsc(aggregateId)
                .stream()
                .map(this::deserialize)
                .collect(Collectors.toList());
    }

    @Override
    public List<BaseEvent> getEventsAfter(String aggregateId, int eventNumber) {
        return eventRepository.findByAggregateIdAndEventNumberGreaterThanOrderByEventNumberAsc(aggregateId, eventNumber)
                .stream()
                .map(this::deserialize)
                .collect(Collectors.toList());
    }

    public List<BaseEvent> getAllEventsOrdered() {
        return eventRepository.findAll().stream()
                .sorted((e1, e2) -> e1.getTimestamp().compareTo(e2.getTimestamp()))
                .map(this::deserialize)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void saveSnapshot(SnapshotEntity snapshot) {
        Optional<SnapshotEntity> existing = snapshotRepository.findByAggregateId(snapshot.getAggregateId());
        if (existing.isPresent()) {
            SnapshotEntity toUpdate = existing.get();
            toUpdate.setSnapshotData(snapshot.getSnapshotData());
            toUpdate.setLastEventNumber(snapshot.getLastEventNumber());
            toUpdate.setCreatedAt(snapshot.getCreatedAt());
            snapshotRepository.save(toUpdate);
        } else {
            snapshotRepository.save(snapshot);
        }
    }

    @Override
    public Optional<SnapshotEntity> getLatestSnapshot(String aggregateId) {
        return snapshotRepository.findByAggregateId(aggregateId);
    }

    private String serialize(BaseEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing event", e);
        }
    }

    private BaseEvent deserialize(EventEntity eventEntity) {
        try {
            Class<? extends BaseEvent> eventClass = getEventClass(eventEntity.getEventType());
            return objectMapper.readValue(eventEntity.getEventData(), eventClass);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializing event", e);
        }
    }

    private Class<? extends BaseEvent> getEventClass(String eventType) {
        switch (eventType) {
            case "AccountCreatedEvent": return AccountCreatedEvent.class;
            case "MoneyDepositedEvent": return MoneyDepositedEvent.class;
            case "MoneyWithdrawnEvent": return MoneyWithdrawnEvent.class;
            case "AccountClosedEvent": return AccountClosedEvent.class;
            default: throw new IllegalArgumentException("Unknown event type: " + eventType);
        }
    }
}
