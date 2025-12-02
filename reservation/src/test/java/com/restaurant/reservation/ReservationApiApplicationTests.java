package com.restaurant.reservation; // 假设这是您的测试包名

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import com.restaurant.reservation.ReservationApplication;

@SpringBootTest(classes = ReservationApplication.class)
class ReservationApiApplicationTests {

    @Test
    void contextLoads() {
        // 这是一个验证Spring上下文是否能成功加载的测试
    }
}