package com.formation.event;

import org.springframework.stereotype.Component;

// TODO 8.2 : ajouter @ConditionalOnProperty sur la propriete duplicata.notification.enabled
@Component
public class DuplicataLogListener {

	// TODO 5.3 : faire de cette methode un listener (@EventListener)
	public void onDuplicataCreated(DuplicataCreatedEvent event) {
		System.out.println("[Listener log] duplicata " + event.duplicataId() + " cree, thread = "
				+ Thread.currentThread().getName());
	}

}
