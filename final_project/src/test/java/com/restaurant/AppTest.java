package com.restaurant;  // 确保包名正确

import static org.junit.jupiter.api.Assertions.assertTrue;  // JUnit 5 import
import org.junit.jupiter.api.Test;  // JUnit 5 assert

class AppTest {  // 无需 public

    @Test
    void shouldAnswerWithTrue() {  // JUnit 5 @Test
        assertTrue(true);  // JUnit 5 assertTrue
    }
}