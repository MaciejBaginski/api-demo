package com.codetask.client;

import com.codetask.exception.EmployeeClientException;
import com.codetask.model.dto.EmployeeDto;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class EmployeeClient {

    private final RestTemplate restTemplate;
    private final String employeeServiceUrl;
    private final MeterRegistry meterRegistry;

    public EmployeeClient(RestTemplate restTemplate,
                          @Value("${employee.service.url}") String employeeServiceUrl,
                          MeterRegistry meterRegistry) {
        this.restTemplate = restTemplate;
        this.employeeServiceUrl = employeeServiceUrl;
        this.meterRegistry = meterRegistry;
    }

    @Async
    public CompletableFuture<EmployeeDto> getEmployeeById(Long id) {
        return CompletableFuture.supplyAsync(() ->
                Timer.builder("employee.client.request")
                        .description("Time taken to fetch data from Employee API")
                        .tag("employee.id", String.valueOf(id))
                        .register(meterRegistry)
                        .record(() -> performRequest(id))
        );
    }

    private EmployeeDto performRequest(Long id) {
        try {
            String url = String.format("%s/%d", employeeServiceUrl, id);
            ResponseEntity<EmployeeDto> response = restTemplate.getForEntity(url, EmployeeDto.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new EmployeeClientException(
                        String.format("Bad response for employee with id: [%d]: - (%s) with body: %s",
                                id,
                                response.getStatusCode(),
                                response.getBody()));
            }
            return response.getBody();
        } catch (HttpStatusCodeException ex) {
            throw new EmployeeClientException(
                    String.format("Invalid response for employee with id: [%d] - (%s): %s",
                            id,
                            ex.getStatusCode(),
                            ex.getResponseBodyAsString()), ex);
        } catch (ResourceAccessException ex) {
            throw new EmployeeClientException(
                    String.format("I/O exception happened when trying to fetch employee with id: [%d]: %s",
                            id,
                            Optional.of(ex).map(Exception::getCause).orElse(ex)), ex);
        } catch (EmployeeClientException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new EmployeeClientException(
                    String.format("Error when fetching employee with id: [%d]", id), ex);
        }
    }
}

