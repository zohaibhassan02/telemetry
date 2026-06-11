package com.quantifeel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class QuantifeelApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuantifeelApplication.class, args);
    }
}
