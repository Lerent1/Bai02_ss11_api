package org.example.bai02_ss11.repository;

import org.example.bai02_ss11.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}