package com.sirinethi.bankaccount.repository;

import com.sirinethi.bankaccount.model.snapshots.SnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SnapshotRepository extends JpaRepository<SnapshotEntity, UUID> {
    Optional<SnapshotEntity> findByAggregateId(String aggregateId);
}
