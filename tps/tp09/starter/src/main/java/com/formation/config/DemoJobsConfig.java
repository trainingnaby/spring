package com.formation.config;

import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.formation.batch.ErreurTemporaireException;
import com.formation.model.Duplicata;

/**
 * DÉMONSTRATIONS FORMATEUR : entièrement fournies, indépendantes du TP d'export.
 * D1 séquentiel, D2 conditionnel, D3 parallèle, D4 retry, D5 arrêt et redémarrage.
 */
@Configuration
public class DemoJobsConfig {

	private static final Logger log = LoggerFactory.getLogger(DemoJobsConfig.class);

	// ======================= D1 : Tasklet et Steps séquentiels =======================

	@Bean
	Step preparationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("preparationStep", jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D1] Préparation du traitement");
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Step traitementStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("traitementStep", jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D1] Traitement des données");
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Step finalisationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("finalisationStep", jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D1] Finalisation du traitement");
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Job sequentialDemoJob(JobRepository jobRepository, Step preparationStep, Step traitementStep, Step finalisationStep) {
		return new JobBuilder("sequentialDemoJob", jobRepository)
				.start(preparationStep)
				.next(traitementStep)
				.next(finalisationStep)
				.build();
	}

	// ======================= D2 : Steps conditionnels =======================

	/** Le paramètre « resultat » (OK ou KO) fixe l'ExitStatus du Step : "COMPLETED" ou "KO". Le BatchStatus reste COMPLETED. */
	@Bean
	@StepScope
	Tasklet verificationTasklet(@Value("#{jobParameters['resultat']}") String resultat) {
		return (contribution, chunkContext) -> {
			log.info("[D2] Vérification : résultat demandé = {}", resultat);
			if ("KO".equals(resultat)) {
				contribution.setExitStatus(new ExitStatus("KO"));
			}
			return RepeatStatus.FINISHED;
		};
	}

	@Bean
	Step verificationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, Tasklet verificationTasklet) {
		return new StepBuilder("verificationStep", jobRepository).tasklet(verificationTasklet, transactionManager).build();
	}

	@Bean
	Step traitementNominalStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("traitementNominalStep", jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D2] Chemin NOMINAL : traitement");
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Step erreurStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("erreurStep", jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D2] Chemin ALTERNATIF : gestion de l'erreur");
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Job conditionalDemoJob(JobRepository jobRepository, Step verificationStep, Step traitementNominalStep, Step erreurStep) {
		return new JobBuilder("conditionalDemoJob", jobRepository)
				.start(verificationStep).on("KO").to(erreurStep)
				.from(verificationStep).on("*").to(traitementNominalStep)
				.end()
				.build();
	}

	// ======================= D3 : Steps parallèles =======================

	private Step stepParallele(String nom, JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder(nom, jobRepository).tasklet((contribution, chunkContext) -> {
			log.info("[D3] {} DÉBUT {} thread={}", nom, LocalTime.now(), Thread.currentThread().getName());
			Thread.sleep(2000); // délai artificiel : rend le chevauchement visible
			log.info("[D3] {} FIN   {} thread={}", nom, LocalTime.now(), Thread.currentThread().getName());
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
	}

	@Bean
	Job parallelDemoJob(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		Flow flowA = new FlowBuilder<Flow>("flowA").start(stepParallele("stepA", jobRepository, transactionManager)).build();
		Flow flowB = new FlowBuilder<Flow>("flowB").start(stepParallele("stepB", jobRepository, transactionManager)).build();
		Flow flowsEnParallele = new FlowBuilder<Flow>("flowsEnParallele")
				.split(new SimpleAsyncTaskExecutor("flow-"))
				.add(flowA, flowB)
				.build();
		return new JobBuilder("parallelDemoJob", jobRepository).start(flowsEnParallele).end().build();
	}

	// ======================= D4 : Retry =======================

	/** @StepScope : une nouvelle instance par exécution, donc l'erreur se reproduit à chaque lancement (déterministe). */
	@Bean
	@StepScope
	RetryProcessor retryProcessor() {
		return new RetryProcessor();
	}

	static class RetryProcessor implements ItemProcessor<String, String> {
		private int tentativesSurElement3 = 0;

		@Override
		public String process(String element) {
			log.info("[D4] Traitement de l'élément {}", element);
			if (element.equals("3")) {
				tentativesSurElement3++;
				if (tentativesSurElement3 == 1) {
					log.warn("[D4] Erreur temporaire simulée");
					throw new ErreurTemporaireException("Erreur temporaire simulée sur l'élément 3");
				}
				log.info("[D4] Nouvelle tentative (n°{}) pour l'élément 3", tentativesSurElement3);
			}
			log.info("[D4] Traitement réussi : élément {}", element);
			return element;
		}
	}

	@Bean
	Step retryStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, RetryProcessor retryProcessor) {
		return new StepBuilder("retryStep", jobRepository)
				.<String, String>chunk(2, transactionManager)
				.reader(new ListItemReader<>(List.of("1", "2", "3", "4", "5")))
				.processor(retryProcessor)
				.writer(elements -> log.info("[D4] Écriture du chunk : {}", elements.getItems()))
				.faultTolerant()
				.retry(ErreurTemporaireException.class)
				.retryLimit(3)
				.build();
	}

	@Bean
	Job retryDemoJob(JobRepository jobRepository, Step retryStep) {
		return new JobBuilder("retryDemoJob", jobRepository).start(retryStep).build();
	}

	// ======================= D5 : Arrêt et redémarrage =======================
	// 30 duplicatas lus par chunks de 5, avec un délai artificiel : le job dure environ 20 secondes.
	// Le reader JDBC sauvegarde sa position dans l'ExecutionContext : le redémarrage reprend au dernier chunk validé.

	@Bean
	JdbcCursorItemReader<Duplicata> stopDemoReader(javax.sql.DataSource dataSource) {
		return new JdbcCursorItemReaderBuilder<Duplicata>()
				.name("stopDemoReader")
				.dataSource(dataSource)
				.sql("SELECT id, numero_fiscal, montant, annee, pdf_url FROM duplicata ORDER BY id LIMIT 30")
				.rowMapper(BatchInfraConfig.DUPLICATA_ROW_MAPPER)
				.build();
	}

	@Bean
	ItemProcessor<Duplicata, Duplicata> stopDemoProcessor(@Value("${tp.demo.delai-ms}") long delaiMs) {
		return duplicata -> {
			Thread.sleep(delaiMs); // délai artificiel : laisse le temps de demander l'arrêt
			return duplicata;
		};
	}

	@Bean
	Step stopRestartStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			JdbcCursorItemReader<Duplicata> stopDemoReader, ItemProcessor<Duplicata, Duplicata> stopDemoProcessor) {
		return new StepBuilder("stopRestartStep", jobRepository)
				.<Duplicata, Duplicata>chunk(5, transactionManager)
				.reader(stopDemoReader)
				.processor(stopDemoProcessor)
				.writer(duplicatas -> log.info("[D5] Chunk validé : ids {}", duplicatas.getItems().stream().map(Duplicata::getId).toList()))
				.build();
	}

	@Bean
	Job stopRestartDemoJob(JobRepository jobRepository, Step stopRestartStep) {
		return new JobBuilder("stopRestartDemoJob", jobRepository).start(stopRestartStep).build();
	}
}
