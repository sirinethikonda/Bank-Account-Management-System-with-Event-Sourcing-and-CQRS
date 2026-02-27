package com.sirinethi.bankaccount.service.eventbus;

import com.sirinethi.bankaccount.model.events.types.BaseEvent;

public interface EventPublisher {
    void publish(BaseEvent event);
}
