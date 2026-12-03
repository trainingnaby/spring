package com.formation.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

// Document Elasticsearch : copie "pour la recherche" d'un Duplicata (H2 reste la source de verite)
@Document(indexName = "duplicatas")
public class DuplicataDocument {

	// meme identifiant que le duplicata enregistre dans H2
	@Id
	private long id;

	// Keyword : valeur exacte, non analysee (contrairement a Text)
	@Field(type = FieldType.Keyword)
	private String numeroFiscal;

	@Field(type = FieldType.Integer)
	private Integer montant;

	@Field(type = FieldType.Keyword)
	private String pdfUrl;

	// Integer plutot que Year : evite un convertisseur ; l'entite JPA garde son type Year
	@Field(type = FieldType.Integer)
	private Integer annee;

	public DuplicataDocument() {
	}

	public DuplicataDocument(long id, String numeroFiscal, Integer montant, String pdfUrl, Integer annee) {
		this.id = id;
		this.numeroFiscal = numeroFiscal;
		this.montant = montant;
		this.pdfUrl = pdfUrl;
		this.annee = annee;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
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

	public String getPdfUrl() {
		return pdfUrl;
	}

	public void setPdfUrl(String pdfUrl) {
		this.pdfUrl = pdfUrl;
	}

	public Integer getAnnee() {
		return annee;
	}

	public void setAnnee(Integer annee) {
		this.annee = annee;
	}

	@Override
	public String toString() {
		return "DuplicataDocument [id=" + id + ", numeroFiscal=" + numeroFiscal + ", montant=" + montant + ", pdfUrl="
				+ pdfUrl + ", annee=" + annee + "]";
	}

}
