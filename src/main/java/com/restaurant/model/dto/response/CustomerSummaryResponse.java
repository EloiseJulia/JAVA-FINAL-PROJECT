package main.java.com.restaurant.model.dto.response;

import lombok.Data;

@Data
public class CustomerSummaryResponse {
    private Long id;
    private String name;
    private String email;

    public static CustomerSummaryResponse from(com.restaurant.model.entity.Customer customer) {
        CustomerSummaryResponse response = new CustomerSummaryResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        return response;
    }
}