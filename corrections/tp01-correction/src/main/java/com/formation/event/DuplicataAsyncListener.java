package com.formation.event;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

// Exercice 5 (complement) : listener lent, execute dans un autre thread grace a @Async
@Component
public class DuplicataAsyncListener {

	@Async
	@EventListener
	public void onDuplicataCreated(DuplicataCreatedEvent event) throws InterruptedException {
		System.out.println("[Listener async] debut, thread = " + Thread.currentThread().getName());
		Thread.sleep(1000);
		System.out.println("[Listener async] fin pour " + event.duplicataId());
	}

}
