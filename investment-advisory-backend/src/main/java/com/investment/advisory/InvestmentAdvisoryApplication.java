package com.investment.advisory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

// Exclude security auto-config for simpler API testing initially
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class InvestmentAdvisoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvestmentAdvisoryApplication.class, args);
    }
}
