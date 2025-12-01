package main.java.com.restaurant.model.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AvailabilityRequest {

    @NotNull(message = "日期是必填的")
    @Future(message = "日期必须是未来时间")
    private LocalDate date;

    @NotNull(message = "顾客人数是必填的")
    @Min(value = 1, message = "顾客人数必须至少为1")
    private Integer numberOfGuests;
}
