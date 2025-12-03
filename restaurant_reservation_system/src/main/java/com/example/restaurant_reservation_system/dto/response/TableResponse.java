package com.example.restaurant_reservation_system.dto.response;

public record TableResponse(
        Long id,
        String tableNumber,
        int capacity
) {
    public static TableResponse fromEntity(com.example.restaurant_reservation_system.model.Table table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }
}
