package com.store.repository;

import com.store.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Product> findByCategoryIdOrderById(Long categoryId);

    List<Product> findBySupplierIdOrderById(Long supplierId);

    boolean existsByCategoryId(Long categoryId);

    boolean existsBySupplierId(Long supplierId);
}
