// src/main/java/com/restaurant/dto/response/TableResponse.java
package com.restaurant.reservation_api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TableResponse {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("tableNumber")
    private String tableNumber;

    @JsonProperty("description")
    private String description;

    @JsonProperty("capacity")
    private Integer capacity;

    @JsonProperty("tableType")
    private String tableType;

    @JsonProperty("isAvailable")
    private Boolean isAvailable;

    @JsonProperty("restaurantId")
    private Long restaurantId;

    @JsonProperty("restaurantName")
    private String restaurantName;
}
