package com.restaurant.reservationapi.service;

import org.junit.jupiter.api.Test;
import java.time.LocalTime;

public class TimeSlotTest {
    
    @Test
    public void testBellaItaliaTimeSlots() {
        LocalTime openingTime = LocalTime.of(10, 0);
        LocalTime closingTime = LocalTime.of(23, 0);
        final int SLOT_DURATION_HOURS = 2;
        
        LocalTime currentTime = openingTime;
        int iterations = 0;
        int maxIterations = 20; // Safety limit
        
        System.out.println("Opening: " + openingTime);
        System.out.println("Closing: " + closingTime);
        System.out.println("---");
        
        while (!currentTime.plusHours(SLOT_DURATION_HOURS).isAfter(closingTime)) {
            iterations++;
            System.out.println("Iteration " + iterations + ": currentTime = " + currentTime + 
                             ", currentTime + 2h = " + currentTime.plusHours(SLOT_DURATION_HOURS) +
                             ", isAfter(closing)? " + currentTime.plusHours(SLOT_DURATION_HOURS).isAfter(closingTime));
            
            if (iterations > maxIterations) {
                System.out.println("INFINITE LOOP DETECTED!");
                break;
            }
            
            currentTime = currentTime.plusHours(SLOT_DURATION_HOURS);
        }
        
        System.out.println("---");
        System.out.println("Total iterations: " + iterations);
        System.out.println("Final currentTime: " + currentTime);
    }
    
    @Test
    public void testGoldenForkTimeSlots() {
        LocalTime openingTime = LocalTime.of(11, 0);
        LocalTime closingTime = LocalTime.of(22, 0);
        final int SLOT_DURATION_HOURS = 2;
        
        LocalTime currentTime = openingTime;
        int iterations = 0;
        int maxIterations = 20; // Safety limit
        
        System.out.println("Opening: " + openingTime);
        System.out.println("Closing: " + closingTime);
        System.out.println("---");
        
        while (!currentTime.plusHours(SLOT_DURATION_HOURS).isAfter(closingTime)) {
            iterations++;
            System.out.println("Iteration " + iterations + ": currentTime = " + currentTime + 
                             ", currentTime + 2h = " + currentTime.plusHours(SLOT_DURATION_HOURS) +
                             ", isAfter(closing)? " + currentTime.plusHours(SLOT_DURATION_HOURS).isAfter(closingTime));
            
            if (iterations > maxIterations) {
                System.out.println("INFINITE LOOP DETECTED!");
                break;
            }
            
            currentTime = currentTime.plusHours(SLOT_DURATION_HOURS);
        }
        
        System.out.println("---");
        System.out.println("Total iterations: " + iterations);
        System.out.println("Final currentTime: " + currentTime);
    }
}
