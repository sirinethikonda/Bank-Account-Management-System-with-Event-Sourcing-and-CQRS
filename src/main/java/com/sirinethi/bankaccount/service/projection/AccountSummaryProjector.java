package com.sirinethi.bankaccount.service.projection;

import com.sirinethi.bankaccount.model.events.types.*;
import com.sirinethi.bankaccount.model.projections.AccountSummaryEntity;
import com.sirinethi.bankaccount.repository.AccountSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountSummaryProjector {
    private final AccountSummaryRepository repository;

    public void handle(BaseEvent event) {
        if (event instanceof AccountCreatedEvent) {
            AccountCreatedEvent e = (AccountCreatedEvent) event;
            AccountSummaryEntity summary = AccountSummaryEntity.builder()
                    .accountId(e.getAccountId())
                    .ownerName(e.getOwnerName())
                    .balance(e.getInitialBalance())
                    .currency(e.getCurrency())
                    .status("OPEN")
                    .version((long) e.getVersion())
                    .build();
            repository.save(summary);
        } else if (event instanceof MoneyDepositedEvent) {
            MoneyDepositedEvent e = (MoneyDepositedEvent) event;
            updateBalance(e.getAccountId(), e.getAmount(), e.getVersion());
        } else if (event instanceof MoneyWithdrawnEvent) {
            MoneyWithdrawnEvent e = (MoneyWithdrawnEvent) event;
            updateBalance(e.getAccountId(), e.getAmount().negate(), e.getVersion());
        } else if (event instanceof AccountClosedEvent) {
            AccountClosedEvent e = (AccountClosedEvent) event;
            Optional<AccountSummaryEntity> opt = repository.findById(e.getAccountId());
            if (opt.isPresent()) {
                AccountSummaryEntity summary = opt.get();
                summary.setStatus("CLOSED");
                summary.setVersion((long) e.getVersion());
                repository.save(summary);
            }
        }
    }

    private void updateBalance(String accountId, java.math.BigDecimal amount, int version) {
        Optional<AccountSummaryEntity> opt = repository.findById(accountId);
        if (opt.isPresent()) {
            AccountSummaryEntity summary = opt.get();
            if (version > summary.getVersion()) {
                summary.setBalance(summary.getBalance().add(amount));
                summary.setVersion((long) version);
                repository.save(summary);
            }
        }
    }

    public void rebuild(Iterable<BaseEvent> allEvents) {
        repository.deleteAll();
        for (BaseEvent event : allEvents) {
            handle(event);
        }
    }
}
