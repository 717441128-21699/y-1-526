package com.hazard.chemical;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HazardChemicalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HazardChemicalApplication.class, args);
    }
}
