package com.restaurant.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// @SpringBootApplication 负责启动Spring容器、启用自动配置和组件扫描。
// 它会扫描当前包 (com.restaurant.reservation) 及其所有子包。
@SpringBootApplication
// 显式声明JPA Repository的扫描路径（可选，但更安全）
@EnableJpaRepositories(basePackages = "com.restaurant.reservation.repository")
public class ReservationApplication {

    public static void main(String[] args) {
        // 这是Java程序的入口，用于启动Spring Boot应用
        SpringApplication.run(ReservationApplication.class, args);
    }

}