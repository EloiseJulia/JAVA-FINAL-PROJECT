package com.restaurant.reservationapi.dto.response;

import java.util.List;

public class TableAvailability {
    private TableResponse table;
    private List<TimeSlot> availableSlots;

    public TableAvailability() {}

    public TableAvailability(TableResponse table, List<TimeSlot> availableSlots) {
        this.table = table;
        this.availableSlots = availableSlots;
    }

    public TableResponse getTable() { return table; }
    public void setTable(TableResponse table) { this.table = table; }

    public List<TimeSlot> getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(List<TimeSlot> availableSlots) { this.availableSlots = availableSlots; }
}