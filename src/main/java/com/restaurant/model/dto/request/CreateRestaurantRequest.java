package main.java.com.restaurant.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalTime;

@Data
public class CreateRestaurantRequest {

    @NotBlank(message = "餐厅名称是必填的")
    @Size(min = 2, max = 100, message = "餐厅名称长度必须在2-100字符之间")
    private String name;

    @NotBlank(message = "地址是必填的")
    private String address;

    @NotBlank(message = "电话号码是必填的")
    private String phone;

    @NotNull(message = "开业时间是必填的")
    private LocalTime openingTime;

    @NotNull(message = "关门时间是必填的")
    private LocalTime closingTime;
}