package com.formation.service;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.formation.aop.Chronometre;
import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;
import com.formation.event.DuplicataCreatedEvent;
import com.formation.exception.DuplicataException;

@Service
public class DuplicataService {

	private final UserService userService;
	private final PdfUrlGenerator pdfUrlGenerator;
	private final DuplicataProperties properties;
	private final ApplicationEventPublisher eventPublisher;

	List<Duplicata> duplicatas = new CopyOnWriteArrayList<>();

	//@Autowired /// non nécessaire depuis Spring 4.3 si la classe n'a qu'un seul constructeur
	public DuplicataService(UserService userService, PdfUrlGenerator pdfUrlGenerator,
			DuplicataProperties properties, ApplicationEventPublisher eventPublisher) {
		this.userService = userService;
		this.pdfUrlGenerator = pdfUrlGenerator;
		this.properties = properties;
		this.eventPublisher = eventPublisher;
	}
	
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

	@Chronometre
	public Duplicata createDuplicata(String numeroFiscal, int montant, int annee) {
		// UserException si le numero fiscal est inconnu
		userService.findByNumeroFiscal(numeroFiscal);

		if (montant > properties.getMontantMax()) {
			throw new DuplicataException("Montant trop eleve, maximum autorise : " + properties.getMontantMax());
		}

		Duplicata createdDuplicata = new Duplicata();
		String randomId = UUID.randomUUID().toString();

		createdDuplicata.setId(randomId);
		createdDuplicata.setAnnee(Year.of(annee));
		createdDuplicata.setMontant(montant);
		createdDuplicata.setNumeroFiscal(numeroFiscal);
		createdDuplicata.setPdfUrl(pdfUrlGenerator.genererUrl(createdDuplicata));

		this.duplicatas.add(createdDuplicata);

		System.out.println("[Service] duplicata cree, thread = " + Thread.currentThread().getName());
		eventPublisher.publishEvent(new DuplicataCreatedEvent(randomId));

		return createdDuplicata;

	}

}
