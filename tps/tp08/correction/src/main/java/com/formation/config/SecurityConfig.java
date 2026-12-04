package com.formation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * DEMONSTRATION FORMATEUR : Spring Security reactif (fourni, aucun exercice).
 * Profil par defaut : tout est ouvert. Profil "secure" : HTTP Basic, sauf /api/demo/**.
 * Une seule chaine est active a la fois. CSRF est desactive par simplification : API locale testee avec Postman.
 * (HTTP Basic utilise depuis un navigateur peut presenter un risque CSRF.)
 */
@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ReactiveUserDetailsService (et non UserDetailsService) : alice / alice123, mot de passe stocke en BCrypt
	@Bean
	MapReactiveUserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		return new MapReactiveUserDetailsService(User.withUsername("alice")
				.password(passwordEncoder.encode("alice123"))
				.roles("USER")
				.build());
	}

	@Bean
	@Profile("!secure")
	SecurityWebFilterChain ouverte(ServerHttpSecurity http) {
		return http
				.csrf(csrf -> csrf.disable())
				.authorizeExchange(auth -> auth.anyExchange().permitAll())
				.build();
	}

	@Bean
	@Profile("secure")
	SecurityWebFilterChain securisee(ServerHttpSecurity http) {
		return http
				.csrf(csrf -> csrf.disable())
				.authorizeExchange(auth -> auth
						.pathMatchers("/api/demo/**").permitAll()
						.anyExchange().authenticated())
				.httpBasic(Customizer.withDefaults())
				.build();
	}
}
