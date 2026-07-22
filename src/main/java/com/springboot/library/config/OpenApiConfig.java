package com.springboot.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI libraryManagementOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Library Management API")
                .description(
                    "REST API for managing " +
                    "Physical and Digital Books, " +
                    "Members and Borrowing")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Kalieswari M")
                    .email(
                        "kalieswarimasaiah@gmail.com"
                    )));
    }
}
