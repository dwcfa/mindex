package com.mindex.challenge.dto;

import com.mindex.challenge.data.Employee;

public record ReportingStructure(Employee employee, Integer numberOfReports) { }
