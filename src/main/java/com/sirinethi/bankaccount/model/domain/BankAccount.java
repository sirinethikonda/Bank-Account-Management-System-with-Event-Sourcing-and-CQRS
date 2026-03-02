package com.sirinethi.bankaccount.model.domain;

import com.sirinethi.bankaccount.command.CloseAccountCommand;
import com.sirinethi.bankaccount.command.CreateAccountCommand;
import com.sirinethi.bankaccount.command.DepositMoneyCommand;
import com.sirinethi.bankaccount.command.WithdrawMoneyCommand;
import com.sirinethi.bankaccount.model.events.types.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
public class BankAccount {
    public static final String AGGREGATE_TYPE = "BankAccount";

    private String id;
    private int version = 0;
    private List<BaseEvent> uncommittedChanges = new ArrayList<>();

    // State
    private String ownerName;
    private BigDecimal balance = BigDecimal.ZERO;
    private String currency;
    private String status = "CLOSED"; // INITIAL state, OPEN, CLOSED
    private List<String> transactionIds = new ArrayList<>();

    public BankAccount() {
    }

    public void loadFromHistory(List<BaseEvent> events) {
        for (BaseEvent event : events) {
            applyChange(event, false);
        }
    }

    public void createAccount(CreateAccountCommand command) {
        if ("OPEN".equals(this.status)) {
            throw new IllegalStateException("Account already exists.");
        }
        if (command.getInitialBalance() != null && command.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        applyChange(AccountCreatedEvent.builder()
                .accountId(command.getAccountId())
                .ownerName(command.getOwnerName())
                .initialBalance(command.getInitialBalance() != null ? command.getInitialBalance() : BigDecimal.ZERO)
                .currency(command.getCurrency() != null ? command.getCurrency() : "USD")
                .build(), true);
    }

    public void deposit(DepositMoneyCommand command) {
        if (!"OPEN".equals(this.status)) {
            throw new IllegalStateException("Account is not open.");
        }
        if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        if (transactionIds.contains(command.getTransactionId())) {
            // Idempotency: Ignore duplicate
            return;
        }
        applyChange(MoneyDepositedEvent.builder()
                .accountId(this.id)
                .amount(command.getAmount())
                .description(command.getDescription())
                .transactionId(command.getTransactionId())
                .build(), true);
    }

    public void withdraw(WithdrawMoneyCommand command) {
        if (!"OPEN".equals(this.status)) {
            throw new IllegalStateException("Account is not open.");
        }
        if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (this.balance.compareTo(command.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds.");
        }
        if (transactionIds.contains(command.getTransactionId())) {
            // Idempotency
            return;
        }
        applyChange(MoneyWithdrawnEvent.builder()
                .accountId(this.id)
                .amount(command.getAmount())
                .description(command.getDescription())
                .transactionId(command.getTransactionId())
                .build(), true);
    }

    public void closeAccount(CloseAccountCommand command) {
        if (!"OPEN".equals(this.status)) {
            throw new IllegalStateException("Account is not open.");
        }
        if (this.balance.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Account balance must be zero to close.");
        }
        applyChange(AccountClosedEvent.builder()
                .accountId(this.id)
                .reason(command.getReason())
                .build(), true);
    }

    private void applyChange(BaseEvent event, boolean isNew) {
        if (event instanceof AccountCreatedEvent) {
            AccountCreatedEvent e = (AccountCreatedEvent) event;
            this.id = e.getAccountId();
            this.ownerName = e.getOwnerName();
            this.balance = e.getInitialBalance();
            this.currency = e.getCurrency();
            this.status = "OPEN";
        } else if (event instanceof MoneyDepositedEvent) {
            MoneyDepositedEvent e = (MoneyDepositedEvent) event;
            this.balance = this.balance.add(e.getAmount());
            this.transactionIds.add(e.getTransactionId());
        } else if (event instanceof MoneyWithdrawnEvent) {
            MoneyWithdrawnEvent e = (MoneyWithdrawnEvent) event;
            this.balance = this.balance.subtract(e.getAmount());
            this.transactionIds.add(e.getTransactionId());
        } else if (event instanceof AccountClosedEvent) {
            AccountClosedEvent e = (AccountClosedEvent) event;
            this.status = "CLOSED";
        }

        if (isNew) {
            event.setVersion(this.version + 1);
            this.version = event.getVersion();
            uncommittedChanges.add(event);
        } else {
            this.version = event.getVersion();
        }
    }

    public void markChangesAsCommitted() {
        this.uncommittedChanges.clear();
    }
}
