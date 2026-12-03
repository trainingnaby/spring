package com.formation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.formation.config.DuplicataProperties;
import com.formation.domain.Duplicata;
import com.formation.event.DuplicataCreatedEvent;
import com.formation.exception.MontantException;
import com.formation.exception.UserException;
import com.formation.service.DuplicataService;
import com.formation.service.PdfUrlGenerator;
import com.formation.service.UserService;

// Test sans contexte Spring : les dependances sont des mocks passes au constructeur
@ExtendWith(MockitoExtension.class)
class DuplicataServiceTest {

	@Mock
	UserService userService;
	@Mock
	PdfUrlGenerator pdfUrlGenerator;
	@Mock
	ApplicationEventPublisher eventPublisher;

	DuplicataService duplicataService;

	@BeforeEach
	void setUp() {
		DuplicataProperties properties = new DuplicataProperties();
		properties.setPdfBaseUrl("http://test/");
		properties.setMontantMax(1000);
		duplicataService = new DuplicataService(userService, pdfUrlGenerator, properties, eventPublisher);
	}

	@Test
	void creationValide() {
		when(pdfUrlGenerator.genererUrl(any())).thenReturn("http://test/doc.pdf");

		Duplicata duplicata = duplicataService.createDuplicata("AAA", 500, 2023);

		assertEquals("http://test/doc.pdf", duplicata.getPdfUrl());
		assertEquals(1, duplicataService.listDuplicatas().size());
		verify(eventPublisher).publishEvent(any(DuplicataCreatedEvent.class));
	}

	@Test
	void utilisateurInconnu() {
		when(userService.findByNumeroFiscal("ZZZ")).thenThrow(new UserException("User not found"));

		assertThrows(UserException.class, () -> duplicataService.createDuplicata("ZZZ", 500, 2023));
		verifyNoInteractions(eventPublisher);
	}

	@Test
	void montantTropEleve() {
		assertThrows(MontantException.class, () -> duplicataService.createDuplicata("AAA", 5000, 2023));
	}

}
