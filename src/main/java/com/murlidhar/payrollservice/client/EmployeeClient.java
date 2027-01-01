package com.murlidhar.payrollservice.client;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.stereotype.Component;

@Component
public class EmployeeClient {
    private final RestClient restClient;

    public EmployeeClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public boolean employeeExists(Long employeeId) {
        try {
            restClient.get().uri("/api/employees/{id}", employeeId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        } catch (RestClientException ex) {
            throw new IllegalStateException("Employee service is unavailable", ex);
        }
    }
}
