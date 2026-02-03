package com.csci4050.csci_cinemas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Application management (startup/termination, etc.).
 */
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
@EnableScheduling
public class CsciCinemasApplication {

	public static void main(String[] args) {
		SpringApplication.run(CsciCinemasApplication.class, args);
	}

}