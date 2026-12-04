package com.basespringboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

public class SerieDTO {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @Min(value = 1, message = "Il faut au minimum une saison")
    private int seasons;

    @Min(value = 1888, message = "L'année de sortie est invalide")
    private int releaseYear;

    @NotNull(message = "Le genre est obligatoire")
    private Long genreId;

    private String genreName;

    public SerieDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getSeasons() { return seasons; }
    public void setSeasons(int seasons) { this.seasons = seasons; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Long getGenreId() { return genreId; }
    public void setGenreId(Long genreId) { this.genreId = genreId; }

    public String getGenreName() { return genreName; }
    public void setGenreName(String genreName) {
        this.genreName = genreName;
    }
}