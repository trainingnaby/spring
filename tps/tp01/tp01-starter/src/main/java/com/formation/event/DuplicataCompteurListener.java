package com.formation.event;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

@Component
public class DuplicataCompteurListener {

	// TODO 9.2 : remplacer ce compteur par un compteur Micrometer "duplicata.created"
	// (injecter MeterRegistry par constructeur)
	private final AtomicInteger compteur = new AtomicInteger();

	// TODO 5.3 : faire de cette methode un listener (@EventListener)
	public void onDuplicataCreated(DuplicataCreatedEvent event) {
		System.out.println("[Listener compteur] generations = " + compteur.incrementAndGet() + ", thread = "
				+ Thread.currentThread().getName());
	}

}
