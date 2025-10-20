package com.codetask.integration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("employee_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void registerPostgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
    }

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @Test
    void shouldReturnEmployeeFromDatabase() throws Exception {
        //Record is: Employee:(101, 'Bob', 'Smith', DATE '2020-06-10', 1), Role:(1, 'Developer'),
        mockMvc.perform(get("/employees/{employeeId}", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.surname").value("Smith"))
                .andExpect(jsonPath("$.role").value("Developer"))
                .andExpect(jsonPath("$.hiringDate").value(LocalDate.of(2020, 6, 10).toString()));
    }

    @Test
    void shouldHandleMissingEmployee() throws Exception {
        mockMvc.perform(get("/employees/{employeeId}", 0))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Employee not found"))
                .andExpect(jsonPath("$.requestedId").value(0));
    }
}
