package com.basespringboot.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Identifiants de connexion")
public class LoginRequest {

    @Schema(example = "theo.duriez@company.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(example = "password123")
    @NotBlank(message = "Password is required")
    private String password;
}