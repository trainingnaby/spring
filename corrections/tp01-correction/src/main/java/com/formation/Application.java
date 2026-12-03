package com.formation;

import javax.swing.Spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.EnableAsync;

import com.formation.service.DuplicataService;

@SpringBootApplication
@ConfigurationPropertiesScan // enregistre DuplicataProperties comme bean
@EnableAsync // exercice 5 (complement) : active @Async
public class Application {

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication.run(Application.class, args);

		// Recuperer le bean de nom duplicataService et afficher ses duplicatas
		DuplicataService duplicataService = context.getBean("duplicataService", DuplicataService.class);
		System.out.println(duplicataService.listDuplicatas());

//		// voir les beans dans le contexte Spring
//		System.out.println("================ beans dans le contexte spring 	======================");
//		String[] beanNames = context.getBeanDefinitionNames();
//		for (String beanName : beanNames) {
//			System.out.println(beanName);
//		}
//		
//		System.out.println("======================================");

	}

}
