package com.mindex.challenge.service.impl;

import com.mindex.challenge.dao.CompensationRepository;
import com.mindex.challenge.dao.EmployeeRepository;
import com.mindex.challenge.data.Compensation;
import com.mindex.challenge.data.Employee;
import com.mindex.challenge.exception.CompensationNotFoundException;
import com.mindex.challenge.exception.InvalidRequestException;
import com.mindex.challenge.service.CompensationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class CompensationServiceImpl implements CompensationService {
    private static final Logger LOG = LoggerFactory.getLogger(CompensationServiceImpl.class);

    @Autowired
    private CompensationRepository compensationRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public Compensation create(Compensation compensation) {
        LOG.debug("Creating compensation [{}]", compensation);

        Employee employee = employeeRepository.findByEmployeeId(compensation.getEmployeeId());
        if (employee == null) {
            throw new InvalidRequestException("No employee exists for id:" + compensation.getEmployeeId());
        }

        compensation.setId(UUID.randomUUID().toString());

        if (compensation.getEffectiveDate() == null) {
            compensation.setEffectiveDate(LocalDate.now());
        }

        compensationRepository.insert(compensation);

        return compensation;
    }

    @Override
    public Compensation read(String employeeId) {
        LOG.debug("Reading current compensation for employee with id [{}]", employeeId);

        List<Compensation> compensations = compensationRepository.findByEmployeeId(employeeId);

        if (compensations == null || compensations.isEmpty()) {
            throw new CompensationNotFoundException(employeeId);
        }

        return compensations.stream()
                .max(Comparator.comparing(Compensation::getEffectiveDate))
                .orElseThrow(() -> new CompensationNotFoundException(employeeId));
    }

    @Override
    public List<Compensation> readHistory(String employeeId) {
        LOG.debug("Reading compensation history for employee with id [{}]", employeeId);

        List<Compensation> compensations = compensationRepository.findByEmployeeId(employeeId);

        compensations.sort(Comparator.comparing(Compensation::getEffectiveDate).reversed());

        return compensations;
    }
}
