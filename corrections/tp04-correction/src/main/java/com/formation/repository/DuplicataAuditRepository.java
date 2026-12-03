package com.formation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.formation.domain.DuplicataAudit;

public interface DuplicataAuditRepository extends JpaRepository<DuplicataAudit, Long> {

}
