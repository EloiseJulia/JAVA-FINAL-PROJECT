package main.java.com.restaurant.model.dto.response;

import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<TableResponse> tables;

    // 静态工厂方法
    public static RestaurantResponse from(com.restaurant.model.entity.Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        return response;
    }
}
