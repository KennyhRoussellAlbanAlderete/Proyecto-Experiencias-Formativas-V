package com.cinema.system.repository;

import com.cinema.system.entity.SnackProduct;
import com.cinema.system.entity.SnackProduct.ProductCategory;
import com.cinema.system.entity.SnackProduct.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SnackProductRepository extends JpaRepository<SnackProduct, Integer> {

    List<SnackProduct> findByStatus(ProductStatus status);

    List<SnackProduct> findByCategory(ProductCategory category);

    List<SnackProduct> findByStatusAndCategory(ProductStatus status, 
                                                ProductCategory category);
}