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
@Validated // permet de valider les proprietes avec les annotations de validation
public class DuplicataProperties {

	// Le binding entre la propriété "duplicata.pdf-base-url" et le champ pdfBaseUrl est automatique
	// on peut utiliser des underscores ou des tirets dans le nom de la propriete, Spring Boot les convertit automatiquement en camelCase pour le nom du champ
	@NotBlank
	private String pdfBaseUrl;

	// la JSR-380 (Bean Validation 2.0) définit coment faire la validation des beans avec des annotations comme @NotNull, @Size, @Positive, etc.
	// elle ne contient pas d'implémentation, c'est juste une specification
	// Les librairies implementent cette specification : Hibernate Validator, Apache BVal, etc. Spring Boot utilise Hibernate Validator par défaut.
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
