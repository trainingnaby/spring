package com.formation.config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;

/** Chargement des duplicatas dans H2 au démarrage (fourni, hors Spring Batch). Idempotent : sans effet si la table est remplie. */
@Configuration
public class DonneesInitiales {

	private static final Logger log = LoggerFactory.getLogger(DonneesInitiales.class);

	@Bean
	ApplicationRunner chargerDuplicatas(JdbcTemplate jdbc, @Value("${tp.init.fichier}") Resource fichier) {
		return args -> {
			Long existants = jdbc.queryForObject("SELECT COUNT(*) FROM duplicata", Long.class);
			if (existants != null && existants > 0) {
				log.info("{} duplicatas déjà présents : aucun chargement", existants);
				return;
			}
			List<Object[]> lignes = new ArrayList<>();
			try (BufferedReader in = new BufferedReader(new InputStreamReader(fichier.getInputStream(), StandardCharsets.UTF_8))) {
				in.readLine(); // en-tête : numeroFiscal,montant,pdfUrl,annee
				String ligne;
				while ((ligne = in.readLine()) != null) {
					if (ligne.isBlank()) {
						continue;
					}
					String[] c = ligne.split(",");
					lignes.add(new Object[] { c[0], Integer.parseInt(c[1]), Integer.parseInt(c[3]), c[2] });
				}
			}
			jdbc.batchUpdate("INSERT INTO duplicata (numero_fiscal, montant, annee, pdf_url) VALUES (?, ?, ?, ?)", lignes);
			log.info("{} duplicatas chargés depuis {}", lignes.size(), fichier.getFilename());
		};
	}
}
