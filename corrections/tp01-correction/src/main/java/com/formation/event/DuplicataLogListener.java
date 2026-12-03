package com.formation.event;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "duplicata.notification.enabled", havingValue = "true")
public class DuplicataLogListener {

	@EventListener
	public void onDuplicataCreated(DuplicataCreatedEvent event) {
		System.out.println("[Listener log] duplicata " + event.duplicataId() + " cree, thread = "
				+ Thread.currentThread().getName());
	}

}
