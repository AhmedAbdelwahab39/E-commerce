package com.ecommerce.shop_service.controller;

import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.repository.ProductRepository;
import com.ecommerce.shop_service.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    private final ProductRepository productRepository;


    public ProductController(ProductService productService, ProductRepository productRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        if (product.getQuantity() == null) product.setQuantity(product.getStock());
        if (product.getStock() == null) product.setStock(product.getQuantity());
        return productRepository.save(product);
    }

    @PutMapping("/{id}")
    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setQuantity(updatedProduct.getQuantity());

            if (updatedProduct.getStock() != null) {
                product.setStock(updatedProduct.getStock());
            } else if (product.getStock() == null) {
                product.setStock(product.getQuantity());
            }

            return productRepository.save(product);
        }).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }
}
