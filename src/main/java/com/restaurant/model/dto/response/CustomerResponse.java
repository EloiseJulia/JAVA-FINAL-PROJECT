package main.java.com.restaurant.model.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private List<ReservationResponse> reservations;

    public static CustomerResponse from(com.restaurant.model.entity.Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        return response;
    }
}