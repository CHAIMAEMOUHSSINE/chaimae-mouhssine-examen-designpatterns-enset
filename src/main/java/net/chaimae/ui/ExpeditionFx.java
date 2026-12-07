package net.chaimae.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import net.chaimae.aspects.ContexteUtilisateur;
import net.chaimae.aspects.ContexteUtilisateur.Role;
import net.chaimae.decorator.ManutentionSpeciale;
import net.chaimae.decorator.SuiviRenforce;
import net.chaimae.model.Colis;
import net.chaimae.model.Expedition;
import net.chaimae.model.Site;
import net.chaimae.model.Troncon;
import net.chaimae.strategy.TarifExpress;
import net.chaimae.strategy.TarifStandard;

public class ExpeditionFx extends Application {
    private Expedition expedition;
    private final List<Troncon> troncons = new ArrayList<>();
    private final Label etat = new Label("Aucune expédition");
    private final Label message = new Label();

    @Override
    public void start(Stage stage) {
        List<Site> sites = List.of(new Site("A", "Dépôt", Site.Type.DEPOT),
                new Site("B", "Centre de tri", Site.Type.CENTRE_TRI),
                new Site("C", "Point relais", Site.Type.POINT_RELAIS));
        String[] noms = sites.stream().map(s -> s.code() + " — " + s.nom()).toArray(String[]::new);
        var depart = choix(noms);
        var arrivee = choix(noms);
        arrivee.getSelectionModel().select(1);
        var tarif = choix("Standard", "Express");
        var role = choix(Role.LECTEUR, Role.AGENT);
        var reference = new TextField("C-01");
        var poids = new TextField("2");
        var distance = new TextField("100");
        var suivi = new CheckBox("Suivi +3 DH");
        var manutention = new CheckBox("Manutention +7 DH");
        var liste = new ListView<String>();
        liste.setPrefHeight(104);
        message.setWrapText(true);

        var grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.addRow(0, new Label("Référence"), reference, new Label("Poids (kg)"), poids);
        grille.addRow(1, new Label("Départ"), depart, new Label("Arrivée"), arrivee);
        grille.addRow(2, new Label("Distance (km)"), distance, new Label("Tarif"), tarif);
        grille.addRow(3, new Label("Rôle (démo)"), role, suivi, manutention);

        var actions = new HBox(8,
                bouton("Nouveau colis", () -> {
                    expedition = new Expedition(new Colis(reference.getText(), nombre(poids)));
                    expedition.abonner((ref, avant, apres) -> etat.setText(ref + " : " + apres));
                    troncons.clear();
                    liste.getItems().clear();
                    etat.setText(reference.getText() + " : " + expedition.etat());
                }),
                bouton("Ajouter un tronçon", () -> {
                    Site de = sites.get(depart.getSelectionModel().getSelectedIndex());
                    Site vers = sites.get(arrivee.getSelectionModel().getSelectedIndex());
                    double km = nombre(distance);
                    var troncon = new Troncon(de, vers, km,
                            "Express".equals(tarif.getValue()) ? new TarifExpress() : new TarifStandard());
                    if (suivi.isSelected()) troncon.ajouterOption(SuiviRenforce::new);
                    if (manutention.isSelected()) troncon.ajouterOption(ManutentionSpeciale::new);
                    var candidat = new ArrayList<>(troncons);
                    candidat.add(troncon);
                    expedition.definirItineraire(candidat);
                    troncons.add(troncon);
                    liste.getItems().add(de.code() + " → " + vers.code() + " | " + km + " km | " + tarif.getValue()
                            + (suivi.isSelected() ? " + suivi" : "")
                            + (manutention.isSelected() ? " + manutention" : ""));
                }),
                bouton("Estimer", () -> message.setText(String.format(Locale.FRANCE,
                        "Coût estimé : %.2f DH", expedition.estimerCout()))),
                bouton("Expédier", () -> ContexteUtilisateur.agirEnTantQue(role.getValue(), expedition::expedier)),
                bouton("Confirmer livraison",
                        () -> ContexteUtilisateur.agirEnTantQue(role.getValue(), expedition::confirmerLivraison)));
        for (int i = 1; i < actions.getChildren().size(); i++) {
            actions.getChildren().get(i).disableProperty().bind(etat.textProperty().isEqualTo("Aucune expédition"));
        }

        etat.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        var racine = new VBox(12, etat, grille, actions, liste, message);
        racine.setPadding(new Insets(16));
        stage.setTitle("Suivi des expéditions");
        stage.setScene(new Scene(racine, 680, 375));
        stage.show();
    }

    @SafeVarargs
    private static <T> ChoiceBox<T> choix(T... valeurs) {
        var choix = new ChoiceBox<>(FXCollections.observableArrayList(valeurs));
        choix.getSelectionModel().selectFirst();
        return choix;
    }

    private static double nombre(TextField champ) {
        return Double.parseDouble(champ.getText().trim().replace(',', '.'));
    }

    private Button bouton(String libelle, Runnable action) {
        var bouton = new Button(libelle);
        bouton.setOnAction(event -> {
            message.setText("");
            try {
                action.run();
            } catch (RuntimeException e) {
                message.setText(e.getMessage());
            }
        });
        return bouton;
    }
}
