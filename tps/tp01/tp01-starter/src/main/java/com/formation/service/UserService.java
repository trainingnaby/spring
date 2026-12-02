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

	// TODO 1.2 : initialiser trois utilisateurs fictifs (numeros fiscaux AAA, BBB, CCC)
	// dans un constructeur, avec createUser(...)

	// TODO 1.2 : chercher dans la liste "users" ; si le numero fiscal est inconnu,
	// lever UserException au lieu de retourner un utilisateur fictif
	public AppUser findByNumeroFiscal(String numeroFiscal) throws UserException {
		AppUser fictif = new AppUser();
		fictif.setId(UUID.randomUUID().toString());
		fictif.setNumeroFiscal(numeroFiscal);
		fictif.setUsername("fictif");
		return fictif;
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

		users.add(newUser);
		return newUser;
	}

}
