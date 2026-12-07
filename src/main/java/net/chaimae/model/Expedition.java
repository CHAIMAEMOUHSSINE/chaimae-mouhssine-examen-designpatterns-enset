package net.chaimae.model;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.chaimae.observer.ObservateurExpedition;
import net.chaimae.state.EtatExpedition;
import net.chaimae.state.Preparation;

public final class Expedition {
    private final Colis colis;
    private List<Troncon> itineraire = List.of();
    private EtatExpedition etat = new Preparation();
    private final Set<ObservateurExpedition> observateurs = new LinkedHashSet<>();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public String etat() { return etat.libelle(); }

    public void definirItineraire(List<Troncon> troncons) {
        etat.verifierModification();
        List<Troncon> copie = List.copyOf(troncons);
        if (copie.isEmpty()) throw new IllegalArgumentException("L’itinéraire est vide.");
        for (int i = 1; i < copie.size(); i++) {
            if (!copie.get(i - 1).arrivee().code().equals(copie.get(i).depart().code())) {
                throw new IllegalArgumentException("Deux tronçons consécutifs ne se suivent pas.");
            }
        }
        itineraire = copie;
    }

    public double estimerCout() {
        if (itineraire.isEmpty()) throw new IllegalStateException("Itinéraire absent.");
        double total = 0;
        for (Troncon troncon : itineraire) total += troncon.cout(colis.poidsKg());
        return total;
    }

    public void expedier() {
        changerEtat(etat.expedier(!itineraire.isEmpty()));
    }

    public void confirmerLivraison() {
        changerEtat(etat.confirmerLivraison());
    }

    public void abonner(ObservateurExpedition observateur) {
        observateurs.add(Objects.requireNonNull(observateur));
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private void changerEtat(EtatExpedition suivant) {
        String avant = etat.libelle();
        etat = suivant;
        String apres = etat.libelle();
        for (ObservateurExpedition observateur : List.copyOf(observateurs)) {
            try {
                observateur.changementEtat(colis.reference(), avant, apres);
            } catch (RuntimeException e) {
                System.err.println("[OBS] Notification en échec : " + e);
            }
        }
    }
}
