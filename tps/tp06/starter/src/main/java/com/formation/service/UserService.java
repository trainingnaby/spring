package com.formation.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.formation.domain.AppUser;
import com.formation.exception.UserException;
import com.formation.projection.AppUserProjection;
import com.formation.repository.AppUserRepository;

@Service
public class UserService {

	private final AppUserRepository appUserRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
		this.appUserRepository = appUserRepository;
		this.passwordEncoder = passwordEncoder;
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
		newUser.setPassword(passwordEncoder.encode(password)); // BCrypt
		newUser.setAuthorities("ROLE_USER"); // le client ne choisit jamais son role

		return appUserRepository.save(newUser);
	}

	// ---------- Exercice 4 B : projection ----------

	public List<AppUserProjection> findAllProjections() {
		return appUserRepository.findAllProjectedBy();
	}

}
