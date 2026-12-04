package com.improvement_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


@SpringBootApplication
@EnableJpaAuditing
public class ImprovementAppBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(ImprovementAppBackendApplication.class, args);
    }
}
