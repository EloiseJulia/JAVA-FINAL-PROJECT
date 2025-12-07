package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateRestaurantRequest;
import com.resturant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.resturant.reservation_api.dto.response.RestaurantResponse;
import com.resturant.reservation_api.dto.response.RestaurantSummary;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.service.RestaurantService;
import com.resturant.reservation_api.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurant Management", description = "APIs for managing restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final TableService tableService;

    public RestaurantController(RestaurantService restaurantService,
                                TableService tableService) {
        this.restaurantService = restaurantService;
        this.tableService = tableService;
    }

    /**
     * Get all restaurants
     */
    @GetMapping
    @Operation(summary = "Get all restaurants", description = "Retrieve a list of all restaurants")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of restaurants",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = RestaurantSummary.class)))
    public ResponseEntity<List<RestaurantSummary>> getAllRestaurants() {
        List<RestaurantSummary> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get restaurant details by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID", description = "Retrieve detailed information about a specific restaurant")
    @Parameter(name = "id", description = "Restaurant ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurant",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = RestaurantResponse.class))),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    /**
     * Create restaurant
     */
    @PostMapping
    @Operation(summary = "Create a new restaurant", description = "Register a new restaurant in the system")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Restaurant creation request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CreateRestaurantRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Restaurant created successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = RestaurantResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurant);
    }

    /**
     * Update restaurant
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update restaurant information", description = "Update an existing restaurant's information")
    @Parameter(name = "id", description = "Restaurant ID", required = true)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Restaurant update request",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UpdateRestaurantRequest.class)))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Restaurant updated successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = RestaurantResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.updateRestaurant(id, request);
        return ResponseEntity.ok(restaurant);
    }

    /**
     * Delete restaurant
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete restaurant", description = "Remove a restaurant from the system")
    @Parameter(name = "id", description = "Restaurant ID", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Restaurant deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search restaurants
     */
    @GetMapping("/search")
    @Operation(summary = "Search restaurants by name", description = "Find restaurants whose names contain the specified search term")
    @Parameter(name = "name", description = "Search term for restaurant name", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching restaurants",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = RestaurantSummary.class)))
    public ResponseEntity<List<RestaurantSummary>> searchRestaurants(
            @RequestParam String name) {
        List<RestaurantSummary> restaurants = restaurantService.searchRestaurants(name);
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get all tables for restaurant
     */
    @GetMapping("/{id}/tables")
    @Operation(summary = "Get restaurant tables", description = "Retrieve all tables for a specific restaurant")
    @Parameter(name = "id", description = "Restaurant ID", required = true)
    @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurant tables",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TableResponse.class)))
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long id) {
        List<TableResponse> tables = tableService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }
}