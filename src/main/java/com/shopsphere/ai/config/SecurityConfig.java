package com.shopsphere.ai.config;

import org.springframework.context.annotation.Bean; 
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.shopsphere.ai.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;
import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
        
        .cors(cors -> {})
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public authentication APIs
                .requestMatchers("/api/auth/logout")
                .authenticated()

                .requestMatchers("/api/auth/**")
                .permitAll()

                // Admin-only APIs
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // Customer-only APIs
                .requestMatchers("/api/customer/**")
                .hasRole("CUSTOMER")

                .requestMatchers("/api/recommendations/**")
                .hasRole("CUSTOMER")

                .requestMatchers("/api/cart/**")
                .hasRole("CUSTOMER")

                .requestMatchers("/api/orders/**")
                .hasRole("CUSTOMER")

                .requestMatchers("/api/addresses/**")
                .hasRole("CUSTOMER")

                .requestMatchers("/api/checkout/**")
                .hasRole("CUSTOMER")
                
                .requestMatchers("/api/payments/**")
                .hasRole("CUSTOMER")
                
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/reviews/products/**"
                )
                .permitAll()

                .requestMatchers(
                	    HttpMethod.GET,
                	    "/api/products",
                	    "/api/products/**"
                	).permitAll()
                
                .requestMatchers("/api/reviews/**")
                .hasRole("CUSTOMER")
                
                .requestMatchers("/api/wishlist/**")
                .hasRole("CUSTOMER")
                
                // Public catalog
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/catalog/**"
                )
                .permitAll()

                // Everything else
                .anyRequest()
                .authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
    
    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(
                    "http://localhost:5173"
                )
        );

        configuration.setAllowedMethods(
                List.of(
                    "GET",
                    "POST",
                    "PUT",
                    "PATCH",
                    "DELETE",
                    "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                    "Authorization",
                    "Content-Type"
                )
        );

        configuration.setExposedHeaders(
                List.of(
                    "Authorization"
                )
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}