package com.formation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

import com.formation.domain.Duplicata;
import com.formation.projection.DuplicataProjection;

// Configuration Spring Data REST (fournie)
@Configuration
public class RestConfig implements RepositoryRestConfigurer {

	@Override
	public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
		// affiche l'id dans le JSON des duplicatas
		config.exposeIdsFor(Duplicata.class);
		// enregistre la projection DuplicataProjection pour qu'elle soit utilisable via /duplicatas?projection=duplicataProjection
		
		config.getProjectionConfiguration().addProjection(DuplicataProjection.class);

		// Les ecritures generees contourneraient DuplicataService (validation, URL du
		// PDF) :
		// seules les lectures sont autorisees ; creations et modifications passent par
		// /api.
		config.getExposureConfiguration().forDomainType(Duplicata.class)
				.withCollectionExposure((metadata, methods) -> methods.disable(HttpMethod.POST)).withItemExposure(
						(metadata, methods) -> methods.disable(HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE));
		
	}

}
