package com.sirinethi.bankaccount.command;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CloseAccountCommand {
    private String reason;
}
