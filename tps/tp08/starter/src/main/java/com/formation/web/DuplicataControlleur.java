package com.formation.web;

import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.formation.model.Duplicata;
import com.formation.repository.DuplicataRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/duplicatas")
public class DuplicataControlleur {

	private final DuplicataRepository repository;

	public DuplicataControlleur(DuplicataRepository repository) {
		this.repository = repository;
	}

	// Exercice 2.2 : tous les duplicatas
	@GetMapping
	public Flux<Duplicata> trouverTous() {
		// TODO 2.2 : retourner tous les duplicatas du repository
		return Flux.empty();
	}

	// Fourni : map() transforme la valeur, defaultIfEmpty() repond quand le Mono est vide
	@GetMapping("/{id}")
	public Mono<ResponseEntity<Duplicata>> trouver(@PathVariable Long id) {
		return repository.findById(id)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	// Exercice 2.4 : recherche derivee
	@GetMapping("/recherche")
	public Flux<Duplicata> rechercher(@RequestParam Integer montant) {
		// TODO 2.4 (2/2) : retourner repository.findByMontantGreaterThan(montant)
		return Flux.empty();
	}

	// Fourni
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Duplicata> creer(@RequestBody Duplicata duplicata) {
		return repository.save(duplicata);
	}

	// Exercice 3 (fourni) : un element par seconde, delai artificiel sans Thread.sleep()
	@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<Duplicata> stream() {
		return repository.findAll().delayElements(Duration.ofSeconds(1));
	}
}
