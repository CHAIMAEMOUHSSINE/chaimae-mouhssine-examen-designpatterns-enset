package net.chaimae.aspects;

import java.util.Objects;

public final class ContexteUtilisateur {
    public enum Role { LECTEUR, AGENT }

    private static final ThreadLocal<Role> ROLE = new ThreadLocal<>();

    private ContexteUtilisateur() {}

    static boolean estAgent() {
        return ROLE.get() == Role.AGENT;
    }

    public static void agirEnTantQue(Role role, Runnable action) {
        Role avant = ROLE.get();
        ROLE.set(Objects.requireNonNull(role));
        try {
            action.run();
        } finally {
            if (avant == null) ROLE.remove();
            else ROLE.set(avant);
        }
    }
}
