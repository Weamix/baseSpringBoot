package com.basespringboot.dto;

import jakarta.validation.constraints.NotBlank;

public record GenreDTO(
    Long id,

    @NotBlank(message = "Le nom du genre est obligatoire")
    String name,

    String description
) {}