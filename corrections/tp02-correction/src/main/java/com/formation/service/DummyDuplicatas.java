package com.formation.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
@Profile("dev")
public class DummyDuplicatas {

	private final DuplicataService duplicataService;

	public DummyDuplicatas(DuplicataService duplicataService) {
		this.duplicataService = duplicataService;
	}

	@PostConstruct
	public void initDuplicatas() {
		System.out.println("[DummyDuplicatas] @PostConstruct : creation des duplicatas de demonstration");
		duplicataService.createDuplicata("AAA", 2000, 2005);
		duplicataService.createDuplicata("BBB", 1500, 1999);
		duplicataService.createDuplicata("CCC", 3800, 1017);
	}

	@PreDestroy
	public void fermer() {
		System.out.println("[DummyDuplicatas] @PreDestroy : arret de l'application");
	}

}
