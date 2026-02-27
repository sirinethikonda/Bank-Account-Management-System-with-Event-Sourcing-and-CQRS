package com.sirinethi.bankaccount.model.events.types;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@SuperBuilder
public class AccountCreatedEvent extends BaseEvent {
    private String accountId;
    private String ownerName;
    private BigDecimal initialBalance;
    private String currency;
}
