package com.sirinethi.bankaccount.model.snapshots;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "snapshots", indexes = {
        @Index(name = "idx_snap_aggregate_id", columnList = "aggregate_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnapshotEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "snapshot_id", updatable = false, nullable = false)
    private UUID snapshotId;

    @Column(name = "aggregate_id", nullable = false, unique = true)
    private String aggregateId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "snapshot_data", columnDefinition = "json", nullable = false)
    private String snapshotData;

    @Column(name = "last_event_number", nullable = false)
    private Integer lastEventNumber;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
