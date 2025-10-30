package com.example.weather_service.dto.internal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimpleWeatherDTO {
    private String cityName;
    private Double temperature;
    private Double windSpeed;
    private String conditionDescription;
    private String lastUpdated;
}
