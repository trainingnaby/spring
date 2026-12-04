package com.formation.web;

import java.util.List;
import java.util.Map;

/** Représentation JSON simple d'une JobExecution (évite de sérialiser les objets Spring Batch). */
public record ExecutionDto(String jobName, Long executionId, Long instanceId, String status, String exitCode,
		String startTime, String endTime, Map<String, String> parametres, List<StepDto> steps) {

	public record StepDto(String stepName, String status, String exitCode, long readCount, long writeCount,
			long filterCount, long commitCount, long rollbackCount, long skipCount) {
	}
}
