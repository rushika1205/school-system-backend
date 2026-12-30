
package com.schoolportal.studentSection.exam.Examconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ExamConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain examSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .securityMatcher("/api/exams/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}
