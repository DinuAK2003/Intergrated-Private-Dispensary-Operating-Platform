package com.careflow.patient_medical_service.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.auth-service.base-url}") String authServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(authServiceUrl)
                .build();
    }

    public AuthUserResponse validateToken(String token) {

        return restClient.get()
                .uri("/api/auth/me")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .retrieve()
                .body(AuthUserResponse.class);
    }

    public record AuthUserResponse(
            String email,
            List<String> authorities,
            String message
    ) {
    }
}
