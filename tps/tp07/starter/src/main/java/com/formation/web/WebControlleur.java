package com.formation.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.formation.service.DuplicataService;

// Interface web (Thymeleaf) : fournie. La logique metier reste dans DuplicataService.
@Controller
@RequestMapping("/web")
public class WebControlleur {

	private final DuplicataService duplicataService;

	public WebControlleur(DuplicataService duplicataService) {
		this.duplicataService = duplicataService;
	}

	@GetMapping("/duplicatas")
	public String duplicatas(Model model) {
		model.addAttribute("duplicatas", duplicataService.listDuplicatas());
		return "duplicatas";
	}

	@PostMapping("/duplicatas/{id}/montant")
	public String modifierMontant(@PathVariable long id, @RequestParam int montant) {
		duplicataService.modifierMontant(id, montant);
		return "redirect:/web/duplicatas";
	}

	// toutes methodes : Spring Security fait un forward en conservant la methode (ex. POST refuse par CSRF)
	@RequestMapping("/access-denied")
	public String accessDenied() {
		return "access-denied";
	}

}
