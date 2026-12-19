package com.ragheb.elasticsearch.service;

import com.ragheb.elasticsearch.entity.ProductDocument;

import java.util.List;

public interface ProductService {

    ProductDocument create(ProductDocument productDocument);

    ProductDocument getById(String id);

    Iterable<ProductDocument> getAll();

    List<ProductDocument> searchByName(String keyword);

    List<ProductDocument> findByBrand(String brand);

    List<ProductDocument> findByCategory(String category);

    void deleteById(String id);
}
