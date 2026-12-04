package com.formation.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.formation.model.Duplicata;

public interface DuplicataRepository extends ReactiveCrudRepository<Duplicata, Long> {

	// TODO 2.4 (1/2) : ajouter la recherche derivee :
	//   Flux<Duplicata> findByMontantGreaterThan(Integer montant);
}
