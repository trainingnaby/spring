package com.formation;

import org.springframework.data.rest.core.config.Projection;

@Projection(name = "resume", types = Duplicata.class)
public interface DuplicataResume {
    String getNumeroFiscal();
    Integer getMontant();
}
