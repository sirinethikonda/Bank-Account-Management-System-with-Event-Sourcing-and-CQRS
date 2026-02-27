package com.sirinethi.bankaccount.command;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class WithdrawMoneyCommand {
    private BigDecimal amount;
    private String description;
    private String transactionId;
}
