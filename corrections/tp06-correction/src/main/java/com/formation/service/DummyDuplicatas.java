package com.formation.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.formation.domain.Addresse;
import com.formation.domain.AppUser;
import com.formation.repository.AppUserRepository;

// Donnees de demonstration deterministes : 5 utilisateurs, 30 duplicatas
@Component
public class DummyDuplicatas implements CommandLineRunner {

	// proprietaire de chacun des 30 duplicatas (1 a 5) : 10, 8, 6, 4 puis 2 duplicatas
	private static final int[] PROPRIETAIRES = { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
			4, 4, 4, 4, 5, 5 };

	// montant de chacun des 30 duplicatas (entre 500 et 15000, avec des valeurs egales a 4500)
	private static final int[] MONTANTS = { 2000, 4500, 8200, 12500, 700, 15000, 3100, 4500, 9800, 1500, 6400, 2000,
			11000, 500, 4900, 7300, 13200, 3800, 5600, 10400, 4500, 2600, 8900, 14100, 3300, 5200, 9100, 1200, 6800,
			4100 };

	private final AppUserRepository appUserRepository;
	private final DuplicataService duplicataService;
	private final PasswordEncoder passwordEncoder;

	public DummyDuplicatas(AppUserRepository appUserRepository, DuplicataService duplicataService,
			PasswordEncoder passwordEncoder) {
		this.appUserRepository = appUserRepository;
		this.duplicataService = duplicataService;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		creerUser(1, "alice", "ROLE_USER", "Paris", 75001, "rue de Rivoli", 10);
		creerUser(2, "bob", "ROLE_USER", "Lyon", 69001, "rue de la Republique", 25);
		creerUser(3, "claire", "ROLE_USER", "Nantes", 44000, "quai de la Fosse", 3);
		creerUser(4, "david", "ROLE_USER", "Lille", 59000, "rue Nationale", 42);
		creerUser(5, "emma", "ROLE_ADMIN", "Bordeaux", 33000, "cours de l'Intendance", 7);

		// l'annee diminue pour chaque duplicata d'un meme utilisateur : 2024, 2023, 2022...
		int[] dejaCrees = new int[6];
		for (int i = 0; i < PROPRIETAIRES.length; i++) {
			int proprietaire = PROPRIETAIRES[i];
			int annee = 2024 - dejaCrees[proprietaire]++;
			duplicataService.createDuplicata(numeroFiscal(proprietaire), MONTANTS[i], annee);
		}
	}

	private String numeroFiscal(int numero) {
		return "100000000000" + numero;
	}

	private void creerUser(int numero, String username, String authorities, String ville, int codePostal, String rue,
			int numeroRue) {
		Addresse addresse = new Addresse();
		addresse.setVille(ville);
		addresse.setCodePostal(codePostal);
		addresse.setRue(rue);
		addresse.setNumero(numeroRue);

		AppUser user = new AppUser();
		user.setNumeroFiscal(numeroFiscal(numero));
		user.setUsername(username);
		// mots de passe pedagogiques (nom + 123), encodes en BCrypt
		user.setPassword(passwordEncoder.encode(username + "123"));
		user.setAuthorities(authorities);
		user.setEnabled(1);
		user.setAddresse(addresse); // sauvegardee en cascade avec l'utilisateur
		appUserRepository.save(user);
	}

}
