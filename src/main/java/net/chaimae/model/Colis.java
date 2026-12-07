package net.chaimae.model;

import java.util.Objects;

public record Colis(String reference, double poidsKg) {
    public Colis {
        Objects.requireNonNull(reference);
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif et fini.");
        }
    }
}
