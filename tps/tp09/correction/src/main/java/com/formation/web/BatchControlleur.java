package com.formation.web;

import java.util.List;
import java.util.Map;

import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.formation.model.Duplicata;

/** Endpoints de lancement et de consultation. Fourni entièrement. */
@RestController
@RequestMapping("/api")
public class BatchControlleur {

	private final BatchService service;

	public BatchControlleur(BatchService service) {
		this.service = service;
	}

	@PostMapping("/batch/export")
	public ExecutionDto exporter(@RequestParam(defaultValue = "1") long runId) throws Exception {
		return service.lancer("exportJob", runId, null);
	}

	@PostMapping("/batch/demo/sequential")
	public ExecutionDto sequentiel(@RequestParam(defaultValue = "1") long runId) throws Exception {
		return service.lancer("sequentialDemoJob", runId, null);
	}

	@PostMapping("/batch/demo/conditional")
	public ExecutionDto conditionnel(@RequestParam(defaultValue = "1") long runId,
			@RequestParam(defaultValue = "OK") String resultat) throws Exception {
		return service.lancer("conditionalDemoJob", runId, resultat);
	}

	@PostMapping("/batch/demo/parallel")
	public ExecutionDto parallele(@RequestParam(defaultValue = "1") long runId) throws Exception {
		return service.lancer("parallelDemoJob", runId, null);
	}

	@PostMapping("/batch/demo/retry")
	public ExecutionDto retry(@RequestParam(defaultValue = "1") long runId) throws Exception {
		return service.lancer("retryDemoJob", runId, null);
	}

	@PostMapping("/batch/demo/start")
	public ExecutionDto demarrerArretRedemarrage(@RequestParam(defaultValue = "1") long runId) throws Exception {
		return service.lancerAsync("stopRestartDemoJob", runId);
	}

	@GetMapping("/batch/executions/{executionId}")
	public ExecutionDto consulter(@PathVariable long executionId) throws Exception {
		return service.consulter(executionId);
	}

	@PostMapping("/batch/executions/{executionId}/stop")
	public ExecutionDto arreter(@PathVariable long executionId) throws Exception {
		return service.arreter(executionId);
	}

	@PostMapping("/batch/executions/{executionId}/restart")
	public ExecutionDto redemarrer(@PathVariable long executionId) throws Exception {
		return service.redemarrer(executionId);
	}

	@GetMapping("/duplicatas/count")
	public Map<String, Long> compter(@RequestParam(required = false) Integer montantMin) {
		return Map.of("count", service.compter(montantMin));
	}

	@GetMapping("/duplicatas")
	public List<Duplicata> premiers(@RequestParam(defaultValue = "10") int limit) {
		return service.premiers(limit);
	}

	// ---------- erreurs Spring Batch -> JSON lisible ----------

	@ExceptionHandler({ JobInstanceAlreadyCompleteException.class, JobExecutionAlreadyRunningException.class,
			JobRestartException.class, JobExecutionNotRunningException.class })
	public ResponseEntity<Map<String, String>> conflit(Exception e) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("erreur", e.getClass().getSimpleName(), "message", String.valueOf(e.getMessage())));
	}

	@ExceptionHandler({ NoSuchJobExecutionException.class, NoSuchJobException.class })
	public ResponseEntity<Map<String, String>> introuvable(Exception e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.of("erreur", e.getClass().getSimpleName(), "message", String.valueOf(e.getMessage())));
	}
}
