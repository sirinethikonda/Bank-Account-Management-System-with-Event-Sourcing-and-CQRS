package com.sirinethi.bankaccount.service.command;

import com.sirinethi.bankaccount.command.CloseAccountCommand;
import com.sirinethi.bankaccount.command.CreateAccountCommand;
import com.sirinethi.bankaccount.command.DepositMoneyCommand;
import com.sirinethi.bankaccount.command.WithdrawMoneyCommand;
import com.sirinethi.bankaccount.model.domain.BankAccount;
import com.sirinethi.bankaccount.model.events.types.BaseEvent;
import com.sirinethi.bankaccount.model.snapshots.SnapshotEntity;
import com.sirinethi.bankaccount.service.eventbus.EventPublisher;
import com.sirinethi.bankaccount.service.eventstore.EventStore;
import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountCommandService {

    private final EventStore eventStore;
    private final EventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    // Configurable
    private static final int SNAPSHOT_FREQUENCY = 50;

    public void handle(CreateAccountCommand command) {
        BankAccount account = new BankAccount();
        account.createAccount(command);
        saveAndPublish(account);
    }

    public void handle(String accountId, DepositMoneyCommand command) {
        BankAccount account = loadAggregate(accountId);
        account.deposit(command);
        saveAndPublish(account);
    }

    public void handle(String accountId, WithdrawMoneyCommand command) {
        BankAccount account = loadAggregate(accountId);
        account.withdraw(command);
        saveAndPublish(account);
    }

    public void handle(String accountId, CloseAccountCommand command) {
        BankAccount account = loadAggregate(accountId);
        account.closeAccount(command);
        saveAndPublish(account);
    }

    private BankAccount loadAggregate(String accountId) {
        BankAccount account = new BankAccount();
        Optional<SnapshotEntity> snapshotOpt = eventStore.getLatestSnapshot(accountId);
        
        int currentVersion = 0;
        
        if (snapshotOpt.isPresent()) {
            SnapshotEntity snapshot = snapshotOpt.get();
            try {
                account = objectMapper.readValue(snapshot.getSnapshotData(), BankAccount.class);
                currentVersion = snapshot.getLastEventNumber();
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize snapshot", e);
            }
        }

        List<BaseEvent> events = eventStore.getEventsAfter(accountId, currentVersion);
        if (events.isEmpty() && currentVersion == 0) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        
        account.loadFromHistory(events);
        return account;
    }

    private void saveAndPublish(BankAccount account) {
        List<BaseEvent> changes = account.getUncommittedChanges();
        if (changes.isEmpty()) {
            return;
        }

        int expectedVersion = account.getVersion() - changes.size();

        eventStore.saveEvents(account.getId(), BankAccount.AGGREGATE_TYPE, expectedVersion, changes);

        for (BaseEvent event : changes) {
            eventPublisher.publish(event);
        }
        
        account.markChangesAsCommitted();

        // Snapshotting logic check
        createSnapshotIfEligible(account);
    }

    private void createSnapshotIfEligible(BankAccount account) {
        int currentVersion = account.getVersion();
        
        Optional<SnapshotEntity> latestSnapshot = eventStore.getLatestSnapshot(account.getId());
        int lastSnapshotVersion = latestSnapshot.map(SnapshotEntity::getLastEventNumber).orElse(0);

        if (currentVersion - lastSnapshotVersion >= SNAPSHOT_FREQUENCY) {
            try {
                String snapshotData = objectMapper.writeValueAsString(account);
                
                SnapshotEntity snapshot = SnapshotEntity.builder()
                        .snapshotId(UUID.randomUUID())
                        .aggregateId(account.getId())
                        .snapshotData(snapshotData)
                        .lastEventNumber(currentVersion)
                        .createdAt(LocalDateTime.now())
                        .build();
                        
                eventStore.saveSnapshot(snapshot);
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize snapshot", e);
            }
        }
    }
}
