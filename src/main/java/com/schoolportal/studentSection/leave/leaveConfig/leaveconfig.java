package com.schoolportal.studentSection.leave.leaveConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class leaveconfig {
    @Bean
    @Order(3)
    public SecurityFilterChain leaveSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .securityMatcher("/api/leave/**")

                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}