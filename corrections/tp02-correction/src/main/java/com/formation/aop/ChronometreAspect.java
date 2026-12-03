package com.formation.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ChronometreAspect {

	@Around("@annotation(com.formation.aop.Chronometre)")
	public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
		long debut = System.nanoTime();
		try {
			return joinPoint.proceed();
		} finally {
			double dureeMs = (System.nanoTime() - debut) / 1_000_000.0;
			System.out.println("[Chronometre] " + joinPoint.getSignature().getName() + " : " + dureeMs + " ms");
		}
	}

}
