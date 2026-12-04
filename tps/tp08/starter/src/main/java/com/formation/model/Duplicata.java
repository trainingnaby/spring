package com.formation.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("duplicata")
public class Duplicata {

	@Id
	private Long id;

	private String numeroFiscal;
	private Integer montant;
	private Integer annee;

	public Duplicata() {
	}

	public Duplicata(String numeroFiscal, Integer montant, Integer annee) {
		this.numeroFiscal = numeroFiscal;
		this.montant = montant;
		this.annee = annee;
	}

	public Duplicata(Long id, String numeroFiscal, Integer montant, Integer annee) {
		this(numeroFiscal, montant, annee);
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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
}
