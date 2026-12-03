package com.formation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Proprietes "duplicata.*" :
 *   duplicata.pdf-base-url=http://localhost:8080/documents/
 *   duplicata.montant-max=100000
 */
@ConfigurationProperties(prefix = "duplicata")
@Validated
public class DuplicataProperties {

	@NotBlank
	private String pdfBaseUrl;

	@Positive
	private int montantMax;

	public String getPdfBaseUrl() {
		return pdfBaseUrl;
	}

	public void setPdfBaseUrl(String pdfBaseUrl) {
		this.pdfBaseUrl = pdfBaseUrl;
	}

	public int getMontantMax() {
		return montantMax;
	}

	public void setMontantMax(int montantMax) {
		this.montantMax = montantMax;
	}

}
