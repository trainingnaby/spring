package com.formation.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.formation.repository.AppUserRepository;

@Configuration
// TODO 4.1 : activer la securite des methodes avec @EnableMethodSecurity
public class SecurityConfig {

	// Fourni : encode les mots de passe (BCrypt) et verifie ceux de la connexion
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Exercice 1 : deux utilisateurs en memoire (alice USER, emma ADMIN)
	// TODO 2.3 : remplacer ce bean par un bean qui retourne new DatabaseUserDetailsService(appUserRepository)
	// (ajouter le parametre AppUserRepository). Il ne doit rester qu'un seul UserDetailsService.
	@Bean
	UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		UserDetails alice = User.withUsername("alice").password(passwordEncoder.encode("alice123")).roles("USER")
				.build();
		UserDetails emma = User.withUsername("emma").password(passwordEncoder.encode("emma123")).roles("ADMIN")
				.build();
		return new InMemoryUserDetailsManager(alice, emma);
	}

	// ---------- Console H2 (profil dev uniquement, reservee a ADMIN) : fourni ----------
	@Bean
	@Order(0)
	@Profile("dev")
	SecurityFilterChain h2ConsoleSecurityFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher(PathRequest.toH2Console());
		http.authorizeHttpRequests(auth -> auth.anyRequest().hasRole("ADMIN"));
		http.httpBasic(Customizer.withDefaults());
		// exceptions limitees a la console H2 : pas de CSRF sur ses formulaires, frames de meme origine
		http.csrf(csrf -> csrf.ignoringRequestMatchers(PathRequest.toH2Console()));
		http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
		return http.build();
	}

	// ---------- Chaine API : HTTP Basic, sans session ----------
	@Bean
	@Order(1)
	SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher("/api/**");

		// TODO 1.1 : remplacer la regle provisoire ci-dessous (authenticated) par des regles par URL et methode HTTP,
		// les plus specifiques en premier (requestMatchers) :
		//  - PATCH /api/duplicata/*/montant                    : ADMIN
		//  - GET /api/duplicatas/** et GET /api/duplicata/*    : USER ou ADMIN
		//  - POST /api/duplicata/dto                           : USER ou ADMIN
		//  - /api/users/**, /api/user/**, /api/demo/**         : ADMIN
		//  - tout le reste                                     : refuse (denyAll)
		http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated());

		// TODO 1.2 : activer HTTP Basic : http.httpBasic(Customizer.withDefaults());

		// Pas de session d'authentification : les identifiants sont renvoyes a chaque requete
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// CSRF desactive sur cette chaine uniquement (API pedagogique appelee par Postman).
		// STATELESS ne suffit pas a supprimer le risque : un navigateur peut renvoyer HTTP Basic automatiquement.
		http.csrf(csrf -> csrf.disable());

		return http.build();
	}

	// ---------- Chaine web : formulaire, session HTTP et CSRF actives ----------
	@Bean
	@Order(2)
	SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
		// TODO 3.1 : remplacer la regle provisoire ci-dessous (/error reste accessible : sinon les 401 de l'API deviennent des 403) par :
		//  - /login, /error, /web/access-denied et les ressources statiques : sans authentification
		//    (PathRequest.toStaticResources().atCommonLocations())
		//  - GET /web/duplicatas : utilisateur authentifie
		//  - POST /web/** : ADMIN
		//  - tout le reste : refuse
		http.authorizeHttpRequests(auth -> auth.requestMatchers("/error").permitAll().anyRequest().authenticated());

		// TODO 3.2 : activer le formulaire de connexion :
		//   http.formLogin(form -> form.defaultSuccessUrl("/web/duplicatas", true).permitAll());
		// et activer la deconnexion par defaut (POST /logout, puis /login?logout) :
		//   http.logout(Customizer.withDefaults());

		// CSRF reste actif ; page d'erreur 403 fournie
		http.exceptionHandling(e -> e.accessDeniedPage("/web/access-denied"));

		return http.build();
	}

}
