package com.sirinethi.bankaccount.model.events.types;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.ZonedDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@SuperBuilder
public abstract class BaseEvent {
    private UUID id;
    private int version;
    private ZonedDateTime timestamp;
}
