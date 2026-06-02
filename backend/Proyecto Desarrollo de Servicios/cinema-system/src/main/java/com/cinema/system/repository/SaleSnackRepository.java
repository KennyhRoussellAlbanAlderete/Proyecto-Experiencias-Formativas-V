package com.cinema.system.repository;

import com.cinema.system.entity.SaleSnack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SaleSnackRepository
        extends JpaRepository<SaleSnack, Integer> {

    List<SaleSnack> findBySaleId(Integer saleId);
}