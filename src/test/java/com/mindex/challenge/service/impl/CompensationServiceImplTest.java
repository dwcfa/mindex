package com.mindex.challenge.service.impl;

import com.mindex.challenge.data.Compensation;
import com.mindex.challenge.service.CompensationService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CompensationServiceImplTest {

    private String compensationUrl;
    private String compensationEmployeeIdUrl;
    private String compensationHistoryUrl;

    @Autowired
    private CompensationService compensationService;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Before
    public void setup() {
        compensationUrl = "http://localhost:" + port + "/compensation";
        compensationEmployeeIdUrl = "http://localhost:" + port + "/compensation/{employeeId}";
        compensationHistoryUrl = "http://localhost:" + port + "/compensation/{employeeId}/history";
    }

    @Test
    public void testCreateReadCompensation() {
        // Use John Lennon's ID from the test data
        String employeeId = "16a596ae-edd3-4847-99fe-c4518e82c86f";

        Compensation testCompensation = new Compensation();
        testCompensation.setEmployeeId(employeeId);
        testCompensation.setSalary(new BigDecimal("100000.00"));
        testCompensation.setEffectiveDate(LocalDate.now());

        // Create compensation
        Compensation createdCompensation = restTemplate.postForEntity(
                compensationUrl,
                testCompensation,
                Compensation.class
        ).getBody();

        assertNotNull(createdCompensation);
        assertNotNull(createdCompensation.getId());
        assertEquals(employeeId, createdCompensation.getEmployeeId());
        assertEquals(new BigDecimal("100000.00"), createdCompensation.getSalary());
        assertNotNull(createdCompensation.getEffectiveDate());

        // Read compensation
        Compensation readCompensation = restTemplate.getForEntity(
                compensationEmployeeIdUrl,
                Compensation.class,
                employeeId
        ).getBody();

        assertNotNull(readCompensation);
        assertEquals(createdCompensation.getId(), readCompensation.getId());
        assertEquals(employeeId, readCompensation.getEmployeeId());
        assertEquals(new BigDecimal("100000.00"), readCompensation.getSalary());
    }

    @Test
    public void testCreateCompensationInvalidEmployee() {
        String invalidEmployeeId = "invalid-employee-id";

        Compensation testCompensation = new Compensation();
        testCompensation.setEmployeeId(invalidEmployeeId);
        testCompensation.setSalary(new BigDecimal("100000.00"));
        testCompensation.setEffectiveDate(LocalDate.now());

        // Attempt to create compensation with invalid employee
        ResponseEntity<Compensation> response = restTemplate.postForEntity(
                compensationUrl,
                testCompensation,
                Compensation.class
        );

        // Should return BAD_REQUEST (400)
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testCompensationHistory() {
        // Use Paul McCartney's ID from the test data
        String employeeId = "b7839309-3348-463b-a7e3-5de1c168beb3";

        // Create multiple compensations with different effective dates
        Compensation comp1 = new Compensation();
        comp1.setEmployeeId(employeeId);
        comp1.setSalary(new BigDecimal("80000.00"));
        comp1.setEffectiveDate(LocalDate.of(2024, 1, 1));

        Compensation comp2 = new Compensation();
        comp2.setEmployeeId(employeeId);
        comp2.setSalary(new BigDecimal("90000.00"));
        comp2.setEffectiveDate(LocalDate.of(2024, 6, 1));

        Compensation comp3 = new Compensation();
        comp3.setEmployeeId(employeeId);
        comp3.setSalary(new BigDecimal("100000.00"));
        comp3.setEffectiveDate(LocalDate.of(2025, 1, 1));

        // Create all three compensations
        restTemplate.postForEntity(compensationUrl, comp1, Compensation.class);
        restTemplate.postForEntity(compensationUrl, comp2, Compensation.class);
        restTemplate.postForEntity(compensationUrl, comp3, Compensation.class);

        // Get current compensation (should be latest = comp3)
        Compensation current = restTemplate.getForEntity(
                compensationEmployeeIdUrl,
                Compensation.class,
                employeeId
        ).getBody();

        assertNotNull(current);
        assertEquals(new BigDecimal("100000.00"), current.getSalary());

        // Get history (should return all 3, sorted DESC by date)
        ResponseEntity<List> historyResponse = restTemplate.getForEntity(
                compensationHistoryUrl,
                List.class,
                employeeId
        );

        List history = historyResponse.getBody();
        assertNotNull(history);
        assertEquals(3, history.size());
    }

    @Test
    public void testReadCompensationNotFound() {
        // Use Ringo Starr's ID - should have no compensations
        String employeeId = "03aa1462-ffa9-4978-901b-7c001562cf6f";

        // Attempt to read compensation when none exists
        ResponseEntity<Compensation> response = restTemplate.getForEntity(
                compensationEmployeeIdUrl,
                Compensation.class,
                employeeId
        );

        // Should return NOT_FOUND (404) because the resource doesn't exist
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testCompensationHistoryEmpty() {
        // Use Pete Best's ID - should have no compensations
        String employeeId = "62c1084e-6e34-4630-93fd-9153afb65309";

        // Get history when no compensations exist
        ResponseEntity<List> historyResponse = restTemplate.getForEntity(
                compensationHistoryUrl,
                List.class,
                employeeId
        );

        List history = historyResponse.getBody();
        assertNotNull(history);
        assertTrue(history.isEmpty());
        assertEquals(HttpStatus.OK, historyResponse.getStatusCode());
    }
}
