package com.formation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.formation.repository.DuplicataElasticRepository;

// Profil par defaut (dev) : les utilisateurs AAA, BBB, CCC existent
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

	@Autowired
	MockMvc mockMvc;

	// ce test herite des TP precedents et ne depend pas d'Elasticsearch
	@MockitoBean
	DuplicataElasticRepository elasticRepository;

	@Test
	void listeDesDuplicatas() throws Exception {
		mockMvc.perform(get("/api/duplicatas")).andExpect(status().isOk());
	}

	@Test
	void creationValide() throws Exception {
		mockMvc.perform(post("/api/duplicata/dto").contentType(MediaType.APPLICATION_JSON)
				.content("{\"numeroFiscal\":\"1000000000001\",\"montant\":500,\"annee\":2023}"))
				.andExpect(status().isCreated()).andExpect(header().exists("Location"));
	}

	@Test
	void creationInvalide() throws Exception {
		mockMvc.perform(post("/api/duplicata/dto").contentType(MediaType.APPLICATION_JSON)
				.content("{\"numeroFiscal\":\"\",\"montant\":500,\"annee\":2023}"))
				.andExpect(status().isBadRequest());
	}

}
