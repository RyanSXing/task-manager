package com.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@TestPropertySource(properties = {"claude.api.key=test", "claude.model=claude-sonnet-4-6"})
class TaskManagerApplicationTests {

    @Test
    void contextLoads() {
    }
}
