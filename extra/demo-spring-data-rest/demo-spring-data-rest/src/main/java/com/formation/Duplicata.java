package com.formation;

import jakarta.persistence.*;

@Entity
public class Duplicata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numeroFiscal;
    private Integer montant;
    private Integer annee;

    public Duplicata() {}

    public Duplicata(String numeroFiscal, Integer montant, Integer annee) {
        this.numeroFiscal = numeroFiscal;
        this.montant = montant;
        this.annee = annee;
    }

    public Long getId() { return id; }
    public String getNumeroFiscal() { return numeroFiscal; }
    public void setNumeroFiscal(String numeroFiscal) { this.numeroFiscal = numeroFiscal; }
    public Integer getMontant() { return montant; }
    public void setMontant(Integer montant) { this.montant = montant; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
}
