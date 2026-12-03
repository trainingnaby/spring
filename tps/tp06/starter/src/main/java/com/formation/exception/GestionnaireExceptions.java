package com.formation.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Ecoute les exceptions de tous les controlleurs et les transforme en reponses HTTP
@RestControllerAdvice
public class GestionnaireExceptions {

	@ExceptionHandler(UserException.class)
	public ProblemDetail handleUser(UserException ex) {
		return probleme(HttpStatus.NOT_FOUND, "Utilisateur introuvable",
				"Aucun utilisateur ne correspond au numéro fiscal fourni.");
	}

	@ExceptionHandler(DuplicataException.class)
	public ProblemDetail handleDuplicata(DuplicataException ex) {
		return probleme(HttpStatus.NOT_FOUND, "Duplicata introuvable",
				"Aucun duplicata ne correspond à l'identifiant fourni.");
	}

	@ExceptionHandler(MontantException.class)
	public ProblemDetail handleMontant(MontantException ex) {
		return probleme(HttpStatus.BAD_REQUEST, "Montant trop élevé", ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> erreurs = new LinkedHashMap<>();
		for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
			erreurs.put(erreur.getField(), erreur.getDefaultMessage());
		}
		ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, "Données invalides",
				"Champs invalides : " + String.join(", ", erreurs.keySet()));
		probleme.setProperty("erreurs", erreurs);
		return probleme;
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleConflit(DataIntegrityViolationException ex) {
		return probleme(HttpStatus.CONFLICT, "Conflit", "Une contrainte d'unicité est violée.");
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleJsonInvalide(HttpMessageNotReadableException ex) {
		return probleme(HttpStatus.BAD_REQUEST, "Corps de requête invalide",
				"Le corps de la requête n'est pas un JSON valide.");
	}

	private ProblemDetail probleme(HttpStatus status, String titre, String detail) {
		ProblemDetail probleme = ProblemDetail.forStatusAndDetail(status, detail);
		probleme.setTitle(titre);
		return probleme;
	}

}
