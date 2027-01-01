package com.murlidhar.payrollservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean RestClient employeeRestClient(@Value("${employee.service.url}") String employeeServiceUrl) {
        return RestClient.builder().baseUrl(employeeServiceUrl).build();
    }
}
