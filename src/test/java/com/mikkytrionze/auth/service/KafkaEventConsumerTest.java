package com.mikkytrionze.auth.service;

import com.mikkytrionze.auth.common.application.service.KafkaEventHandler;
import com.mikkytrionze.auth.common.infrastructure.messaging.kafka.KafkaEventConsumer;
import com.mikkytrionze.churchAdmin.application.dto.ChurchAdminUpdatedEvent;
import com.mikkytrionze.deacon.application.dto.DeaconCreatedEvent;
import com.mikkytrionze.elder.application.dto.ElderCreatedEvent;
import com.mikkytrionze.member.application.dto.MemberCreatedEvent;
import com.mikkytrionze.role.application.dto.ERole;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @Mock
    private KafkaEventHandler kafkaEventHandler;

    @InjectMocks
    private KafkaEventConsumer kafkaEventConsumer;

    @Test
    void consumeMemberCreatedEvent_delegatesToHandler() {
        MemberCreatedEvent event = MemberCreatedEvent.builder()
                .memberId(123L)
                .username("SampleUser")
                .password(null)
                .roles(List.of(ERole.MEMBER_UNBAPTISED.name()))
                .build();
        kafkaEventConsumer.consumeMemberCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeChurchAdminUpdatedEvent_delegatesToHandler() {
        ChurchAdminUpdatedEvent event = ChurchAdminUpdatedEvent.builder()
            .churchId(12L)
            .activate(Boolean.TRUE)
            .memberId(22L)
            .build();
        kafkaEventConsumer.consumeChurchAdminUpdatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeElderCreatedEvent_delegatesToHandler() {
        ElderCreatedEvent event = ElderCreatedEvent.builder()
            .elderId(1L)
            .memberId(2L)
            .build();
        kafkaEventConsumer.consumeElderCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }

    @Test
    void consumeDeaconCreatedEvent_delegatesToHandler() {
        DeaconCreatedEvent event = DeaconCreatedEvent.builder()
            .deaconId(1L)
            .memberId(2L)
            .build();
        kafkaEventConsumer.consumeDeaconCreatedEvent(event);
        verify(kafkaEventHandler).handleEvent(event);
    }
}
