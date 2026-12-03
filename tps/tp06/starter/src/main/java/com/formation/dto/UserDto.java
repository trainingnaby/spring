package com.formation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Sert uniquement a recevoir le corps JSON de la requete
public class UserDto {

	@NotBlank
	private String numeroFiscal;

	@NotBlank
	private String username;

	@NotBlank
	@Size(min = 4)
	private String password;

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

	@Override
	public String toString() {
		return "UserDto [numeroFiscal=" + numeroFiscal + ", username=" + username + "]";
	}

}
