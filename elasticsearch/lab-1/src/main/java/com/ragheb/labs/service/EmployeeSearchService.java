package com.ragheb.labs.service;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.ragheb.labs.document.Employee;
import com.ragheb.labs.dto.EmployeeSearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders.match;

@Service
@RequiredArgsConstructor
public class EmployeeSearchService {

    private final ElasticsearchOperations operations;

    public SearchHits<Employee> searchByFirstName(String firstName) {

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        match(m -> m
                                .field("firstName")
                                .query(firstName)
                        )
                )
                .build();

        return operations.search(query, Employee.class);
    }


    public SearchHits<Employee> advancedSearch(
            EmployeeSearchRequest request,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        List<Query> filters = new ArrayList<>();

        if (request.getFirstName() != null) {
            filters.add(Query.of(q -> q
                    .match(m -> m
                            .field("firstName")
                            .query(request.getFirstName())
                    )
            ));
        }

        if (request.getDepartment() != null) {
            filters.add(Query.of(q -> q
                    .term(t -> t
                            .field("department")
                            .value(request.getDepartment())
                    )
            ));
        }

        if (request.getActive() != null) {
            filters.add(Query.of(q -> q
                    .term(t -> t
                            .field("active")
                            .value(request.getActive())
                    )
            ));
        }

        if (request.getMinSalary() != null || request.getMaxSalary() != null) {
            filters.add(Query.of(q -> q
                    .range(r -> r.number(n -> {
                        n.field("salary");

                        if (request.getMinSalary() != null) {
                            n.gte(request.getMinSalary());
                        }

                        if (request.getMaxSalary() != null) {
                            n.lte(request.getMaxSalary());
                        }

                        return n;
                    }))
            ));
        }

        if (request.getMinAge() != null || request.getMaxAge() != null) {
            filters.add(Query.of(q -> q
                    .range(r -> r.number(n -> {
                        n.field("age");

                        if (request.getMinAge() != null) {
                            n.gte(request.getMinAge().doubleValue());
                        }

                        if (request.getMaxAge() != null) {
                            n.lte(request.getMaxAge().doubleValue());
                        }

                        return n;
                    }))
            ));
        }

        if (request.getSkill() != null) {
            filters.add(Query.of(q -> q
                    .term(t -> t
                            .field("skills")
                            .value(request.getSkill())
                    )
            ));
        }

        Query boolQuery = Query.of(q -> q
                .bool(b -> b.filter(filters))
        );

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Sort sort = Sort.by(sortDirection, sortBy);

        NativeQuery query = NativeQuery.builder()
                .withQuery(boolQuery)
                .withPageable(PageRequest.of(page, size, sort))
                .build();

        return operations.search(query, Employee.class);
    }
}

