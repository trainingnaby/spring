package com.formation.domain;

// Document Elasticsearch : copie "pour la recherche" d'un Duplicata (H2 reste la source de verite)
// TODO 1.1 : declarer la classe comme document de l'index "duplicatas" (@Document)
public class DuplicataDocument {

	// TODO 1.2 : annoter l'identifiant avec @Id de Spring Data (pas celui de JPA) ; meme valeur que dans H2
	private long id;

	// TODO 1.3 : annoter chaque champ avec @Field : numeroFiscal = Keyword, montant = Integer, pdfUrl = Keyword, annee = Integer
	private String numeroFiscal;

	private Integer montant;

	private String pdfUrl;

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
