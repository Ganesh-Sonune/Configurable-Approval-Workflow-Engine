package com.example.workflow.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // ---------- PUBLIC ----------
                        .requestMatchers("/auth/**", "/h2-console/**").permitAll()

                        // ---------- REQUEST CREATION ----------
                        .requestMatchers(HttpMethod.POST, "/requests")
                        .hasRole("REQUESTER")

                        // ---------- GET REQUEST DETAILS ----------
                        .requestMatchers(HttpMethod.GET, "/requests/*")
                        .hasAnyRole("REQUESTER", "APPROVER", "ADMIN")

                        // ---------- APPROVE / REJECT ----------
                        .requestMatchers(HttpMethod.POST, "/requests/*/approve")
                        .hasAnyRole("APPROVER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/requests/*/reject")
                        .hasAnyRole("APPROVER", "ADMIN")

                        // ---------- HISTORY ----------
                        .requestMatchers(HttpMethod.GET, "/requests/history/*")
                        .hasAnyRole("REQUESTER", "ADMIN")

                        // ---------- EVERYTHING ELSE ----------
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
