package com.basespringboot.service;

import com.basespringboot.dto.SerieDTO;
import com.basespringboot.entity.Genre;
import com.basespringboot.entity.Serie;
import com.basespringboot.repository.GenreRepository;
import com.basespringboot.repository.SerieRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SerieServiceImpl implements SerieService {

    private final SerieRepository serieRepository;
    private final GenreRepository genreRepository;

    public SerieServiceImpl(
            SerieRepository serieRepository,
            GenreRepository genreRepository) {
        this.serieRepository = serieRepository;
        this.genreRepository = genreRepository;
    }

    // READ - Récupérer toutes les séries
    @Override
    public List<SerieDTO> getAll() {
        return serieRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // READ - Récupérer une série par ID
    @Override
    public SerieDTO getById(Long id) {
        return toDTO(findSerieOrThrow(id));
    }

    // CREATE - Ajouter une série
    @Override
    public SerieDTO create(SerieDTO dto) {
        Serie serie = new Serie();
        applyDto(serie, dto);
        return toDTO(serieRepository.save(serie));
    }

    // UPDATE - Modifier une série
    @Override
    public SerieDTO update(Long id, SerieDTO dto) {
        Serie serie = findSerieOrThrow(id);
        applyDto(serie, dto);
        return toDTO(serieRepository.save(serie));
    }

    // DELETE - Supprimer une série
    @Override
    public void delete(Long id) {
        if (!serieRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Série introuvable : " + id);
        }

        serieRepository.deleteById(id);
    }

    // Vérifier si la série existe
    private Serie findSerieOrThrow(Long id) {
        return serieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Série introuvable : " + id));
    }

    // Copier les données du DTO vers l'entité
    private void applyDto(Serie serie, SerieDTO dto) {

        serie.setTitle(dto.getTitle());
        serie.setSeasons(dto.getSeasons());
        serie.setReleaseYear(dto.getReleaseYear());

        if (dto.getGenreId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Un genre est obligatoire");
        }

        Genre genre = genreRepository.findById(dto.getGenreId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Genre introuvable : " + dto.getGenreId()));

        serie.setGenre(genre);
    }

    // Convertir une entité en DTO
    private SerieDTO toDTO(Serie serie) {

        SerieDTO dto = new SerieDTO();

        dto.setId(serie.getId());
        dto.setTitle(serie.getTitle());
        dto.setSeasons(serie.getSeasons());
        dto.setReleaseYear(serie.getReleaseYear());

        if (serie.getGenre() != null) {
            dto.setGenreId(serie.getGenre().getId());
            dto.setGenreName(serie.getGenre().getName());
        }

        return dto;
    }
}