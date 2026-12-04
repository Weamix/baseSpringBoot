package com.basespringboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Données de création ou modification d'un profil utilisateur")
public class UserDto {

    @Schema(example = "alexis.blouin")
    private String username;

    @Schema(example = "alexis.blouin@company.com")
    private String email;

    @Schema(example = "IT")
    private String department;
}