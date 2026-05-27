package org.example.bai02_ss11.test_service;

import org.example.bai02_ss11.model.Product;
import org.example.bai02_ss11.repository.ProductRepository;
import org.example.bai02_ss11.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldIncreaseStockSuccessfully() {
        Product product = Product.builder().id(1L).stockQuantity(100).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class))).thenReturn(product);

        int result = productService.updateStock(1L, 50);

        assertThat(result).isEqualTo(150);
        assertThat(product.getStockQuantity()).isEqualTo(150);

        verify(productRepository).save(product);
    }

    @Test
    void shouldDecreaseStockSuccessfully() {
        Product product = Product.builder().id(1L).stockQuantity(100).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class))).thenReturn(product);

        int result = productService.updateStock(1L, -30);

        assertThat(result).isEqualTo(70);
        assertThat(product.getStockQuantity()).isEqualTo(70);

        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowExceptionWhenResultingStockWouldBeNegative() {
        Product product = Product.builder().id(1L).stockQuantity(10).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock(1L, -20))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock(99L, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: 99");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldCallSaveAfterSuccessfulUpdate() {
        Product product = Product.builder().id(1L).stockQuantity(50).build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.updateStock(1L, 25);

        verify(productRepository, times(1)).save(product);
    }
}