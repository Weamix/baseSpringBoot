package com.basespringboot.service;

import com.basespringboot.dto.GenreDTO;
import com.basespringboot.entity.Genre;
import com.basespringboot.entity.Film;
import com.basespringboot.entity.Serie;
import com.basespringboot.repository.GenreRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenreServiceTest {

    private GenreRepository repository;
    private GenreServiceImpl service;
    private Genre genre;

    @BeforeEach
    void setUp() {
        repository = mock(GenreRepository.class);
        service = new GenreServiceImpl(repository);

        genre = new Genre();
        genre.setId(1L);
        genre.setName("Action");
        genre.setDescription("Films d'action");
    }

    @Test
    void testCreate() {
        GenreDTO dto = new GenreDTO(
                null, "Action", "Films d'action");

        when(repository.save(any(Genre.class)))
                .thenReturn(genre);

        GenreDTO result = service.create(dto);

        assertEquals(1L, result.id());
        assertEquals("Action", result.name());

        verify(repository).save(any(Genre.class));
    }

    @Test
    void testFindAll() {
        when(repository.findAll())
                .thenReturn(List.of(genre));

        List<GenreDTO> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Action", result.get(0).name());
    }

    @Test
    void testFindById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(genre));

        GenreDTO result = service.findById(1L);

        assertEquals("Action", result.name());
    }

    @Test
    void testUpdate() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(genre));

        when(repository.save(any(Genre.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        GenreDTO dto = new GenreDTO(
                1L, "Comédie", "Films humoristiques");

        GenreDTO result = service.update(1L, dto);

        assertEquals("Comédie", result.name());
        assertEquals("Films humoristiques",
                result.description());
    }

    @Test
    void testDelete() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(genre));

        service.delete(1L);

        verify(repository).delete(genre);
    }

    @Test
    void testGenreNotFound() {
        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.findById(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    void testDeleteGenreWithFilm() {
        genre.getFilms().add(new Film());

        when(repository.findById(1L))
                .thenReturn(Optional.of(genre));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.delete(1L));

        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(repository, never()).delete(any());
    }

    @Test
    void testDeleteGenreWithSerie() {
        genre.getSeries().add(new Serie());

        when(repository.findById(1L))
                .thenReturn(Optional.of(genre));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.delete(1L));

        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(repository, never()).delete(any());
    }
}