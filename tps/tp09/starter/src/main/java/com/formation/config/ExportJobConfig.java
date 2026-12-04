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
import org.springframework.batch.repeat.RepeatStatus;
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
				// TODO 1 : ne sélectionner que les duplicatas dont le montant dépasse 4500 (clause WHERE)
				.sql("SELECT id, numero_fiscal, montant, annee, pdf_url FROM duplicata ORDER BY id")
				.rowMapper(BatchInfraConfig.DUPLICATA_ROW_MAPPER)
				.build();
	}

	/** Processor (facultatif dans un Step) : transforme un Duplicata en une ligne de texte. */
	@Bean
	ItemProcessor<Duplicata, String> exportProcessor() {
		// TODO 2 : retourner la ligne "numeroFiscal;montant;annee" (ex. "Maurene;6834;2018")
		return duplicata -> "";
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
		// TODO 3 : remplacer ce tasklet provisoire par un step par chunks de 100 :
		//   .<Duplicata, String>chunk(100, transactionManager) puis .reader(...) .processor(...) .writer(...)
		return new StepBuilder("exportStep", jobRepository)
				.tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
				.build();
	}

	/** Job : un seul Step. Le Job est la définition du traitement, le Step en est une étape. */
	@Bean
	Job exportJob(JobRepository jobRepository, Step exportStep, Step finalisationStep) {
		// TODO 4 : démarrer le job avec exportStep (finalisationStep est un step provisoire de la démonstration D1)
		return new JobBuilder("exportJob", jobRepository)
				.start(finalisationStep)
				.build();
	}
}
