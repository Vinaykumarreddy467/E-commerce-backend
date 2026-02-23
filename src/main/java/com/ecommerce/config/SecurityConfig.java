package com.ecommerce.config;

import com.ecommerce.security.JwtFilter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ─── Route Access Rules ────────────────────────────────────────────────────────
 *
 *  PUBLIC  (no token needed):
 *    POST  /api/auth/register
 *    POST  /api/auth/login
 *    GET   /api/products        (browse products)
 *    GET   /api/products/{id}
 *    GET   /api/categories      (browse categories)
 *
 *  USER + ADMIN (valid JWT required):
 *    GET/POST/PUT/DELETE  /api/cart/**
 *    GET/POST             /api/orders/**
 *    GET                  /api/payments/**
 *
 *  ADMIN only (valid JWT with role ADMIN required):
 *    POST   /api/products
 *    PUT    /api/products/{id}
 *    DELETE /api/products/{id}
 *    POST   /api/categories
 *    PUT    /api/categories/{id}
 *    DELETE /api/categories/{id}
 *    PUT    /api/orders/{id}/status
 *
 * ──────────────────────────────────────────────────────────────────────────────
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — REST APIs use tokens, not sessions
            .csrf(csrf -> csrf.disable())

            // Stateless — no HTTP sessions; every request carries the JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // ── Public endpoints (no token needed) ──
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categories").permitAll()

                // ── Admin-only: product management ──
                .requestMatchers(HttpMethod.POST,   "/api/products").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")

                // ── Admin-only: category management ──
                .requestMatchers(HttpMethod.POST,   "/api/categories").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")

                // ── Admin-only: manually update any order status ──
                .requestMatchers(HttpMethod.PUT, "/api/orders/**/status").hasRole("ADMIN")

                // ── Authenticated users: cart, orders, payments ──
                .requestMatchers("/api/cart/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/orders/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/payments/**").hasAnyRole("USER", "ADMIN")

                // ── User profile management ──
                .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN")

                // ── All other requests require authentication ──
                .anyRequest().authenticated()
            )

            // Register JWT filter to run before Spring's username/password filter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
