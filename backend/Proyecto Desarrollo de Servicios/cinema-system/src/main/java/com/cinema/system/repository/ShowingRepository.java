package com.cinema.system.repository;

import com.cinema.system.entity.Showing;
import com.cinema.system.entity.Showing.ShowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShowingRepository extends JpaRepository<Showing, Integer> {

    List<Showing> findByMovieId(Integer movieId);
    
    List<Showing> findByShowDate(LocalDate showDate);
    
    List<Showing> findByStatus(ShowingStatus status);
    
    List<Showing> findByMovieIdAndShowDate(Integer movieId, LocalDate showDate);
}