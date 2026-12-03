package com.formation.projection;

// Projection par interface : seules ces deux colonnes sont lues
public interface AppUserProjection {

	String getNumeroFiscal();

	String getUsername();

}
