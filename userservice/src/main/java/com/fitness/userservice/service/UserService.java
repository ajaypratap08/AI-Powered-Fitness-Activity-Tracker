//package com.fitness.userservice.service;
//
//import com.fitness.userservice.dto.RegisterRequest;
//import com.fitness.userservice.dto.UserResponse;
//import com.fitness.userservice.modal.User;
//import com.fitness.userservice.repo.UserRepo;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Service;
//import org.springframework.web.server.ResponseStatusException;
//
//import java.util.UUID;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class UserService {
//
//    @Autowired
//    private UserRepo userRepo;
//
//    public UserResponse register(RegisterRequest request) {
//        if (userRepo.existsByEmail(request.getEmail())) {
//            User existingUser = userRepo.findByEmail(request.getEmail());
//            UserResponse userResponse = new UserResponse();
//            userResponse.setId(UUID.fromString(existingUser.getId()));
//            userResponse.setEmail(existingUser.getEmail());
//            userResponse.setPassword(existingUser.getPassword());
//            userResponse.setKeycloakId(existingUser.getKeycloakId());
//            userResponse.setFirstName(existingUser.getFirstName());
//            userResponse.setLastName(existingUser.getLastName());
//            userResponse.setCreatedAt(existingUser.getCreatedAt());
//            userResponse.setUpdatedAt(existingUser.getUpdatedAt());
//            return userResponse;
//        }
//        User user = new User();
//        user.setEmail(request.getEmail());
//        user.setPassword(request.getPassword());
//        user.setFirstName(request.getFirstName());
//        user.setLastName(request.getLastName());
//        user.setKeycloakId(request.getKeycloakId());
//        User savedUser = userRepo.save(user);
//
//        UserResponse userResponse = new UserResponse();
//        userResponse.setId(UUID.fromString(savedUser.getId()));
//        userResponse.setEmail(savedUser.getEmail());
//        userResponse.setPassword(savedUser.getPassword());
//        userResponse.setKeycloakId(savedUser.getKeycloakId());
//        userResponse.setFirstName(savedUser.getFirstName());
//        userResponse.setLastName(savedUser.getLastName());
//        userResponse.setCreatedAt(savedUser.getCreatedAt());
//        userResponse.setUpdatedAt(savedUser.getUpdatedAt());
//
//        return userResponse;
//    }
//
//    public UserResponse getUserProfile(String userId) {
//        User user = userRepo.findById(userId)
//                .orElseThrow(() ->
//                        new ResponseStatusException(
//                                HttpStatus.NOT_FOUND,
//                                "User Not Found"
//                        )
//                );
//
//        UserResponse userResponse = new UserResponse();
//        userResponse.setId(UUID.fromString(user.getId()));
//        userResponse.setEmail(user.getEmail());
//        userResponse.setPassword(user.getPassword());
//        userResponse.setKeycloakId(user.getKeycloakId());
//        userResponse.setFirstName(user.getFirstName());
//        userResponse.setLastName(user.getLastName());
//        userResponse.setCreatedAt(user.getCreatedAt());
//        userResponse.setUpdatedAt(user.getUpdatedAt());
//
//        return userResponse;
//    }
//
//    public Boolean existByUserId(String userId) {
//        log.info("Calling user validation API for userId: {}",userId);
//        return userRepo.existsByKeycloakId(userId);
////        return userRepo.existsById(userId);
//    }
//}
package com.fitness.userservice.service;

import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.modal.User;
import com.fitness.userservice.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private UserRepo userRepo;

    public UserResponse register(RegisterRequest request) {
        // 1. Check if user already exists by email
        if (userRepo.existsByEmail(request.getEmail())) {
            User existingUser = userRepo.findByEmail(request.getEmail());
            log.info("User {} already exists.", request.getEmail());

            // --- CRITICAL FIX: Update Keycloak ID if missing ---
            if (existingUser.getKeycloakId() == null && request.getKeycloakId() != null) {
                log.info("Linking existing user {} to Keycloak ID: {}", request.getEmail(), request.getKeycloakId());
                existingUser.setKeycloakId(request.getKeycloakId());
                existingUser = userRepo.save(existingUser); // <--- THIS SAVE WAS MISSING
            }
            // ---------------------------------------------------

            return mapToUserResponse(existingUser);
        }

        // 2. Logic for New Users
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setKeycloakId(request.getKeycloakId());

        User savedUser = userRepo.save(user);
        return mapToUserResponse(savedUser);
    }

    public UserResponse getUserProfile(String userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User Not Found"));
        return mapToUserResponse(user);
    }

    public Boolean existByUserId(String userId) {
        log.info("Calling user validation API for userId: {}", userId);
        return userRepo.existsByKeycloakId(userId);
    }

    // Helper method to map User -> UserResponse
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        try {
            response.setId(UUID.fromString(user.getId()));
        } catch (Exception e) {
            // Handle if ID isn't UUID or log error
        }
        response.setEmail(user.getEmail());
        response.setPassword(user.getPassword());
        response.setKeycloakId(user.getKeycloakId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}