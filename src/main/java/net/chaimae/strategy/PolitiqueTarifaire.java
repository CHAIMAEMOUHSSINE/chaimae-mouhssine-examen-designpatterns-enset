package net.chaimae.strategy;

@FunctionalInterface
public interface PolitiqueTarifaire {
    double calculer(double poidsKg, double distanceKm);
}
