package com.formation.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.formation.domain.AppUser;
import com.formation.exception.UserException;
import com.formation.projection.AppUserProjection;
import com.formation.repository.AppUserRepository;

@Service
public class UserService {

	private final AppUserRepository appUserRepository;

	public UserService(AppUserRepository appUserRepository) {
		this.appUserRepository = appUserRepository;
	}

	public AppUser findByNumeroFiscal(String numeroFiscal) {
		return appUserRepository.findByNumeroFiscal(numeroFiscal).orElseThrow(() -> new UserException("User not found"));
	}

	public List<AppUser> findAllUsers() {
		return appUserRepository.findAll();
	}

	public AppUser createUser(String numeroFiscal, String username, String password) {
		AppUser newUser = new AppUser();
		newUser.setNumeroFiscal(numeroFiscal);
		newUser.setEnabled(1);
		newUser.setUsername(username);
		newUser.setPassword(password);

		return appUserRepository.save(newUser);
	}

	// ---------- Exercice 4 B : projection ----------

	public List<AppUserProjection> findAllProjections() {
		// TODO 4.4 : appeler appUserRepository.findAllProjectedBy()
		return List.of();
	}

}
