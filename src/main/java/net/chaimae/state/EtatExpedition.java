package net.chaimae.state;

public interface EtatExpedition {
    String libelle();

    default void verifierModification() {
        throw new IllegalStateException("L’itinéraire ne peut être modifié qu’en préparation.");
    }

    default EtatExpedition expedier(boolean itineraireValide) {
        throw new IllegalStateException("L’expédition doit être en préparation.");
    }

    default EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("L’expédition doit être en transit.");
    }
}
