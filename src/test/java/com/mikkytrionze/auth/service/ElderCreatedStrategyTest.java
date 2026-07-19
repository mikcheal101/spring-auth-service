package com.mikkytrionze.auth.service;

import com.mikkytrionze.auth.common.application.strategy.impl.ElderCreatedStrategy;
import com.mikkytrionze.elder.application.dto.ElderCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ElderCreatedStrategyTest {

    @InjectMocks
    private ElderCreatedStrategy elderCreatedStrategy;

    @Test
    void process_doesNotThrow() {
        ElderCreatedEvent event = new ElderCreatedEvent();
        assertDoesNotThrow(() -> elderCreatedStrategy.process(event));
    }

    @Test
    void supports_withElderCreatedEvent_returnsTrue() {
        assertTrue(elderCreatedStrategy.supports(ElderCreatedEvent.class));
    }

    @Test
    void supports_withOtherClass_returnsFalse() {
        assertFalse(elderCreatedStrategy.supports(String.class));
    }
}
