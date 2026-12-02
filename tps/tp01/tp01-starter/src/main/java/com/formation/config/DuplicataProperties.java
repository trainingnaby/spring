package com.formation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Proprietes "duplicata.*" :
 *   duplicata.pdf-base-url=http://localhost:8080/documents/
 *   duplicata.montant-max=100000
 */
// TODO 3.2 : ajouter @Validated, puis @NotBlank sur pdfBaseUrl et @Positive sur montantMax
@ConfigurationProperties(prefix = "duplicata")
public class DuplicataProperties {

	private String pdfBaseUrl;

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
