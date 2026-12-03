package com.formation.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.formation.domain.AppUser;
import com.formation.dto.UserDto;
import com.formation.projection.AppUserProjection;
import com.formation.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class UserControlleur {

	private final UserService userService;

	public UserControlleur(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/users")
	public List<AppUser> users() {
		return userService.findAllUsers();
	}

	// ---------- Exercice 4 B : projection ----------

	@GetMapping("/users/projections")
	public List<AppUserProjection> projections() {
		return userService.findAllProjections();
	}

	// 404 : UserException traitee par GestionnaireExceptions
	@GetMapping("/users/{numeroFiscal}")
	public AppUser user(@PathVariable String numeroFiscal) {
		return userService.findByNumeroFiscal(numeroFiscal);
	}

	@PostMapping("/user/dto")
	public ResponseEntity<AppUser> createUserDto(@RequestBody @Valid UserDto userDto) {
		AppUser user = userService.createUser(userDto.getNumeroFiscal(), userDto.getUsername(),
				userDto.getPassword());
		return ResponseEntity.status(HttpStatus.CREATED).body(user);
	}

}
