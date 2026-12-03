package com.formation.service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;

import com.formation.domain.AppUser;
import com.formation.exception.UserException;

@Service
public class UserService {

	List<AppUser> users = new CopyOnWriteArrayList<>();

	// Trois utilisateurs fictifs, disponibles dans tous les profils
	public UserService() {
		createUser("AAA", "alice", "demo");
		createUser("BBB", "bob", "demo");
		createUser("CCC", "claire", "demo");
	}

	public AppUser findByNumeroFiscal(String numeroFiscal) {
		for (AppUser currentUser : users) {
			if (currentUser.getNumeroFiscal().equals(numeroFiscal)) {
				return currentUser;
			}
		}
		throw new UserException("User not found");
	}

	public List<AppUser> findAllUsers() {
		return users;
	}

	public AppUser createUser(String numeroFiscal, String username, String password) {
		AppUser newUser = new AppUser();
		newUser.setId(UUID.randomUUID().toString());
		newUser.setNumeroFiscal(numeroFiscal);
		newUser.setEnabled(1);
		newUser.setUsername(username);
		newUser.setPassword(password);

		users.add(newUser);
		return newUser;
	}

}
