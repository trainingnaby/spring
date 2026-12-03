package com.formation.config;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.formation.domain.AppUser;
import com.formation.repository.AppUserRepository;

// Charge l'utilisateur depuis H2 ; le PasswordEncoder verifie ensuite le mot de passe.
// Volontairement sans @Component : le bean est declare dans SecurityConfig.
public class DatabaseUserDetailsService implements UserDetailsService {

	private final AppUserRepository appUserRepository;

	public DatabaseUserDetailsService(AppUserRepository appUserRepository) {
		this.appUserRepository = appUserRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) {
		AppUser appUser = appUserRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu"));
		// authorities : "ROLE_USER" ou "ROLE_ADMIN" (liste separee par des virgules)
		return User.withUsername(appUser.getUsername()).password(appUser.getPassword())
				.authorities(AuthorityUtils.commaSeparatedStringToAuthorityList(appUser.getAuthorities()))
				.disabled(appUser.getEnabled() == 0).build();
	}

}
