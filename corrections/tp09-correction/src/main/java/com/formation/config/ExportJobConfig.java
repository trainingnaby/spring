package com.formation.config;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.formation.model.Duplicata;

/**
 * TP STAGIAIRES : exporter depuis H2 les duplicatas dont le montant dépasse 4500
 * vers output/duplicatas-export.txt.
 * Base H2 -> JdbcCursorItemReader -> ItemProcessor -> FlatFileItemWriter -> fichier texte
 */
@Configuration
public class ExportJobConfig {

	/** Reader : lit la base progressivement (curseur SQL) et produit un objet Duplicata par ligne. */
	@Bean
	JdbcCursorItemReader<Duplicata> exportReader(DataSource dataSource) {
		return new JdbcCursorItemReaderBuilder<Duplicata>()
				.name("exportReader")
				.dataSource(dataSource)
				.sql("SELECT id, numero_fiscal, montant, annee, pdf_url FROM duplicata WHERE montant > 4500 ORDER BY id") // TODO 1
				.rowMapper(BatchInfraConfig.DUPLICATA_ROW_MAPPER)
				.build();
	}

	/** Processor (facultatif dans un Step) : transforme un Duplicata en une ligne de texte. */
	@Bean
	ItemProcessor<Duplicata, String> exportProcessor() {
		return duplicata -> duplicata.getNumeroFiscal() + ";" + duplicata.getMontant() + ";" + duplicata.getAnnee(); // TODO 2
	}

	/** Writer (fourni) : reçoit les lignes par chunks et les écrit dans le fichier. Le répertoire est créé au besoin. */
	@Bean
	FlatFileItemWriter<String> exportWriter(@Value("${tp.export.fichier}") String chemin) {
		return new FlatFileItemWriterBuilder<String>()
				.name("exportWriter")
				.resource(new FileSystemResource(chemin))
				.lineAggregator(ligne -> ligne)
				.build();
	}

	/** Step : lit, transforme, écrit 100 éléments, valide la transaction du chunk, passe au groupe suivant. */
	@Bean
	Step exportStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			JdbcCursorItemReader<Duplicata> exportReader, ItemProcessor<Duplicata, String> exportProcessor,
			FlatFileItemWriter<String> exportWriter) {
		return new StepBuilder("exportStep", jobRepository)
				.<Duplicata, String>chunk(100, transactionManager) // TODO 3
				.reader(exportReader)
				.processor(exportProcessor)
				.writer(exportWriter)
				.build();
	}

	/** Job : un seul Step. Le Job est la définition du traitement, le Step en est une étape. */
	@Bean
	Job exportJob(JobRepository jobRepository, Step exportStep) {
		return new JobBuilder("exportJob", jobRepository)
				.start(exportStep) // TODO 4
				.build();
	}
}
