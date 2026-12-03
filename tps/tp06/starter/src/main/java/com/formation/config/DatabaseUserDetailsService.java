package com.formation.config;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.formation.domain.AppUser;
import com.formation.repository.AppUserRepository;

// Charge l'utilisateur depuis H2 ; le PasswordEncoder verifie ensuite le mot de passe.
// Volontairement sans @Component : le bean est declare dans SecurityConfig (TODO 2.3).
public class DatabaseUserDetailsService implements UserDetailsService {

	private final AppUserRepository appUserRepository;

	public DatabaseUserDetailsService(AppUserRepository appUserRepository) {
		this.appUserRepository = appUserRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) {
		// TODO 2.1 : chercher l'utilisateur avec findByUsername ; sinon lever UsernameNotFoundException
		// TODO 2.2 : construire le UserDetails : User.withUsername(...).password(...).authorities(...).disabled(...).build()
		//  - authorities : "ROLE_USER" ou "ROLE_ADMIN" (AuthorityUtils.commaSeparatedStringToAuthorityList)
		//  - disabled : l'attribut enabled vaut 0
		throw new UsernameNotFoundException("TODO 2.1");
	}

}
