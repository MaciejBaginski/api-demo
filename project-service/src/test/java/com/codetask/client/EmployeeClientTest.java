package com.codetask.client;

import com.codetask.exception.EmployeeClientException;
import com.codetask.model.dto.EmployeeDto;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(EmployeeClient.class)
@TestPropertySource(properties = {
        "employee.service.url=http://test-service/employees"
})
class EmployeeClientTest {

    @Autowired
    private EmployeeClient employeeClient;

    @Autowired
    private MockRestServiceServer mockServer;

    @TestConfiguration
    static class TestConfig {
        @Bean
        RestTemplate restTemplate(RestTemplateBuilder builder) {
            return builder
                    .connectTimeout(Duration.ofMillis(500))
                    .readTimeout(Duration.ofMillis(500))
                    .build();
        }

        @Bean
        MeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }
    }

    @Test
    void shouldReturnEmployeeSuccessfully() {
        String body = """
                {"id":101,"name":"John","surname":"Doe","hiringDate":"2020-01-01","role":"Developer"}
                """;

        mockServer.expect(requestTo("http://test-service/employees/101"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        CompletableFuture<EmployeeDto> future = employeeClient.getEmployeeById(101L);
        EmployeeDto result = future.join();

        assertEquals(101L, result.id());
        assertEquals("John", result.name());
        assertEquals("Doe", result.surname());
        assertEquals(LocalDate.of(2020, 1, 1), result.hiringDate());
        assertEquals("Developer", result.role());
    }

    @Test
    void shouldThrowWhenResponseIsInvalid() {
        mockServer.expect(requestTo("http://test-service/employees/101"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).body("Employee not found"));

        CompletableFuture<EmployeeDto> future = employeeClient.getEmployeeById(101L);

        assertThatThrownBy(future::join)
                .hasCauseInstanceOf(EmployeeClientException.class)
                .hasRootCauseInstanceOf(HttpStatusCodeException.class)
                .hasMessageContaining("Invalid response for employee with id: [101] - (404 NOT_FOUND): Employee not found");
    }

    @Test
    void shouldThrowWhenTimeoutOccurs() {
        mockServer.expect(requestTo("http://test-service/employees/101"))
                .andRespond(request -> {
                    throw new ResourceAccessException("Timeout!");
                });

        CompletableFuture<EmployeeDto> future = employeeClient.getEmployeeById(101L);

        assertThatThrownBy(future::join)
                .hasCauseInstanceOf(EmployeeClientException.class)
                .hasRootCauseInstanceOf(ResourceAccessException.class)
                .hasMessageContaining("I/O exception happened when trying to fetch employee with id: [101]:")
                .hasMessageContaining("Timeout!");
    }

    @Test
    void shouldThrowWhenUnexpectedExceptionOccurs() {
        mockServer.expect(requestTo("http://test-service/employees/101"))
                .andRespond(request -> {
                    throw new RuntimeException("Something weird happened");
                });

        CompletableFuture<EmployeeDto> future = employeeClient.getEmployeeById(101L);

        assertThatThrownBy(future::join)
                .hasCauseInstanceOf(EmployeeClientException.class)
                .hasRootCauseInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error when fetching employee with id: [101]");
    }

    @Test
    void shouldThrowWhenResponseBodyIsNull() {
        mockServer.expect(requestTo("http://test-service/employees/101"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        CompletableFuture<EmployeeDto> future = employeeClient.getEmployeeById(101L);

        assertThatThrownBy(future::join)
                .hasCauseInstanceOf(EmployeeClientException.class)
                .hasMessageContaining("Bad response for employee with id: [101]: - (200 OK) with body: null");
    }
}
