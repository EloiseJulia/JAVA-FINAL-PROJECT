// dto/request/CreateReservationRequest.java
package com.restaurant.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationRequest {
    
    @NotNull(message = "tableID cannot be empty")
    private Long tableId;
    
    @NotNull(message = "customerID cannot be empty")
    private Long customerId;
    
    @NotNull(message = "reservation time cannot be empty")
    @Future(message = "reservation time must be the future time")
    private LocalDateTime reservationTime;
    
    @NotNull(message = "dinner customer cannot be zero")
    @Min(value = 1, message = "1 customer at least")
    private Integer partySize;
}