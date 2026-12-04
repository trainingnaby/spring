package com.formation.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.formation.model.Duplicata;

import reactor.core.publisher.Flux;

public interface DuplicataRepository extends ReactiveCrudRepository<Duplicata, Long> {

	// Exercice 2.4 : recherche derivee (meme convention de nommage que Spring Data JPA)
	Flux<Duplicata> findByMontantGreaterThan(Integer montant);
}
