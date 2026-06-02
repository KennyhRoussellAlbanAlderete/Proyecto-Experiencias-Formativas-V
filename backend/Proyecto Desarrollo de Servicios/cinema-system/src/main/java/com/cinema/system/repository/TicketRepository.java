package com.cinema.system.repository;

import com.cinema.system.entity.Ticket;
import com.cinema.system.entity.Ticket.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    List<Ticket> findByUserId(Integer userId);
    
    List<Ticket> findByShowingId(Integer showingId);
    
    List<Ticket> findByStatus(TicketStatus status);
    
    Boolean existsByShowingIdAndSeat(Integer showingId, String seat);
}