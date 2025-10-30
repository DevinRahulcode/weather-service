package com.example.weather_service.controller;

import com.example.weather_service.dto.internal.FavoriteCityDTO;
import com.example.weather_service.service.FavoriteCityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Tag(name = "Favorites", description = "Endpoints for managing favorite cities")
@RestController
@RequestMapping("/api/v1/favorites")
@CrossOrigin(origins = "*")
public class FavoriteCityController {

    @Autowired
    private FavoriteCityService favoriteCityService;

    @Operation(
            summary = "Get all favorite cities",
            description = "Returns a list of all cities saved as favorites."
    )
    @GetMapping
    public ResponseEntity<List<FavoriteCityDTO>> getAllFavorites() {
        List<FavoriteCityDTO> favorites = favoriteCityService.getAllFavorites();
        return ResponseEntity.ok(favorites);
    }

    @Operation(
            summary = "Add a city to favorites",
            description = "Adds a new city to the list of favorite cities."
    )
    @PostMapping
    public ResponseEntity<FavoriteCityDTO> addFavorite(
            @Parameter(description = "City details to add to favorites")
            @RequestBody FavoriteCityDTO favoriteCityDTO) {

        if (favoriteCityDTO.getCityName() == null || favoriteCityDTO.getCityName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City name cannot be empty");
        }

        try {
            FavoriteCityDTO addedCity = favoriteCityService.addFavorite(favoriteCityDTO.getCityName());
            return new ResponseEntity<>(addedCity, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @Operation(
            summary = "Remove a favorite city by ID",
            description = "Deletes a city from favorites using its unique ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFavorite(
            @Parameter(description = "ID of the city to remove", example = "1")
            @PathVariable Long id) {

        try {
            favoriteCityService.removeFavorite(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
