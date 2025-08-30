package com.example.service;

import com.example.entity.Product;
import com.example.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Lấy danh sách sản phẩm
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Thêm sản phẩm
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Sửa sản phẩm
    public Product updateProduct(Long id, Product product) {
        Product old = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found!"));
        old.setName(product.getName());
        old.setPrice(product.getPrice());
        old.setDescription(product.getDescription());
        old.setStock(product.getStock());
        return productRepository.save(old);
    }

    // Xóa sản phẩm
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
