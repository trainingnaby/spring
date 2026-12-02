package com.formation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
@Profile("dev")
public class DummyDuplicatas {

	// TODO 1.1 : remplacer @Autowired sur l'attribut par une injection par constructeur
	@Autowired
	private DuplicataService duplicataService;

	// TODO 4.1 : afficher un message dans cette methode
	@PostConstruct
	public void initDuplicatas() {
		duplicataService.createDuplicata("AAA", 2000, 2005);
		duplicataService.createDuplicata("BBB", 1500, 1999);
		duplicataService.createDuplicata("CCC", 3800, 1017);
	}

	// TODO 4.1 : ajouter une methode @PreDestroy qui affiche un message

}
