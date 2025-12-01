package main.java.com.restaurant.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateCustomerRequest {

    @NotBlank(message = "姓名是必填的")
    @Size(min = 2, max = 50, message = "姓名长度必须在2-50字符之间")
    private String name;

    @NotBlank(message = "邮箱是必填的")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "电话号码是必填的")
    private String phone;
}