package com.formation.demo;

import org.springframework.stereotype.Service;

import com.formation.aop.Chronometre;

@Service
public class ChronometreDemo {

	@Chronometre
	public String calculer() {
		return "Calcul termine";
	}

	public String appelInterne() {
		return this.calculer();
	}

}
