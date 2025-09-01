package com.ecommerce.shop_service.service;

import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    public Product addProduct(Product product) {
        if(product.getQuantity() == null) {
            product.setQuantity(product.getStock());
        }
        if(product.getStock() == null) {
            product.setStock(product.getQuantity());
        }
        return productRepository.save(product);
    }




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


    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }


    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }


    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }


    public boolean reduceStock(Long productId, int quantity) {
        Product product = getProduct(productId);
        if (product.getStock() < quantity) return false;
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
        return true;
    }
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
    }
}
