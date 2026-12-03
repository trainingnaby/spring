package com.formation.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Component
public class DuplicataCompteurListener {

	private final Counter compteur;

	public DuplicataCompteurListener(MeterRegistry meterRegistry) {
		this.compteur = meterRegistry.counter("duplicata.created");
	}

	@EventListener
	public void onDuplicataCreated(DuplicataCreatedEvent event) {
		compteur.increment();
		System.out.println("[Listener compteur] generations = " + (int) compteur.count() + ", thread = "
				+ Thread.currentThread().getName());
	}

}
