package com.formation.demo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class ScopesDemo {

	// identifiant du singleton ScopesDemo lui-meme
	private final String id = UUID.randomUUID().toString();

	// prototype injecte UNE SEULE FOIS, a la creation du singleton
	private final GenerationContext contextInjecte;

	// permet de demander une nouvelle instance a chaque appel de getObject()
	private final ObjectProvider<GenerationContext> contextProvider;

	public ScopesDemo(GenerationContext contextInjecte, ObjectProvider<GenerationContext> contextProvider) {
		this.contextInjecte = contextInjecte;
		this.contextProvider = contextProvider;
	}

	public Map<String, String> comparer() {
		Map<String, String> resultat = new LinkedHashMap<>();
		resultat.put("singleton1", id);
		resultat.put("singleton2", id);
		resultat.put("prototypeInjecte1", contextInjecte.getId());
		resultat.put("prototypeInjecte2", contextInjecte.getId());
		resultat.put("objectProvider1", contextProvider.getObject().getId());
		resultat.put("objectProvider2", contextProvider.getObject().getId());
		return resultat;
	}

}
