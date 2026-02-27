package com.sirinethi.bankaccount.service.eventbus;

import com.sirinethi.bankaccount.model.events.types.BaseEvent;
import com.sirinethi.bankaccount.service.projection.AccountSummaryProjector;
import com.sirinethi.bankaccount.service.projection.TransactionHistoryProjector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SyncEventPublisher implements EventPublisher {

    private final AccountSummaryProjector accountSummaryProjector;
    private final TransactionHistoryProjector transactionHistoryProjector;

    @Override
    public void publish(BaseEvent event) {
        // Run projections synchronously as per requirements
        accountSummaryProjector.handle(event);
        transactionHistoryProjector.handle(event);
    }
}
