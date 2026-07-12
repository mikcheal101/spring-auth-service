package com.mikkytrionze.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.mikkytrionze.auth", "com.mikkytrionze.roles"})
public class NkstApplication {

	public static void main(String[] args) {
		SpringApplication.run(NkstApplication.class, args);
	}

}
