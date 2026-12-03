package com.formation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.formation.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByNumeroFiscal(String numeroFiscal);

	// TODO 4.3 : ajouter List<AppUserProjection> findAllProjectedBy();

}
