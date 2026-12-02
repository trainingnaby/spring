package com.formation.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;

// TODO 2.3 : mettre temporairement @Profile("prod") en commentaire
// TODO 2.6 : le remettre
@Component
@Profile("prod")
public class RemotePdfUrlGenerator implements PdfUrlGenerator {

	private final DuplicataProperties properties;

	public RemotePdfUrlGenerator(DuplicataProperties properties) {
		this.properties = properties;
	}

	@Override
	public String genererUrl(Duplicata duplicata) {
		// TODO 3.4 : utiliser properties.getPdfBaseUrl() a la place de l'URL en dur
		return "https://documents.example.com/" + duplicata.getId() + ".pdf";
	}

}
