// dto/request/CreateReservationRequest.java
package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    // 常量定义
    public static final int MIN_GUESTS = 1;

    @NotNull(message = "顾客ID不能为空")
    private Long customerId;

    @NotNull(message = "餐桌ID不能为空")
    private Long tableId;

    @Future(message = "预订时间必须是未来时间")
    @NotNull(message = "预订时间不能为空")
    private LocalDateTime reservationTime;

    @Min(value = MIN_GUESTS, message = "用餐人数必须至少为" + MIN_GUESTS)
    @NotNull(message = "用餐人数不能为空")
    private Integer numberOfGuests;

    // Getter和Setter
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
}