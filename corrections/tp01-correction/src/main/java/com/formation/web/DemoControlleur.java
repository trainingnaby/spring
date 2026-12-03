package com.formation.web;

import java.util.List;
import java.util.Map;

import org.springframework.aop.support.AopUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.formation.demo.ChronometreDemo;
import com.formation.demo.GenerationDemo;
import com.formation.demo.ScopesDemo;
import com.formation.domain.AppUser;
import com.formation.domain.Duplicata;
import com.formation.exception.DuplicataException;
import com.formation.exception.UserException;
import com.formation.service.DuplicataService;
import com.formation.service.PdfUrlGenerator;
import com.formation.service.UserService;

@RestController
@RequestMapping("/api")
public class DemoControlleur {

	private final UserService userService;
	private final DuplicataService duplicataService;
	private final PdfUrlGenerator generateur;
	private final ScopesDemo scopesDemo;
	private final ChronometreDemo chronometreDemo;
	private final GenerationDemo generationDemo;

	public DemoControlleur(UserService userService, DuplicataService duplicataService,
			PdfUrlGenerator generateur, ScopesDemo scopesDemo, ChronometreDemo chronometreDemo,
			GenerationDemo generationDemo) {
		this.userService = userService;
		this.duplicataService = duplicataService;
		this.generateur = generateur;
		this.scopesDemo = scopesDemo;
		this.chronometreDemo = chronometreDemo;
		this.generationDemo = generationDemo;
	}

	// ---------- Fonctionnalites de base ----------

	@GetMapping("/users")
	public List<AppUser> users() {
		return userService.findAllUsers();
	}

	@GetMapping("/users/{numeroFiscal}")
	public AppUser user(@PathVariable String numeroFiscal) {
		return userService.findByNumeroFiscal(numeroFiscal);
	}

	@GetMapping("/duplicatas")
	public List<Duplicata> duplicatas() {
		return duplicataService.listDuplicatas();
	}

	// Le corps JSON est un Duplicata : seuls numeroFiscal, montant et annee sont utilises
	@PostMapping("/duplicatas")
	public Duplicata creerDuplicata(@RequestBody Duplicata demande) {
		return duplicataService.createDuplicata(demande.getNumeroFiscal(), demande.getMontant(),
				demande.getAnnee().getValue());
	}

	// ---------- Demonstrations ----------

	@GetMapping("/demo/scopes")
	public Map<String, String> scopes() {
		return scopesDemo.comparer();
	}

	@GetMapping("/demo/proxy")
	public String proxy() {
		return "ChronometreDemo est un proxy : " + AopUtils.isAopProxy(chronometreDemo) + " ("
				+ chronometreDemo.getClass().getSimpleName() + ")";
	}

	@GetMapping("/demo/direct")
	public String direct() {
		return chronometreDemo.calculer();
	}

	@GetMapping("/demo/interne")
	public String interne() {
		return chronometreDemo.appelInterne();
	}

	@GetMapping("/demo/corrige")
	public String corrige() {
		return generationDemo.deleguer();
	}

	@GetMapping("/demo/generateur")
	public String generateur() {
		return generateur.getClass().getSimpleName();
	}

	// Gestion d'erreur minimale : message en clair avec le statut 400
	@ExceptionHandler({ UserException.class, DuplicataException.class })
	public ResponseEntity<String> erreurMetier(RuntimeException e) {
		return ResponseEntity.badRequest().body(e.getMessage());
	}

}
