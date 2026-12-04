package com.formation.config;

import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.support.SimpleJobOperator;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.jdbc.core.RowMapper;

import com.formation.model.Duplicata;

/**
 * Infrastructure fournie (non modifiée par les stagiaires).
 * - jobLauncher (auto-configuré par Spring Boot) : synchrone, la requête HTTP attend la fin du job (import, export, retry).
 * - asyncJobLauncher : le job tourne dans un autre thread, la requête rend la main (démo arrêt/redémarrage).
 * - asyncJobOperator : JobOperator (stop, restart) branché sur le lanceur asynchrone.
 * Lancement asynchrone d'un Job et exécution parallèle de ses Steps sont deux choses différentes.
 */
@Configuration
public class BatchInfraConfig {

	/** Mapping SQL -> Java d'une ligne de la table DUPLICATA (fourni). */
	public static final RowMapper<Duplicata> DUPLICATA_ROW_MAPPER = (rs, n) -> new Duplicata(rs.getLong("id"),
			rs.getString("numero_fiscal"), rs.getInt("montant"), rs.getInt("annee"), rs.getString("pdf_url"));

	@Bean
	JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
		TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
		launcher.setJobRepository(jobRepository);
		launcher.setTaskExecutor(new SimpleAsyncTaskExecutor("batch-"));
		launcher.afterPropertiesSet();
		return launcher;
	}

	@Bean
	JobOperator asyncJobOperator(JobRepository jobRepository, JobExplorer jobExplorer, JobRegistry jobRegistry,
			@Qualifier("asyncJobLauncher") JobLauncher asyncJobLauncher) throws Exception {
		SimpleJobOperator operator = new SimpleJobOperator();
		operator.setJobRepository(jobRepository);
		operator.setJobExplorer(jobExplorer);
		operator.setJobRegistry(jobRegistry);
		operator.setJobLauncher(asyncJobLauncher);
		operator.afterPropertiesSet();
		return operator;
	}
}
