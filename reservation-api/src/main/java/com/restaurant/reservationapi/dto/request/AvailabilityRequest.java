// dto/request/AvailabilityRequest.java
package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class AvailabilityRequest {

    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;

    @Future(message = "查询日期必须是未来时间")
    @NotNull(message = "查询日期不能为空")
    private LocalDateTime date;

    // Getter和Setter
    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}