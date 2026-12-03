package com.formation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.formation.domain.AppUser;
import com.formation.projection.AppUserProjection;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByNumeroFiscal(String numeroFiscal);

	// Exercice 2 : utilise par DatabaseUserDetailsService
	Optional<AppUser> findByUsername(String username);

	// Exercice 4 B : projection par interface
	List<AppUserProjection> findAllProjectedBy();

}
