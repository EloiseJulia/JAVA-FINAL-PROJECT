package com.example.reservation_api.dto.response;

import lombok.Builder; 
import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder // Builder 模式简化了创建 Response 对象的过程
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    // 包含 Table 的摘要列表
    private List<TableResponse> tables; 
}
