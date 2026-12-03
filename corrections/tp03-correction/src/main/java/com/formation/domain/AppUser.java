package com.formation.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class AppUser {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long id;
	@Column(unique = true)
	private String numeroFiscal;
	private String username;
	// jamais renvoye dans les reponses JSON, mais accepte en entree
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password;
	private String authorities;
	private int enabled;
	// relation OneToOne unidirectionnelle
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "id_addresse", referencedColumnName = "id_addresse")
	private Addresse addresse;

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

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getAuthorities() {
		return authorities;
	}

	public void setAuthorities(String authorities) {
		this.authorities = authorities;
	}

	public int getEnabled() {
		return enabled;
	}

	public void setEnabled(int enabled) {
		this.enabled = enabled;
	}

	public Addresse getAddresse() {
		return addresse;
	}

	public void setAddresse(Addresse addresse) {
		this.addresse = addresse;
	}

	// le mot de passe n'est volontairement pas affiche
	@Override
	public String toString() {
		return "AppUser [id=" + id + ", numeroFiscal=" + numeroFiscal + ", username=" + username + ", authorities="
				+ authorities + ", enabled=" + enabled + ", addresse=" + addresse + "]";
	}

}
