package com.careflow.patient_medical_service.config;

import com.careflow.patient_medical_service.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception

                    .authenticationEntryPoint((request, response, authException) -> {
                        response.sendError(
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Authentication is required."
                        );
                    })

                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        response.sendError(
                                HttpServletResponse.SC_FORBIDDEN,
                                "You do not have permission to access this resource."
                        );
                    })
            )

            .authorizeHttpRequests(auth -> auth

                    // Allow preflight requests
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                    // Allow error endpoint
                    .requestMatchers("/error").permitAll()

                    // View patient information
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/patients",
                            "/api/patients/**"
                    ).hasAnyRole(
                            "DOCTOR",
                            "ASSISTANT",
                            "ADMIN"
                    )

                    // Register new patients
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/patients"
                    ).hasAnyRole(
                            "DOCTOR",
                            "ASSISTANT"
                    )

                    // Update patient information
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/patients/**"
                    ).hasAnyRole(
                            "DOCTOR",
                            "ASSISTANT"
                    )

                    // Deny all other API requests by default
                    .requestMatchers("/api/**").denyAll()

                    // Allow non-API resources
                    .anyRequest().permitAll()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
