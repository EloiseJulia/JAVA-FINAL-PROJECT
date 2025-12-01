package main.java.com.restaurant.model.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateReservationRequest {

    @NotNull(message = "餐厅ID是必填的")
    private Long restaurantId;

    @NotNull(message = "顾客ID是必填的")
    private Long customerId;

    @NotNull(message = "预订日期是必填的")
    @Future(message = "预订日期必须是未来时间")
    private LocalDate reservationDate;

    @NotNull(message = "预订时间是必填的")
    private LocalTime reservationTime;

    @NotNull(message = "顾客人数是必填的")
    @Min(value = 1, message = "顾客人数必须至少为1")
    private Integer numberOfGuests;
}
