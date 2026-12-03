package com.formation.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.formation.domain.Duplicata;
import com.formation.dto.DuplicataDto;
import com.formation.service.DuplicataService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class DuplicataControlleur {

	private final DuplicataService duplicataService;

	public DuplicataControlleur(DuplicataService duplicataService) {
		this.duplicataService = duplicataService;
	}

	@GetMapping("/duplicatas")
	public List<Duplicata> listDuplicatas() {
		return duplicataService.listDuplicatas();
	}

	// 404 : DuplicataException traitee par GestionnaireExceptions
	@GetMapping("/duplicata/{id}")
	public Duplicata getDuplicata(@PathVariable String id) {
		return duplicataService.getDuplicata(id);
	}

	@PostMapping("/duplicata/dto")
	public ResponseEntity<Duplicata> createDuplicataDto(@RequestBody @Valid DuplicataDto duplicataDto) {
		Duplicata duplicata = duplicataService.createDuplicata(duplicataDto.getNumeroFiscal(),
				duplicataDto.getMontant(), duplicataDto.getAnnee());
		URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/duplicata/{id}")
				.buildAndExpand(duplicata.getId()).toUri();
		return ResponseEntity.created(location).body(duplicata);
	}

}
