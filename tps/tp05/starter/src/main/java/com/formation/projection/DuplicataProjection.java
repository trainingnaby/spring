package com.formation.projection;

import org.springframework.data.rest.core.config.Projection;

import com.formation.domain.Duplicata;

// Projection Spring Data REST : GET /data/duplicatas?projection=resume
@Projection(name = "resume", types = Duplicata.class)
public interface DuplicataProjection {

	String getNumeroFiscal();

	int getMontant();

}
