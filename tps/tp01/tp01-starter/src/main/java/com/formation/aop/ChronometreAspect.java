package com.formation.aop;

import org.aspectj.lang.ProceedingJoinPoint;

// TODO 6.2 : en faire un aspect Spring (@Aspect, @Component)
public class ChronometreAspect {

	// TODO 6.2 : @Around sur les methodes annotees @Chronometre ; mesurer avec System.nanoTime(),
	// afficher le nom de la methode et la duree en ms, retourner le resultat (try/finally)
	public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
		return joinPoint.proceed();
	}

}
