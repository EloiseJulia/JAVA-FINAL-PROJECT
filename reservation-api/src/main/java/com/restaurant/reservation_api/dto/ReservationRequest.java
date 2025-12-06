package com.restaurant.reservation_api.dto;

// jakarta.validation...: 这些是 Spring Boot Validation (Hibernate Validator) 的注解。
// 它们的作用是：在数据进入你的代码逻辑之前，自动检查数据格式是否正确。如果不正确，Spring 会自动报错，不需要你写 if-else。
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ReservationRequest {

    // @NotNull: 也就是必须填，不能是空 (null)。
    // message = "...": 如果用户没填，系统会返回这个错误提示给用户。
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Date and time is required")
    // @Future: 这是一个很棒的验证。它会自动检查用户输入的时间是否在“当前时间之后”。
    // 你不用自己写 logic check (if time < now)，Spring 帮你做了。
    @Future(message = "Reservation must be in the future")
    private LocalDateTime dateTime;

    @Min(value = 1, message = "Must have at least 1 guest")
    private Integer guestCount;

    // --- 必须提供 Getter 和 Setter，否则 Spring 无法读取或写入数据 ---

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
    }
}