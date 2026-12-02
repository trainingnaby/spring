package com.formation.demo;

import java.util.UUID;

import org.springframework.stereotype.Component;

// TODO 4.2 : declarer ce bean avec le scope prototype
@Component
public class GenerationContext {

	private final String id = UUID.randomUUID().toString();

	public String getId() {
		return id;
	}

}
