package com.formation.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// Pas de relation JPA vers Duplicata : l'audit doit pouvoir exister meme si le duplicata est annule
@Entity
public class DuplicataAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private Long duplicataId;
	private String action;
	private LocalDateTime dateAction;

	public DuplicataAudit() {
	}

	public DuplicataAudit(Long duplicataId, String action) {
		this.duplicataId = duplicataId;
		this.action = action;
		this.dateAction = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getDuplicataId() {
		return duplicataId;
	}

	public void setDuplicataId(Long duplicataId) {
		this.duplicataId = duplicataId;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public LocalDateTime getDateAction() {
		return dateAction;
	}

	public void setDateAction(LocalDateTime dateAction) {
		this.dateAction = dateAction;
	}

	@Override
	public String toString() {
		return "DuplicataAudit [id=" + id + ", duplicataId=" + duplicataId + ", action=" + action + ", dateAction="
				+ dateAction + "]";
	}

}
