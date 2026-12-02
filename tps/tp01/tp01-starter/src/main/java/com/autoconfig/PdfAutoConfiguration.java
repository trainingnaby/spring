package com.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import com.formation.config.DuplicataProperties;
import com.formation.service.LocalPdfUrlGenerator;
import com.formation.service.PdfUrlGenerator;

@AutoConfiguration
public class PdfAutoConfiguration {

	// TODO 2.2 et TODO 3.1 : mettre temporairement @Bean en commentaire
	// TODO 2.6 et TODO 3.5 : le remettre
	@Bean
	// TODO 8.1 : ajouter ici @ConditionalOnMissingBean(PdfUrlGenerator.class)
	public PdfUrlGenerator pdfUrlGenerator(DuplicataProperties properties) {
		return new LocalPdfUrlGenerator(properties);
	}

}
