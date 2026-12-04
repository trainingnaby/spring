package com.formation.model;

public class Duplicata {

	private Long id;
	private String numeroFiscal;
	private Integer montant;
	private Integer annee;
	private String pdfUrl;

	public Duplicata() {
	}

	public Duplicata(String numeroFiscal, Integer montant, Integer annee, String pdfUrl) {
		this.numeroFiscal = numeroFiscal;
		this.montant = montant;
		this.annee = annee;
		this.pdfUrl = pdfUrl;
	}

	public Duplicata(Long id, String numeroFiscal, Integer montant, Integer annee, String pdfUrl) {
		this(numeroFiscal, montant, annee, pdfUrl);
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

	public String getPdfUrl() {
		return pdfUrl;
	}

	public void setPdfUrl(String pdfUrl) {
		this.pdfUrl = pdfUrl;
	}
}
