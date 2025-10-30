package com.example.weather_service.service;

import com.example.weather_service.dto.external.response.GeocodingApiResponse;
import com.example.weather_service.dto.external.response.WeatherApiResponse;
import com.example.weather_service.dto.internal.SimpleWeatherDTO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

@Service
public class WeatherService {

    private static final Logger log = LogManager.getLogger(WeatherService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${api.open-meteo.geocoding.url}")
    private String geocodingApiUrl;

    @Value("${api.open-meteo.forecast.url}")
    private String forecastApiUrl;

    private static final Map<Integer, String> WMO_CODES = new HashMap<>();
    static {
        WMO_CODES.put(0, "Clear sky");
        WMO_CODES.put(1, "Mainly clear");
        WMO_CODES.put(2, "Partly cloudy");
        WMO_CODES.put(3, "Overcast");
        WMO_CODES.put(45, "Fog");
        WMO_CODES.put(48, "Depositing rime fog");
        WMO_CODES.put(51, "Light drizzle");
        WMO_CODES.put(53, "Moderate drizzle");
        WMO_CODES.put(55, "Dense drizzle");
        WMO_CODES.put(56, "Light freezing drizzle");
        WMO_CODES.put(57, "Dense freezing drizzle");
        WMO_CODES.put(61, "Slight rain");
        WMO_CODES.put(63, "Moderate rain");
        WMO_CODES.put(65, "Heavy rain");
        WMO_CODES.put(66, "Light freezing rain");
        WMO_CODES.put(67, "Heavy freezing rain");
        WMO_CODES.put(71, "Slight snow fall");
        WMO_CODES.put(73, "Moderate snow fall");
        WMO_CODES.put(75, "Heavy snow fall");
        WMO_CODES.put(77, "Snow grains");
        WMO_CODES.put(80, "Slight rain showers");
        WMO_CODES.put(81, "Moderate rain showers");
        WMO_CODES.put(82, "Violent rain showers");
        WMO_CODES.put(85, "Slight snow showers");
        WMO_CODES.put(86, "Heavy snow showers");
        WMO_CODES.put(95, "Thunderstorm");
        WMO_CODES.put(96, "Thunderstorm with slight hail");
        WMO_CODES.put(99, "Thunderstorm with heavy hail");
    }

    public SimpleWeatherDTO getWeatherForCity(String cityName) {
        log.info("Fetching weather for city: {}", cityName);

        // Step 1: Geocode city name to coordinates
        GeocodingApiResponse.Result cityCoordinates = getCoordinatesForCity(cityName);
        if (cityCoordinates == null) {
            log.warn("Could not find coordinates for city: {}", cityName);
            throw new IllegalArgumentException("Could not find coordinates for city: " + cityName);
        }
        log.info("Found coordinates for {}: Lat={}, Lon={}", cityName, cityCoordinates.getLatitude(), cityCoordinates.getLongitude());

        // Step 2: Fetch weather forecast
        WeatherApiResponse weatherResponse = getWeatherForecast(cityCoordinates.getLatitude(), cityCoordinates.getLongitude());

        // Step 3: Map API response to internal DTO
        SimpleWeatherDTO result = mapToSimpleWeatherDTO(cityName, weatherResponse);
        log.debug("Weather DTO created: {}", result);
        return result;
    }

    private GeocodingApiResponse.Result getCoordinatesForCity(String cityName) {
        String url = UriComponentsBuilder.fromHttpUrl(geocodingApiUrl)
                .queryParam("name", cityName)
                .queryParam("count", 1)
                .toUriString();

        log.debug("Calling Geocoding API: {}", url);

        try {
            GeocodingApiResponse response = restTemplate.getForObject(url, GeocodingApiResponse.class);
            if (response != null && response.getResults() != null && !response.getResults().isEmpty()) {
                return response.getResults().get(0);
            } else {
                log.warn("Geocoding API returned no results for city: {}", cityName);
                return null;
            }
        } catch (HttpClientErrorException e) {
            log.error("HTTP error calling Geocoding API for {}: {} - {}", cityName, e.getStatusCode(), e.getResponseBodyAsString(), e);
            return null;
        } catch (RestClientException e) {
            log.error("Network error calling Geocoding API for {}: {}", cityName, e.getMessage(), e);
            return null;
        }
    }

    private WeatherApiResponse getWeatherForecast(double latitude, double longitude) {
        String url = UriComponentsBuilder.fromHttpUrl(forecastApiUrl)
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current", "temperature_2m,wind_speed_10m,weather_code")
                .queryParam("temperature_unit", "celsius")
                .queryParam("wind_speed_unit", "kmh")
                .queryParam("timezone", "auto")
                .toUriString();

        log.debug("Calling Weather Forecast API: {}", url);

        try {
            WeatherApiResponse response = restTemplate.getForObject(url, WeatherApiResponse.class);
            if (response == null || response.getCurrent() == null) {
                log.error("Weather API returned invalid response for Lat={}, Lon={}", latitude, longitude);
                throw new RuntimeException("Received invalid weather data from API.");
            }
            return response;
        } catch (HttpClientErrorException e) {
            log.error("HTTP error calling Weather API for Lat={}, Lon={}: {} - {}", latitude, longitude, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Error fetching weather data: " + e.getMessage());
        } catch (RestClientException e) {
            log.error("Network error calling Weather API for Lat={}, Lon={}: {}", latitude, longitude, e.getMessage(), e);
            throw new RuntimeException("Error fetching weather data: " + e.getMessage());
        }
    }

    private SimpleWeatherDTO mapToSimpleWeatherDTO(String cityName, WeatherApiResponse apiResponse) {
        WeatherApiResponse.Current current = apiResponse.getCurrent();
        String conditionDescription = WMO_CODES.getOrDefault(current.getWeatherCode(), "Unknown code: " + current.getWeatherCode());

        return SimpleWeatherDTO.builder()
                .cityName(cityName)
                .temperature(current.getTemperature2m())
                .windSpeed(current.getWindSpeed10m())
                .conditionDescription(conditionDescription)
                .lastUpdated(current.getTime())
                .build();
    }
}
