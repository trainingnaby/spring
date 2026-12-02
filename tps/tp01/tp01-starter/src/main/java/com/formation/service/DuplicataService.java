package com.formation.service;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.formation.domain.Duplicata;
import com.formation.exception.DuplicataException;

@Service
public class DuplicataService {

	// TODO 1.1 : remplacer @Autowired sur l'attribut par une injection par constructeur
	@Autowired
	private UserService userService;

	// TODO 2.1 : injecter PdfUrlGenerator (par constructeur)
	// TODO 2.5 : essayer @Qualifier sur ce parametre du constructeur
	// TODO 3.3 : injecter aussi DuplicataProperties (par constructeur)
	// TODO 5.1 : injecter aussi ApplicationEventPublisher (par constructeur)

	List<Duplicata> duplicatas = new CopyOnWriteArrayList<>();

	public List<Duplicata> listDuplicatas() {
		return duplicatas;
	}

	public void supprimerDuplicata() {

	}

	public Duplicata getDuplicata(String id) {
		for (Duplicata currentDuplicata : duplicatas) {
			if (currentDuplicata.getId().equals(id)) {
				return currentDuplicata;
			}
		}
		throw new DuplicataException("Duplica with  " + id + "not found !");
	}

	// TODO 6.3 : ajouter @Chronometre sur cette methode
	public Duplicata createDuplicata(String numeroFiscal, int montant, int annee) {
		// UserException si le numero fiscal est inconnu
		userService.findByNumeroFiscal(numeroFiscal);

		// TODO 3.3 : lever DuplicataException si montant > montantMax

		Duplicata createdDuplicata = new Duplicata();
		String randomId = UUID.randomUUID().toString();

		createdDuplicata.setId(randomId);
		createdDuplicata.setAnnee(Year.of(annee));
		createdDuplicata.setMontant(montant);
		createdDuplicata.setNumeroFiscal(numeroFiscal);
		// TODO 2.1 : remplacer cette URL construite "en dur" par pdfUrlGenerator.genererUrl(...)
		createdDuplicata.setPdfUrl("http://localhost:8080/documents/" + randomId + ".pdf");

		this.duplicatas.add(createdDuplicata);

		// TODO 5.2 : afficher le nom du thread courant (Thread.currentThread().getName())
		// TODO 5.1 : publier un DuplicataCreatedEvent avec l'id du duplicata

		return createdDuplicata;

	}

}
