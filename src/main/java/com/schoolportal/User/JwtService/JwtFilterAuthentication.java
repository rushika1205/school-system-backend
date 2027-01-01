
package com.schoolportal.User.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilterAuthentication extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilterAuthentication(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs")
                || path.equals("/swagger-ui.html")
                || path.equals("/api/auth/login")
                || path.equals("/api/auth/admin-login")
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/send-otp")
                || path.equals("/api/auth/verify-otp")
                || path.equals("/api/auth/forgot-password")
                || path.equals("/api/auth/verify-reset-otp")
                || path.equals("/api/auth/reset-password")
                || path.equals("/error");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();
        String authHeader = request.getHeader("Authorization");

        System.out.println(
                "JWT FILTER HIT -> " + request.getMethod()
                        + " " + path
                        + " | Auth Header Present: " + (authHeader != null)
                        + " | StartsWith Bearer: "
                        + (authHeader != null && authHeader.startsWith("Bearer "))
        );

        // No token: continue. SecurityConfig will reject protected APIs.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "JWT token is empty"
            );
            return;
        }

        try {

            // Extract JWT claims
            String email = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);

            if (email == null || email.isBlank()
                    || role == null || role.isBlank()) {

                SecurityContextHolder.clearContext();

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid JWT claims"
                );
                return;
            }

            // Validate JWT
            if (!jwtService.isTokenValid(token, email)) {

                SecurityContextHolder.clearContext();

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid or expired token"
                );
                return;
            }

            // Normalize role
            String normalizedRole = role.trim().toUpperCase();

            if (normalizedRole.startsWith("ROLE_")) {
                normalizedRole = normalizedRole.substring(5);
            }

            if (normalizedRole.equals("NONTEACHING")) {
                normalizedRole = "NON_TEACHING";
            }

            // Spring Security authority
            String authority = "ROLE_" + normalizedRole;

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(authority)
                            )
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            // Set authenticated user in SecurityContext
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            System.out.println("========== JWT AUTHENTICATION ==========");
            System.out.println("Email: " + email);
            System.out.println("JWT Role: " + role);
            System.out.println("Granted Authority: "
                    + authentication.getAuthorities());
            System.out.println("========================================");

        } catch (Exception e) {

            SecurityContextHolder.clearContext();

            System.out.println(
                    "JWT Authentication Error: " + e.getMessage()
            );

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
