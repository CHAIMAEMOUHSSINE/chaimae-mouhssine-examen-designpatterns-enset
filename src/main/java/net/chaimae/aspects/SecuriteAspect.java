package net.chaimae.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class SecuriteAspect {
    @Before("execution(void net.chaimae.model.Expedition.expedier())"
            + " || execution(void net.chaimae.model.Expedition.confirmerLivraison())")
    public void verifierRole() {
        if (!ContexteUtilisateur.estAgent()) {
            throw new SecurityException("Accès refusé : le rôle AGENT est requis.");
        }
    }
}
