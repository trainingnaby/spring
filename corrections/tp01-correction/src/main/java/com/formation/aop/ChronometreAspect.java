package com.formation.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ChronometreAspect {

	@Around("@annotation(com.formation.aop.Chronometre)") // toutes les méthodes annotées avec @Chronometre
	public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
		long debut = System.nanoTime(); // debut du chronométrage
		try {
			return joinPoint.proceed(); // appel de la méthode cible (la méthode annotée avec @Chronometre) et récupération du résultat
		} finally {
			double dureeMs = (System.nanoTime() - debut) / 1_000_000.0; // calcul de la durée en millisecondes
			System.out.println("[Chronometre] " + joinPoint.getSignature().getName() + " : " + dureeMs + " ms");
		}
	}

}
