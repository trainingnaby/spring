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
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.formation.repository.AppUserRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	// Fourni : encode les mots de passe (BCrypt) et verifie ceux de la connexion
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Un seul UserDetailsService, partage par l'API (Basic) et le web (formulaire) : utilisateurs H2
	@Bean
	UserDetailsService userDetailsService(AppUserRepository appUserRepository) {
		return new DatabaseUserDetailsService(appUserRepository);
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

		// Exercice 1 (TODO 1.1) : regles les plus specifiques en premier
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.PATCH, "/api/duplicata/*/montant").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET, "/api/duplicatas/**", "/api/duplicata/*").hasAnyRole("USER", "ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/duplicata/dto").hasAnyRole("USER", "ADMIN")
				.requestMatchers("/api/users/**", "/api/user/**", "/api/demo/**").hasRole("ADMIN")
				.anyRequest().denyAll());

		// Exercice 1 (TODO 1.2)
		http.httpBasic(Customizer.withDefaults());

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
		// Exercice 3 (TODO 3.1)
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/error", "/web/access-denied").permitAll()
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				.requestMatchers(HttpMethod.GET, "/web/duplicatas").authenticated()
				.requestMatchers(HttpMethod.POST, "/web/**").hasRole("ADMIN")
				.anyRequest().denyAll());

		// Exercice 3 (TODO 3.2) : formulaire ; deconnexion par defaut : POST /logout (avec token CSRF), puis /login?logout
		http.formLogin(form -> form.defaultSuccessUrl("/web/duplicatas", true).permitAll());
		http.logout(Customizer.withDefaults());

		// CSRF reste actif ; page d'erreur 403 fournie
		http.exceptionHandling(e -> e.accessDeniedPage("/web/access-denied"));

		return http.build();
	}

}
