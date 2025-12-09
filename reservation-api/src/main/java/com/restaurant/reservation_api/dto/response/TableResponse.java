package com.restaurant.reservation_api.dto.response;

public record TableResponse(
        Long id,
        String tableNumber,
        int capacity
) {
    public static TableResponse fromEntity(com.restaurant.reservation_api.model.Table table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }
}
