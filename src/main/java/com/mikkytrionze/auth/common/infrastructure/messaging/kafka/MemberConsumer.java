package com.mikkytrionze.auth.common.infrastructure.messaging.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.mikkytrionze.auth.user.application.service.UserService;
import com.mikkytrionze.member.application.dto.MemberCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemberConsumer {

    private final UserService userService;

    @KafkaListener(topics = "${kafka.topic.member-created}", groupId = "${kafka.group-id}")
    public void consumeMemberCreatedEvent(MemberCreatedEvent memberCreatedEvent) {
        log.info("Received member created event: {}", memberCreatedEvent);
        
        userService.processMemberCreatedEvent(memberCreatedEvent.getUsername(), memberCreatedEvent.getRoles());
    }
}
