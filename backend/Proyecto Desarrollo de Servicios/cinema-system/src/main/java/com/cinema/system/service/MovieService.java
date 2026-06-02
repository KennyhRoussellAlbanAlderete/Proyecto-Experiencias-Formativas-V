package com.cinema.system.service;

import com.cinema.system.dto.MovieDTO;
import com.cinema.system.entity.Movie;
import com.cinema.system.entity.Movie.MovieStatus;
import com.cinema.system.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // GET - Obtener todas las peliculas
    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener pelicula por ID
    public MovieDTO getMovieById(Integer id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pelicula no encontrada"));
        return mapToDTO(movie);
    }

    // GET - Obtener peliculas activas
    public List<MovieDTO> getActiveMovies() {
        return movieRepository.findByStatus(MovieStatus.ACTIVE)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // POST - Crear pelicula
    public MovieDTO createMovie(MovieDTO dto) {
        Movie movie = new Movie();
        movie.setTitle(dto.getTitle());
        movie.setGenre(dto.getGenre());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        movie.setStatus(MovieStatus.ACTIVE);
        movie.setImageUrl(dto.getImageUrl());
        Movie saved = movieRepository.save(movie);
        return mapToDTO(saved);
    }

    // PUT - Actualizar pelicula
    public MovieDTO updateMovie(Integer id, MovieDTO dto) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pelicula no encontrada"));
        movie.setTitle(dto.getTitle());
        movie.setGenre(dto.getGenre());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        movie.setImageUrl(dto.getImageUrl());
        if (dto.getStatus() != null) {
            movie.setStatus(MovieStatus.valueOf(dto.getStatus()));
        }
        Movie updated = movieRepository.save(movie);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar pelicula
    public void deleteMovie(Integer id) {
        if (!movieRepository.existsById(id)) {
            throw new RuntimeException("Pelicula no encontrada");
        }
        movieRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    private MovieDTO mapToDTO(Movie movie) {
        MovieDTO dto = new MovieDTO();
        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setGenre(movie.getGenre());
        dto.setDuration(movie.getDuration());
        dto.setDescription(movie.getDescription());
        dto.setStatus(movie.getStatus().name());
        dto.setImageUrl(movie.getImageUrl());
        return dto;
    }
}