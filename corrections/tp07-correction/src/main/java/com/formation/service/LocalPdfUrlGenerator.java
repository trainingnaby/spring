package com.formation.service;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;

// Classe Java simple : declaree comme bean par PdfAutoConfiguration (exercice 8)
public class LocalPdfUrlGenerator implements PdfUrlGenerator {

	private final DuplicataProperties properties;

	public LocalPdfUrlGenerator(DuplicataProperties properties) {
		this.properties = properties;
	}

	@Override
	public String genererUrl(Duplicata duplicata) {
		return properties.getPdfBaseUrl() + duplicata.getId() + ".pdf";
	}

}
