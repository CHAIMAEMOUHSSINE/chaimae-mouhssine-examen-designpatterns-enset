package net.chaimae.state;

public final class Preparation implements EtatExpedition {
    @Override
    public String libelle() { return "Préparation"; }

    @Override
    public void verifierModification() {}

    @Override
    public EtatExpedition expedier(boolean itineraireValide) {
        if (!itineraireValide) throw new IllegalStateException("Itinéraire absent.");
        return new EnTransit();
    }
}
