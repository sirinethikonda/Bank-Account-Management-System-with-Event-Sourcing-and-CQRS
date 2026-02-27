package com.sirinethi.bankaccount.repository;

import com.sirinethi.bankaccount.model.events.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, UUID> {
    List<EventEntity> findByAggregateIdOrderByEventNumberAsc(String aggregateId);
    List<EventEntity> findByAggregateIdAndEventNumberGreaterThanOrderByEventNumberAsc(String aggregateId, int eventNumber);
}
