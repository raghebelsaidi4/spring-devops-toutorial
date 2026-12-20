package com.ragheb.labs.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EmployeeSearchRequest {

    private String firstName;

    private String department;

    private Integer minAge;

    private Integer maxAge;

    private Double minSalary;

    private Double maxSalary;

    private Boolean active;

    private String skill;
}
