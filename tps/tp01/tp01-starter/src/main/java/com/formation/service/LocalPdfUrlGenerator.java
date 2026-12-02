package com.formation.service;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;

// Classe Java simple : declaree comme bean par PdfAutoConfiguration (exercice 8)
// TODO 2.3 : ajouter temporairement @Component
// TODO 2.4 : ajouter temporairement @Primary
// TODO 3.1 : ajouter temporairement @Component et @Profile("dev")
// TODO 2.6 et TODO 3.5 : retirer ces annotations temporaires
public class LocalPdfUrlGenerator implements PdfUrlGenerator {

	private final DuplicataProperties properties;

	public LocalPdfUrlGenerator(DuplicataProperties properties) {
		this.properties = properties;
	}

	@Override
	public String genererUrl(Duplicata duplicata) {
		// TODO 3.4 : utiliser properties.getPdfBaseUrl() a la place de l'URL en dur
		return "http://localhost:8080/documents/" + duplicata.getId() + ".pdf";
	}

}
