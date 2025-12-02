package com.restaurant.reservation; // 假设这是您的测试包名

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// 修正：显式指定主配置类
@SpringBootTest(classes = ReservationApiApplication.class) // <--- 在这里添加 classes = ...
class ReservationApiApplicationTests {

    @Test
    void contextLoads() {
        // 这是一个验证Spring上下文是否能成功加载的测试
    }
}