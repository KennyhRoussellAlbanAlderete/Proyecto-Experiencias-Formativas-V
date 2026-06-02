package com.cinema.system.repository;

import com.cinema.system.entity.SaleTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SaleTicketRepository
        extends JpaRepository<SaleTicket, Integer> {

    List<SaleTicket> findBySaleId(Integer saleId);
}