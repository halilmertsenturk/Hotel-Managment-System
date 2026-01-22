package com.hms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Hotel Management System.
 * 
 * This is the entry point for the Spring Boot application.
 * Spring Boot will automatically scan for components in this package and sub-packages.
 */
@SpringBootApplication
public class HotelManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotelManagementSystemApplication.class, args);
    }
}
