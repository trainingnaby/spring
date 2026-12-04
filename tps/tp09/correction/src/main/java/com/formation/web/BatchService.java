package com.formation.web;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.formation.config.BatchInfraConfig;
import com.formation.model.Duplicata;

/** Lancement et exploitation des jobs. Fourni entièrement. */
@Service
public class BatchService {

	private final Map<String, Job> jobs; // tous les Job du contexte, par nom de bean
	private final JobLauncher jobLauncher;
	private final JobLauncher asyncJobLauncher;
	private final JobOperator jobOperator;
	private final JobExplorer jobExplorer;
	private final JdbcTemplate jdbc;

	public BatchService(Map<String, Job> jobs, @Qualifier("jobLauncher") JobLauncher jobLauncher,
			@Qualifier("asyncJobLauncher") JobLauncher asyncJobLauncher,
			@Qualifier("asyncJobOperator") JobOperator jobOperator, JobExplorer jobExplorer, JdbcTemplate jdbc) {
		this.jobs = jobs;
		this.jobLauncher = jobLauncher;
		this.asyncJobLauncher = asyncJobLauncher;
		this.jobOperator = jobOperator;
		this.jobExplorer = jobExplorer;
		this.jdbc = jdbc;
	}

	// ---------- lancement ----------

	/** Paramètres identifiants : runId (et resultat pour le job conditionnel). Même job + mêmes paramètres = même JobInstance. */
	public ExecutionDto lancer(String nomJob, long runId, String resultat) throws Exception {
		return lancer(jobLauncher, nomJob, runId, resultat);
	}

	/** Lancement asynchrone : la réponse HTTP revient aussitôt, le job continue dans un autre thread. */
	public ExecutionDto lancerAsync(String nomJob, long runId) throws Exception {
		return lancer(asyncJobLauncher, nomJob, runId, null);
	}

	private ExecutionDto lancer(JobLauncher launcher, String nomJob, long runId, String resultat) throws Exception {
		Job job = jobs.get(nomJob);
		if (job == null) {
			throw new NoSuchJobException("Job inconnu : " + nomJob);
		}
		JobParametersBuilder builder = new JobParametersBuilder().addLong("runId", runId);
		if (resultat != null) {
			builder.addString("resultat", resultat);
		}
		JobParameters parametres = builder.toJobParameters();
		return decrire(launcher.run(job, parametres));
	}

	// ---------- exploitation ----------

	public ExecutionDto consulter(long executionId) throws NoSuchJobExecutionException {
		JobExecution execution = jobExplorer.getJobExecution(executionId);
		if (execution == null) {
			throw new NoSuchJobExecutionException("Aucune exécution " + executionId);
		}
		return decrire(execution);
	}

	/** Arrêt coopératif : le statut passe à STOPPING, le step s'arrête à la fin du chunk en cours. */
	public ExecutionDto arreter(long executionId) throws Exception {
		jobOperator.stop(executionId);
		return consulter(executionId);
	}

	/** Redémarrage : nouvelle JobExecution de la même JobInstance. */
	public ExecutionDto redemarrer(long executionId) throws Exception {
		return consulter(jobOperator.restart(executionId));
	}

	private ExecutionDto decrire(JobExecution e) {
		Map<String, String> params = e.getJobParameters().getParameters().entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, p -> String.valueOf(p.getValue().getValue())));
		List<ExecutionDto.StepDto> steps = e.getStepExecutions().stream().map(this::decrire).toList();
		return new ExecutionDto(e.getJobInstance().getJobName(), e.getId(), e.getJobInstance().getInstanceId(),
				e.getStatus().name(), e.getExitStatus().getExitCode(), String.valueOf(e.getStartTime()),
				String.valueOf(e.getEndTime()), params, steps);
	}

	private ExecutionDto.StepDto decrire(StepExecution s) {
		return new ExecutionDto.StepDto(s.getStepName(), s.getStatus().name(), s.getExitStatus().getExitCode(),
				s.getReadCount(), s.getWriteCount(), s.getFilterCount(), s.getCommitCount(), s.getRollbackCount(),
				s.getSkipCount());
	}

	// ---------- consultation des données ----------

	public long compter(Integer montantMin) {
		if (montantMin == null) {
			return jdbc.queryForObject("SELECT COUNT(*) FROM duplicata", Long.class);
		}
		return jdbc.queryForObject("SELECT COUNT(*) FROM duplicata WHERE montant > ?", Long.class, montantMin);
	}

	public List<Duplicata> premiers(int limit) {
		return jdbc.query("SELECT id, numero_fiscal, montant, annee, pdf_url FROM duplicata ORDER BY id LIMIT ?",
				BatchInfraConfig.DUPLICATA_ROW_MAPPER, limit);
	}
}
