package com.formation.web;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.data.web.PagedModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

	// ---------- Socle REST (TP 02) ----------

	@GetMapping("/duplicatas")
	public List<Duplicata> listDuplicatas() {
		return duplicataService.listDuplicatas();
	}

	@GetMapping("/duplicata/{id}")
	public Duplicata getDuplicata(@PathVariable long id) {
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

	// ---------- TP 05 : Spring HATEOAS (les endpoints /api existants ne changent pas) ----------

	@GetMapping(value = "/hateoas/duplicatas/{id}", produces = MediaTypes.HAL_JSON_VALUE)
	public EntityModel<Duplicata> getDuplicataHateoas(@PathVariable long id) {
		Duplicata duplicata = duplicataService.getDuplicata(id);
		// TODO 3.1 : creer la ressource : EntityModel<Duplicata> model = EntityModel.of(duplicata);
		// TODO 3.2 : ajouter le lien self avec linkTo(methodOn(...)) vers cet endpoint (withSelfRel)
		// TODO 3.3 : ajouter le lien "duplicatas" vers listDuplicatas() (withRel("duplicatas"))
		EntityModel<Duplicata> model = null;
		return model;
	}

	// Collection hypermedia (fournie, demonstration du formateur)
	@GetMapping(value = "/hateoas/duplicatas", produces = MediaTypes.HAL_JSON_VALUE)
	public CollectionModel<EntityModel<Duplicata>> listDuplicatasHateoas() {
		List<EntityModel<Duplicata>> duplicatas = duplicataService.listDuplicatas().stream()
				.map(d -> EntityModel.of(d,
						linkTo(methodOn(DuplicataControlleur.class).getDuplicataHateoas(d.getId())).withSelfRel()))
				.toList();
		return CollectionModel.of(duplicatas,
				linkTo(methodOn(DuplicataControlleur.class).listDuplicatasHateoas()).withSelfRel());
	}

	// ---------- Exercices 1 et 2 : repository et methodes derivees ----------

	// sans parametre : nombre total ; avec min : nombre de duplicatas au-dessus de min
	@GetMapping("/duplicatas/count")
	public long count(@RequestParam(required = false) Integer min) {
		if (min == null) {
			return duplicataService.countDuplicatas();
		}
		return duplicataService.countByMontantSuperieur(min);
	}

	@GetMapping("/duplicatas/recherche/numero-fiscal")
	public List<Duplicata> rechercheNumeroFiscal(@RequestParam String numeroFiscal) {
		return duplicataService.findByNumeroFiscal(numeroFiscal);
	}

	@GetMapping("/duplicatas/recherche/annee-montant")
	public List<Duplicata> rechercheAnneeMontant(@RequestParam int annee, @RequestParam int min) {
		return duplicataService.findByAnneeEtMontant(annee, min);
	}

	// ---------- Exercice 4 A : pagination et tri ----------

	// PagedModel : representation simple et stable d'une Page (content + page)
	@GetMapping("/duplicatas/paging")
	public PagedModel<Duplicata> paging(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "id,asc") String sort) {
		return new PagedModel<>(duplicataService.findAllByPaging(page, size, sort));
	}

	// ---------- Exercice 3 : @Query ----------

	@GetMapping("/duplicatas/jpql")
	public List<Duplicata> jpql(@RequestParam int min) {
		return duplicataService.rechercherParMontant(min);
	}

	@GetMapping("/duplicatas/native")
	public List<Duplicata> nativeSql(@RequestParam int min) {
		return duplicataService.rechercherNative(min);
	}

	// Modification du montant (@Modifying) : conservee pour les TP suivants
	@PatchMapping("/duplicata/{id}/montant")
	public Duplicata modifierMontant(@PathVariable long id, @RequestParam int montant) {
		return duplicataService.modifierMontant(id, montant);
	}

}
