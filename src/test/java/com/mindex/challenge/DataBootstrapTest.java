package com.mindex.challenge;

import com.mindex.challenge.dao.CompensationRepository;
import com.mindex.challenge.dao.EmployeeRepository;
import com.mindex.challenge.data.Compensation;
import com.mindex.challenge.data.Employee;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class DataBootstrapTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CompensationRepository compensationRepository;


    @Test
    public void testEmployeeRepository() {
        Employee employee = employeeRepository.findByEmployeeId("16a596ae-edd3-4847-99fe-c4518e82c86f");
        assertNotNull(employee);
        assertEquals("John", employee.getFirstName());
        assertEquals("Lennon", employee.getLastName());
        assertEquals("Development Manager", employee.getPosition());
        assertEquals("Engineering", employee.getDepartment());
    }

    @Test
    public void testCompensationRepository() {
        String employeeId = "16a596ae-edd3-4847-99fe-c4518e82c86f";

        String compId = "b5e9f1c3-4d7a-4f2b-9c8e-1a6d5b3f8e2c";

        List<Compensation> compensationList =
                compensationRepository.findByEmployeeId(employeeId);

        assertFalse(compensationList.isEmpty());

        boolean found = compensationList.stream()
                .anyMatch(c -> compId.equals(c.getId()));

        assertTrue(found);
    }
}