package com.formation.event;

// Uniquement l'identifiant : pas de donnee personnelle dans l'evenement
public record DuplicataCreatedEvent(String duplicataId) {
}
