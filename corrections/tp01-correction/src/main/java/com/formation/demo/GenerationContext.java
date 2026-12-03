package com.formation.demo;

import java.util.UUID;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class GenerationContext {

	private final String id = UUID.randomUUID().toString();

	public String getId() {
		return id;
	}

}
