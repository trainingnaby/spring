package com.formation.web;

import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.formation.domain.DuplicataAudit;
import com.formation.dto.DuplicataDto;
import com.formation.service.DuplicataService;

import jakarta.validation.Valid;

// Demonstration du rollback : erreur volontaire reservee aux exercices en local (profil dev)
@RestController
@RequestMapping("/api/demo")
@Profile("dev")
public class DemoControlleur {

	private final DuplicataService duplicataService;

	public DemoControlleur(DuplicataService duplicataService) {
		this.duplicataService = duplicataService;
	}

	// Appel depuis un autre bean : il passe par le proxy Spring (donc par @Transactional)
	@PostMapping("/transactions/creation")
	public Object creation(@RequestBody @Valid DuplicataDto dto, @RequestParam(defaultValue = "false") boolean erreur) {
		return duplicataService.creerAvecAudit(dto.getNumeroFiscal(), dto.getMontant(), dto.getAnnee(), erreur);
	}

	@GetMapping("/compteurs")
	public Map<String, Long> compteurs() {
		return duplicataService.compteurs();
	}

	@GetMapping("/audits")
	public List<DuplicataAudit> audits() {
		return duplicataService.listAudits();
	}

}
