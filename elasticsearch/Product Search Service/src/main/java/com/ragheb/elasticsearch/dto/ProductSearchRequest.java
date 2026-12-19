package com.ragheb.elasticsearch.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;

@Setter
@Getter
public class ProductSearchRequest {
    private String keyword;
    private String brand;
    private String category;
    private Double minPrice;
    private Double maxPrice;
    private Boolean available;
    private int page = 0;
    private int pageSize = 10;
    private String sortBy = "price";
    private Sort.Direction direction = Sort.Direction.DESC;
}
