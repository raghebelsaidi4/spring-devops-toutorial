package com.ragheb.elasticsearch.service;

import com.ragheb.elasticsearch.dto.ProductSearchRequest;
import com.ragheb.elasticsearch.entity.ProductDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ElasticsearchOperations operations;

    public SearchHits<ProductDocument> search(ProductSearchRequest request) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(bool -> {
                    if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                        bool.must(m -> m.match(match -> match
                                .field("name")
                                .query(request.getKeyword())
                        ));
                    }
                    if (request.getBrand() != null) {

                        bool.filter(f -> f.term(t -> t.field("brand")
                                .value(request.getBrand())
                        ));
                    }
                    if (request.getCategory() != null) {

                        bool.filter(f -> f.term(t -> t.field("category")
                                .value(request.getCategory())
                        ));
                    }
                    if (request.getAvailable() != null) {

                        bool.filter(f -> f.term(t -> t.field("available")
                                .value(request.getAvailable())
                        ));
                    }
                    if (request.getMinPrice() != null || request.getMaxPrice() != null) {

                        bool.filter(f -> f.range(r ->
                                r.number(n -> {
                                    n.field("price");
                                    if (request.getMinPrice() != null) {
                                        n.gte(request.getMinPrice());
                                    }
                                    if (request.getMaxPrice() != null) {
                                        n.lte(request.getMaxPrice());
                                    }
                                    return n;
                                })
                        ));
                    }
                    return bool;
                }))
                .withPageable(PageRequest.of(
                        request.getPage(),
                        request.getPageSize(),
                        Sort.by(
                                request.getDirection(),
                                request.getSortBy()
                        )
                ))
                .build();

        return operations.search(query, ProductDocument.class);

    }
}
