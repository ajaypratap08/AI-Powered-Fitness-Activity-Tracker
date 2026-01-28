
package com.fitness.activityservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserValidationService {

    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {

        return userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                // Handle 4xx errors
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(
                                new RuntimeException("User not found: " + userId)
                        );
                    }
                    return Mono.error(
                            new RuntimeException("Invalid request for user: " + userId)
                    );
                })

                // Handle 5xx errors (503, etc.)
                .onStatus(HttpStatusCode::is5xxServerError, response ->
                        Mono.error(
                                new RuntimeException("User service unavailable. Please try again later.")
                        )
                )

                .bodyToMono(Boolean.class)
                .block(); // blocking is acceptable here since you are using Spring MVC
    }
}
