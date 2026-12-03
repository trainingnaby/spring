package com.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.formation.config.DuplicataProperties;
import com.formation.service.LocalPdfUrlGenerator;
import com.formation.service.PdfUrlGenerator;

@AutoConfiguration
public class PdfAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(PdfUrlGenerator.class)
	public PdfUrlGenerator pdfUrlGenerator(DuplicataProperties properties) {
		return new LocalPdfUrlGenerator(properties);
	}

}
