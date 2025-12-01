package main.java.com.restaurant.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTableRequest {

    @NotBlank(message = "桌号是必填的")
    private String tableNumber;

    @NotNull(message = "容量是必填的")
    @Min(value = 1, message = "容量必须至少为1")
    private Integer capacity;

    @NotNull(message = "餐厅ID是必填的")
    private Long restaurantId;
}