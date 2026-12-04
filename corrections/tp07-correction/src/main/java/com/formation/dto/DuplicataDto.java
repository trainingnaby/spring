package com.formation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Sert uniquement a recevoir le corps JSON de la requete.
// Integer (et non int) : permet de detecter une valeur absente.
public class DuplicataDto {

	@NotBlank
	private String numeroFiscal;

	@NotNull
	@Positive
	private Integer montant;

	@NotNull
	private Integer annee;

	public String getNumeroFiscal() {
		return numeroFiscal;
	}

	public void setNumeroFiscal(String numeroFiscal) {
		this.numeroFiscal = numeroFiscal;
	}

	public Integer getMontant() {
		return montant;
	}

	public void setMontant(Integer montant) {
		this.montant = montant;
	}

	public Integer getAnnee() {
		return annee;
	}

	public void setAnnee(Integer annee) {
		this.annee = annee;
	}

	@Override
	public String toString() {
		return "DuplicataDto [numeroFiscal=" + numeroFiscal + ", montant=" + montant + ", annee=" + annee + "]";
	}

}
