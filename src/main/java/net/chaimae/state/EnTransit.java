package net.chaimae.state;

public final class EnTransit implements EtatExpedition {
    @Override
    public String libelle() { return "En transit"; }

    @Override
    public EtatExpedition confirmerLivraison() { return new Livree(); }
}
