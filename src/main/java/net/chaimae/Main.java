package net.chaimae;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.chaimae.adapter.CalculateurAdapter;
import net.chaimae.aspects.ContexteUtilisateur;
import net.chaimae.aspects.ContexteUtilisateur.Role;
import net.chaimae.decorator.ManutentionSpeciale;
import net.chaimae.decorator.SuiviRenforce;
import net.chaimae.model.Colis;
import net.chaimae.model.Expedition;
import net.chaimae.model.Site;
import net.chaimae.model.Troncon;
import net.chaimae.observer.ObservateurExpedition;
import net.chaimae.strategy.TarifExpress;
import net.chaimae.strategy.TarifStandard;

public class Main {
    public static void main(String[] args) {
        Site a = new Site("A", "Dépôt", Site.Type.DEPOT);
        Site b = new Site("B", "Tri", Site.Type.CENTRE_TRI);
        Site c = new Site("C", "Relais", Site.Type.POINT_RELAIS);
        Troncon ab = new Troncon(a, b, 100, new TarifStandard());
        Troncon bc = new Troncon(b, c, 40, new TarifExpress());
        Expedition expedition = new Expedition(new Colis("C-01", 2));

        prix(16, ab.cout(2), "T1 Standard");
        ab.setPolitique(new TarifExpress());
        prix(26, ab.cout(2), "T1 Express");
        ab.ajouterOption(SuiviRenforce::new);
        ab.ajouterOption(ManutentionSpeciale::new);
        ab.setPolitique(new TarifStandard());
        prix(26, ab.cout(2), "T2 Options +3 et +7, conservées après changement de tarif");

        CalculateurAdapter adaptateur = new CalculateurAdapter((g, km) -> {
            exiger(g == 1235 && km == 50, "Unités transmises à l’ancien calculateur");
            System.out.println("[ANCIEN] " + g + " g / " + km + " km");
            return 1234;
        });
        prix(12.34, new Troncon(a, b, 50, adaptateur).cout(1.2346), "T3 Adaptateur");
        refuser("T3 poids hors plage int", ArithmeticException.class,
                () -> adaptateur.calculer(3_000_000, 50));
        refuser("T4 poids nul", IllegalArgumentException.class, () -> new Colis("X", 0));
        refuser("T4 distance négative", IllegalArgumentException.class,
                () -> new Troncon(a, b, -1, new TarifStandard()));
        refuser("T4 estimation sans itinéraire", IllegalStateException.class, expedition::estimerCout);
        refuser("T4 départ sans itinéraire", IllegalStateException.class, () -> agent(expedition::expedier));
        refuser("T4 liste vide", IllegalArgumentException.class, () -> expedition.definirItineraire(List.of()));
        expedition.definirItineraire(List.of(ab, bc));
        refuser("T4 itinéraire discontinu", IllegalArgumentException.class,
                () -> expedition.definirItineraire(List.of(bc, ab)));
        prix(44.80, expedition.estimerCout(), "T5 Estimation avant départ, itinéraire valide conservé");

        List<String> notifications = new ArrayList<>();
        ObservateurExpedition tableau = (ref, avant, apres) -> {
            notifications.add("Tableau:" + apres);
            System.out.println("[TABLEAU] " + ref + " : " + avant + " -> " + apres);
        };
        ObservateurExpedition client = (ref, avant, apres) -> {
            notifications.add("Client:" + apres);
            System.out.println("[CLIENT] " + ref + " : " + avant + " -> " + apres);
        };
        expedition.abonner(tableau);
        expedition.abonner(client);
        refuser("T6 LECTEUR expédie", SecurityException.class, expedition::expedier);
        refuser("T6 AGENT livre trop tôt", IllegalStateException.class, () -> agent(expedition::confirmerLivraison));
        exiger(expedition.etat().equals("Préparation") && notifications.isEmpty(), "Refus sans effet");
        agent(expedition::expedier);
        exiger(expedition.etat().equals("En transit"), "Départ autorisé");
        expedition.desabonner(client);
        refuser("T7 modification en transit", IllegalStateException.class,
                () -> expedition.definirItineraire(List.of(ab)));
        refuser("T7 second départ", IllegalStateException.class, () -> agent(expedition::expedier));
        refuser("T7 LECTEUR livre", SecurityException.class, expedition::confirmerLivraison);
        exiger(expedition.etat().equals("En transit"), "Refus de livrer sans effet");
        agent(expedition::confirmerLivraison);
        refuser("T8 seconde livraison", IllegalStateException.class, () -> agent(expedition::confirmerLivraison));
        exiger(expedition.etat().equals("Livrée"), "Livraison autorisée");
        exiger(notifications.equals(List.of("Tableau:En transit", "Client:En transit", "Tableau:Livrée")),
                "Ordre des notifications et désabonnement");
        prix(44.80, expedition.estimerCout(), "T8 Estimation après livraison");
        System.out.println("[OK] T6–T8 États, rôles et notifications vérifiés.");
    }

    private static void agent(Runnable action) {
        ContexteUtilisateur.agirEnTantQue(Role.AGENT, action);
    }

    private static void prix(double attendu, double obtenu, String scenario) {
        exiger(Math.abs(attendu - obtenu) < 0.00001, scenario);
        System.out.printf(Locale.FRANCE, "[OK] %s : %.2f DH%n", scenario, obtenu);
    }

    private static void refuser(String scenario, Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (!type.isInstance(e)) throw e;
            System.out.println("[OK] " + scenario + " : " + e.getClass().getSimpleName());
            return;
        }
        throw new AssertionError("Refus attendu : " + scenario);
    }

    private static void exiger(boolean condition, String scenario) {
        if (!condition) throw new AssertionError(scenario);
    }
}
