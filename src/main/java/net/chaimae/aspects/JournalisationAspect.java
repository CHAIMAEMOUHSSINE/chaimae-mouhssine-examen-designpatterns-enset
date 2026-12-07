package net.chaimae.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("net.chaimae.aspects.JournalisationAspect, net.chaimae.aspects.SecuriteAspect")
public class JournalisationAspect {
    @Around("execution(* *(..)) && (within(net.chaimae.model..*) || within(net.chaimae.strategy..*)"
            + " || within(net.chaimae.state..*) || within(net.chaimae.observer..*)"
            + " || within(net.chaimae.adapter..*) || within(net.chaimae.decorator..*)"
            + " || within(net.chaimae.legacy..*))")
    public Object journaliser(ProceedingJoinPoint appel) throws Throwable {
        String methode = appel.getSignature().getDeclaringType().getSimpleName()
                + "." + appel.getSignature().getName();
        try {
            Object resultat = appel.proceed();
            System.out.println("[LOG] " + methode + " -> succès");
            return resultat;
        } catch (Throwable e) {
            System.out.println("[LOG] " + methode + " -> exception " + e.getClass().getSimpleName());
            throw e;
        }
    }
}
