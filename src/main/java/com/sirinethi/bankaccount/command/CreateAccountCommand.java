package com.sirinethi.bankaccount.command;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class CreateAccountCommand {
    private String accountId;
    private String ownerName;
    private BigDecimal initialBalance;
    private String currency;
}
