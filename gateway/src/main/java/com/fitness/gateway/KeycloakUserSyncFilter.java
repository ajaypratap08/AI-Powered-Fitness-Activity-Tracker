//package com.fitness.gateway;
//
//import com.fitness.gateway.user.RegisterRequest;
//import com.fitness.gateway.user.UserService;
//import com.nimbusds.jwt.JWTClaimsSet;
//import com.nimbusds.jwt.SignedJWT;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import org.springframework.web.server.WebFilter;
//import org.springframework.web.server.WebFilterChain;
//import reactor.core.publisher.Mono;
//
//@Component
//@Slf4j
//@RequiredArgsConstructor
//public class KeycloakUserSyncFilter implements WebFilter {
//
//    private final UserService userService;
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
//        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
//        String tokenHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
//
//        // 1. Check if token exists
//        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
//
//            // Clean the token (Remove "Bearer " safely)
//            String token = tokenHeader.substring(7);
//
//            // 2. Extract User Details
//            RegisterRequest registerRequest = getUserDetails(token);
//
//            // DEBUG LOG: Check what we got
//            if (registerRequest == null) {
//                log.error("Failed to extract details from token. RegisterRequest is NULL.");
//            } else {
//                log.info("Extracted from Token -> ID: {}, Email: {}", registerRequest.getKeycloakId(), registerRequest.getEmail());
//            }
//
//            // 3. FIX for First Login: If Header is Null, use ID from Token
//            if (userId == null && registerRequest != null) {
//                userId = registerRequest.getKeycloakId();
//                log.info("Header was null. Using ID from token: {}", userId);
//            }
//
//            // 4. Proceed only if we have a valid User ID
//            if (userId != null) {
//                String finalUserId = userId;
//                return userService.validateUser(finalUserId)
//                        .flatMap(exist -> {
//                            if (!exist) {
//                                log.info("User {} not found. Registering...", finalUserId);
//                                if (registerRequest != null) {
//                                    return userService.registerUser(registerRequest).then();
//                                }
//                            }
//                            return Mono.empty();
//                        })
//                        .then(Mono.defer(() -> {
//                            // Forward request with the X-User-ID header
//                            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
//                                    .header("X-User-ID", finalUserId)
//                                    .build();
//                            return chain.filter(exchange.mutate().request(mutatedRequest).build());
//                        }));
//            }
//        }
//
//        return chain.filter(exchange);
//    }
//
//    private RegisterRequest getUserDetails(String token) {
//        try {
//            // Parse the token
//            SignedJWT signedJWT = SignedJWT.parse(token);
//            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
//
//            // Create the request object
//            RegisterRequest registerRequest = new RegisterRequest();
//
//            // 'sub' is the standard field for User ID in Keycloak
//            registerRequest.setKeycloakId(claims.getStringClaim("sub"));
//            registerRequest.setEmail(claims.getStringClaim("email"));
//            registerRequest.setFirstName(claims.getStringClaim("given_name"));
//            registerRequest.setLastName(claims.getStringClaim("family_name"));
//            registerRequest.setPassword("dummy@123");
//
//            return registerRequest;
//
//        } catch (Exception e) {
//            log.error("Error parsing JWT token: {}", e.getMessage());
//            e.printStackTrace(); // This will print the full error if parsing fails
//            return null;
//        }
//    }
//}
package com.fitness.gateway;

import com.fitness.gateway.user.RegisterRequest;
import com.fitness.gateway.user.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeycloakUserSyncFilter implements WebFilter {

    private final UserService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        String tokenHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
            try {
                // 1. Extract Token & User Details
                String token = tokenHeader.substring(7);
                RegisterRequest registerRequest = getUserDetails(token);

                // 2. Fix for First Login: If Header is Null, use ID from Token
                if (userId == null && registerRequest != null) {
                    userId = registerRequest.getKeycloakId();
                    log.info("First Login: Extracted ID from token: {}", userId);
                }

                // 3. Sync Logic
                if (userId != null) {
                    String finalUserId = userId; // Final variable for lambda
                    return userService.validateUser(finalUserId)
                            .flatMap(exist -> {
                                if (!exist) {
                                    log.info("User {} not found in system. Registering...", finalUserId);
                                    if (registerRequest != null) {
                                        return userService.registerUser(registerRequest).then();
                                    }
                                }
                                return Mono.empty();
                            })
                            .then(Mono.defer(() -> {
                                // 4. Forward Request with X-User-ID Header
                                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                                        .header("X-User-ID", finalUserId)
                                        .build();
                                return chain.filter(exchange.mutate().request(mutatedRequest).build());
                            }));
                }

            } catch (Exception e) {
                log.error("Error in Keycloak Sync Filter", e);
            }
        }
        return chain.filter(exchange);
    }

    private RegisterRequest getUserDetails(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            RegisterRequest request = new RegisterRequest();
            request.setKeycloakId(claims.getStringClaim("sub"));
            request.setEmail(claims.getStringClaim("email"));
            request.setFirstName(claims.getStringClaim("given_name"));
            request.setLastName(claims.getStringClaim("family_name"));
            request.setPassword("dummy@123");

            return request;
        } catch (Exception e) {
            log.error("Failed to parse JWT", e);
            return null;
        }
    }
}