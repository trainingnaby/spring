package com.formation.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/demo")
public class DemoControlleur {

	// Exercice 1.1 : Mono = zero ou une valeur (ou une erreur)
	@GetMapping("/mono")
	public Mono<String> mono() {
		return Mono.just("Bonjour WebFlux");
	}

	// Jackson n'encode pas un simple String en JSON : on emballe chaque prenom dans un petit objet
	public record Personne(String nom) {
	}

	// Exercice 1.2 : Flux = zero, une ou plusieurs valeurs (ou une erreur)
	@GetMapping(value = "/flux", produces = MediaType.APPLICATION_JSON_VALUE)
	public Flux<Personne> flux() {
		return Flux.just("Alice", "Bob", "Emma").map(Personne::new);
	}
}
