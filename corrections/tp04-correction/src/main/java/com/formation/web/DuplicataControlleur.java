package com.formation.web;

import java.net.URI;
import java.util.List;

import org.springframework.data.web.PagedModel;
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
import com.formation.domain.DuplicataDocument;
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

	// ---------- TP 04 : documents Elasticsearch ----------

	// 404 si le document n'existe pas (DuplicataException traitee par GestionnaireExceptions)
	@GetMapping("/duplicata/document/{id}")
	public DuplicataDocument getDocument(@PathVariable long id) {
		return duplicataService.getDocumentById(id);
	}

	@GetMapping("/duplicata/documents")
	public List<DuplicataDocument> getDocuments() {
		return duplicataService.getDocuments();
	}

	@GetMapping("/duplicata/documents/recherche/numero-fiscal")
	public List<DuplicataDocument> documentsParNumeroFiscal(@RequestParam String numeroFiscal) {
		return duplicataService.findDocumentsByNumeroFiscal(numeroFiscal);
	}

	@GetMapping("/duplicata/documents/recherche/montant")
	public List<DuplicataDocument> documentsParMontant(@RequestParam int min) {
		return duplicataService.findDocumentsByMontant(min);
	}

	// requete personnalisee (@Query JSON)
	@GetMapping("/duplicata/documents/query")
	public List<DuplicataDocument> documentsQuery(@RequestParam int min) {
		return duplicataService.rechercherDocumentsParMontant(min);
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
