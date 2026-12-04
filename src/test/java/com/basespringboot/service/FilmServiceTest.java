package com.basespringboot.service;

import com.basespringboot.dto.FilmDTO;
import com.basespringboot.entity.Film;
import com.basespringboot.entity.Genre;
import com.basespringboot.repository.FilmRepository;
import com.basespringboot.repository.GenreRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FilmServiceTest {

    private FilmRepository filmRepository;
    private GenreRepository genreRepository;
    private FilmServiceImpl service;
    private Film film;
    private Genre genre;

    @BeforeEach
    void setUp() {
        filmRepository = mock(FilmRepository.class);
        genreRepository = mock(GenreRepository.class);

        service = new FilmServiceImpl(
                filmRepository, genreRepository);

        genre = new Genre();
        genre.setId(1L);
        genre.setName("Action");

        film = new Film();
        film.setId(1L);
        film.setTitre("Inception");
        film.setAnneeSortie(2010);
        film.setDureeMinutes(148);
        film.setGenre(genre);
    }

    @Test
    void testCreate() {
        FilmDTO dto = new FilmDTO(
                null, "Inception", 2010, 148, 1L);

        when(genreRepository.findById(1L))
                .thenReturn(Optional.of(genre));

        when(filmRepository.save(any(Film.class)))
                .thenAnswer(invocation -> {
                    Film saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        FilmDTO result = service.creerFilm(dto);

        assertEquals(1L, result.id());
        assertEquals("Inception", result.titre());
        assertEquals(2010, result.anneeSortie());
        assertEquals(148, result.dureeMinutes());
        assertEquals(1L, result.genreId());

        verify(filmRepository).save(any(Film.class));
    }

    @Test
    void testFindAll() {
        when(filmRepository.findAll())
                .thenReturn(List.of(film));

        List<FilmDTO> result =
                service.obtenirTousLesFilms();

        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).titre());
    }

    @Test
    void testFindById() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film));

        FilmDTO result = service.obtenirFilmParId(1L);

        assertEquals("Inception", result.titre());
    }

    @Test
    void testUpdate() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film));

        when(genreRepository.findById(1L))
                .thenReturn(Optional.of(genre));

        when(filmRepository.save(any(Film.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        FilmDTO dto = new FilmDTO(
                1L, "Interstellar", 2014, 169, 1L);

        FilmDTO result = service.modifierFilm(1L, dto);

        assertEquals("Interstellar", result.titre());
        assertEquals(2014, result.anneeSortie());
        assertEquals(169, result.dureeMinutes());
    }

    @Test
    void testDelete() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film));

        service.supprimerFilm(1L);

        verify(filmRepository).delete(film);
    }

    @Test
    void testFilmNotFound() {
        when(filmRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.obtenirFilmParId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    void testGenreNotFound() {
        FilmDTO dto = new FilmDTO(
                null, "Inception", 2010, 148, 999L);

        when(genreRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.creerFilm(dto));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(filmRepository, never()).save(any());
    }
}