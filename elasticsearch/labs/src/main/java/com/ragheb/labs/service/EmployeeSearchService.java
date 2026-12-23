package com.ragheb.labs.service;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.ragheb.labs.document.Employee;
import com.ragheb.labs.dto.EmployeeSearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.AggregationsContainer;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.stereotype.Service;
import co.elastic.clients.elasticsearch._types.aggregations.DateHistogramBucket;
import co.elastic.clients.elasticsearch._types.aggregations.DateHistogramAggregate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders.*;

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

    // multi field search
    public SearchHits<Employee> multiFieldSearch(String keyword) {

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        multiMatch(m -> m
                                .fields(
                                        "firstName",
                                        "lastName",
                                        "skills"
                                )
                                .query(keyword)
                        )
                )
                .build();

        return operations.search(query, Employee.class);
    }

    // fuzzy query
    public SearchHits<Employee> fuzzySearch(String keyword) {

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        match(m -> m
                                .field("skills")
                                .query(keyword)
                                .fuzziness("AUTO")
                        )
                )
                .build();

        return operations.search(query, Employee.class);
    }

    // Highlighting
    public SearchHits<Employee> searchWithHighlight(String keyword) {

        Highlight highlight = new Highlight(
                List.of(
                        new HighlightField("firstName"),
                        new HighlightField("lastName"),
                        new HighlightField("skills")
                )
        );

        //connect highlight to entity
        HighlightQuery highlightQuery =
                new HighlightQuery(highlight, Employee.class);

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        multiMatch(m -> m
                                .fields("firstName", "lastName", "skills")
                                .query(keyword)
                        )
                )
                .withHighlightQuery(highlightQuery)
                .build();

        return operations.search(query, Employee.class);
    }

    // Boosting
    public SearchHits<Employee> searchWithBoosting(String keyword) {

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        multiMatch(m -> m
                                .fields(
                                        "skills^3",
                                        "firstName^2",
                                        "lastName"
                                )
                                .query(keyword)
                        )
                )
                .build();

        return operations.search(query, Employee.class);
    }

    // combine search
    public SearchHits<Employee> combinedAdvancedSearch(
            String keyword,
            Integer minAge,
            Integer maxAge,
            Double minSalary,
            Boolean active
    ) {

        List<Query> filters = new ArrayList<>();

        if (minAge != null || maxAge != null) {
            filters.add(
                    Query.of(q -> q.range(r -> r.number(n -> {
                        n.field("age");

                        if (minAge != null) {
                            n.gte(minAge.doubleValue());
                        }

                        if (maxAge != null) {
                            n.lte(maxAge.doubleValue());
                        }

                        return n;
                    })))
            );
        }

        if (minSalary != null) {
            filters.add(
                    Query.of(q -> q.range(r -> r.number(n -> n
                            .field("salary")
                            .gte(minSalary)
                    )))
            );
        }

        if (active != null) {
            filters.add(
                    Query.of(q -> q.term(t -> t
                            .field("active")
                            .value(active)
                    ))
            );
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(
                        bool(b -> {
                            b.must(m -> m.multiMatch(mm -> mm
                                    .fields(
                                            "firstName^2",
                                            "lastName",
                                            "skills^3"
                                    )
                                    .query(keyword)
                                    .fuzziness("AUTO")
                            ));

                            if (!filters.isEmpty()) {
                                b.filter(filters);
                            }

                            return b;
                        })
                )
                .withHighlightQuery(
                        new HighlightQuery(
                                new Highlight(
                                        List.of(
                                                new HighlightField("firstName"),
                                                new HighlightField("lastName"),
                                                new HighlightField("skills")
                                        )
                                ),
                                Employee.class
                        )
                )
                .build();

        return operations.search(query, Employee.class);
    }

    public SearchHits<Employee> getEmployeesPerDepartment() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "employees_per_department",
                        Aggregation.of(a -> a
                                .terms(t -> t
                                        .field("department")
                                        .size(10)
                                )
                        )
                )
                .withMaxResults(0)
                .build();

        return operations.search(query, Employee.class);
    }

    // extract bucket
    public Map<String, Long> getDepartmentStatistics() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "employees_per_department",
                        Aggregation.of(a -> a
                                .terms(t -> t
                                        .field("department")
                                        .size(10)
                                )
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) searchHits.getAggregations();

        StringTermsAggregate departmentAggregation =
                aggregations.aggregations()
                        .get(Integer.parseInt("employees_per_department"))
                        .aggregation()
                        .getAggregate()
                        .sterms();

        Map<String, Long> result = new LinkedHashMap<>();

        for (StringTermsBucket bucket : departmentAggregation.buckets().array()) {
            result.put(
                    bucket.key().stringValue(),
                    bucket.docCount()
            );
        }

        return result;
    }

    // calculate avg of salary
    public Double getAverageSalary() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "average_salary",
                        Aggregation.of(a -> a
                                .avg(avg -> avg.field("salary"))
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) searchHits.getAggregations();

        return aggregations.aggregations()
                .get(Integer.parseInt("average_salary"))
                .aggregation()
                .getAggregate()
                .avg()
                .value();
    }

    // calculate min/max of salary
    public Map<String, Double> getSalaryStatistics() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "minimum_salary",
                        Aggregation.of(a -> a
                                .min(m -> m.field("salary"))
                        )
                )
                .withAggregation(
                        "maximum_salary",
                        Aggregation.of(a -> a
                                .max(m -> m.field("salary"))
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) searchHits.getAggregations();

        Double minimumSalary = aggregations.aggregations()
                .get(Integer.parseInt("minimum_salary"))
                .aggregation()
                .getAggregate()
                .min()
                .value();

        Double maximumSalary = aggregations.aggregations()
                .get(Integer.parseInt("maximum_salary"))
                .aggregation()
                .getAggregate()
                .max()
                .value();

        Map<String, Double> result = new LinkedHashMap<>();

        result.put("minimumSalary", minimumSalary);
        result.put("maximumSalary", maximumSalary);

        return result;
    }

    // Use Date Histogram Agg
    public Map<String, Long> getEmployeesPerMonth() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "employees_per_month",
                        Aggregation.of(a -> a
                                .dateHistogram(d -> d
                                        .field("hireDate")
                                        .calendarInterval(
                                                co.elastic.clients.elasticsearch._types.aggregations.CalendarInterval.Month
                                        )
                                )
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) searchHits.getAggregations();

        DateHistogramAggregate histogram = aggregations.aggregations()
                .get(Integer.parseInt("employees_per_month"))
                .aggregation()
                .getAggregate()
                .dateHistogram();

        Map<String, Long> result = new LinkedHashMap<>();

        for (DateHistogramBucket bucket : histogram.buckets().array()) {
            result.put(
                    bucket.keyAsString(),
                    bucket.docCount()
            );
        }

        return result;
    }

    // Nest Aggregation
    public Map<String, Map<String, Double>> getDepartmentSalaryStatistics() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "departments",
                        Aggregation.of(a -> a
                                .terms(t -> t
                                        .field("department")
                                        .size(10)
                                )
                                .aggregations(
                                        "average_salary",
                                        Aggregation.of(sub -> sub
                                                .avg(avg -> avg.field("salary"))
                                        )
                                )
                                .aggregations(
                                        "maximum_salary",
                                        Aggregation.of(sub -> sub
                                                .max(max -> max.field("salary"))
                                        )
                                )
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) searchHits.getAggregations();

        StringTermsAggregate departments = aggregations.aggregations()
                .get(Integer.parseInt("departments"))
                .aggregation()
                .getAggregate()
                .sterms();

        Map<String, Map<String, Double>> result = new LinkedHashMap<>();

        for (StringTermsBucket bucket : departments.buckets().array()) {

            Map<String, Double> statistics = new LinkedHashMap<>();

            statistics.put(
                    "averageSalary",
                    bucket.aggregations()
                            .get("average_salary")
                            .avg()
                            .value()
            );

            statistics.put(
                    "maximumSalary",
                    bucket.aggregations()
                            .get("maximum_salary")
                            .max()
                            .value()
            );

            result.put(bucket.key().stringValue(), statistics);
        }

        return result;
    }

    // use pipeline
    public Double getAverageOfDepartmentAverages() {

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.matchAll(m -> m)))
                .withAggregation(
                        "departments",
                        Aggregation.of(a -> a
                                .terms(t -> t
                                        .field("department")
                                        .size(10)
                                )
                                .aggregations(
                                        "average_salary",
                                        Aggregation.of(sub -> sub
                                                .avg(avg -> avg.field("salary"))
                                        )
                                )
                        )
                )
                .withAggregation(
                        "average_of_department_averages",
                        Aggregation.of(a -> a
                                .avgBucket(avg -> avg
                                        .bucketsPath(b -> b.single("departments>average_salary"))
                                )
                        )
                )
                .withMaxResults(0)
                .build();

        SearchHits<Employee> searchHits =
                operations.search(query, Employee.class);

        AggregationsContainer<?> aggregationsContainer =
                searchHits.getAggregations();

        if (aggregationsContainer == null) {
            throw new IllegalStateException("No aggregations found in Elasticsearch response");
        }

        ElasticsearchAggregations aggregations =
                (ElasticsearchAggregations) aggregationsContainer;

        return aggregations
                .get("average_of_department_averages")
                .aggregation()
                .getAggregate()
                .simpleValue()
                .value();
    }
}

