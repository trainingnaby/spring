package com.formation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import java.util.List;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner init(DuplicataRepository repository) {
        return args -> repository.saveAll(List.of(
            new Duplicata("1000000000001", 2500, 2024),
            new Duplicata("1000000000001", 6000, 2023),
            new Duplicata("1000000000002", 4500, 2024),
            new Duplicata("1000000000003", 8000, 2024),
            new Duplicata("1000000000003", 1200, 2023),
            new Duplicata("1000000000004", 9500, 2022)
        ));
    }
}
