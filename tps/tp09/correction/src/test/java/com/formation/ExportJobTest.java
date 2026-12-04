package com.formation;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Test fourni (démonstration formateur) : lance exportJob sur 5 duplicatas de test, dans une base H2 en mémoire
 * distincte de celle du TP et avec un fichier de sortie temporaire. Plusieurs Jobs existent : on désigne exportJob.
 */
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:testbatch",
		"tp.init.fichier=classpath:duplicatas-test.csv" })
@SpringBatchTest
class ExportJobTest {

	@TempDir
	static Path repertoireTemporaire;

	@DynamicPropertySource
	static void fichierDeSortie(DynamicPropertyRegistry registry) {
		registry.add("tp.export.fichier", () -> repertoireTemporaire.resolve("export.txt").toString());
	}

	@Autowired
	private JobLauncherTestUtils jobLauncherTestUtils;

	@Autowired
	@Qualifier("exportJob")
	private Job exportJob;

	@Autowired
	@Qualifier("jobLauncher")
	private JobLauncher jobLauncher;

	@BeforeEach
	void choisirLeJobEtLeLanceur() {
		jobLauncherTestUtils.setJob(exportJob);
		jobLauncherTestUtils.setJobLauncher(jobLauncher);
	}

	@Test
	void exportJobExporteLesDuplicatasDeMontantSuperieurA4500() throws Exception {
		JobExecution execution = jobLauncherTestUtils
				.launchJob(new JobParametersBuilder().addLong("runId", 1L).toJobParameters());

		assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
		StepExecution step = execution.getStepExecutions().iterator().next();
		assertThat(step.getReadCount()).isEqualTo(2);
		assertThat(step.getWriteCount()).isEqualTo(2);
		List<String> lignes = Files.readAllLines(repertoireTemporaire.resolve("export.txt"));
		assertThat(lignes).containsExactly("Bob;5000;2021", "David;7500;2023");
	}
}
