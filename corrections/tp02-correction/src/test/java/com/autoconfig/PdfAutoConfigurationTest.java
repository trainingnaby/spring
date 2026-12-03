package com.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;

import com.formation.config.DuplicataProperties;
import com.formation.service.LocalPdfUrlGenerator;
import com.formation.service.PdfUrlGenerator;
import com.formation.service.RemotePdfUrlGenerator;

class PdfAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withUserConfiguration(ProprietesConfig.class)
			.withConfiguration(AutoConfigurations.of(PdfAutoConfiguration.class))
			.withPropertyValues("duplicata.pdf-base-url=http://test/", "duplicata.montant-max=1000");

	@Test
	void generateurParDefautCree() {
		runner.run(context -> {
			assertThat(context).hasSingleBean(PdfUrlGenerator.class);
			assertThat(context.getBean(PdfUrlGenerator.class)).isInstanceOf(LocalPdfUrlGenerator.class);
		});
	}

	@Test
	void generateurPersonnaliseDesactiveLeGenerateurParDefaut() {
		runner.withUserConfiguration(GenerateurPersonnaliseConfig.class).run(context -> {
			assertThat(context).hasSingleBean(PdfUrlGenerator.class);
			assertThat(context.getBean(PdfUrlGenerator.class)).isInstanceOf(RemotePdfUrlGenerator.class);
		});
	}

	@EnableConfigurationProperties(DuplicataProperties.class)
	static class ProprietesConfig {
	}

	static class GenerateurPersonnaliseConfig {
		@Bean
		PdfUrlGenerator generateurPersonnalise(DuplicataProperties properties) {
			return new RemotePdfUrlGenerator(properties);
		}
	}

}
