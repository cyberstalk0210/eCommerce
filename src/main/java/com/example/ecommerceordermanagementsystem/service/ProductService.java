package com.example.ecommerceordermanagementsystem.service;

import com.example.ecommerceordermanagementsystem.dto.ApiResponse;
import com.example.ecommerceordermanagementsystem.exceptions.InsufficientStockException;
import com.example.ecommerceordermanagementsystem.exceptions.ProductNotFoundException;
import com.example.ecommerceordermanagementsystem.entities.Product;
import com.example.ecommerceordermanagementsystem.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ApiResponse<?> create(Product product) {
        validateProduct(product);
        product.setCreatedAt(LocalDateTime.now());
        product.setActive(true);
        productRepository.save(product);
        return new ApiResponse<>(true,"Product created successfully",200);
    }

    public ApiResponse<?> getAll() {
        return new ApiResponse<>(productRepository.findAll());
    }

    public ApiResponse<?> getById(Long id) {
        return new ApiResponse<>(productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id)));
    }

    public ApiResponse<?> update(Long id, Product updatedProduct) {
        Product product = productRepository.getReferenceById(id);
        validateProduct(updatedProduct);
        product.setProductName(updatedProduct.getProductName());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());
        product.setCategory(updatedProduct.getCategory());
        product.setActive(updatedProduct.getActive());

        productRepository.save(product);
        return new ApiResponse<>(true,"Product updated successfully",200);
    }


    public ApiResponse<?> delete(Long id) {
        Product product = productRepository.getReferenceById(id);
        productRepository.delete(product);
        return new ApiResponse<>(true,"Product deleted successfully",200);
    }

    private void validateProduct(Product product) {
        if (productRepository.findByProductName(product.getProductName()) != null) {
            throw new ProductNotFoundException("Product with name " + product.getProductName() + " not found");
        }
        if (product.getProductName() == null || product.getProductName().isBlank())
            throw new ProductNotFoundException("Product name is required");
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0)
            throw new InsufficientStockException("Price must be greater than zero");

        if (product.getStock() == null || product.getStock() < 0)
            throw new InsufficientStockException("Stock cannot be negative");

        if (product.getCategory() == null || product.getCategory().isBlank())
            throw new ProductNotFoundException("Category is required");
    }
}
