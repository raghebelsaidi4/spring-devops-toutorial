package com.ragheb.elasticsearch.repository;

import com.ragheb.elasticsearch.entity.ProductDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends ElasticsearchRepository<ProductDocument, String> {

    List<ProductDocument> findByBrand(String brand);

    List<ProductDocument> findByCategory(String category);

    List<ProductDocument> findByAvailable();

    List<ProductDocument> findByPriceBetween(Double minPrice, Double maxPrice);

    @Query("""
            {
              "match": {
                "name": {
                  "query": "?0"
                }
              }
            }
            """)
    List<ProductDocument> searchByName(String keyword);
}
