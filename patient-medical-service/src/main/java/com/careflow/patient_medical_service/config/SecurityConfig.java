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

                    // Patient viewing
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/patients",
                            "/api/patients/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR",
                            "ASSISTANT"
                    )

                    // Patient registration
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/patients"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR",
                            "ASSISTANT"
                    )

                    // Patient updating
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/patients/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR",
                            "ASSISTANT"
                    )

                    // Patient deletion
                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/patients/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR"
                    )

                    // Consultation management
                    .requestMatchers(
                            "/api/consultations",
                            "/api/consultations/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR"
                    )

                    // Medical record management
                    .requestMatchers(
                            "/api/medical-records",
                            "/api/medical-records/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR"
                    )

                    // Prescription management
                    .requestMatchers(
                            "/api/prescriptions",
                            "/api/prescriptions/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR"
                    )

                    // In-house test management
                    .requestMatchers(
                            "/api/in-house-tests",
                            "/api/in-house-tests/**"
                    ).hasAnyRole(
                            "ADMIN",
                            "DOCTOR"
                    )

                    // Deny all other API requests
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