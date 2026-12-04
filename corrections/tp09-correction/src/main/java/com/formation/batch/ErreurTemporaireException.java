package com.formation.batch;

/** Erreur simulée considérée comme temporaire : Spring Batch peut réessayer (démonstration retry). */
public class ErreurTemporaireException extends RuntimeException {

	public ErreurTemporaireException(String message) {
		super(message);
	}
}
