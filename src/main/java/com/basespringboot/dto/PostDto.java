package com.basespringboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Données de création ou modification d'une publication")
public class PostDto {

    @Schema(example = "Bonjour l'équipe ! Bienvenue sur le réseau interne.")
    private String content;

    @Schema(example = "1", description = "Identifiant de l'auteur")
    private Long userId;
}