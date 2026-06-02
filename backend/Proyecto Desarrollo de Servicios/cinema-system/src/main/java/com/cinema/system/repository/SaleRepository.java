package com.cinema.system.repository;

import com.cinema.system.entity.Sale;
import com.cinema.system.entity.Sale.SaleStatus;
import com.cinema.system.entity.Sale.SaleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Integer> {

    List<Sale> findByUserId(Integer userId);
    List<Sale> findByCashierId(Integer cashierId);
    List<Sale> findByStatus(SaleStatus status);
    List<Sale> findBySaleType(SaleType saleType);
    List<Sale> findByCreatedAtBetween(
        LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(s.total) FROM Sale s WHERE s.status = 'COMPLETED'")
    java.math.BigDecimal getTotalRevenue();

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.status = 'COMPLETED'")
    Long getTotalSales();
}