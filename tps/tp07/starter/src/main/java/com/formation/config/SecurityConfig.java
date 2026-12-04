package com.formation.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	// Fourni : encore utilise par la creation d'AppUser (donnees metier). Plus aucune authentification locale.
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ---------- Fourni : roles Keycloak (realm_access.roles) -> ROLE_USER / ROLE_ADMIN ----------

	private static List<GrantedAuthority> rolesKeycloak(Map<String, Object> claims) {
		List<GrantedAuthority> authorities = new ArrayList<>();
		if (claims != null && claims.get("realm_access") instanceof Map<?, ?> realmAccess
				&& realmAccess.get("roles") instanceof Collection<?> roles) {
			for (Object role : roles) {
				authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
			}
		}
		return authorities;
	}

	// API : roles lus dans le Access Token ; le nom du principal est preferred_username.
	// Volontairement pas un @Bean : il faut le brancher explicitement dans la chaine API (TODO 1).
	private static JwtAuthenticationConverter keycloakJwtConverter() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setPrincipalClaimName("preferred_username");
		converter.setJwtGrantedAuthoritiesConverter((Jwt jwt) -> rolesKeycloak(jwt.getClaims()));
		return converter;
	}

	// Web : roles lus dans l'ID Token ; les autorites OIDC standard sont conservees
	@Bean
	GrantedAuthoritiesMapper grantedAuthoritiesMapper() {
		return authorities -> {
			Set<GrantedAuthority> mapped = new HashSet<>(authorities);
			for (GrantedAuthority authority : authorities) {
				if (authority instanceof OidcUserAuthority oidcAuthority) {
					mapped.addAll(rolesKeycloak(oidcAuthority.getIdToken().getClaims()));
				}
			}
			return mapped;
		};
	}

	// Fourni : deconnexion OIDC (termine aussi la session SSO de Keycloak), puis retour sur l'application
	@Bean
	OidcClientInitiatedLogoutSuccessHandler oidcLogoutSuccessHandler(
			ClientRegistrationRepository clientRegistrationRepository) {
		OidcClientInitiatedLogoutSuccessHandler handler = new OidcClientInitiatedLogoutSuccessHandler(
				clientRegistrationRepository);
		handler.setPostLogoutRedirectUri("{baseUrl}/web/duplicatas");
		return handler;
	}

	// ---------- Chaine API : Bearer Token (JWT Keycloak), sans session ----------
	@Bean
	@Order(1)
	SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher("/api/**");

		// convertisseur de roles Keycloak fourni
		JwtAuthenticationConverter jwtAuthenticationConverter = keycloakJwtConverter();

		http.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.PATCH, "/api/duplicata/*/montant").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET, "/api/duplicatas/**", "/api/duplicata/*").hasAnyRole("USER", "ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/duplicata/dto").hasAnyRole("USER", "ADMIN")
				.requestMatchers("/api/users/**", "/api/user/**", "/api/demo/**").hasRole("ADMIN")
				.anyRequest().denyAll());

		// TODO 1 : activer le Resource Server JWT avec le convertisseur de roles fourni (l'API reste fermee sans lui) :
		//   http.oauth2ResourceServer(oauth2 -> oauth2
		//       .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// CSRF desactive sur cette chaine uniquement : le Bearer Token n'est pas envoye automatiquement par un navigateur
		http.csrf(csrf -> csrf.disable());

		return http.build();
	}

	// ---------- Chaine web : OpenID Connect, session HTTP et CSRF actives ----------
	@Bean
	@Order(2)
	SecurityFilterChain webSecurityFilterChain(HttpSecurity http,
			OidcClientInitiatedLogoutSuccessHandler oidcLogoutSuccessHandler) throws Exception {
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/oauth2/**", "/login/oauth2/**", "/error", "/web/access-denied")
				.permitAll()
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				.requestMatchers(HttpMethod.GET, "/web/duplicatas").authenticated()
				.requestMatchers(HttpMethod.POST, "/web/**").hasRole("ADMIN")
				.anyRequest().denyAll());

		// TODO 2 : activer OAuth2 Login (les routes web restent fermees sans lui) :
		//   http.oauth2Login(oauth2 -> oauth2.defaultSuccessUrl("/web/duplicatas", true));

		// deconnexion : POST /logout avec token CSRF, puis deconnexion OIDC
		http.logout(logout -> logout.logoutSuccessHandler(oidcLogoutSuccessHandler));

		http.exceptionHandling(e -> e.accessDeniedPage("/web/access-denied"));

		return http.build();
	}

}
