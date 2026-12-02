package com.formation.demo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class ScopesDemo {

	// identifiant du singleton ScopesDemo lui-meme
	private final String id = UUID.randomUUID().toString();

	// prototype injecte UNE SEULE FOIS, a la creation du singleton
	private final GenerationContext contextInjecte;

	// TODO 4.3 : injecter aussi un ObjectProvider<GenerationContext> (par constructeur)
	public ScopesDemo(GenerationContext contextInjecte) {
		this.contextInjecte = contextInjecte;
	}

	public Map<String, String> comparer() {
		Map<String, String> resultat = new LinkedHashMap<>();
		resultat.put("singleton1", id);
		resultat.put("singleton2", id);
		resultat.put("prototypeInjecte1", contextInjecte.getId());
		resultat.put("prototypeInjecte2", contextInjecte.getId());
		// TODO 4.3 : ajouter objectProvider1 et objectProvider2 (deux appels a getObject())
		return resultat;
	}

}
