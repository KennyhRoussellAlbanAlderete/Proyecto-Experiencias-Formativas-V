package com.cinema.system.repository;

import com.cinema.system.entity.SnackOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SnackOrderItemRepository extends JpaRepository<SnackOrderItem, Integer> {

    List<SnackOrderItem> findByOrderId(Integer orderId);
}