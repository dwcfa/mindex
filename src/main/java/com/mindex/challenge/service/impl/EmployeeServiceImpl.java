package com.mindex.challenge.service.impl;

import com.mindex.challenge.dao.EmployeeRepository;
import com.mindex.challenge.data.Employee;
import com.mindex.challenge.dto.ReportingStructure;
import com.mindex.challenge.exception.EmployeeNotFoundException;
import com.mindex.challenge.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public Employee create(Employee employee) {
        LOG.debug("Creating employee [{}]", employee);

        employee.setEmployeeId(UUID.randomUUID().toString());
        employeeRepository.insert(employee);

        return employee;
    }

    @Override
    public Employee read(String id) {
        LOG.debug("Creating employee with id [{}]", id);

        Employee employee = employeeRepository.findByEmployeeId(id);

        if (employee == null) {
            throw new EmployeeNotFoundException(id);
        }

        return employee;
    }

    @Override
    public Employee update(Employee employee) {
        LOG.debug("Updating employee [{}]", employee);

        return employeeRepository.save(employee);
    }

    @Override
    public ReportingStructure getReportingStructure(String id) {
        LOG.debug("Getting reporting structure for employee with id [{}]", id);

        Employee employee = read(id);
        int numberOfReports = countReports(employee, new HashSet<>());

        return new ReportingStructure(employee, numberOfReports);
    }

    private int countReports(Employee employee, Set<String> visited) {
        if (employee == null || employee.getDirectReports() == null || employee.getDirectReports().isEmpty()) {
            return 0;
        }
        int count = 0;
        Queue<Employee> queue = new LinkedList<>();

        queue.addAll(employee.getDirectReports());

        while (!queue.isEmpty()) {
            Employee report = queue.poll();
            String reportId = report.getEmployeeId();

            if (visited.contains(reportId)) {
                continue;
            }

            visited.add(reportId);
            count++;

            Employee fullReport = employeeRepository.findByEmployeeId(reportId);
            if (fullReport != null && fullReport.getDirectReports() != null) {
                queue.addAll(fullReport.getDirectReports());
            }
        }
        return count;
    }
}
