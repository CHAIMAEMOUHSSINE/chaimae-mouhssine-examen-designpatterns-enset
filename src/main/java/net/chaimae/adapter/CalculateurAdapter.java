package net.chaimae.adapter;

import java.util.Objects;
import net.chaimae.legacy.AncienCalculateur;
import net.chaimae.strategy.PolitiqueTarifaire;

public final class CalculateurAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancien;

    public CalculateurAdapter(AncienCalculateur ancien) {
        this.ancien = Objects.requireNonNull(ancien);
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        int grammes = Math.toIntExact(Math.round(poidsKg * 1000));
        return ancien.prixCentimes(grammes, distanceKm) / 100.0;
    }
}
