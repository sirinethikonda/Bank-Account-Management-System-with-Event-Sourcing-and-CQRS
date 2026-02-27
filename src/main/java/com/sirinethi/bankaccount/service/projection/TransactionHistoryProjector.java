package com.sirinethi.bankaccount.service.projection;

import com.sirinethi.bankaccount.model.events.types.*;
import com.sirinethi.bankaccount.model.projections.TransactionHistoryEntity;
import com.sirinethi.bankaccount.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionHistoryProjector {
    private final TransactionHistoryRepository repository;

    public void handle(BaseEvent event) {
        if (event instanceof MoneyDepositedEvent) {
            MoneyDepositedEvent e = (MoneyDepositedEvent) event;
            saveTransaction(e.getTransactionId(), e.getAccountId(), "DEPOSIT", e.getAmount(), e.getDescription(), e);
        } else if (event instanceof MoneyWithdrawnEvent) {
            MoneyWithdrawnEvent e = (MoneyWithdrawnEvent) event;
            saveTransaction(e.getTransactionId(), e.getAccountId(), "WITHDRAWAL", e.getAmount(), e.getDescription(), e);
        }
    }

    private void saveTransaction(String txId, String accId, String type, java.math.BigDecimal amount, String description, BaseEvent event) {
        // Idempotency check: if txId exists, ignore
        if (!repository.existsById(txId)) {
            TransactionHistoryEntity tx = TransactionHistoryEntity.builder()
                    .transactionId(txId)
                    .accountId(accId)
                    .type(type)
                    .amount(amount)
                    .description(description)
                    .timestamp(event.getTimestamp())
                    .build();
            repository.save(tx);
        }
    }

    public void rebuild(Iterable<BaseEvent> allEvents) {
        repository.deleteAll();
        for (BaseEvent event : allEvents) {
            handle(event);
        }
    }
}
