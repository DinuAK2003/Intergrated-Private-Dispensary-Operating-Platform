package com.careflow.patient_medical_service.security;

import com.careflow.patient_medical_service.security.AuthServiceClient.AuthUserResponse;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    public JwtAuthenticationFilter(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isBlank()) {
            writeError(
                    response,
                    HttpStatus.UNAUTHORIZED,
                    "Bearer token is missing."
            );
            return;
        }

        try {
            AuthUserResponse authUser =
                    authServiceClient.validateToken(token);

            if (authUser == null
                    || authUser.email() == null
                    || authUser.email().isBlank()
                    || authUser.authorities() == null
                    || authUser.authorities().isEmpty()) {

                writeError(
                        response,
                        HttpStatus.UNAUTHORIZED,
                        "Invalid authentication response."
                );
                return;
            }

            List<SimpleGrantedAuthority> authorities =
                    authUser.authorities()
                            .stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            authUser.email(),
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (HttpClientErrorException exception) {

            SecurityContextHolder.clearContext();

            writeError(
                    response,
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired authentication token."
            );
            return;

        } catch (ResourceAccessException exception) {

            SecurityContextHolder.clearContext();

            writeError(
                    response,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Authentication service is currently unavailable."
            );
            return;

        } catch (Exception exception) {

            SecurityContextHolder.clearContext();

            writeError(
                    response,
                    HttpStatus.UNAUTHORIZED,
                    "Authentication failed."
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeError(
            HttpServletResponse response,
            HttpStatus status,
            String message
    ) throws IOException {

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                """
                {
                    "status": %d,
                    "error": "%s",
                    "message": "%s"
                }
                """.formatted(
                        status.value(),
                        status.getReasonPhrase(),
                        message
                )
        );
    }
}