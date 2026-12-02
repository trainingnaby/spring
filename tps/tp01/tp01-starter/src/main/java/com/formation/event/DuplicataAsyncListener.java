package com.formation.event;

// Exercice 5 (complement) : listener lent
// TODO 5.4 : ajouter @Component, creer un duplicata et mesurer la duree de la requete
// TODO 5.5 : ajouter @EnableAsync sur Application et @Async sur la methode, puis comparer
public class DuplicataAsyncListener {

	// TODO 5.4 : en faire un listener (@EventListener)
	public void onDuplicataCreated(DuplicataCreatedEvent event) throws InterruptedException {
		System.out.println("[Listener async] debut, thread = " + Thread.currentThread().getName());
		Thread.sleep(1000);
		System.out.println("[Listener async] fin pour " + event.duplicataId());
	}

}
