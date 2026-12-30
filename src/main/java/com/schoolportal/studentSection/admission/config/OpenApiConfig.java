package com.schoolportal.admission.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI admissionOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Admission API (Standards 5 to 12)")
                        .version("1.0")
                        .description("REST API for managing student admissions for classes 5th to 12th."));
    }
}
