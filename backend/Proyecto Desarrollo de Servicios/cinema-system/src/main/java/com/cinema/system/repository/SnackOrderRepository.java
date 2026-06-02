package com.cinema.system.repository;

import com.cinema.system.entity.SnackOrder;
import com.cinema.system.entity.SnackOrder.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SnackOrderRepository extends JpaRepository<SnackOrder, Integer> {

    List<SnackOrder> findByUserId(Integer userId);

    List<SnackOrder> findByStatus(OrderStatus status);
}