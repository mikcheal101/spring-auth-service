package com.mikkytrionze.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class NkstApplicationTests {

    @Test
    void contextLoads() {
        NkstApplication app = new NkstApplication();
        assertNotNull(app);
    }
}
