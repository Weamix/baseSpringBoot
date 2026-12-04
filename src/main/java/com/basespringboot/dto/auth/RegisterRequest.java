package com.basespringboot.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Données requises pour l'inscription d'un employé")
public class RegisterRequest {

    @Schema(example = "theo.duriez", description = "Nom d'utilisateur de l'employé")
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(example = "theo.duriez@company.com", description = "Adresse email professionnelle unique")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(example = "password123", description = "Mot de passe (minimum 6 caractères)")
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Schema(example = "IT", description = "Service ou département de l'employé")
    @NotBlank(message = "Department is required")
    private String department;
}