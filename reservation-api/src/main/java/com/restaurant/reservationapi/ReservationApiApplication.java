package com.restaurant.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ReservationApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationApiApplication.class, args);

        System.out.println("=========================================");
        System.out.println("餐厅预订系统启动成功!");
        System.out.println("API地址: http://localhost:8080");
        System.out.println("H2控制台: http://localhost:8080/h2-console");
        System.out.println("JDBC URL: jdbc:h2:mem:restaurantdb");
        System.out.println("用户名: sa");
        System.out.println("密码: (空)");
        System.out.println("=========================================");
    }
}