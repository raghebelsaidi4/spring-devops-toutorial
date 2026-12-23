package com.ragheb.labs.controller;

import com.ragheb.labs.document.Employee;
import com.ragheb.labs.dto.EmployeeSearchRequest;
import com.ragheb.labs.service.EmployeeSearchService;
import com.ragheb.labs.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeSearchService search;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee createEmployee(@RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    @GetMapping("/{id}")
    public Employee findEmployeeById(@PathVariable String id) {
        return employeeService.findEmployeeById(id);
    }

    @GetMapping("/all")
    public Iterable<Employee> findAllEmployees() {
        return employeeService.findAllEmployees();
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable String id, @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable String id) {
        employeeService.deleteEmployee(id);
    }

    @GetMapping("/search")
    public SearchHits<Employee> searchByFirstName(@RequestParam String firstName) {
        return search.searchByFirstName(firstName);
    }


    @PostMapping("/search/advanced")
    public SearchHits<Employee> advancedSearch(
            @RequestBody EmployeeSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "salary") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return search.advancedSearch(
                request,
                page,
                size,
                sortBy,
                direction
        );
    }

    @GetMapping("/search/multi-field")
    public SearchHits<Employee> multiFieldSearch(@RequestParam String keyword) {
        return search.multiFieldSearch(keyword);
    }

    @GetMapping("/search/fuzzy")
    public SearchHits<Employee> fuzzySearch(@RequestParam String keyword) {
        return search.fuzzySearch(keyword);
    }

    @GetMapping("/search/highlight")
    public SearchHits<Employee> searchWithHighlight(@RequestParam String keyword) {
        return search.searchWithHighlight(keyword);
    }

    @GetMapping("/search/boost")
    public SearchHits<Employee> searchWithBoosting(@RequestParam String keyword) {
        return search.searchWithBoosting(keyword);
    }

    @GetMapping("/search/combined")
    public SearchHits<Employee> combinedAdvancedSearch(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Boolean active
    ) {
        return search.combinedAdvancedSearch(
                keyword,
                minAge,
                maxAge,
                minSalary,
                active
        );
    }

    @GetMapping("/analytics/departments")
    public SearchHits<Employee> getEmployeesPerDepartment() {
        return search.getEmployeesPerDepartment();
    }

    @GetMapping("/analytics/departments/statistics")
    public Map<String, Long> getDepartmentStatistics() {
        return search.getDepartmentStatistics();
    }

    @GetMapping("/analytics/average-salary")
    public Double getAverageSalary() {
        return search.getAverageSalary();
    }

    @GetMapping("/analytics/salary-range")
    public Map<String, Double> getSalaryStatistics() {
        return search.getSalaryStatistics();
    }

    @GetMapping("/analytics/hiring-trends")
    public Map<String, Long> getEmployeesPerMonth() {
        return search.getEmployeesPerMonth();
    }

    @GetMapping("/analytics/departments/salary-statistics")
    public Map<String, Map<String, Double>> getDepartmentSalaryStatistics() {
        return search.getDepartmentSalaryStatistics();
    }
}
