package com.gestionstock.controller;

import com.gestionstock.model.Fournisseur;
import com.gestionstock.service.FournisseurService;
import com.gestionstock.service.FournisseurServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class FournisseurController {

    @FXML
    private TableView<Fournisseur> tableFournisseurs;
    @FXML
    private TableColumn<Fournisseur, String> colonneNom;
    @FXML
    private TableColumn<Fournisseur, String> colonneEmail;
    @FXML
    private TableColumn<Fournisseur, String> colonneTel;
    @FXML
    private TableColumn<Fournisseur, Long> colonneNbProduits;

    private final FournisseurService fournisseurService = new FournisseurServiceImpl();

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colonneNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colonneEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colonneTel.setCellValueFactory(new PropertyValueFactory<>("tel"));
        colonneNbProduits.setCellValueFactory(data -> {
            long nb = fournisseurService.countProduitsByFournisseur(data.getValue().getId());
            return new javafx.beans.property.SimpleObjectProperty<>(nb);
        });
    }

    private void chargerDonnees() {
        List<Fournisseur> fournisseurs = fournisseurService.findAllFournisseurs();
        ObservableList<Fournisseur> liste = FXCollections.observableArrayList(fournisseurs);
        tableFournisseurs.setItems(liste);
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void ouvrirFormulaireModification() {
        Fournisseur fournisseurSelectionne = tableFournisseurs.getSelectionModel().getSelectedItem();

        if (fournisseurSelectionne == null) {
            afficherAlerteInfo("Veuillez sélectionner un fournisseur à modifier.");
            return;
        }

        ouvrirFormulaire(fournisseurSelectionne);
    }

    private void ouvrirFormulaire(Fournisseur fournisseurAModifier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/AddFournisseurDialog.fxml"));
            Parent racine = loader.load();

            AddFournisseurDialogController controller = loader.getController();
            if (fournisseurAModifier != null) {
                controller.preRemplirPourModification(fournisseurAModifier);
            }

            Stage fenetreDialogue = new Stage();
            fenetreDialogue.setTitle(fournisseurAModifier != null ? "Modifier Fournisseur" : "Nouveau Fournisseur");
            fenetreDialogue.initModality(Modality.APPLICATION_MODAL);
            fenetreDialogue.setScene(new Scene(racine));
            fenetreDialogue.showAndWait();

            if (controller.isEnregistrementReussi()) {
                chargerDonnees();
            }

        } catch (IOException e) {
            afficherAlerteErreur("Impossible d'ouvrir le formulaire de fournisseur.");
        }
    }

    @FXML
    private void supprimerFournisseur() {
        Fournisseur fournisseurSelectionne = tableFournisseurs.getSelectionModel().getSelectedItem();

        if (fournisseurSelectionne == null) {
            afficherAlerteInfo("Veuillez sélectionner un fournisseur à supprimer.");
            return;
        }

        long nbProduitsRattaches = fournisseurService.countProduitsByFournisseur(fournisseurSelectionne.getId());
        if (nbProduitsRattaches > 0) {
            afficherAlerteErreur("Impossible de supprimer ce fournisseur : " + nbProduitsRattaches + " produit(s) y sont encore rattachés.");
            return;
        }

        Alert alerteConfirmation = new Alert(Alert.AlertType.CONFIRMATION);
        alerteConfirmation.setTitle("Confirmation de suppression");
        alerteConfirmation.setHeaderText(null);
        alerteConfirmation.setContentText("Voulez-vous vraiment supprimer le fournisseur \"" + fournisseurSelectionne.getNom() + "\" ?");

        Optional<ButtonType> reponse = alerteConfirmation.showAndWait();

        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            fournisseurService.deleteFournisseur(fournisseurSelectionne.getId());
            chargerDonnees();
        }
    }

    private void afficherAlerteInfo(String message) {
        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setTitle("Information");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    private void afficherAlerteErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}