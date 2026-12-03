package com.formation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.formation.exception.UserException;
import com.formation.service.UserService;

// Test sans Spring : on cree le service avec "new"
class UserServiceTest {

	private final UserService userService = new UserService();

	@Test
	void utilisateurConnu() {
		assertEquals("alice", userService.findByNumeroFiscal("AAA").getUsername());
	}

	@Test
	void utilisateurInconnu() {
		assertThrows(UserException.class, () -> userService.findByNumeroFiscal("ZZZ"));
	}

}
