package com.fitness.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Enter valid Email")
    private String email;
    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password is minimum 6 char")
    private String password;
    private String keycloakId;
    private String firstName;
    private String lastName;
}
