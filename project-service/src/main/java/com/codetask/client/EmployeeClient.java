package com.codetask.client;

import com.codetask.exception.EmployeeClientException;
import com.codetask.model.dto.EmployeeDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class EmployeeClient {

    private final RestTemplate restTemplate;
    private final String employeeServiceUrl;

    public EmployeeClient(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${employee.service.url}") String employeeServiceUrl) {

        this.restTemplate = restTemplateBuilder
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(3))
                .build();

        this.employeeServiceUrl = employeeServiceUrl;
    }

    @Async
    public CompletableFuture<EmployeeDto> getEmployeeById(Long id) {
        try {
            String url = String.format("%s/%d", employeeServiceUrl, id);
            ResponseEntity<EmployeeDto> response = restTemplate.getForEntity(url, EmployeeDto.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new EmployeeClientException("Bad response: " + response.getStatusCode(), id, null);
            }

            return CompletableFuture.completedFuture(response.getBody());
        }
        catch (HttpStatusCodeException ex) {
            throw new EmployeeClientException("Invalid response (" + ex.getStatusCode() + "): " + ex.getResponseBodyAsString(), id, ex);
        }
        catch (Exception ex) {
            throw new EmployeeClientException("Unexpected error fetching employee", id, ex);
        }
    }
}

