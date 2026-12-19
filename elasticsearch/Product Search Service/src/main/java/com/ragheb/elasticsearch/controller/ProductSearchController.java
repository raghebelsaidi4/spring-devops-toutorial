package com.ragheb.elasticsearch.controller;

import com.ragheb.elasticsearch.dto.ProductSearchRequest;
import com.ragheb.elasticsearch.entity.ProductDocument;
import com.ragheb.elasticsearch.service.ProductSearchService;
import com.ragheb.elasticsearch.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductSearchController {

    private final ProductService productService;
    private final ProductSearchService productSearchService;

    @PostMapping
    public ProductDocument create(@RequestBody ProductDocument product) {
        return productService.create(product);
    }

    @GetMapping("/{id}")
    public ProductDocument findById(@PathVariable String id) {
        return productService.getById(id);
    }

    @GetMapping
    public Iterable<ProductDocument> findAll() {
        return productService.getAll();
    }

    @GetMapping("/search")
    public List<ProductDocument> search(@RequestParam String keyword){
        return productService.searchByName(keyword);
    }

    @GetMapping("/brand/{brand}")
    public List<ProductDocument> findByBrand(@PathVariable String brand){
        return productService.findByBrand(brand);
    }

    @GetMapping("/category/{category}")
    public List<ProductDocument> findByCategory(@PathVariable String category){
        return productService.findByCategory(category);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable String id) {
        productService.deleteById(id);
    }

    // Elasticsearch operation
    @PostMapping("/operation/search")
    public SearchHits<ProductDocument> search(@RequestBody ProductSearchRequest productSearchRequest) {
        return productSearchService.search(productSearchRequest);
    }
}
