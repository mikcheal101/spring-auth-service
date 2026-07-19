package com.mikkytrionze.auth.service;

import com.mikkytrionze.auth.common.application.service.KafkaEventHandler;
import com.mikkytrionze.auth.common.infrastructure.messaging.kafka.KafkaEventConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @Mock
    private KafkaEventHandler kafkaEventHandler;

    @InjectMocks
    private KafkaEventConsumer kafkaEventConsumer;

    @Test
    void consumeMemberCreatedEvent_delegatesToHandler() {
        Object event = new Object();
        kafkaEventConsumer.consumeMemberCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeChurchAdminUpdatedEvent_delegatesToHandler() {
        Object event = new Object();
        kafkaEventConsumer.consumeChurchAdminUpdatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeElderCreatedEvent_delegatesToHandler() {
        Object event = new Object();
        kafkaEventConsumer.consumeElderCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeDeaconCreatedEvent_delegatesToHandler() {
        Object event = new Object();
        kafkaEventConsumer.consumeDeaconCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }
}
