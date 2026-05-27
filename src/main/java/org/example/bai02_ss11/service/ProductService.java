package org.example.bai02_ss11.service;

import lombok.RequiredArgsConstructor;
import org.example.bai02_ss11.model.Product;
import org.example.bai02_ss11.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public int updateStock(Long productId, int quantityChange) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found with ID: " + productId));

        int newStock = product.getStockQuantity() + quantityChange;

        if (newStock < 0) {
            throw new IllegalArgumentException(
                    "Resulting stock would be negative");
        }

        product.setStockQuantity(newStock);

        productRepository.save(product);

        return newStock;
    }
}