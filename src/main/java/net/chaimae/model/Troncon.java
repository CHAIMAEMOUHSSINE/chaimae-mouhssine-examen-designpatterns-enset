package net.chaimae.model;

import java.util.Objects;
import java.util.function.UnaryOperator;
import net.chaimae.strategy.PolitiqueTarifaire;

public final class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;
    private PolitiqueTarifaire tarif = this::coutDeBase;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive et finie.");
        }
        this.distanceKm = distanceKm;
        setPolitique(politique);
    }

    public Site depart() { return depart; }
    public Site arrivee() { return arrivee; }

    public void setPolitique(PolitiqueTarifaire politique) {
        this.politique = Objects.requireNonNull(politique);
    }

    public void ajouterOption(UnaryOperator<PolitiqueTarifaire> option) {
        tarif = Objects.requireNonNull(option.apply(tarif));
    }

    public double cout(double poidsKg) {
        return tarif.calculer(poidsKg, distanceKm);
    }

    private double coutDeBase(double poidsKg, double distanceKm) {
        return politique.calculer(poidsKg, distanceKm);
    }
}
