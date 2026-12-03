package com.formation.service;

import java.time.Year;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;
import com.formation.domain.DuplicataAudit;
import com.formation.exception.DuplicataException;
import com.formation.exception.MontantException;
import com.formation.repository.DuplicataAuditRepository;
import com.formation.repository.DuplicataRepository;

@Service
public class DuplicataService {

	private final UserService userService;
	private final PdfUrlGenerator pdfUrlGenerator;
	private final DuplicataProperties properties;
	private final DuplicataRepository duplicataRepository;
	private final DuplicataAuditRepository duplicataAuditRepository;

	public DuplicataService(UserService userService, PdfUrlGenerator pdfUrlGenerator, DuplicataProperties properties,
			DuplicataRepository duplicataRepository, DuplicataAuditRepository duplicataAuditRepository) {
		this.userService = userService;
		this.pdfUrlGenerator = pdfUrlGenerator;
		this.properties = properties;
		this.duplicataRepository = duplicataRepository;
		this.duplicataAuditRepository = duplicataAuditRepository;
	}

	// ================= Exercice 1 : CRUD =================

	public List<Duplicata> listDuplicatas() {
		return duplicataRepository.findAll();
	}

	public Duplicata getDuplicata(long id) {
		return duplicataRepository.findById(id)
				.orElseThrow(() -> new DuplicataException("Duplica with  " + id + " not found !"));
	}

	public Duplicata createDuplicata(String numeroFiscal, int montant, int annee) {
		// UserException si le numero fiscal est inconnu
		userService.findByNumeroFiscal(numeroFiscal);

		if (montant > properties.getMontantMax()) {
			throw new MontantException("Le montant dépasse la limite autorisée (" + properties.getMontantMax() + ")");
		}

		Duplicata createdDuplicata = new Duplicata();
		createdDuplicata.setAnnee(Year.of(annee));
		createdDuplicata.setMontant(montant);
		createdDuplicata.setNumeroFiscal(numeroFiscal);

		// l'id est genere par la base : il faut sauvegarder avant de construire l'URL du PDF
		createdDuplicata = duplicataRepository.save(createdDuplicata);
		createdDuplicata.setPdfUrl(pdfUrlGenerator.genererUrl(createdDuplicata));
		return duplicataRepository.save(createdDuplicata);
	}

	public long countDuplicatas() {
		return duplicataRepository.count();
	}

	// ================= Exercice 2 : methodes derivees =================

	public List<Duplicata> findByNumeroFiscal(String numeroFiscal) {
		// TODO 2.2 : appeler duplicataRepository.findByNumeroFiscal(...)
		return List.of();
	}

	public long countByMontantSuperieur(int min) {
		// TODO 2.2 : appeler duplicataRepository.countByMontantGreaterThan(...)
		return 0;
	}

	public List<Duplicata> findByAnneeEtMontant(int annee, int min) {
		// TODO 2.2 : appeler duplicataRepository.findByAnneeAndMontantGreaterThan(Year.of(annee), min)
		return List.of();
	}

	// ================= Exercice 3 : @Query =================

	public List<Duplicata> rechercherParMontant(int min) {
		// TODO 3.2 : appeler duplicataRepository.rechercherParMontant(...)
		return List.of();
	}

	public List<Duplicata> rechercherNative(int min) {
		return duplicataRepository.rechercherNative(min);
	}

	// Modification du montant (@Modifying) : montree par le formateur, conservee pour les TP suivants
	@Transactional
	public Duplicata modifierMontant(long id, int montant) {
		if (montant <= 0) {
			throw new MontantException("Le montant doit être strictement positif");
		}
		if (montant > properties.getMontantMax()) {
			throw new MontantException("Le montant dépasse la limite autorisée (" + properties.getMontantMax() + ")");
		}
		int lignesModifiees = duplicataRepository.modifierMontant(id, montant);
		if (lignesModifiees == 0) {
			throw new DuplicataException("Duplica with  " + id + " not found !");
		}
		return getDuplicata(id);
	}

	// ================= Exercice 4 A : pagination et tri =================

	private static final List<String> CHAMPS_TRI = List.of("id", "montant", "annee");

	public Page<Duplicata> findAllByPaging(int page, int size, String sort) {
		int taille = Math.min(Math.max(size, 1), 20); // taille de page limitee a 20
		String[] morceaux = sort.split(",");
		String champ = CHAMPS_TRI.contains(morceaux[0]) ? morceaux[0] : "id"; // champs de tri autorises
		Sort.Direction sens = morceaux.length > 1 && morceaux[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC
				: Sort.Direction.ASC;
		Sort tri = Sort.by(sens, champ).and(Sort.by("id")); // l'id departage les montants egaux
		Pageable pageable = PageRequest.of(Math.max(page, 0), taille, tri);
		// TODO 4.1 : appeler duplicataRepository.findAll(pageable)
		return Page.empty(pageable);
	}

	// ================= Exercice 5 : transactions =================

	// Cree le duplicata puis enregistre l'audit CREATION (deux ecritures)
	// TODO 5.1 : ajouter @Transactional sur cette methode
	public Duplicata creerAvecAudit(String numeroFiscal, int montant, int annee, boolean erreur) {
		Duplicata duplicata = createDuplicata(numeroFiscal, montant, annee);
		duplicataAuditRepository.save(new DuplicataAudit(duplicata.getId(), "CREATION"));
		if (erreur) {
			throw new IllegalStateException("Erreur simulee apres les sauvegardes");
		}
		return duplicata;
	}

	public Map<String, Long> compteurs() {
		return Map.of("duplicatas", duplicataRepository.count(), "audits", duplicataAuditRepository.count());
	}

	public List<DuplicataAudit> listAudits() {
		return duplicataAuditRepository.findAll();
	}

}
