package com.example.weather_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Weather Service API")
                        .description("REST API for managing favorite cities and fetching weather data.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Devin Rahul")))
                .addTagsItem(new Tag().name("Weather").description("Endpoints for retrieving weather data"))
                .addTagsItem(new Tag().name("Favorites").description("Endpoints for managing favorite cities"));
    }
}
