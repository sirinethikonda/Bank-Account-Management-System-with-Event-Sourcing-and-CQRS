package com.sirinethi.bankaccount.service.query;

import com.sirinethi.bankaccount.model.domain.BankAccount;
import com.sirinethi.bankaccount.model.events.types.BaseEvent;
import com.sirinethi.bankaccount.model.projections.AccountSummaryEntity;
import com.sirinethi.bankaccount.model.projections.TransactionHistoryEntity;
import com.sirinethi.bankaccount.repository.AccountSummaryRepository;
import com.sirinethi.bankaccount.repository.EventRepository;
import com.sirinethi.bankaccount.repository.TransactionHistoryRepository;
import com.sirinethi.bankaccount.service.eventstore.EventStore;
import com.sirinethi.bankaccount.service.eventstore.JpaEventStore;
import com.sirinethi.bankaccount.service.projection.AccountSummaryProjector;
import com.sirinethi.bankaccount.service.projection.TransactionHistoryProjector;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountQueryService {
    private final AccountSummaryRepository summaryRepository;
    private final TransactionHistoryRepository transactionRepository;
    private final EventStore eventStore;
    private final JpaEventStore jpaEventStore;
    private final EventRepository eventRepository;

    private final AccountSummaryProjector summaryProjector;
    private final TransactionHistoryProjector transactionProjector;

    public AccountSummaryEntity getAccountSummary(String accountId) {
        return summaryRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
    }

    public List<BaseEvent> getAccountEvents(String accountId) {
        return eventStore.getEvents(accountId);
    }

    public Map<String, Object> getBalanceAt(String accountId, ZonedDateTime timestamp) {
        List<BaseEvent> events = eventStore.getEvents(accountId);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        // Time travel: only apply events up to the given timestamp
        List<BaseEvent> pastEvents = events.stream()
                .filter(e -> !e.getTimestamp().isAfter(timestamp))
                .collect(Collectors.toList());

        BankAccount account = new BankAccount();
        account.loadFromHistory(pastEvents);

        Map<String, Object> result = new HashMap<>();
        result.put("accountId", account.getId());
        result.put("balanceAt", account.getBalance());
        result.put("timestamp", timestamp.toString()); // Keep ISO-8601 formatting

        return result;
    }

    public PaginatedResponse<TransactionHistoryEntity> getTransactions(String accountId, int page, int pageSize) {
        // Validation boundary
        if (page < 1) page = 1;
        Pageable pageable = PageRequest.of(page - 1, pageSize);

        Page<TransactionHistoryEntity> resultPage = transactionRepository.findAllByAccountIdOrderByTimestampDesc(accountId, pageable);

        return new PaginatedResponse<>(
                page,
                pageSize,
                resultPage.getTotalPages(),
                resultPage.getTotalElements(),
                resultPage.getContent()
        );
    }

    public void rebuildProjections() {
        summaryRepository.deleteAll();
        transactionRepository.deleteAll();

        // Assuming relatively small scale for this project constraints
        List<BaseEvent> allEvents = jpaEventStore.getAllEventsOrdered();
        
        for (BaseEvent event : allEvents) {
            summaryProjector.handle(event);
            transactionProjector.handle(event);
        }
    }

    public Map<String, Object> getProjectionStatus() {
        long totalEvents = eventRepository.count();
        // Since we are synchronous, lag is always 0. But we calculate based on the latest event timestamp if we want.
        Map<String, Object> response = new HashMap<>();
        response.put("totalEventsInStore", totalEvents);
        
        List<Map<String, Object>> projectors = List.of(
                Map.of("name", "AccountSummaries", "lastProcessedEventNumberGlobal", totalEvents, "lag", 0),
                Map.of("name", "TransactionHistory", "lastProcessedEventNumberGlobal", totalEvents, "lag", 0)
        );
        response.put("projections", projectors);
        
        return response;
    }
}
