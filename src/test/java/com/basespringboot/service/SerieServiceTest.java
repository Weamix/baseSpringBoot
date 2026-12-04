package com.basespringboot.service;

import com.basespringboot.dto.SerieDTO;
import com.basespringboot.entity.Serie;
import com.basespringboot.entity.Genre;
import com.basespringboot.repository.SerieRepository;
import com.basespringboot.repository.GenreRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SerieServiceTest {

    private SerieRepository serieRepository;
    private GenreRepository genreRepository;
    private SerieServiceImpl service;
    private Serie serie;
    private Genre genre;

    @BeforeEach
    void setUp() {
        serieRepository = mock(SerieRepository.class);
        genreRepository = mock(GenreRepository.class);

        service = new SerieServiceImpl(
                serieRepository, genreRepository);

        genre = new Genre();
        genre.setId(1L);
        genre.setName("Drame");

        serie = new Serie();
        serie.setId(1L);
        serie.setTitle("Breaking Bad");
        serie.setSeasons(5);
        serie.setReleaseYear(2008);
        serie.setGenre(genre);
    }

    private SerieDTO createDto(
            String title, int seasons,
            int year, Long genreId) {

        SerieDTO dto = new SerieDTO();
        dto.setTitle(title);
        dto.setSeasons(seasons);
        dto.setReleaseYear(year);
        dto.setGenreId(genreId);

        return dto;
    }

    @Test
    void testCreate() {
        SerieDTO dto = createDto(
                "Breaking Bad", 5, 2008, 1L);

        when(genreRepository.findById(1L))
                .thenReturn(Optional.of(genre));

        when(serieRepository.save(any(Serie.class)))
                .thenAnswer(invocation -> {
                    Serie saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        SerieDTO result = service.create(dto);

        assertEquals(1L, result.getId());
        assertEquals("Breaking Bad", result.getTitle());
        assertEquals(5, result.getSeasons());
        assertEquals(2008, result.getReleaseYear());
        assertEquals(1L, result.getGenreId());
    }

    @Test
    void testGetAll() {
        when(serieRepository.findAll())
                .thenReturn(List.of(serie));

        List<SerieDTO> result = service.getAll();

        assertEquals(1, result.size());
        assertEquals("Breaking Bad",
                result.get(0).getTitle());
    }

    @Test
    void testGetById() {
        when(serieRepository.findById(1L))
                .thenReturn(Optional.of(serie));

        SerieDTO result = service.getById(1L);

        assertEquals("Breaking Bad", result.getTitle());
    }

    @Test
    void testUpdate() {
        when(serieRepository.findById(1L))
                .thenReturn(Optional.of(serie));

        when(genreRepository.findById(1L))
                .thenReturn(Optional.of(genre));

        when(serieRepository.save(any(Serie.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        SerieDTO dto = createDto(
                "Better Call Saul", 6, 2015, 1L);

        SerieDTO result = service.update(1L, dto);

        assertEquals("Better Call Saul",
                result.getTitle());
        assertEquals(6, result.getSeasons());
        assertEquals(2015, result.getReleaseYear());
    }

    @Test
    void testDelete() {
        when(serieRepository.existsById(1L))
                .thenReturn(true);

        service.delete(1L);

        verify(serieRepository).deleteById(1L);
    }

    @Test
    void testSerieNotFound() {
        when(serieRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.getById(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    void testGenreNotFound() {
        SerieDTO dto = createDto(
                "Breaking Bad", 5, 2008, 999L);

        when(genreRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.create(dto));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(serieRepository, never()).save(any());
    }

    @Test
    void testMissingGenre() {
        SerieDTO dto = createDto(
                "Breaking Bad", 5, 2008, null);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.create(dto));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(serieRepository, never()).save(any());
    }

    @Test
    void testDeleteUnknownSerie() {
        when(serieRepository.existsById(999L))
                .thenReturn(false);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.delete(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(serieRepository, never())
                .deleteById(anyLong());
    }
}