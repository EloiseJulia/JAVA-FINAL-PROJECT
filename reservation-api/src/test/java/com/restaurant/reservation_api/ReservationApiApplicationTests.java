package com.restaurant.reservation_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ReservationApiApplicationTests {

	@Test
	void contextLoads() {
	}

    @Test
    void mainMethod_ShouldStartApplication() {
        ReservationApiApplication.main(new String[]{});
    }
}
