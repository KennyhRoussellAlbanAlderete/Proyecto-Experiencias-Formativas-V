package com.cinema.system.service;

import com.cinema.system.dto.SnackProductDTO;
import com.cinema.system.entity.SnackProduct;
import com.cinema.system.entity.SnackProduct.ProductCategory;
import com.cinema.system.entity.SnackProduct.ProductStatus;
import com.cinema.system.repository.SnackProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SnackProductService {

    @Autowired
    private SnackProductRepository snackProductRepository;

    // GET - Obtener todos los productos
    public List<SnackProductDTO> getAllProducts() {
        return snackProductRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener producto por ID
    public SnackProductDTO getProductById(Integer id) {
        SnackProduct product = snackProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return mapToDTO(product);
    }

    // GET - Obtener productos activos
    public List<SnackProductDTO> getActiveProducts() {
        return snackProductRepository.findByStatus(ProductStatus.ACTIVE)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener productos por categoria
    public List<SnackProductDTO> getProductsByCategory(String category) {
        return snackProductRepository
                .findByCategory(ProductCategory.valueOf(category))
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // POST - Crear producto
    public SnackProductDTO createProduct(SnackProductDTO dto) {
        SnackProduct product = new SnackProduct();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(ProductCategory.valueOf(dto.getCategory()));
        product.setStatus(ProductStatus.ACTIVE);
        SnackProduct saved = snackProductRepository.save(product);
        return mapToDTO(saved);
    }

    // PUT - Actualizar producto
    public SnackProductDTO updateProduct(Integer id, SnackProductDTO dto) {
        SnackProduct product = snackProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(ProductCategory.valueOf(dto.getCategory()));
        if (dto.getStatus() != null) {
            product.setStatus(ProductStatus.valueOf(dto.getStatus()));
        }
        SnackProduct updated = snackProductRepository.save(product);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar producto
    public void deleteProduct(Integer id) {
        if (!snackProductRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado");
        }
        snackProductRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    public SnackProduct getProductEntity(Integer id) {
        return snackProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    private SnackProductDTO mapToDTO(SnackProduct product) {
        SnackProductDTO dto = new SnackProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setCategory(product.getCategory().name());
        dto.setStatus(product.getStatus().name());
        return dto;
    }
}