//package com.fitness.gateway.user;
//
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import org.springframework.web.reactive.function.client.WebClientResponseException;
//import reactor.core.publisher.Mono;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class UserService {
//
//    private final WebClient userServiceWebClient;
//
//    public Mono<Boolean> validateUser(String userId) {
//        log.info("Calling User Validation API for userId: {}", userId);
//        return userServiceWebClient.get()
//                .uri("/api/users/{userId}/validate", userId)
//                .retrieve()
//                .bodyToMono(Boolean.class)
//                .onErrorResume(WebClientResponseException.class, e -> {
//                    if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
//                        return Mono.error(new RuntimeException("User Not Found: " + userId));
//                    } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
//                        return Mono.error(new RuntimeException("Invalid Request: " + userId));
//                    }
//                    return Mono.error(new RuntimeException("Unexpected error during validation: " + e.getMessage()));
//                });
//    }
//
//    public Mono<UserResponse> registerUser(RegisterRequest registerRequest) {
//        log.info("Attempting to register user with Keycloak ID: {}", registerRequest.getKeycloakId());
//
//        return userServiceWebClient.post()
//                .uri("/api/users/register")
//                .bodyValue(registerRequest)
//                .retrieve()
//                .bodyToMono(UserResponse.class)
//                .onErrorResume(WebClientResponseException.class, e -> {
//                    log.error("Registration failed. Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
//
//                    // FIX: If user already exists (409), just ignore it and treat as success.
//                    if (e.getStatusCode() == HttpStatus.CONFLICT) {
//                        log.warn("User already exists in DB. Skipping registration error to allow login.");
//                        return Mono.empty();
//                    }
//
//                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
//                        return Mono.error(new RuntimeException("Invalid Registration Request: " + e.getResponseBodyAsString()));
//                    }
//                    return Mono.error(new RuntimeException("Backend Error: " + e.getStatusCode()));
//                })
//                .onErrorResume(Exception.class, e -> {
//                    log.error("Unexpected error in registerUser", e);
//                    return Mono.error(new RuntimeException("Internal System Error: " + e.getMessage()));
//                });
//    }
//}
package com.fitness.gateway.user;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId) {
        return userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.NOT_FOUND) return Mono.error(new RuntimeException("User Not Found"));
                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST) return Mono.error(new RuntimeException("Invalid Request"));
                    return Mono.error(e);
                });
    }

    public Mono<UserResponse> registerUser(RegisterRequest registerRequest) {
        return userServiceWebClient.post()
                .uri("/api/users/register")
                .bodyValue(registerRequest)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    // Safe handling if user already exists
                    if (e.getStatusCode() == HttpStatus.CONFLICT) {
                        log.warn("User already exists during sync. Continuing...");
                        return Mono.empty();
                    }
                    log.error("Registration failed: {}", e.getResponseBodyAsString());
                    return Mono.error(new RuntimeException("Registration Failed"));
                });
    }
}