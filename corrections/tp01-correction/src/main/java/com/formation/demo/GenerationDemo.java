package com.formation.demo;

import org.springframework.stereotype.Service;

@Service
public class GenerationDemo {

	private final ChronometreDemo chronometreDemo;

	public GenerationDemo(ChronometreDemo chronometreDemo) {
		this.chronometreDemo = chronometreDemo;
	}

	// L'appel passe par le proxy de ChronometreDemo : l'aspect s'execute
	public String deleguer() {
		return chronometreDemo.calculer();
	}

}
