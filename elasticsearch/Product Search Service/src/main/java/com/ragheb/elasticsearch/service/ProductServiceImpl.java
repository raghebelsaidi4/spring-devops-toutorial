package com.ragheb.elasticsearch.service;

import com.ragheb.elasticsearch.entity.ProductDocument;
import com.ragheb.elasticsearch.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductDocument create(ProductDocument productDocument) {
        return productRepository.save(productDocument);
    }

    @Override
    public ProductDocument getById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Override
    public Iterable<ProductDocument> getAll() {
        return productRepository.findAll();
    }

    @Override
    public List<ProductDocument> searchByName(String keyword) {
        return productRepository.searchByName(keyword);
    }

    @Override
    public List<ProductDocument> findByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    @Override
    public List<ProductDocument> findByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    @Override
    public void deleteById(String id) {
        productRepository.deleteById(id);
    }
}
