package com.example.theProject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//Till now
@SpringBootApplication
public class TheProjectApplication {
	public static void main(String[] args) {
		SpringApplication.run(TheProjectApplication.class, args);
		System.out.println("Started the application");
	}
}