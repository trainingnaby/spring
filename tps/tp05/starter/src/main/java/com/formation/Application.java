package com.formation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan // enregistre DuplicataProperties comme bean
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
