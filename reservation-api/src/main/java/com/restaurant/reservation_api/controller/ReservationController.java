package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import 

// @RestController: 告诉 Spring 这是一个专门处理 REST API 请求的控制器。
// 它会自动把方法的返回值转换成 JSON 格式，而不是去寻找 HTML 页面。
@RestController
// @RequestMapping: 定义这个控制器的“地盘”。
// 所有以 /api/reservations 开头的请求（比如 http://localhost:8080/api/reservations）都由这里处理。
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    // 构造函数注入 Service
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // @PostMapping: 表示这个方法只处理 HTTP POST 请求（通常用于“创建”数据）。
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            // @Valid: 这是一个开关。它告诉 Spring：“请先检查一下 request 里的数据符不符合我在 DTO 里写的规则（@NotNull,
            // @Future 等）”。
            // 如果不符合，直接报错，根本不会进入下面的代码。

            // @RequestBody: 告诉 Spring：“请去读取 HTTP 请求的 Body 部分（JSON），然后把它转换成 Java 对象”。
            @Valid @RequestBody ReservationRequest request) {

        // 1. 调用 Service 层干活
        ReservationResponse response = reservationService.createReservation(request);

        // 2. 返回结果
        // ResponseEntity: 这是一个包装器，它允许我们控制 HTTP 状态码、Header 和 Body。
        // HttpStatus.CREATED: 对应状态码 201。表示“资源创建成功”。这是 RESTful API 的标准做法（比返回 200 OK
        // 更专业）。
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    // 2. 取消预订 (使用 DELETE 方法)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build(); // 返回 204 No Content
    }
    
    // 3. 获取某客户的所有预订
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long customerId) {
        return ResponseEntity.ok(reservationService.getCustomerReservations(customerId));
    }
}