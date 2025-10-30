package com.example.weather_service.controller;

import com.example.weather_service.dto.internal.SimpleWeatherDTO;
import com.example.weather_service.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Weather", description = "Endpoints for retrieving weather data")
@RestController
@RequestMapping("/api/v1/weather")
@CrossOrigin(origins = "*")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @Operation(
            summary = "Get weather details for a city",
            description = "Fetches temperature, humidity, and other weather details for the given city name."
    )
    @GetMapping
    public ResponseEntity<SimpleWeatherDTO> getWeather(
            @Parameter(description = "City name to retrieve weather for", example = "London")
            @RequestParam String city) {

        if (city == null || city.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City parameter is required");
        }

        try {
            SimpleWeatherDTO weather = weatherService.getWeatherForCity(city);
            return ResponseEntity.ok(weather);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve weather data: " + e.getMessage());
        }
    }
}
