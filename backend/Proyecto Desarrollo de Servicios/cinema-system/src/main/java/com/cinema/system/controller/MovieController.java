package com.cinema.system.controller;

import com.cinema.system.dto.MovieDTO;
import com.cinema.system.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*")
public class MovieController {

    @Autowired
    private MovieService movieService;

    // GET - Obtener todas las peliculas
    @GetMapping
    public ResponseEntity<List<MovieDTO>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // GET - Obtener pelicula por ID
    @GetMapping("/{id}")
    public ResponseEntity<MovieDTO> getMovieById(@PathVariable Integer id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    // GET - Obtener peliculas activas
    @GetMapping("/active")
    public ResponseEntity<List<MovieDTO>> getActiveMovies() {
        return ResponseEntity.ok(movieService.getActiveMovies());
    }

    // POST - Crear pelicula
    @PostMapping
    public ResponseEntity<MovieDTO> createMovie(@RequestBody MovieDTO dto) {
        return ResponseEntity.ok(movieService.createMovie(dto));
    }

    // PUT - Actualizar pelicula
    @PutMapping("/{id}")
    public ResponseEntity<MovieDTO> updateMovie(
            @PathVariable Integer id,
            @RequestBody MovieDTO dto) {
        return ResponseEntity.ok(movieService.updateMovie(id, dto));
    }

    // DELETE - Eliminar pelicula
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable Integer id) {
        movieService.deleteMovie(id);
        return ResponseEntity.ok("Pelicula eliminada correctamente");
    }
}