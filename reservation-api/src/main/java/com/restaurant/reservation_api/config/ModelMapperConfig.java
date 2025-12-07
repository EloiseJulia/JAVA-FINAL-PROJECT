package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.*;
import com.restaurant.reservation_api.model.*;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class ModelMapperConfig {
    
    private static final DateTimeFormatter TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("HH:mm");
    
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        
        modelMapper.getConfiguration()
            .setMatchingStrategy(MatchingStrategies.STRICT)
            .setSkipNullEnabled(true)
            .setFieldMatchingEnabled(true);
        
        configureCustomerMapping(modelMapper);
        configureRestaurantMapping(modelMapper);
        configureReservationMapping(modelMapper);
        configureTableMapping(modelMapper);
        
        return modelMapper;
    }
    
    private void configureCustomerMapping(ModelMapper modelMapper) {
        TypeMap<Customer, CustomerResponse> typeMap = 
            modelMapper.createTypeMap(Customer.class, CustomerResponse.class);
        
        typeMap.addMapping(
            source -> source.getReservations() != null ? source.getReservations().size() : 0,
            CustomerResponse::setTotalReservations
        );
    }
    
    private void configureRestaurantMapping(ModelMapper modelMapper) {
        TypeMap<Restaurant, RestaurantResponse> typeMap = 
            modelMapper.createTypeMap(Restaurant.class, RestaurantResponse.class);
        
        typeMap.addMapping(
            source -> formatTime(source.getOpeningTime()), 
            RestaurantResponse::setOpeningTime
        );
        
        typeMap.addMapping(
            source -> formatTime(source.getClosingTime()), 
            RestaurantResponse::setClosingTime
        );
        
        typeMap.addMapping(
            source -> source.getTables() != null ? source.getTables().size() : 0, 
            RestaurantResponse::setTotalTables
        );
    }
    
    private void configureReservationMapping(ModelMapper modelMapper) {
        modelMapper.typeMap(CreateReservationRequest.class, Reservation.class)
            .addMappings(mapper -> {
                mapper.skip(Reservation::setId);
                mapper.skip(Reservation::setStatus);
                mapper.skip(Reservation::setCreatedAt);
                mapper.skip(Reservation::setCustomer);
                mapper.skip(Reservation::setTable);
                mapper.skip(Reservation::setRestaurant);
            });
        
        TypeMap<Reservation, ReservationResponse> typeMap = 
            modelMapper.createTypeMap(Reservation.class, ReservationResponse.class);
        
        typeMap.addMapping(
            source -> source.getCustomer() != null ? source.getCustomer().getName() : null,
            ReservationResponse::setCustomerName
        );
        
        typeMap.addMapping(
            source -> source.getTable() != null ? 
                source.getTable().getTableNumber() != null ? 
                    String.valueOf(source.getTable().getTableNumber()) : null : null, 
            ReservationResponse::setTableNumber
        );
        
        typeMap.addMapping(
            source -> source.getTable() != null ? source.getTable().getCapacity() : null, 
            ReservationResponse::setTableCapacity
        );
        
        typeMap.addMapping(
            source -> source.getTable() != null ? source.getTable().getId() : null, 
            ReservationResponse::setTableId
        );

        typeMap.addMapping(
            source -> source.getRestaurant() != null ? source.getRestaurant().getName() : null,
            ReservationResponse::setRestaurantName
        );
        
        typeMap.addMapping(
            source -> source.getRestaurant() != null ? source.getRestaurant().getId() : null, 
            ReservationResponse::setRestaurantId
        );

        typeMap.addMapping(
            source -> source.getStatus() != null ? source.getStatus().name() : null, 
            ReservationResponse::setStatus
        );
    }
    
    private void configureTableMapping(ModelMapper modelMapper) {
        try {
            Class.forName("com.restaurant.reservation_api.dto.response.TableResponse");

            TypeMap<RestaurantTable, TableResponse> typeMap = 
                modelMapper.createTypeMap(RestaurantTable.class, TableResponse.class);
            
            typeMap.addMapping(
                source -> source.getRestaurant() != null ? source.getRestaurant().getName() : null, 
                TableResponse::setRestaurantName
            );
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: TableResponse class not found. Skipping table mapping configuration.");
        }
    }
    
    private String formatTime(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_FORMATTER);
    }
}