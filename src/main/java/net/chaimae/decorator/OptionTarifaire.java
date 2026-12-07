package net.chaimae.decorator;

import java.util.Objects;
import net.chaimae.strategy.PolitiqueTarifaire;

public abstract class OptionTarifaire implements PolitiqueTarifaire {
    private final PolitiqueTarifaire composant;
    private final double supplement;

    protected OptionTarifaire(PolitiqueTarifaire composant, double supplement) {
        this.composant = Objects.requireNonNull(composant);
        this.supplement = supplement;
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return composant.calculer(poidsKg, distanceKm) + supplement;
    }
}
