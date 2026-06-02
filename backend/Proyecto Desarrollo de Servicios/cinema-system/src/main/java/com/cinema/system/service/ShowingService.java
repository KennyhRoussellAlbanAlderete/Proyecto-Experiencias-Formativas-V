package com.cinema.system.service;

import com.cinema.system.dto.ShowingDTO;
import com.cinema.system.entity.Movie;
import com.cinema.system.entity.Showing;
import com.cinema.system.entity.Showing.ShowingStatus;
import com.cinema.system.repository.MovieRepository;
import com.cinema.system.repository.ShowingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowingService {

    @Autowired
    private ShowingRepository showingRepository;

    @Autowired
    private MovieRepository movieRepository;

    // GET - Obtener todas las funciones
    public List<ShowingDTO> getAllShowings() {
        return showingRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener funcion por ID
    public ShowingDTO getShowingById(Integer id) {
        Showing showing = showingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcion no encontrada"));
        return mapToDTO(showing);
    }

    // POST - Crear funcion
    public ShowingDTO createShowing(ShowingDTO dto) {
        Movie movie = movieRepository.findById(
                Integer.parseInt(dto.getMovieTitle()))
                .orElseThrow(() -> new RuntimeException("Pelicula no encontrada"));

        Showing showing = new Showing();
        showing.setMovie(movie);
        showing.setRoom(dto.getRoom());
        showing.setShowDate(dto.getShowDate());
        showing.setShowTime(dto.getShowTime());
        showing.setCapacity(dto.getCapacity());
        showing.setAvailableSeats(dto.getCapacity());
        showing.setPrice(dto.getPrice());
        showing.setStatus(ShowingStatus.SCHEDULED);

        Showing saved = showingRepository.save(showing);
        return mapToDTO(saved);
    }

    // PUT - Actualizar funcion
    public ShowingDTO updateShowing(Integer id, ShowingDTO dto) {
        Showing showing = showingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcion no encontrada"));

        showing.setRoom(dto.getRoom());
        showing.setShowDate(dto.getShowDate());
        showing.setShowTime(dto.getShowTime());
        showing.setCapacity(dto.getCapacity());
        showing.setPrice(dto.getPrice());
        if (dto.getStatus() != null) {
            showing.setStatus(ShowingStatus.valueOf(dto.getStatus()));
        }

        Showing updated = showingRepository.save(showing);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar funcion
    public void deleteShowing(Integer id) {
        if (!showingRepository.existsById(id)) {
            throw new RuntimeException("Funcion no encontrada");
        }
        showingRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    private ShowingDTO mapToDTO(Showing showing) {
        ShowingDTO dto = new ShowingDTO();
        dto.setId(showing.getId());
        dto.setMovieTitle(showing.getMovie().getTitle());
        dto.setRoom(showing.getRoom());
        dto.setShowDate(showing.getShowDate());
        dto.setShowTime(showing.getShowTime());
        dto.setCapacity(showing.getCapacity());
        dto.setAvailableSeats(showing.getAvailableSeats());
        dto.setPrice(showing.getPrice());
        dto.setStatus(showing.getStatus().name());
        return dto;
    }
}