package com.formation.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;

@Component
@Profile("prod")
public class RemotePdfUrlGenerator implements PdfUrlGenerator {

	private final DuplicataProperties properties;

	public RemotePdfUrlGenerator(DuplicataProperties properties) {
		this.properties = properties;
	}

	@Override
	public String genererUrl(Duplicata duplicata) {
		return properties.getPdfBaseUrl() + duplicata.getId() + ".pdf";
	}

}
