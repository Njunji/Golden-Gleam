package com.zingo.integrations.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(CorsConfigurationSource corsConfigurationSource) {
        this.corsConfigurationSource = corsConfigurationSource;
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(this.corsConfigurationSource))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable())
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**","/swagger-ui/**", "/v3/api-docs/**","/swagger-resources/**", "/webjars/**").permitAll()
                        .requestMatchers("/express-payment/**", "/payment/**", "/api/payutilities/**").permitAll()
                        .requestMatchers("/ws/chat/**", "/ws/chat/info/**", "/ws/chat/info").permitAll()
                        .requestMatchers("/api/chat/**").permitAll()
                        .requestMatchers("/api/xp/**").permitAll()
                        .requestMatchers("/api/shop/**").hasAnyRole("SHOPOWNER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "api/categories").permitAll()
                        .requestMatchers(HttpMethod.GET, "api/products-shop/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "api/orders/get-cart-details").permitAll()
                        .requestMatchers(HttpMethod.POST, "api/orders/webhook").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}