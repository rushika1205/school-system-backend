
package com.schoolportal.freamework.Config;

import com.schoolportal.User.JwtService.JwtFilterAuthentication;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilterAuthentication jwtFilterAuthentication;

    public SecurityConfig(JwtFilterAuthentication jwtFilterAuthentication) {
        this.jwtFilterAuthentication = jwtFilterAuthentication;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        config.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // OPTIONS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/error"
                        ).permitAll()

                        // Public authentication APIs
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/admin-login",
                                "/api/auth/send-otp",
                                "/api/auth/verify-otp",
                                "/api/auth/forgot-password",
                                "/api/auth/verify-reset-otp",
                                "/api/auth/reset-password"
                        ).permitAll()

                        // Authenticated users can fetch a profile by ID.
                        // Ownership must also be checked in the service.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/users/*"
                        ).authenticated()

                        // ADMIN-only authentication management APIs
                        .requestMatchers(
                                "/api/auth/pending-users",
                                "/api/auth/approved-users",
                                "/api/auth/users",
                                "/api/auth/role/**",
                                "/api/auth/approve/**",
                                "/api/auth/update-admin/**",
                                "/api/auth/update-teacher/**",
                                "/api/auth/update-user/**"
                        ).hasRole("ADMIN")

                        // Departments
                        .requestMatchers(HttpMethod.GET, "/api/departments/**")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER", "STUDENT")

                        .requestMatchers("/api/departments/**")
                        .hasAnyRole("ADMIN", "HOD")

                        // Teachers
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/teachers",
                                "/api/teachers/",
                                "/api/teachers/teaching",
                                "/api/teachers/non-teaching"
                        ).hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/teachers",
                                "/api/teachers/**"
                        ).hasAnyRole("ADMIN", "HOD", "TEACHER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/teachers/*/profile"
                        ).hasRole("TEACHER")

                        .requestMatchers("/api/teachers/**")
                        .hasAnyRole("ADMIN", "HOD")

                        // Admissions
                        .requestMatchers(HttpMethod.POST, "/api/admissions")
                        .hasAnyRole("ADMIN", "HOD", "STUDENT")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/admissions",
                                "/api/admissions/**"
                        ).hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(HttpMethod.PUT, "/api/admissions/**")
                        .hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(HttpMethod.PATCH, "/api/admissions/**")
                        .hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(HttpMethod.DELETE, "/api/admissions/**")
                        .hasRole("ADMIN")

                        // Attendance
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/attendance/clock-in",
                                "/api/attendance/clock-out"
                        ).hasAnyRole(
                                "ADMIN", "HOD", "TEACHER", "STUDENT",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        .requestMatchers(HttpMethod.POST, "/api/attendance")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER")

                        .requestMatchers(HttpMethod.GET, "/api/attendance/**")
                        .hasAnyRole(
                                "ADMIN", "HOD", "TEACHER", "STUDENT",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        // Clock In / Clock Out
                        .requestMatchers(
                                "/api/clockinout/clock-in",
                                "/api/clockinout/clock-out"
                        ).hasAnyRole(
                                "ADMIN", "HOD", "TEACHER",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        .requestMatchers("/api/clockinout/history/**")
                        .hasAnyRole(
                                "ADMIN", "HOD", "TEACHER",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        // Students
                        .requestMatchers(HttpMethod.POST, "/api/students")
                        .hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(HttpMethod.GET, "/api/students/**")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER", "STUDENT")




                                .requestMatchers(HttpMethod.POST, "/api/fees/structure")
                                .hasAnyRole("ADMIN", "HOD")

                                .requestMatchers(HttpMethod.PUT, "/api/fees/structure/**")
                                .hasAnyRole("ADMIN", "HOD")

                                .requestMatchers(HttpMethod.GET, "/api/fees/structure/**")
                                .hasAnyRole("ADMIN", "HOD", "TEACHER", "STUDENT")

                                .requestMatchers(HttpMethod.POST, "/api/fees")
                                .hasAnyRole("ADMIN", "HOD")

                                .requestMatchers(HttpMethod.GET, "/api/fees/**")
                                .hasAnyRole("ADMIN", "HOD", "TEACHER", "STUDENT")



                        .requestMatchers(HttpMethod.POST, "/api/exams")
                        .hasAnyRole("ADMIN", "HOD")

                        .requestMatchers(HttpMethod.GET, "/api/exams/**")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER", "STUDENT")

                        .requestMatchers(HttpMethod.DELETE, "/api/exams/**")
                        .hasAnyRole("ADMIN", "HOD")

                        // Leave
                        .requestMatchers(HttpMethod.POST, "/api/leave/apply")
                        .hasAnyRole(
                                "ADMIN", "HOD", "TEACHER", "STUDENT",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        .requestMatchers(HttpMethod.GET, "/api/leave/pending/**")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER")

                        .requestMatchers(HttpMethod.GET, "/api/leave/history/**")
                        .hasAnyRole(
                                "ADMIN", "HOD", "TEACHER", "STUDENT",
                                "NON_TEACHING", "NONTEACHING"
                        )

                        .requestMatchers(HttpMethod.PUT, "/api/leave/**")
                        .hasAnyRole("ADMIN", "HOD", "TEACHER")

                        // All remaining APIs require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilterAuthentication,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
